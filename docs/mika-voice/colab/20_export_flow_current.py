#!/usr/bin/env python3
"""MIKA Voice // 20 - re-export the ONNX bundle against the CURRENT pocket-tts lib.

SCAR (v2.11.0): the upstream exporter (csukuangfj/pocket-tts-onnx-export) built
TTSModel.load_model(DEFAULT_VARIANT) and then did load_state_dict(our_weights,
strict=True/False) *inside a try/except that swallowed the exception*. Our 24L
split-layout safetensors hit a SIZE MISMATCH (speaker_proj 1024x512 vs our
1024x32), the load died silently, and all five graphs were traced from the
un-reloaded default model -> structurally valid ONNX that speaks gibberish.
Diagnosis chain: docs/mika-voice/colab/15..19 (runtime A/B proved artifact,
inference-lib render proved weights, key diff proved layout/model mismatch).

FIX: build the model through the PROVEN path (config-override yaml + current
lib, same as 16_diag_lib.py), ASSERT the weights actually landed (fingerprint
gate - never fail silently), patch the streaming forwards for traceability
(out-of-place cache writes, tensor-arithmetic masks, no .item()), and re-trace
all five graphs with the official IO contract (names/order from 19_diag_probes):
  lm_main      sequence[1,seq,32] text_embeddings[1,text,1024] state_i ->
               conditioning[1,1024] eos_logit[1,1] out_state_i
  lm_flow      c[1,1024] s[1,1] t[1,1] x[1,32] -> flow_dir[1,32]
  encoder      audio[1,1,len] -> latents[1,t,1024]
  conditioner  token_ids[1,seq] -> embeddings[1,seq,1024]
  decoder      latent[1,seq,32] state_i -> audio_frame out_state_i

GATE AFTER EXPORT: run 15_diag_runtime.py (numeric A/B vs the official bundle;
target rms ~0.10, sane duration). Shapes are NOT a gate - waveforms are.
"""
import argparse
import io
import os
import sys

import torch
import torch.nn as nn
import torch.nn.functional as F


# ==============================================================================
# 1. MODEL BUILD (proven config-override path - NEVER load_state_dict with a
#    swallowed exception again)
# ==============================================================================

def build_model(lib_root, base_yaml, weights_path, work_dir, tokenizer_path=""):
    import safetensors.torch
    from huggingface_hub import hf_hub_download

    sys.path.insert(0, lib_root)
    tok = tokenizer_path
    if not tok:
        # ✨ TOKENLESS LOCAL RE-EXPORT (v2.11.01 beta): the canonical tokenizer
        # lives in the GATED `kyutai/pocket-tts` repo (401 without a token). The
        # PUBLIC `kyutai/pocket-tts-without-voice-cloning` mirror ships the same
        # tokenizer.json, so a tokenless local decoder re-export still builds.
        try:
            tok = hf_hub_download(
                "kyutai/pocket-tts", "tokenizer.json", token=os.environ.get("HF_TOKEN")
            )
        except Exception as exc:  # noqa: BLE001 — the mirror IS the fallback
            print(
                "[EXPORT] gated tokenizer download failed (%s) — using public mirror"
                % exc.__class__.__name__,
                flush=True,
            )
            tok = hf_hub_download(
                "kyutai/pocket-tts-without-voice-cloning", "tokenizer.json"
            )

    cfg = io.open(base_yaml, encoding="utf-8").read()
    out = []
    for line in cfg.split("\n"):
        if line.startswith("weights_path:"):
            out.append("weights_path: %s" % weights_path)
        elif line.startswith("weights_path_without_voice_cloning:"):
            out.append("weights_path_without_voice_cloning: %s" % weights_path)
        elif "tokenizer_path:" in line:
            out.append("    tokenizer_path: %s" % tok)
        else:
            out.append(line)
    os.makedirs(work_dir, exist_ok=True)
    cfg_path = os.path.join(work_dir, "mika_local.yaml")
    io.open(cfg_path, "w", encoding="utf-8").write("\n".join(out))
    print("[EXPORT] local config written:", cfg_path, flush=True)

    from pocket_tts import TTSModel

    model = TTSModel.load_model(config=cfg_path)
    model.eval()

    # ------------------------------------------------------------------
    # WEIGHT FINGERPRINT GATE (the exact check v2.11.0 was missing).
    # Compare the in-memory model against the safetensors file, key by key.
    # A silent partial load MUST abort the export.
    # ------------------------------------------------------------------
    ref = safetensors.torch.load_file(weights_path)
    live = model.state_dict()
    missing = [k for k in ref if k not in live]
    if missing:
        raise SystemExit(
            "[GATE] %d safetensors keys missing in model, e.g. %s"
            % (len(missing), missing[:4])
        )
    bad = [
        (k, tuple(ref[k].shape), tuple(live[k].shape))
        for k in ref
        if ref[k].shape != live[k].shape
    ]
    if bad:
        raise SystemExit("[GATE] shape mismatches model vs file: %s" % bad[:4])
    probes = [k for k in ref if "flow_lm.transformer.layers.0.self_attn" in k]
    probes += [k for k in ref if k == "flow_lm.speaker_proj_weight"]
    for k in probes:
        if not torch.allclose(ref[k].float(), live[k].float()):
            raise SystemExit(
                "[GATE] WEIGHTS DID NOT LOAD: %s differs from safetensors" % k
            )
    n_layers = len(
        {k.split(".")[3] for k in live if k.startswith("flow_lm.transformer.layers.")}
    )
    print(
        "[GATE] weights verified: %d flow_lm layers, speaker_proj %s, probes match"
        % (n_layers, tuple(live["flow_lm.speaker_proj_weight"].shape)),
        flush=True,
    )
    return model


