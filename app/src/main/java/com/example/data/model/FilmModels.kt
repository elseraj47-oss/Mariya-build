package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class CategoryGroup(val label: String) {
    ALL("All"),
    HORROR("Horror"),
    MYTHOLOGY("Mythology"),
    THRILLER("Thriller"),
    ORIGINAL("Cinema & Drama")
}

enum class StoryCategory(
    val displayName: String,
    val group: CategoryGroup,
    val isHorror: Boolean = false,
    val isMythology: Boolean = false,
    val defaultAtmosphere: String
) {
    EXTREME_HORROR("Extreme Horror", CategoryGroup.HORROR, isHorror = true, defaultAtmosphere = "Oppressive dread, visceral silence, cold shadows"),
    PSYCHOLOGICAL_HORROR("Psychological Horror", CategoryGroup.HORROR, isHorror = true, defaultAtmosphere = "Paranoid, claustrophobic, reality-bending tension"),
    SUPERNATURAL_HORROR("Supernatural Horror", CategoryGroup.HORROR, isHorror = true, defaultAtmosphere = "Eerie mist, ancient curses, flickering amber lantern light"),
    MYSTERY_THRILLER("Thriller", CategoryGroup.THRILLER, defaultAtmosphere = "Rain-slicked noir suspense, sharp revelations"),
    MYSTERY("Mystery", CategoryGroup.THRILLER, defaultAtmosphere = "Layered clues, shadowy corridors, quiet tension"),
    ACTION("Action", CategoryGroup.ORIGINAL, defaultAtmosphere = "Kinetic choreography, blazing contrast, high stakes"),
    EMOTIONAL_DRAMA("Emotional Drama", CategoryGroup.ORIGINAL, defaultAtmosphere = "Intimate human depth, warm tungsten light, tender pauses"),
    FANTASY("Fantasy", CategoryGroup.ORIGINAL, defaultAtmosphere = "Luminous mythical realms, soaring awe, magical mist"),
    MYTHOLOGICAL_STORIES("Mythological Stories", CategoryGroup.MYTHOLOGY, isMythology = true, defaultAtmosphere = "Grand celestial wonder, sacred Vedic aura"),
    ANCIENT_INDIAN("Ancient Indian Stories", CategoryGroup.MYTHOLOGY, isMythology = true, defaultAtmosphere = "Royal sandstone courts, timeless heritage drama"),
    MAHABHARATA("Mahabharata", CategoryGroup.MYTHOLOGY, isMythology = true, defaultAtmosphere = "Epic battlefield gravitas, dharma and destiny"),
    RAMAYANA("Ramayana", CategoryGroup.MYTHOLOGY, isMythology = true, defaultAtmosphere = "Noble devotion, luminous forest groves, epic heroism"),
    KRISHNA("Krishna Stories", CategoryGroup.MYTHOLOGY, isMythology = true, defaultAtmosphere = "Moonlit Yamuna banks, divine serenity and wisdom"),
    MAHADEV("Mahadev Stories", CategoryGroup.MYTHOLOGY, isMythology = true, defaultAtmosphere = "Cosmic Kailash snowstorms, trident energy, sacred ash"),
    HANUMAN("Hanuman Stories", CategoryGroup.MYTHOLOGY, isMythology = true, defaultAtmosphere = "Unstoppable devotion, golden dawn, soaring strength"),
    ORIGINAL_CINEMATIC("Cinematic Short Films", CategoryGroup.ORIGINAL, defaultAtmosphere = "Widescreen human emotion, atmospheric realism");

    companion object {
        fun fromName(name: String): StoryCategory =
            entries.find { it.displayName.equals(name, ignoreCase = true) || it.name == name }
                ?: ORIGINAL_CINEMATIC
    }
}

enum class StoryLanguage(val displayName: String, val isDevanagari: Boolean) {
    HINDI("Hindi (Devanagari)", true),
    ENGLISH("English", false),
    NEPALI("Nepali", true);

    companion object {
        fun fromName(name: String): StoryLanguage =
            entries.find { it.displayName.equals(name, ignoreCase = true) || it.name == name } ?: HINDI
    }
}

