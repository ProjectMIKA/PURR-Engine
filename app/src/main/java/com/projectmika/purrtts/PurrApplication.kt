package com.projectmika.purrtts

import android.app.Application
import com.projectmika.purrtts.core.purr.PurrDefaultPresets
import com.projectmika.purrtts.core.purr.PurrProfileRepository
import com.projectmika.purrtts.core.purr.VramResidencyPolicy
import com.projectmika.purrtts.engine.ModelCatalogManager
import com.projectmika.purrtts.engine.TtsBackendRouter
import com.projectmika.purrtts.engine.audiobook.AudiobookConstructorManager
import com.projectmika.purrtts.service.PurrKeepWarmService
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * ✨ MIKA'S PURR-TTS APPLICATION CONTAINER ✨
 * Hosts singleton repository, dual-runtime backend router, model catalog manager,
 * and resumable audiobook constructor shared between the system-wide TextToSpeechService
 * and the Jetpack Compose Forge UI.
 */
class PurrApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var repository: PurrProfileRepository
        private set

    lateinit var backendRouter: TtsBackendRouter
        private set

    lateinit var modelCatalogManager: ModelCatalogManager
        private set

    lateinit var audiobookManager: AudiobookConstructorManager
        private set

    override fun onCreate() {
        super.onCreate()
        runCatching { PDFBoxResourceLoader.init(applicationContext) }
        repository = PurrProfileRepository(this)
        backendRouter = TtsBackendRouter(this, repository)
        modelCatalogManager = ModelCatalogManager(this, repository)
        audiobookManager = AudiobookConstructorManager(this, repository, backendRouter)
        ensureMikaVoicePacks()

        appScope.launch {
            repository.state
                .map { s ->
                    VramResidencyPolicy.shouldRunForegroundService(
                        config = s.vramResidency,
                        moduleSlotted = VramResidencyPolicy.TOOL_ID in s.slottedCartridges
                    )
                }
                .distinctUntilChanged()
                .collect { shouldRun ->
                    PurrKeepWarmService.syncWithState(this@PurrApplication, shouldRun)
                }
        }
    }

    /**
     * MIKA'S OWN VOICE (v2.10.0): copy the bundled reference takes out of res/raw once,
     * then register the shipped clones through the capability-only path. Errors are
     * swallowed - a missing pack must never crash boot (fail-soft law).
     */
    private fun ensureMikaVoicePacks() {
        runCatching {
            val dir = java.io.File(filesDir, "cloned_refs").apply { mkdirs() }
            val ref06b = java.io.File(dir, "mika_ref_06b.wav")
            val ref17b = java.io.File(dir, "mika_ref_17b.wav")
            // v2.11.0: LITE's reference take (her own trained-voice tier).
            val refLite = java.io.File(dir, "mika_ref_lite.wav")
            listOf(
                ref06b to R.raw.mika_ref_06b,
                ref17b to R.raw.mika_ref_17b,
                refLite to R.raw.mika_ref_lite
            ).forEach { (target, resId) ->
                if (!target.exists() || target.length() <= 44L) {
                    resources.openRawResource(resId).use { input ->
                        target.outputStream().use { out -> input.copyTo(out) }
                    }
                }
            }
            repository.ensureShippedClones(
                PurrDefaultPresets.mikaShippedVoices(
                    ref06b.absolutePath,
                    ref17b.absolutePath,
                    refLite.absolutePath
                )
            )
        }
    }
}
