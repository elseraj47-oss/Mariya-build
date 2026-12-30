package com.example.data.model

import org.json.JSONObject

enum class FilmDurationTarget(val seconds: Int, val label: String, val recommendedScenes: Int) {
    SEC_15(15, "15 seconds", 3),
    SEC_30(30, "30 seconds", 4),
    SEC_60(60, "60 seconds", 6),
    SEC_90(90, "90 seconds", 8),
    SEC_120(120, "120 seconds", 10);

    companion object {
        fun fromSeconds(sec: Int): FilmDurationTarget =
            entries.find { it.seconds == sec } ?: SEC_60
    }
}

enum class VideoResolutionTarget(val label: String) {
    RES_1080P("1080p Full HD"),
    RES_720P("720p HD")
}

enum class VisualStyleOption(val label: String) {
    PHOTOREALISTIC("Cinematic Photorealism"),
    HORROR_ATMOSPHERE("Dark Atmospheric Horror"),
    MYTHOLOGICAL_EPIC("Mythological Grandeur"),
    INDIAN_HERITAGE("Ancient Indian Period Cinema"),
    NEO_NOIR("Anamorphic Neo-Noir"),
    EMOTIONAL_REALISM("Intimate Dramatic Realism")
}

enum class MusicMoodOption(val label: String) {
    HORROR_AMBIENCE("Horror Ambience & Drones"),
    SUSPENSE_TENSION("Suspense & Rising Tension"),
    EPIC_ORCHESTRAL("Epic Mythological Orchestral"),
    EMOTIONAL_STRINGS("Emotional Acoustic & Strings"),
    DEVOTIONAL_CELESTIAL("Sacred Flute & Temple Bells"),
    ACTION_PERCUSSION("Driving Action Percussion"),
    MINIMAL_SILENCE("Minimalist Silence & Foley")
}

enum class NarratorPreset(val label: String, val voicePitch: Float, val voiceRate: Float) {
    DEEP_CINEMATIC("Deep Cinematic Narrator", 0.84f, 0.88f),
    HORROR_NARRATOR("Horror Whisper Narrator", 0.78f, 0.82f),
    EMOTIONAL_NARRATOR("Emotional Storyteller", 0.96f, 0.90f),
    DRAMATIC_NARRATOR("Dramatic Epic Narrator", 0.88f, 0.92f),
    NONE("No Narrator (Dialogue Only)", 1.0f, 1.0f)
}

enum class DialogueStyleOption(val label: String) {
    NATURAL_CONVERSATIONAL("Natural & Realistic"),
    DRAMATIC_CINEMATIC("Intense & Dramatic"),
    POETIC_CLASSICAL("Poetic / Mythological"),
    TERSE_SUSPENSE("Minimal & Suspenseful")
}

data class CompleteFilmRequest(
    val storyIdea: String,
    val titleHint: String,
    val genre: StoryCategory,
    val duration: FilmDurationTarget = FilmDurationTarget.SEC_60,
    val language: StoryLanguage = StoryLanguage.HINDI,
    val visualStyle: VisualStyleOption = VisualStyleOption.PHOTOREALISTIC,
    val aspectRatio: VideoAspectRatio = VideoAspectRatio.VERTICAL_9_16,
    val resolution: VideoResolutionTarget = VideoResolutionTarget.RES_1080P,
    val characterCount: Int = 3,
    val narratorPreset: NarratorPreset = NarratorPreset.DEEP_CINEMATIC,
    val musicPreference: MusicMoodOption = MusicMoodOption.HORROR_AMBIENCE,
    val dialogueStyle: DialogueStyleOption = DialogueStyleOption.DRAMATIC_CINEMATIC
)

enum class PipelineStageStatus(val badge: String) {
    PENDING("Pending"),
    RUNNING("Working"),
    DONE("Done"),
    EXTERNAL_REQUIRED("Provider Needed"),
    ERROR("Error")
}