# ==============================================================================
# 2. TRACEABILITY PATCHES (current-lib API: attention.py / conv.py)
#    - attention forward: original int(offset.item()) + data-dependent pad
#      branch are untraceable; rewritten as tensor arithmetic + out-of-place
#      cache writes (clone + tensor-offset setitem -> dynamic in ONNX).
#    - conv forwards: originals mutate state tensors in-place, which ONNX
#      tracing mis-lowers; out-of-place updates keep the graph pure.
# ==============================================================================

def install_patches():
    from pocket_tts.modules import attention as att
    from pocket_tts.modules import conv as conv_mod
    from pocket_tts.modules.stateful_module import StatefulModule

    SMA = att.StreamingMultiheadAttention

    def patched_forward(self, query, model_state, attn_mask=None):
        state = None if model_state is None else self.get_state(model_state)
        projected = self.in_proj(query)
        b, t, _ = projected.shape
        d = self.dim_per_head
        q = projected[..., : self.attn_dim].view(b, t, self.num_heads, d)
        kv = projected[..., self.attn_dim:].view(b, t, 2, self.num_kv_heads, d)
        k, v = torch.unbind(kv, dim=2)

        if state is None:
            rope_off = torch.zeros((), dtype=torch.long, device=q.device)
            offset_t = torch.zeros((b,), dtype=torch.long, device=q.device)
        else:
            rope_off = state["offset"].view(-1)[0]
            offset_t = state["offset"]
        q, k = self.rope(q, k, offset=rope_off)
        q = q.transpose(1, 2)

        if state is None:
            k_attn = k.permute(0, 2, 1, 3)
            v_attn = v.permute(0, 2, 1, 3)
            pos_k = torch.arange(k_attn.shape[2], device=q.device, dtype=torch.long)
            pos_k = pos_k.view(1, -1).expand(b, -1)
        else:
            cache = state["cache"]
            off = state["offset"].view(-1)[0]
            new_cache = cache.clone()
            new_cache[0, :, off: off + k.shape[1]] = k
            new_cache[1, :, off: off + v.shape[1]] = v
            state["cache"] = new_cache
            valid = new_cache[:, :, : off + k.shape[1]]
            k_attn = valid[0].permute(0, 2, 1, 3)
            v_attn = valid[1].permute(0, 2, 1, 3)
            pos_k = torch.arange(k_attn.shape[2], device=q.device, dtype=torch.long)
            pos_k = pos_k.view(1, -1).expand(b, -1)

        if self.num_kv_heads != self.num_heads:
            rep = self.num_heads // self.num_kv_heads
            k_attn = k_attn.repeat_interleave(rep, dim=1)
            v_attn = v_attn.repeat_interleave(rep, dim=1)

        if attn_mask is None:
            pos_q = offset_t.view(-1, 1) + torch.arange(
                t, device=q.device, dtype=torch.long
            ).view(1, -1)
            delta = pos_q[:, :, None] - pos_k[:, None, :]
            keep = delta >= 0
            if self.context is not None:
                keep = keep & (delta < self.context)
            attn_mask = torch.full(keep.shape, float("-inf"), device=q.device)
            attn_mask = attn_mask.masked_fill(keep, 0.0)
            attn_mask = attn_mask[:, None]

        x = F.scaled_dot_product_attention(q, k_attn, v_attn, attn_mask, dropout_p=0.0)
        x = x.transpose(1, 2)
        bh, th, hh, dh = x.shape
        x = x.reshape(bh, th, hh * dh)
        return self.out_proj(x)

    def patched_sma_increment_step(self, state, increment=1):
        # Out-of-place offset bump (in-place += on a graph input confuses export).
        state["offset"] = state["offset"] + increment

    def patched_conv1d_forward(self, x, model_state=None):
        B, C, T = x.shape
        if model_state is None:
            state = self.init_state(B, 0)
        else:
            state = self.get_state(model_state)
        TP = state["previous"].shape[-1]
        if TP and self.pad_mode == "replicate":
            init = x[..., :1]
            state["previous"] = torch.where(
                state["first"].view(-1, 1, 1), init, state["previous"]
            )
        if TP:
            x = torch.cat([state["previous"], x], dim=-1)
        y = self.conv(x)
        if TP:
            state["previous"] = x[..., -TP:]
            if self.pad_mode == "replicate":
                state["first"] = torch.zeros_like(state["first"])
        return y

    def patched_convtr_forward(self, x, mimi_state=None):
        if mimi_state is None:
            state_dict = {"partial": self.init_state(x.shape[0], 0)["partial"]}
        else:
            state_dict = self.get_state(mimi_state)
        layer_state = state_dict["partial"]
        y = self.convtr(x)
        PT = layer_state.shape[-1]
        if PT > 0:
            y_start = y[..., :PT] + layer_state
            y_end = y[..., PT:]
            y = torch.cat([y_start, y_end], dim=-1)
            bias = self.convtr.bias
            for_partial = y[..., -PT:]
            if bias is not None:
                for_partial = for_partial - bias[:, None]
            state_dict["partial"] = for_partial
            y = y[..., :-PT]
        return y

    # Subclass attributes shadow the base-class no-op installed last.
    SMA.forward = patched_forward
    SMA.increment_step = patched_sma_increment_step
    conv_mod.StreamingConv1d.forward = patched_conv1d_forward
    conv_mod.StreamingConvTranspose1d.forward = patched_convtr_forward
    StatefulModule.increment_step = lambda self, state, increment=1: None


