package com.projectmika.purrtts.core.purr

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}