data class PipelineStageItem(
    val index: Int,
    val title: String,
    val detail: String,
    val status: PipelineStageStatus = PipelineStageStatus.PENDING
) {
    companion object {
        fun initialFourteenStages(): List<PipelineStageItem> = listOf(
            PipelineStageItem(1, "Story Development", "Premise, emotional arc & dramatic stakes"),
            PipelineStageItem(2, "Screenplay Writing", "Duration-paced cinematic script (local)"),
            PipelineStageItem(3, "Opening Hook", "High-retention first 3 seconds"),
            PipelineStageItem(4, "Character Creation", "Distinct roles, traits & voice identities"),
            PipelineStageItem(5, "Character Consistency Lock", "Reusable identity block locked into all scenes"),
            PipelineStageItem(6, "Scene-by-Scene Storyboard", "Exact duration-allocated shot list (60s = 6 scenes)"),
            PipelineStageItem(7, "Cinematic Image Prompts", "Copyable high-detail prompts for every scene"),
            PipelineStageItem(8, "Seedance 2.5 Video Prompts", "6 continuity-locked motion & camera prompts"),
            PipelineStageItem(9, "Hindi / Local Dialogue", "Devanagari, Nepali or English spoken script"),
            PipelineStageItem(10, "Voice-Over Script & TTS", "Delivery cues + free device speech preview"),
            PipelineStageItem(11, "BGM Planning", "Royalty-free score mood & cue sheet"),
            PipelineStageItem(12, "SFX & Foley Plan", "Scene-specific sound design & mix levels"),
            PipelineStageItem(13, "Timeline & Duration Check", "Exact duration verified & saved on device"),
            PipelineStageItem(14, "Export Dossier Ready", "TXT / JSON download & animatic preview")
        )
    }
}

data class AudioPlan(
    val musicTheme: String = "",
    val musicCueNotes: String = "",
    val sfxOverview: String = "",
    val voiceVolume: Float = 1.0f,
    val musicVolume: Float = 0.45f,
    val sfxVolume: Float = 0.65f,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toJson(): String = JSONObject().apply {
        put("musicTheme", musicTheme)
        put("musicCueNotes", musicCueNotes)
        put("sfxOverview", sfxOverview)
        put("voiceVolume", voiceVolume.toDouble())
        put("musicVolume", musicVolume.toDouble())
        put("sfxVolume", sfxVolume.toDouble())
        put("updatedAt", updatedAt)
    }.toString()

    companion object {
        fun fromJson(json: String): AudioPlan {
            if (json.isBlank()) return AudioPlan()
            return runCatching {
                val o = JSONObject(json)
                AudioPlan(
                    musicTheme = o.optString("musicTheme"),
                    musicCueNotes = o.optString("musicCueNotes"),
                    sfxOverview = o.optString("sfxOverview"),
                    voiceVolume = o.optDouble("voiceVolume", 1.0).toFloat().coerceIn(0f, 1f),
                    musicVolume = o.optDouble("musicVolume", 0.45).toFloat().coerceIn(0f, 1f),
                    sfxVolume = o.optDouble("sfxVolume", 0.65).toFloat().coerceIn(0f, 1f),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            }.getOrDefault(AudioPlan())
        }
    }
}

data class ExternalProviderSettings(
    val videoProviderName: String = "Seedance 2.5",
    val videoBackendUrl: String = "",
    val musicBackendUrl: String = "",
    val voiceBackendUrl: String = "",
    val assemblyBackendUrl: String = ""
)

object DurationAllocator {
    /**
     * Distributes totalSeconds across sceneCount scenes so the sum matches exactly.
     */
    fun distribute(totalSeconds: Int, sceneCount: Int): List<Int> {
        val safeCount = sceneCount.coerceAtLeast(1)
        val safeTotal = totalSeconds.coerceAtLeast(safeCount)
        val base = safeTotal / safeCount
        val remainder = safeTotal % safeCount
        return List(safeCount) { index ->
            base + if (index < remainder) 1 else 0
        }
    }

    fun parseSceneSeconds(durationLabel: String): Int {
        return durationLabel.filter(Char::isDigit).toIntOrNull()?.coerceIn(1, 180) ?: 8
    }

    fun formatClock(totalSeconds: Int): String {
        val mins = totalSeconds / 60
        val secs = totalSeconds % 60
        return "%d:%02d".format(mins, secs)
    }
}