enum class VideoAspectRatio(val label: String, val description: String) {
    VERTICAL_9_16("9:16", "Vertical Reels / Shorts"),
    LANDSCAPE_16_9("16:9", "Widescreen Cinema"),
    SQUARE_1_1("1:1", "Square Social"),
    PORTRAIT_4_5("4:5", "Portrait Feed");

    companion object {
        fun fromLabel(label: String): VideoAspectRatio =
            entries.find { it.label == label || it.name == label } ?: LANDSCAPE_16_9
    }
}

enum class SceneDurationOption(val label: String, val seconds: Int) {
    EIGHT_SEC("8s", 8),
    TEN_SEC("10s", 10),
    FIFTEEN_SEC("15s", 15);

    companion object {
        fun fromLabel(label: String): SceneDurationOption =
            entries.find { it.label == label || it.name == label } ?: EIGHT_SEC
    }
}

enum class VideoPromptPlatform(val displayName: String, val guidance: String) {
    SEEDANCE_2_5("Seedance 2.5", "Provider-ready text-to-video & image-to-video shot choreography with locked character reference, realistic physics, camera path, and native audio cues."),
    GOOGLE_VEO("Google Veo", "Rich natural-language shot choreography, synchronized spoken dialogue, diegetic SFX, cinematic camera physics."),
    GOOGLE_FLOW("Google Flow", "Scene-continuous storyboard prompts with explicit start/end continuity, locked subject identity, and temporal pacing."),
    UNIVERSAL("Universal AI Video", "Clear platform-agnostic cinematic video prompt structured by shot, subject, lighting, motion, audio, and negative rules.");

    companion object {
        fun fromName(name: String): VideoPromptPlatform =
            entries.find { it.displayName.equals(name, ignoreCase = true) || it.name == name } ?: SEEDANCE_2_5
    }
}

data class CharacterProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val ageCategory: String,
    val gender: String,
    val faceDescription: String,
    val hairstyle: String,
    val clothing: String,
    val bodyAppearance: String,
    val personality: String,
    val voiceDescription: String,
    val specialCharacteristics: String,
    val referenceImagePath: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toConsistencyBlock(): String = buildString {
        append("$name ($ageCategory, $gender)")
        if (faceDescription.isNotBlank()) append(" | Face: $faceDescription")
        if (hairstyle.isNotBlank()) append(" | Hair: $hairstyle")
        if (clothing.isNotBlank()) append(" | Outfit: $clothing")
        if (bodyAppearance.isNotBlank()) append(" | Build: $bodyAppearance")
        if (personality.isNotBlank()) append(" | Personality: $personality")
        if (voiceDescription.isNotBlank()) append(" | Voice: $voiceDescription")
        if (specialCharacteristics.isNotBlank()) append(" | Distinct traits: $specialCharacteristics")
    }

    fun toShareText(): String = buildString {
        appendLine("CHARACTER PROFILE: $name")
        appendLine("Age / Gender: $ageCategory • $gender")
        if (faceDescription.isNotBlank()) appendLine("Face: $faceDescription")
        if (hairstyle.isNotBlank()) appendLine("Hairstyle: $hairstyle")
        if (clothing.isNotBlank()) appendLine("Clothing: $clothing")
        if (bodyAppearance.isNotBlank()) appendLine("Body Appearance: $bodyAppearance")
        if (personality.isNotBlank()) appendLine("Personality: $personality")
        if (voiceDescription.isNotBlank()) appendLine("Voice: $voiceDescription")
        if (specialCharacteristics.isNotBlank()) appendLine("Special Traits: $specialCharacteristics")
        appendLine()
        append("CONSISTENCY LOCK: ${toConsistencyBlock()}")
    }
}

