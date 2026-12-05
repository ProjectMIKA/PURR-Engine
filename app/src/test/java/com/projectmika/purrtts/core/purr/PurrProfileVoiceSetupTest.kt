package com.projectmika.purrtts.core.purr

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * ✨ PURE-JVM TESTS FOR v2.9.0 VOICE-SETUP PROFILES, FAVORITES + MASTER BYPASS ✨
 * Guards the restore half of profile saving: a profile saved with INCLUDE VOICES must restore
 * its stored engine + primary/dialogue voices + dual-split setup on selectProfile, while vibe-only
 * saves keep the legacy carry-over behavior byte-for-byte. Also covers custom-only deletion and
 * the global favorites / enhancements-master-bypass persistence round-trip.
 */
class PurrProfileVoiceSetupTest {

    private fun newRepo(): Pair<PurrProfileRepository, File> {
        val dir = Files.createTempDirectory("purr_voice_setup").toFile()
        return PurrProfileRepository(dir) to dir
    }

    @Test
    fun `saved voice profile restores its stored engine voices and split setup`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateActiveProfile {
                it.copy(enableDualVoiceSplit = true, primaryVoiceId = "voice_a", dialogueVoiceId = "voice_b")
            }
            repo.saveAsNewProfile("Storytime", includeVoiceSetup = true)
            assertTrue(repo.currentProfile.carriesVoiceSetup)
            val snapshotId = repo.currentProfile.id

            // Switch to a built-in vibe preset and mangle the setup afterwards.
            val builtInId = repo.state.value.profiles.first { !it.carriesVoiceSetup && it.id != snapshotId }.id
            repo.selectProfile(builtInId)
            repo.updateActiveProfile { it.copy(enableDualVoiceSplit = false, primaryVoiceId = "voice_z") }

            // Restoring the snapshot brings the whole split setup back.
            repo.selectProfile(snapshotId)
            val restored = repo.currentProfile
            assertTrue(restored.enableDualVoiceSplit)
            assertEquals("voice_a", restored.primaryVoiceId)
            assertEquals("voice_b", restored.dialogueVoiceId)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `vibe-only save keeps the legacy carry-over behavior`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateActiveProfile { it.copy(primaryVoiceId = "voice_a") }
            repo.saveAsNewProfile("PlainVibe", includeVoiceSetup = false)
            assertFalse(repo.currentProfile.carriesVoiceSetup)
            val vibeId = repo.currentProfile.id

            val builtInId = repo.state.value.profiles.first { it.id != vibeId && !it.carriesVoiceSetup }.id
            repo.selectProfile(builtInId)
            repo.updateActiveProfile { it.copy(primaryVoiceId = "voice_changed") }