# ==============================================================================
# 3. STATE UTILS (inlined from onnx_export.export_utils - sorted, deterministic
#    order; the runtime flattens in the same order so IO state_i stay aligned)
# ==============================================================================

def flatten_state(state):
    flat = []
    for key in sorted(state.keys()):
        value = state[key]
        if isinstance(value, dict):
            flat.extend(flatten_state(value))
        elif isinstance(value, torch.Tensor):
            flat.append(value)
    return flat


def unflatten_state(flat_list, structure):
    state = {}
    idx = 0
    for key in sorted(structure.keys()):
        value = structure[key]
        if isinstance(value, dict):
            sub_state, consumed = unflatten_state(flat_list[idx:], value)
            state[key] = sub_state
            idx += consumed
        else:
            state[key] = flat_list[idx].clone()
            idx += 1
    return state, idx


def get_state_structure(state):
    structure = {}
    for key in sorted(state.keys()):
        value = state[key]
        if isinstance(value, dict):
            structure[key] = get_state_structure(value)
        else:
            structure[key] = "tensor"
    return structure


def _shape1(x):
    if torch.jit.is_tracing():
        from torch.onnx import operators

        return operators.shape_as_tensor(x)[1]
    return x.shape[1]


# ==============================================================================
# 4. WRAPPERS (split-flow design + mimi graphs; IO contract = official bundle)
# ==============================================================================