data class SceneItem(
    val id: String = UUID.randomUUID().toString(),
    val sceneNumber: Int,
    val title: String,
    val duration: String,
    val environment: String,
    val characterAppearance: String,
    val characterPosition: String,
    val characterActions: String,
    val facialExpressions: String,
    val cameraAngle: String,
    val cameraMovement: String,
    val lighting: String,
    val atmosphere: String,
    val dialogue: String,
    val voiceInstructions: String,
    val soundEffects: String,
    val imagePrompt: String = "",
    val videoPrompt: String,
    val storyboardImagePath: String = ""
) {
    fun toCopyText(): String = buildString {
        appendLine("SCENE $sceneNumber: $title ($duration)")
        appendLine("Environment: $environment")
        appendLine("Character Appearance: $characterAppearance")
        appendLine("Position: $characterPosition")
        appendLine("Actions: $characterActions")
        appendLine("Facial Expressions: $facialExpressions")
        appendLine("Camera Angle: $cameraAngle | Movement: $cameraMovement")
        appendLine("Lighting: $lighting | Atmosphere: $atmosphere")
        if (dialogue.isNotBlank()) appendLine("Dialogue: $dialogue")
        if (voiceInstructions.isNotBlank()) appendLine("Voice Direction: $voiceInstructions")
        if (soundEffects.isNotBlank()) appendLine("SFX: $soundEffects")
        if (imagePrompt.isNotBlank()) {
            appendLine()
            appendLine("CINEMATIC IMAGE PROMPT:")
            appendLine(imagePrompt)
        }
        appendLine()
        appendLine("SEEDANCE 2.5 VIDEO PROMPT:")
        append(videoPrompt)
    }
}

data class DialogueLine(
    val id: String = UUID.randomUUID().toString(),
    val sceneNumber: Int,
    val speaker: String,
    val isNarrator: Boolean = false,
    val textDevanagari: String,
    val emotion: String,
    val voiceTone: String,
    val continuityNote: String = ""
) {
    fun toCopyText(): String = buildString {
        append("Scene $sceneNumber • ")
        append(if (isNarrator) "NARRATOR" else speaker.uppercase())
        if (emotion.isNotBlank()) append(" [$emotion]")
        appendLine()
        appendLine(textDevanagari)
        if (voiceTone.isNotBlank()) appendLine("Voice tone: $voiceTone")
        if (continuityNote.isNotBlank()) append("Continuity: $continuityNote")
    }.trim()
}

data class VideoPromptItem(
    val id: String = UUID.randomUUID().toString(),
    val sceneNumber: Int,
    val title: String,
    val platform: String,
    val aspectRatio: String,
    val duration: String,
    val promptText: String,
    val cameraInstructions: String,
    val audioAndLipSync: String,
    val consistencyNotes: String
) {
    fun toCopyText(): String = buildString {
        appendLine("SHOT $sceneNumber: $title")
        appendLine("Platform: $platform | Ratio: $aspectRatio | Duration: $duration")
        appendLine()
        appendLine(promptText)
        if (cameraInstructions.isNotBlank()) appendLine("\nCamera: $cameraInstructions")
        if (audioAndLipSync.isNotBlank()) appendLine("Audio & Lip-Sync: $audioAndLipSync")
        if (consistencyNotes.isNotBlank()) append("Consistency: $consistencyNotes")
    }.trim()
}