            // Legacy law: switching vibe presets preserves the user's CURRENT voice choice.
            repo.selectProfile(vibeId)
            assertEquals("voice_changed", repo.currentProfile.primaryVoiceId)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `deleteProfile removes only custom profiles and never empties the roster`() {
        val (repo, dir) = newRepo()
        try {
            val builtInId = repo.currentProfile.id
            repo.saveAsNewProfile("Temp", includeVoiceSetup = true)
            val customId = repo.currentProfile.id

            assertFalse(repo.deleteProfile(builtInId))
            assertTrue(repo.state.value.profiles.any { it.id == builtInId })

            assertTrue(repo.deleteProfile(customId))
            assertFalse(repo.state.value.profiles.any { it.id == customId })
            assertTrue(repo.state.value.profiles.any { it.id == repo.state.value.activeProfileId })
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `favorites and master bypass persist across repository instances`() {
        val (repo, dir) = newRepo()
        try {
            repo.toggleFavoriteVoice("af_bella")
            repo.toggleFavoriteVoice("af_sarah")
            repo.toggleFavoriteVoice("af_bella")
            repo.setEnhancementsMasterBypass(true)

            val reloaded = PurrProfileRepository(dir)
            assertEquals(setOf("af_sarah"), reloaded.state.value.favoriteVoiceIds)
            assertTrue(reloaded.state.value.enhancementsMasterBypass)
        } finally {
            dir.deleteRecursively()
        }
    }

    // ✨ v2.9.1 LOCK-IN LAW ''—'' the exact reported replay: save a split setup, configure
    // elsewhere, re-select the custom profile, EVERYTHING speech-related returns.
    @Test
    fun `saved split setup survives save switch reselect replay`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateActiveProfile {
                it.copy(
                    enableDualVoiceSplit = true,
                    primaryVoiceId = "voice_n",
                    dialogueVoiceId = "voice_d",
                    baseSpeed = 0.9f,
                    basePitch = 1.05f,
                    narrationRateMultiplier = 0.88f,
                    narrationVolumeMultiplier = 0.62f
                )
            }
            assertTrue(repo.saveAsNewProfile("Duet", includeVoiceSetup = true))
            val customId = repo.currentProfile.id

            repo.selectProfile("gachaswipe_default")
            repo.updateActiveProfile {
                it.copy(
                    enableDualVoiceSplit = false,
                    primaryVoiceId = "voice_x",
                    dialogueVoiceId = "voice_y",
                    baseSpeed = 1.2f,
                    basePitch = 0.95f,
                    narrationRateMultiplier = 1.0f,
                    narrationVolumeMultiplier = 1.0f
                )
            }

            repo.selectProfile(customId)
            val restored = repo.currentProfile
            assertTrue(restored.enableDualVoiceSplit)
            assertEquals("voice_n", restored.primaryVoiceId)
            assertEquals("voice_d", restored.dialogueVoiceId)
            assertEquals(0.9f, restored.baseSpeed, 0.0001f)
            assertEquals(1.05f, restored.basePitch, 0.0001f)
            assertEquals(0.88f, restored.narrationRateMultiplier, 0.0001f)
            assertEquals(0.62f, restored.narrationVolumeMultiplier, 0.0001f)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `same-name save updates the existing custom profile in place`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateActiveProfile { it.copy(primaryVoiceId = "voice_one") }
            assertTrue(repo.saveAsNewProfile("Locked", includeVoiceSetup = true))
            val stableId = repo.currentProfile.id
            val profileCount = repo.state.value.profiles.size

            repo.updateActiveProfile { it.copy(primaryVoiceId = "voice_two", baseSpeed = 0.85f) }
            assertFalse(repo.saveAsNewProfile("locked", includeVoiceSetup = true))

            assertEquals(stableId, repo.currentProfile.id)
            assertEquals(profileCount, repo.state.value.profiles.size)
            assertEquals("voice_two", repo.currentProfile.primaryVoiceId)
            assertEquals(0.85f, repo.currentProfile.baseSpeed, 0.0001f)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `updateProfileSnapshot pushes the active setup into a non-active custom`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateActiveProfile { it.copy(primaryVoiceId = "voice_a") }
            repo.saveAsNewProfile("Target", includeVoiceSetup = true)
            val targetId = repo.currentProfile.id

            repo.selectProfile("gachaswipe_default")
            repo.updateActiveProfile { it.copy(primaryVoiceId = "voice_b", baseSpeed = 0.8f) }

            assertTrue(repo.updateProfileSnapshot(targetId))
            val target = repo.state.value.profiles.first { it.id == targetId }
            assertEquals("voice_b", target.primaryVoiceId)
            assertEquals(0.8f, target.baseSpeed, 0.0001f)
            // The active profile is untouched by an update-push.
            assertEquals("gachaswipe_default", repo.state.value.activeProfileId)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `updateProfileSnapshot refuses built-in profiles`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateActiveProfile { it.copy(primaryVoiceId = "voice_a") }
            repo.saveAsNewProfile("Mine", includeVoiceSetup = true)
            assertFalse(repo.updateProfileSnapshot("gachaswipe_default"))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `custom snapshot survives a repository reload with non-catalog voices`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateActiveProfile { it.copy(primaryVoiceId = "voice_saved", dialogueVoiceId = "voice_saved_d") }
            repo.saveAsNewProfile("ReloadLock", includeVoiceSetup = true)

            val reloaded = PurrProfileRepository(dir)
            val restored = reloaded.state.value.profiles.first { it.name == "ReloadLock" }
            assertEquals("voice_saved", restored.primaryVoiceId)
            assertEquals("voice_saved_d", restored.dialogueVoiceId)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `custom snapshot is immune to cartridge slot healing`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateActiveProfile {
                it.copy(
                    selectedCartridgeId = "rom_kokoro_sherpa",
                    primaryVoiceId = "af_bella",
                    dialogueVoiceId = "af_sarah",
                    enableDualVoiceSplit = true
                )
            }
            repo.saveAsNewProfile("Immune", includeVoiceSetup = true)
            val customId = repo.currentProfile.id

            repo.setCartridgeSlotted("rom_kokoro_sherpa", false)

            val snapshot = repo.state.value.profiles.first { it.id == customId }
            assertEquals("rom_kokoro_sherpa", snapshot.selectedCartridgeId)
            assertEquals("af_bella", snapshot.primaryVoiceId)
            assertEquals("af_sarah", snapshot.dialogueVoiceId)
            assertTrue(snapshot.enableDualVoiceSplit)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `default voice echo memo persists across repository instances`() {
        val (repo, dir) = newRepo()
        try {
            repo.noteDefaultVoiceIssued("af_bella")
            val reloaded = PurrProfileRepository(dir)
            assertEquals("af_bella", reloaded.state.value.lastIssuedDefaultVoiceName)
        } finally {
            dir.deleteRecursively()
        }
    }

    // PROFILE ENGINE SNAPSHOT (v2.9.3): the LiteRT lane is part of the saved setup - the
    // profile must speak through the exact engine it was saved on, across bay drift + reboots.
    @Test
    fun `saved voice profile pins and restores the kokoro engine lane`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateModelState(
                "rom_kokoro_litert",
                ModelBundleState(
                    "rom_kokoro_litert",
                    DownloadState.INSTALLED,
                    sha256Verified = true,
                    localPath = "/gpu"
                )
            )
            repo.updateActiveProfile {
                it.copy(
                    selectedCartridgeId = "rom_kokoro_sherpa",
                    preferredBackend = BackendType.SHERPA_ONNX,
                    primaryVoiceId = "af_bella"
                )
            }
            assertTrue(repo.saveAsNewProfile("GpuLock", includeVoiceSetup = true))
            val customId = repo.currentProfile.id
            assertEquals(true, repo.currentProfile.prefersLitertGpu)

            // The bay drifts while a built-in vibe preset is active.
            repo.selectProfile("gachaswipe_default")
            repo.setSubCartridgeEnabled("rom_kokoro_litert", false)
            assertFalse("rom_kokoro_litert" in repo.state.value.enabledSubCartridges)

            // Restoring the snapshot re-lights the saved lane.
            repo.selectProfile(customId)
            assertEquals(true, repo.currentProfile.prefersLitertGpu)
            assertTrue("rom_kokoro_litert" in repo.state.value.enabledSubCartridges)

            // The pin survives an app restart (carriesVoiceSetup profiles skip boot healing).
            val reloaded = PurrProfileRepository(dir)
            assertEquals(true, reloaded.state.value.profiles.first { it.id == customId }.prefersLitertGpu)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `chip toggle live-tracks the active custom but never pins built-in vibes`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateModelState(
                "rom_kokoro_npu_g2p",
                ModelBundleState(
                    "rom_kokoro_npu_g2p",
                    DownloadState.INSTALLED,
                    sha256Verified = true,
                    localPath = "/npu"
                )
            )
            // Built-in active: the bay toggle stays global, the vibe preset stays AUTO.
            repo.setSubCartridgeEnabled("rom_kokoro_npu_g2p", true)
            assertNull(repo.currentProfile.prefersNpuG2p)

            // Saving while the chip is lit pins it; toggling while active live-tracks.
            repo.saveAsNewProfile("NpuLock", includeVoiceSetup = true)
            assertEquals(true, repo.currentProfile.prefersNpuG2p)
            repo.setSubCartridgeEnabled("rom_kokoro_npu_g2p", false)
            assertEquals(false, repo.currentProfile.prefersNpuG2p)
            assertFalse("rom_kokoro_npu_g2p" in repo.state.value.enabledSubCartridges)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `selecting a saved profile re-slots its ejected engine cartridge`() {
        val (repo, dir) = newRepo()
        try {
            repo.updateModelState(
                "rom_piper",
                ModelBundleState(
                    "rom_piper",
                    DownloadState.INSTALLED,
                    sha256Verified = true,
                    localPath = "/piper"
                )
            )
            repo.selectEngineCartridge("rom_piper")
            assertTrue(repo.saveAsNewProfile("PiperLock", includeVoiceSetup = true))
            val customId = repo.currentProfile.id

            repo.setCartridgeSlotted("rom_piper", false)
            assertFalse(repo.isCartridgeSlotted("rom_piper"))
            repo.selectProfile("gachaswipe_default")

            assertTrue(repo.selectProfile(customId))
            assertTrue(repo.isCartridgeSlotted("rom_piper"))
            assertEquals("rom_piper", repo.currentProfile.selectedCartridgeId)
        } finally {
            dir.deleteRecursively()
        }
    }
}