class FlowMainWrapper(nn.Module):
    """Backbone step: sequence+text_embeddings+states -> conditioning, eos, states."""

    def __init__(self, flow_lm, state_structure, eos_threshold=-4.0):
        super().__init__()
        self.flow_lm = flow_lm
        self.state_structure = state_structure
        self.eos_threshold = eos_threshold

    def forward(self, sequence, text_embeddings, flat_state):
        model_state, _ = unflatten_state(flat_state, self.state_structure)
        sequence = torch.where(torch.isnan(sequence), self.flow_lm.bos_emb, sequence)
        input_ = self.flow_lm.input_linear(sequence)
        transformer_out = self.flow_lm.backbone(
            input_, text_embeddings, sequence, model_state
        )
        c = transformer_out[:, -1]
        # EOS CALIBRATION (Session 9): the trainer's generation (the approved
        # listen ladder) fires EOS when raw out_eos(z) > -1.0; the sherpa C++
        # runtime fires when the graph's eos_logit > -4.0 (fixed in
        # offline-tts-pocket-impl.h). Shifting by -3.0 makes sherpa's cutoff
        # mathematically identical to the approved ladder behavior instead of
        # truncating mid-sentence (heard as "cut off at the end").
        eos_logit = self.flow_lm.out_eos(c) - 3.0

        increment = _shape1(sequence) + _shape1(text_embeddings)

        def recurse(s):
            if "offset" in s:
                s["offset"] = s["offset"] + increment
            for v in s.values():
                if isinstance(v, dict):
                    recurse(v)

        recurse(model_state)
        return (c, eos_logit, *flatten_state(model_state))


class FlowNetWrapper(nn.Module):
    """Stateless flow step: conditioning + time/noise -> velocity."""

    def __init__(self, flow_lm):
        super().__init__()
        self.flow_net = flow_lm.flow_net

    def forward(self, c, s, t, x):
        return self.flow_net(c, s, t, x)


class MimiEncoderWrapper(nn.Module):
    """Reference audio -> voice conditioning ([B, 1+T, 1024]).

    CRITICAL (Session 9): our config sets insert_bos_before_voice: true, so
    training always fed [bos_before_voice, voice, text]. The PyTorch lib
    prepends bos_before_voice in get_state_for_audio_prompt, but the sherpa
    C++ runner does NOT - it feeds the encoder output verbatim as the voice
    conditioning pass (offline-tts-pocket-impl.h). The BOS must therefore be
    baked into THIS graph, or the ONNX path runs BOS-less (out of distribution)
    and babbles while every PyTorch render sounds perfect.
    """

    def __init__(self, mimi, speaker_proj_weight, bos_before_voice):
        super().__init__()
        self.mimi = mimi
        self.register_buffer("speaker_proj_weight", speaker_proj_weight)
        self.register_buffer("bos_before_voice", bos_before_voice)

    def forward(self, audio):
        encoded = self.mimi.encode_to_latent(audio)  # [B, T, dim] (current lib)
        v_emb = F.linear(encoded, self.speaker_proj_weight)
        bos = self.bos_before_voice.expand(v_emb.shape[0], -1, -1)
        return torch.cat([bos, v_emb], dim=1)


class MimiDecoderWrapper(nn.Module):
    """Latent frame -> audio frame + updated conv/KV states."""

    def __init__(self, mimi, state_structure, emb_std, emb_mean):
        super().__init__()
        self.mimi = mimi
        self.state_structure = state_structure
        self.register_buffer("emb_std", emb_std)
        self.register_buffer("emb_mean", emb_mean)

    def forward(self, latent, flat_state):
        from pocket_tts.modules.stateful_module import increment_steps

        model_state, _ = unflatten_state(flat_state, self.state_structure)
        latent = latent * self.emb_std + self.emb_mean
        audio_frame = self.mimi.decode_from_latent(latent, model_state)
        increment = _shape1(latent) * 16  # 12.5 Hz latent -> 200 Hz transformer
        increment_steps(self.mimi, model_state, increment)
        return (audio_frame, *flatten_state(model_state))


# ==============================================================================
# 5. EXPORT + NUMERIC PARITY (pytorch wrapper vs ORT on the SAME model; this
#    catches trace bugs. The weight gate above catches the v2.11.0 bug class.)
# ==============================================================================