data class FilmProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val category: StoryCategory,
    val language: StoryLanguage,
    val durationMinutes: Int,
    val characterCount: Int,
    val atmosphere: String,
    val openingHook: String,
    val endingStyle: String,
    val narrationStyle: String,
    val storyContent: String,
    val scenes: List<SceneItem> = emptyList(),
    val dialogues: List<DialogueLine> = emptyList(),
    val videoPrompts: List<VideoPromptItem> = emptyList(),
    val attachedCharacterIds: List<String> = emptyList(),
    val audioPlan: AudioPlan = AudioPlan(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toExportText(allCharacters: List<CharacterProfile>): String = buildString {
        appendLine("====================================================")
        appendLine("MARIYA AI FILM STUDIO — PRODUCTION DOSSIER")
        appendLine("====================================================")
        appendLine("Title: $title")
        appendLine("Category: ${category.displayName}")
        appendLine("Language: ${language.displayName}")
        appendLine("Target Duration: $durationMinutes min | Characters: $characterCount")
        appendLine("Atmosphere: $atmosphere")
        appendLine("Opening Hook: $openingHook")
        appendLine("Ending Style: $endingStyle")
        appendLine("Narration: $narrationStyle")
        appendLine()

        val attached = allCharacters.filter { it.id in attachedCharacterIds }
        if (attached.isNotEmpty()) {
            appendLine("--- ATTACHED CAST (CONSISTENCY PROFILES) ---")
            attached.forEach { ch ->
                appendLine(ch.toShareText())
                appendLine()
            }
        }

        if (storyContent.isNotBlank()) {
            appendLine("--- STORY SCREENPLAY ---")
            appendLine(storyContent)
            appendLine()
        }

        if (scenes.isNotEmpty()) {
            appendLine("--- CINEMATIC SCENE BREAKDOWN ---")
            scenes.forEach { scene ->
                appendLine(scene.toCopyText())
                appendLine("----------------------------------------------------")
            }
            appendLine()
        }

        if (dialogues.isNotEmpty()) {
            appendLine("--- DIALOGUE SCRIPT ---")
            dialogues.forEach { line ->
                appendLine(line.toCopyText())
                appendLine()
            }
        }

        if (videoPrompts.isNotEmpty()) {
            appendLine("--- AI VIDEO PROMPTS ---")
            videoPrompts.forEach { prompt ->
                appendLine(prompt.toCopyText())
                appendLine("----------------------------------------------------")
            }
            appendLine()
        }

        if (audioPlan.musicTheme.isNotBlank() || audioPlan.musicCueNotes.isNotBlank() || audioPlan.sfxOverview.isNotBlank()) {
            appendLine("--- AUDIO & SOUND DESIGN PLAN ---")
            if (audioPlan.musicTheme.isNotBlank()) appendLine("Music Theme: ${audioPlan.musicTheme}")
            if (audioPlan.musicCueNotes.isNotBlank()) appendLine("Cue Notes: ${audioPlan.musicCueNotes}")
            if (audioPlan.sfxOverview.isNotBlank()) appendLine("SFX Overview: ${audioPlan.sfxOverview}")
            appendLine(
                "Mix Levels: Voice ${(audioPlan.voiceVolume * 100).toInt()}% | Music ${(audioPlan.musicVolume * 100).toInt()}% | SFX ${(audioPlan.sfxVolume * 100).toInt()}%"
            )
        }
    }.trim()

    fun toJsonManifest(
        allCharacters: List<CharacterProfile>,
        aspectRatio: VideoAspectRatio,
        resolution: VideoResolutionTarget
    ): String {
        val attached = allCharacters.filter { it.id in attachedCharacterIds }
        val root = JSONObject().apply {
            put("studio", "Mariya AI Film Studio")
            put("id", id)
            put("title", title)
            put("category", category.displayName)
            put("language", language.displayName)
            put("targetDurationMinutes", durationMinutes)
            put("targetAspectRatio", aspectRatio.label)
            put("targetResolution", resolution.label)
            put("atmosphere", atmosphere)
            put("openingHook", openingHook)
            put("endingStyle", endingStyle)
            put("narrationStyle", narrationStyle)
            put("storyContent", storyContent)
            put("castCount", attached.size)
            put("characters", JSONArray().apply {
                attached.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("ageCategory", c.ageCategory)
                        put("gender", c.gender)
                        put("consistencyBlock", c.toConsistencyBlock())
                        put("hasReferenceImage", c.referenceImagePath.isNotBlank())
                    })
                }
            })
            put("scenes", JSONArray(FilmJsonCodec.encodeScenes(scenes)))
            put("dialogues", JSONArray(FilmJsonCodec.encodeDialogues(dialogues)))
            put("videoPrompts", JSONArray(FilmJsonCodec.encodeVideoPrompts(videoPrompts)))
            put("audioPlan", JSONObject(audioPlan.toJson()))
            put("totalSceneSeconds", scenes.sumOf { DurationAllocator.parseSceneSeconds(it.duration) })
            put("updatedAt", updatedAt)
        }
        return root.toString(2)
    }
}

data class StudioSettings(
    val themeModeId: String = "cinema_dark",
    val defaultLanguage: StoryLanguage = StoryLanguage.HINDI,
    val defaultVideoRatio: VideoAspectRatio = VideoAspectRatio.VERTICAL_9_16,
    val defaultSceneDuration: SceneDurationOption = SceneDurationOption.EIGHT_SEC,
    val defaultPromptStyle: VideoPromptPlatform = VideoPromptPlatform.GOOGLE_VEO
)

