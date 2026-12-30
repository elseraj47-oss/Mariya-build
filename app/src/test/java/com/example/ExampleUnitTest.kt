package com.example

import com.example.data.ai.LocalFilmPreProdEngine
import com.example.data.ai.SceneGenerationRequest
import com.example.data.model.AudioPlan
import com.example.data.model.CharacterProfile
import com.example.data.model.DurationAllocator
import com.example.data.model.FilmProject
import com.example.data.model.SceneDurationOption
import com.example.data.model.SceneItem
import com.example.data.model.StoryCategory
import com.example.data.model.StoryLanguage
import com.example.data.model.VideoAspectRatio
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun durationAllocator_matchesExactTargetAcrossAllPresets() {
        val presets = listOf(15 to 3, 30 to 4, 60 to 6, 90 to 8, 120 to 10)
        for ((totalSeconds, scenes) in presets) {
            val allocated = DurationAllocator.distribute(totalSeconds, scenes)
            assertEquals("Scene count mismatch for ${totalSeconds}s", scenes, allocated.size)
            assertEquals("Total duration mismatch for ${totalSeconds}s", totalSeconds, allocated.sum())
            assertTrue("Every scene must have >= 1s", allocated.all { it >= 1 })
        }
    }

    @Test
    fun durationAllocator_parsesAndFormatsClock() {
        assertEquals(12, DurationAllocator.parseSceneSeconds("12s"))
        assertEquals(8, DurationAllocator.parseSceneSeconds(""))
        assertEquals("1:05", DurationAllocator.formatClock(65))
        assertEquals("2:00", DurationAllocator.formatClock(120))
    }

    @Test
    fun localEngine_generatesSixScenesWithSeparatePromptsAndCastLock() = runBlocking {
        val engine = LocalFilmPreProdEngine()
        val hero = CharacterProfile(
            id = "c1",
            name = "Arjun",
            ageCategory = "Late 20s",
            gender = "Male",
            faceDescription = "Sharp jawline and intense dark eyes",
            hairstyle = "Long tied-back black hair",
            clothing = "Weathered crimson shawl over dark tunic",
            bodyAppearance = "Athletic build",
            personality = "Fearless",
            voiceDescription = "Deep resonant baritone",
            specialCharacteristics = "Copper trident pendant"
        )
        val scenes = engine.generateScenes(
            SceneGenerationRequest(
                title = "Temple of Ash",
                category = StoryCategory.SUPERNATURAL_HORROR,
                storyContext = "A forbidden temple bell wakes an ancient guardian at midnight.",
                sceneCount = 6,
                duration = SceneDurationOption.TEN_SEC,
                aspectRatio = VideoAspectRatio.VERTICAL_9_16,
                language = StoryLanguage.HINDI,
                cast = listOf(hero)
            )
        )
        assertEquals(6, scenes.size)
        val totalSeconds = scenes.sumOf { DurationAllocator.parseSceneSeconds(it.duration) }
        assertEquals(60, totalSeconds)
        scenes.forEach { scene ->
            assertTrue("imagePrompt must be non-blank", scene.imagePrompt.isNotBlank())
            assertTrue("videoPrompt must be non-blank", scene.videoPrompt.isNotBlank())
            assertTrue("imagePrompt must lock cast description", scene.imagePrompt.contains("Arjun"))
            assertTrue("videoPrompt must lock cast description", scene.videoPrompt.contains("Arjun"))
        }
    }

    @Test
    fun filmProject_exportDossierIncludesAudioAndCastConsistency() {
        val hero = CharacterProfile(
            id = "c1",
            name = "Aarav",
            ageCategory = "Late 20s",
            gender = "Male",
            faceDescription = "Sharp jawline",
            hairstyle = "Messy black hair",
            clothing = "Dark olive jacket",
            bodyAppearance = "Lean",
            personality = "Focused",
            voiceDescription = "Low calm baritone",
            specialCharacteristics = "Silver ring"
        )
        val project = FilmProject(
            title = "Night Gate",
            category = StoryCategory.SUPERNATURAL_HORROR,
            language = StoryLanguage.HINDI,
            durationMinutes = 1,
            characterCount = 1,
            atmosphere = "Eerie fog",
            openingHook = "Bell rings alone",
            endingStyle = "Twist",
            narrationStyle = "Deep Cinematic",
            storyContent = "A cold night at the sealed gate.",
            attachedCharacterIds = listOf("c1"),
            scenes = listOf(
                SceneItem(
                    id = "s1", sceneNumber = 1, title = "Hook", duration = "10s",
                    environment = "Temple Gate", characterAppearance = "Aarav",
                    characterPosition = "Center", characterActions = "Looks up",
                    facialExpressions = "Shock", cameraAngle = "Low",
                    cameraMovement = "Push in", lighting = "Amber", atmosphere = "Fog",
                    dialogue = "कौन है?", voiceInstructions = "Whisper",
                    soundEffects = "Bell", imagePrompt = "Wide shot temple gate at night",
                    videoPrompt = "Low angle temple gate at night"
                )
            ),
            audioPlan = AudioPlan(musicTheme = "Horror Drone", sfxOverview = "Temple bell echo")
        )
        val dossier = project.toExportText(listOf(hero))
        assertTrue(dossier.contains("MARIYA AI FILM STUDIO"))
        assertTrue(dossier.contains("Aarav"))
        assertTrue(dossier.contains("Horror Drone"))
        assertTrue(dossier.contains("Temple bell echo"))
        assertTrue(dossier.contains("Wide shot temple gate at night"))
    }
}