def _export(module, args, path, input_names, output_names, dynamic_axes):
    torch.onnx.export(
        module,
        args,
        path,
        input_names=input_names,
        output_names=output_names,
        dynamic_axes=dynamic_axes,
        opset_version=14,
        dynamo=False,
    )
    print("[EXPORT] wrote %s" % path, flush=True)


def _parity(onnx_path, inputs, pt_outs, tag):
    import numpy as np
    import onnxruntime as ort

    sess = ort.InferenceSession(onnx_path, providers=["CPUExecutionProvider"])
    outs = sess.run(None, inputs)
    for a, b in zip(pt_outs, outs):
        pa = a.detach().cpu().numpy() if isinstance(a, torch.Tensor) else a
        np.testing.assert_allclose(pa, b, rtol=1e-4, atol=1e-4)
    print("[PARITY] %s: %d outputs match (rtol 1e-4)" % (tag, len(outs)), flush=True)


def export_all(model, out_dir, seq_len, dec_seq=3000, only="all"):
    from pocket_tts.modules.stateful_module import init_states

    os.makedirs(out_dir, exist_ok=True)
    flow_lm, mimi = model.flow_lm, model.mimi
    ldim = flow_lm.ldim

    def wanted(name):
        return only in ("all", name)

    with torch.no_grad():
        # ---------------- text conditioner (tokens -> embeddings) ----------
        if wanted("conditioner"):
            tok = torch.randint(0, 1000, (1, 20))
            cond_path = os.path.join(out_dir, "text_conditioner.onnx")
            pt_cond = flow_lm.conditioner(tok)
            _export(
                flow_lm.conditioner, (tok,), cond_path, ["token_ids"], ["embeddings"],
                {"token_ids": {1: "seq_len"}, "embeddings": {1: "seq_len"}},
            )
            _parity(cond_path, {"token_ids": tok.numpy()}, [pt_cond], "conditioner")

        # ---------------- encoder (audio -> voice conditioning) -------------
        if wanted("encoder"):
            enc_path = os.path.join(out_dir, "mimi_encoder.onnx")
            enc = MimiEncoderWrapper(
                mimi,
                flow_lm.speaker_proj_weight.detach().clone(),
                flow_lm.bos_before_voice.detach().clone(),
            )
            audio = torch.randn(1, 1, 24000)
            pt_enc = enc(audio)
            _export(
                enc, (audio,), enc_path, ["audio"], ["latents"],
                {"audio": {2: "audio_len"}, "latents": {2: "latent_len"}},
            )
            _parity(enc_path, {"audio": audio.numpy()}, [pt_enc], "encoder")

        # ---------------- decoder (latent -> audio frame + states) ----------
        if wanted("decoder"):
            dec_path = os.path.join(out_dir, "mimi_decoder.onnx")
            # ✨ DECODER CAPACITY KNOB (v2.11.01 beta): the mimi transformer KV
            # cache is sized in INNER steps (200 Hz) — `seq_len` is latent frames
            # (12.5 Hz), so the old shared 1000 gave only 62.5 latent frames =
            # 5.0 s of audio before the mask build overflowed and the graph threw
            # ("Expand ... invalid expand shape"). `dec_seq` sizes ONLY the
            # decoder states: 3000 = 15 s per generated sentence.
            mimi_state = init_states(mimi, batch_size=1, sequence_length=dec_seq)
            structure = get_state_structure(mimi_state)
            flat = flatten_state(mimi_state)
            dec = MimiDecoderWrapper(mimi, structure, flow_lm.emb_std, flow_lm.emb_mean)
            latent = torch.randn(1, 1, ldim)
            pt_dec = dec(latent, flat)
            state_in = ["state_%d" % i for i in range(len(flat))]
            state_out = ["out_state_%d" % i for i in range(len(flat))]
            _export(
                dec, (latent, flat), dec_path, ["latent"] + state_in,
                ["audio_frame"] + state_out, {"latent": {1: "seq_len"}},
            )
            ort_in = {"latent": latent.numpy()}
            ort_in.update({"state_%d" % i: t.numpy() for i, t in enumerate(flat)})
            _parity(dec_path, ort_in, list(pt_dec), "decoder (%d states)" % len(flat))

        # ---------------- flow LM main --------------------------------------
        if wanted("lm_main"):
            main_path = os.path.join(out_dir, "flow_lm_main.onnx")
            lm_state = init_states(flow_lm, batch_size=1, sequence_length=seq_len)
            lm_structure = get_state_structure(lm_state)
            lm_flat = flatten_state(lm_state)
            main = FlowMainWrapper(flow_lm, lm_structure)
            seq = torch.randn(1, 1, ldim)
            text = torch.randn(1, 4, flow_lm.dim)
            pt_main = main(seq, text, lm_flat)
            lm_in = ["sequence", "text_embeddings"] + [
                "state_%d" % i for i in range(len(lm_flat))
            ]
            lm_out = ["conditioning", "eos_logit"] + [
                "out_state_%d" % i for i in range(len(lm_flat))
            ]
            _export(
                main, (seq, text, lm_flat), main_path, lm_in, lm_out,
                {"sequence": {1: "seq_len"}, "text_embeddings": {1: "text_len"}},
            )
            ort_in = {"sequence": seq.numpy(), "text_embeddings": text.numpy()}
            ort_in.update({"state_%d" % i: t.numpy() for i, t in enumerate(lm_flat)})
            _parity(main_path, ort_in, list(pt_main), "lm_main (%d states)" % len(lm_flat))

        # ---------------- flow net ------------------------------------------
        if wanted("lm_flow"):
            flow_path = os.path.join(out_dir, "flow_lm_flow.onnx")
            net = FlowNetWrapper(flow_lm)
            c = torch.randn(1, flow_lm.dim)
            s = torch.zeros(1, 1)
            t = torch.ones(1, 1)
            x = torch.randn(1, ldim)
            pt_flow = net(c, s, t, x)
            _export(
                net, (c, s, t, x), flow_path, ["c", "s", "t", "x"], ["flow_dir"],
                {"c": {0: "batch"}, "s": {0: "batch"}, "t": {0: "batch"},
                 "x": {0: "batch"}},
            )
            _parity(
                flow_path,
                {"c": c.numpy(), "s": s.numpy(), "t": t.numpy(), "x": x.numpy()},
                [pt_flow],
                "lm_flow",
            )