// Clean JSON converters for local Room storage
object FilmJsonCodec {
    fun encodeScenes(items: List<SceneItem>): String {
        val arr = JSONArray()
        items.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("sceneNumber", s.sceneNumber)
                    put("title", s.title)
                    put("duration", s.duration)
                    put("environment", s.environment)
                    put("characterAppearance", s.characterAppearance)
                    put("characterPosition", s.characterPosition)
                    put("characterActions", s.characterActions)
                    put("facialExpressions", s.facialExpressions)
                    put("cameraAngle", s.cameraAngle)
                    put("cameraMovement", s.cameraMovement)
                    put("lighting", s.lighting)
                    put("atmosphere", s.atmosphere)
                    put("dialogue", s.dialogue)
                    put("voiceInstructions", s.voiceInstructions)
                    put("soundEffects", s.soundEffects)
                    put("imagePrompt", s.imagePrompt)
                    put("videoPrompt", s.videoPrompt)
                    put("storyboardImagePath", s.storyboardImagePath)
                }
            )
        }
        return arr.toString()
    }

    fun decodeScenes(json: String): List<SceneItem> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                SceneItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    sceneNumber = o.optInt("sceneNumber", idx + 1),
                    title = o.optString("title"),
                    duration = o.optString("duration", "10s"),
                    environment = o.optString("environment"),
                    characterAppearance = o.optString("characterAppearance"),
                    characterPosition = o.optString("characterPosition"),
                    characterActions = o.optString("characterActions"),
                    facialExpressions = o.optString("facialExpressions"),
                    cameraAngle = o.optString("cameraAngle"),
                    cameraMovement = o.optString("cameraMovement"),
                    lighting = o.optString("lighting"),
                    atmosphere = o.optString("atmosphere"),
                    dialogue = o.optString("dialogue"),
                    voiceInstructions = o.optString("voiceInstructions"),
                    soundEffects = o.optString("soundEffects"),
                    imagePrompt = o.optString("imagePrompt", ""),
                    videoPrompt = o.optString("videoPrompt"),
                    storyboardImagePath = o.optString("storyboardImagePath", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeDialogues(items: List<DialogueLine>): String {
        val arr = JSONArray()
        items.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("sceneNumber", d.sceneNumber)
                    put("speaker", d.speaker)
                    put("isNarrator", d.isNarrator)
                    put("textDevanagari", d.textDevanagari)
                    put("emotion", d.emotion)
                    put("voiceTone", d.voiceTone)
                    put("continuityNote", d.continuityNote)
                }
            )
        }
        return arr.toString()
    }

    fun decodeDialogues(json: String): List<DialogueLine> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                DialogueLine(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    sceneNumber = o.optInt("sceneNumber", 1),
                    speaker = o.optString("speaker"),
                    isNarrator = o.optBoolean("isNarrator", false),
                    textDevanagari = o.optString("textDevanagari"),
                    emotion = o.optString("emotion"),
                    voiceTone = o.optString("voiceTone"),
                    continuityNote = o.optString("continuityNote")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeVideoPrompts(items: List<VideoPromptItem>): String {
        val arr = JSONArray()
        items.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("sceneNumber", p.sceneNumber)
                    put("title", p.title)
                    put("platform", p.platform)
                    put("aspectRatio", p.aspectRatio)
                    put("duration", p.duration)
                    put("promptText", p.promptText)
                    put("cameraInstructions", p.cameraInstructions)
                    put("audioAndLipSync", p.audioAndLipSync)
                    put("consistencyNotes", p.consistencyNotes)
                }
            )
        }
        return arr.toString()
    }

    fun decodeVideoPrompts(json: String): List<VideoPromptItem> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                VideoPromptItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    sceneNumber = o.optInt("sceneNumber", idx + 1),
                    title = o.optString("title"),
                    platform = o.optString("platform", "Google Veo"),
                    aspectRatio = o.optString("aspectRatio", "9:16"),
                    duration = o.optString("duration", "8s"),
                    promptText = o.optString("promptText"),
                    cameraInstructions = o.optString("cameraInstructions"),
                    audioAndLipSync = o.optString("audioAndLipSync"),
                    consistencyNotes = o.optString("consistencyNotes")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeStringList(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    fun decodeStringList(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { arr.getString(it) }
        }.getOrDefault(emptyList())
    }
}
