package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AudioPlan
import com.example.data.model.CharacterProfile
import com.example.data.model.FilmProject
import com.example.data.model.SceneItem
import com.example.data.model.StoryCategory
import com.example.data.model.StoryLanguage
import com.example.data.model.VideoAspectRatio
import com.example.data.model.VideoResolutionTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        val tagline = context.getString(R.string.brand_tagline)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
        assertEquals("Create Cinematic Worlds With AI.", tagline)
    }

    @Test
    fun `audioPlan json round trip preserves fields`() {
        val original = AudioPlan(
            musicTheme = "Dark ambient tanpura drone",
            musicCueNotes = "0:00 low drone, 0:45 sudden silence",
            sfxOverview = "Creaking wooden gate, distant temple bell",
            voiceVolume = 0.95f,
            musicVolume = 0.35f,
            sfxVolume = 0.70f,
            updatedAt = 123456L
        )
        val decoded = AudioPlan.fromJson(original.toJson())
        assertEquals(original.musicTheme, decoded.musicTheme)
        assertEquals(original.musicCueNotes, decoded.musicCueNotes)
        assertEquals(original.sfxOverview, decoded.sfxOverview)
        assertEquals(original.voiceVolume, decoded.voiceVolume, 0.001f)
        assertEquals(original.musicVolume, decoded.musicVolume, 0.001f)
        assertEquals(original.sfxVolume, decoded.sfxVolume, 0.001f)
    }

    @Test
    fun `filmProject manifest json includes duration and resolution`() {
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
                    soundEffects = "Bell", videoPrompt = "Low angle temple gate at night"
                )
            ),
            audioPlan = AudioPlan(musicTheme = "Horror Drone", sfxOverview = "Temple bell echo")
        )
        val manifest = project.toJsonManifest(
            listOf(hero),
            VideoAspectRatio.VERTICAL_9_16,
            VideoResolutionTarget.RES_1080P
        )
        assertTrue(manifest.contains("\"totalSceneSeconds\": 10"))
        assertTrue(manifest.contains("\"targetResolution\": \"1080p Full HD\""))
    }
}