def main():
    parser = argparse.ArgumentParser(description="Re-export MIKA ONNX bundle (current lib)")
    parser.add_argument("--lib", default="/content/pocket-tts")
    parser.add_argument(
        "--yaml", default="/content/pocket-tts/pocket_tts/config/english_2026-04_24l.yaml"
    )
    parser.add_argument("--weights", default="/content/mika_lite_24l.safetensors")
    parser.add_argument("--output_dir", "-o", default="/content/mika_onnx_current")
    parser.add_argument("--work_dir", default="/content/libcfg")
    parser.add_argument("--seq_len", type=int, default=1000)
    # ✨ DECODER CAPACITY (v2.11.01 beta): inner-step KV capacity for the mimi
    # decoder ONLY (seconds x 200). `seq_len` stays the LM's latent-frame capacity.
    parser.add_argument("--dec_seq", type=int, default=3000)
    parser.add_argument(
        "--only",
        default="all",
        choices=["all", "decoder", "lm_main", "lm_flow", "encoder", "conditioner"],
        help="emit a single graph; decoder-only keeps every other bundle byte untouched",
    )
    parser.add_argument(
        "--tokenizer",
        default="",
        help="local tokenizer.json (skips the gated HF download)",
    )
    # parse_known_args: the colab CLI appends its own trailing args to sys.argv
    args, _ = parser.parse_known_args()

    torch.manual_seed(42)
    model = build_model(args.lib, args.yaml, args.weights, args.work_dir, args.tokenizer)
    install_patches()
    export_all(model, args.output_dir, args.seq_len, args.dec_seq, args.only)
    print(
        "[EXPORT] %s graph(s) written to %s"
        % ("all five" if args.only == "all" else args.only, args.output_dir),
        flush=True,
    )
    print(
        "[EXPORT] NEXT: runtime A/B gate -> 15_diag_runtime.py (target rms ~0.10)",
        flush=True,
    )


if __name__ == "__main__":
    main()
