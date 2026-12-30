package com.example.data.ai

import com.example.data.model.AudioPlan
import com.example.data.model.CharacterProfile
import com.example.data.model.CompleteFilmRequest
import com.example.data.model.DialogueLine
import com.example.data.model.DurationAllocator
import com.example.data.model.MusicMoodOption
import com.example.data.model.SceneDurationOption
import com.example.data.model.SceneItem
import com.example.data.model.StoryCategory
import com.example.data.model.StoryLanguage
import com.example.data.model.VideoAspectRatio
import com.example.data.model.VideoPromptItem
import com.example.data.model.VideoPromptPlatform
import java.util.UUID

data class StoryGenerationRequest(
    val title: String,
    val category: StoryCategory,
    val durationMinutes: Int,
    val characterCount: Int,
    val language: StoryLanguage,
    val atmosphere: String,
    val openingHook: String,
    val endingStyle: String,
    val narrationStyle: String,
    val cast: List<CharacterProfile>,
    val extraNotes: String = ""
)

data class SceneGenerationRequest(
    val title: String,
    val category: StoryCategory,
    val storyContext: String,
    val sceneCount: Int,
    val duration: SceneDurationOption,
    val aspectRatio: VideoAspectRatio,
    val language: StoryLanguage,
    val cast: List<CharacterProfile>
)

data class DialogueGenerationRequest(
    val title: String,
    val storyContext: String,
    val sceneCount: Int,
    val tone: String,
    val includeNarrator: Boolean,
    val cast: List<CharacterProfile>,
    val language: StoryLanguage = StoryLanguage.HINDI
)

data class VideoPromptGenerationRequest(
    val title: String,
    val storyOrSceneSummary: String,
    val platform: VideoPromptPlatform,
    val aspectRatio: VideoAspectRatio,
    val duration: SceneDurationOption,
    val shotCount: Int,
    val cast: List<CharacterProfile>
)

interface AiFilmRepository {
    suspend fun generateStoryStream(
        request: StoryGenerationRequest,
        onPartialText: (String) -> Unit
    ): String

    suspend fun generateScenes(request: SceneGenerationRequest): List<SceneItem>
    suspend fun generateDialogues(request: DialogueGenerationRequest): List<DialogueLine>
    suspend fun generateVideoPrompts(request: VideoPromptGenerationRequest): List<VideoPromptItem>
    suspend fun enhanceCharacterProfile(draft: CharacterProfile, genreHint: String): CharacterProfile
    suspend fun generateCastForFilm(request: CompleteFilmRequest, storySummary: String): List<CharacterProfile>
    suspend fun generateAudioCuePlan(
        title: String,
        genre: StoryCategory,
        storyContext: String,
        musicPreference: MusicMoodOption
    ): AudioPlan
}

/**
 * 100% Free, on-device cinematic pre-production engine.
 * Requires NO API keys, NO billing, NO paid subscriptions, and NO network calls.
 * Generates editable screenplays, consistency-locked character profiles,
 * sequential storyboards, cinematic image prompts, Seedance 2.5 video prompts,
 * Hindi Devanagari / Nepali / English dialogues, voice-over direction, and BGM/SFX plans.
 */
class LocalFilmPreProdEngine : AiFilmRepository {

    private data class GenrePalette(
        val locationPrimary: String,
        val locationSecondary: String,
        val locationClimax: String,
        val lightingStyle: String,
        val colorGrade: String,
        val soundAmbience: String,
        val sfxHook: String,
        val sfxClimax: String,
        val musicScore: String
    )

    private fun paletteFor(category: StoryCategory): GenrePalette = when {
        category.isHorror -> GenrePalette(
            locationPrimary = "abandoned sandstone haveli corridor lit by a single flickering oil lantern",
            locationSecondary = "rain-slicked courtyard with gnarled banyan tree and fog drifting across carved pillars",
            locationClimax = "sealed underground sanctum door with trembling brass chains and deep shadows",
            lightingStyle = "low-key chiaroscuro, warm flickering amber lantern against icy moonlight shadows",
            colorGrade = "desaturated obsidian, cold steel-blue shadows, subtle ember-orange highlights",
            soundAmbience = "distant night wind howling through broken shutters, slow water drips, uneasy silence",
            sfxHook = "sudden metallic latch snap followed by a whispered echo",
            sfxClimax = "low sub-bass rumble, shattering lantern glass, sharp dead silence",
            musicScore = "Original low tanpura drone, bowed cello harmonics, sparse eerie heartbeat pulse"
        )
        category.isMythology -> GenrePalette(
            locationPrimary = "ancient Vedic stone temple courtyard overlooking misty Himalayan peaks at golden dawn",
            locationSecondary = "sacred river bank glowing with floating earthen diyas under swirling incense smoke",
            locationClimax = "storm-lit cosmic mountain ridge radiating golden-amber celestial rays through dark clouds",
            lightingStyle = "epic volumetric god-rays, dramatic rim lighting, glowing brass fire braziers",
            colorGrade = "rich burnt saffron, deep midnight indigo, luminous antique gold",
            soundAmbience = "echoing mountain wind, distant river current, crackling ceremonial fire",
            sfxHook = "deep resonant conch shell blast echoing across the valley",
            sfxClimax = "booming temple kettledrums, thunderclap, shimmering harmonic resonance",
            musicScore = "Original orchestral percussion, sacred bansuri flute motif, deep choral drone"
        )
        category == StoryCategory.ACTION -> GenrePalette(
            locationPrimary = "narrow neon-lit monsoon alleyway glistening with puddle reflections",
            locationSecondary = "crowded night rooftop ringed with steel girders and distant city headlights",
            locationClimax = "rain-drenched industrial warehouse bathed in sweeping amber searchlights",
            lightingStyle = "high-contrast practical backlighting, sharp rain-streak rim light",
            colorGrade = "deep charcoal, electric cyan shadows, punchy tungsten-orange flares",
            soundAmbience = "driving monsoon rain, distant traffic hum, echoing footsteps",
            sfxHook = "sharp metallic clang and sudden rushing breath",
            sfxClimax = "heavy bass impact, flying sparks, echoing concrete skid",
            musicScore = "Original driving taiko-style percussion, tense synth bass ostinato, sharp brass stabs"
        )
        category == StoryCategory.MYSTERY_THRILLER || category == StoryCategory.MYSTERY -> GenrePalette(
            locationPrimary = "quiet midnight study cluttered with yellowed dossiers and a humming desk lamp",
            locationSecondary = "fog-bound railway platform under flickering sodium-vapor overhead lights",
            locationClimax = "locked archive room with scattered photographs illuminated by a flashlight beam",
            lightingStyle = "neo-noir venetian-blind shadows, crisp cyan ambient spill, single hard key light",
            colorGrade = "cool slate blue, midnight charcoal, muted amber practical glow",
            soundAmbience = "ticking wall clock, muffled rain on glass, distant train horn",
            sfxHook = "slow key turning in a rusted lock, crisp paper tear",
            sfxClimax = "sudden door slam, sharp violin screech cutting into silence",
            musicScore = "Original ticking pulse, muted piano chords, rising analog suspense pad"
        )
        else -> GenrePalette(
            locationPrimary = "warm sunlit courtyard balcony overlooking quiet evening streets at dusk",
            locationSecondary = "intimate dimly lit cafe corner beside a rain-beaded window",
            locationClimax = "sweeping hilltop overlook beneath glowing twilight clouds",
            lightingStyle = "soft naturalistic window light, gentle golden-hour rim light",
            colorGrade = "deep navy shadows, soft warm amber skin tones, balanced filmic contrast",
            soundAmbience = "soft evening breeze, distant city murmur, quiet room tone",
            sfxHook = "soft breath intake and a gentle ceramic cup set down",
            sfxClimax = "wind swelling across the overlook, emotional silent pause",
            musicScore = "Original acoustic guitar arpeggio, warm solo violin, delicate ambient swell"
        )
    }

    override suspend fun generateStoryStream(
        request: StoryGenerationRequest,
        onPartialText: (String) -> Unit
    ): String {
        val coreTitle = request.title.trim().ifBlank { "${request.category.displayName} Short Film" }
        val palette = paletteFor(request.category)
        val castNames = request.cast.map { it.name }.ifEmpty { defaultNamesFor(request.category) }
        val lead = castNames.first()
        val second = castNames.getOrElse(1) { if (request.category.isMythology) "Acharya" else "Meera" }
        val ideaSeed = request.extraNotes
            .lineSequence()
            .firstOrNull { it.startsWith("CORE IDEA:") }
            ?.removePrefix("CORE IDEA:")
            ?.trim()
            ?.ifBlank { null }
            ?: request.extraNotes.trim().ifBlank {
                "An unforgettable ${request.category.displayName.lowercase()} turning point unfolds inside ${palette.locationPrimary}."
            }

        val text = when (request.language) {
            StoryLanguage.HINDI -> buildString {
                appendLine("शीर्षक: $coreTitle")
                appendLine("शैली: ${request.category.displayName} | माहौल: ${request.atmosphere}")
                appendLine("कथा-सार: $ideaSeed")
                appendLine()
                appendLine("【ओपनिंग हुक — पहले 3 सेकंड】")
                appendLine("अँधेरे सन्नाटे को चीरती एक अचानक आवाज़। ${palette.sfxHook}। कैमरा तेज़ी से $lead के स्तब्ध चेहरे पर लॉक होता है।")
                appendLine()
                appendLine("【अंक 1 — स्थापना और रहस्य】")
                appendLine("दृश्य खुलता है: ${palette.locationPrimary}। $lead ने कभी नहीं सोचा था कि आज की यह घटना सब कुछ बदल देगी। ${request.narrationStyle} की गंभीर आवाज़ में रहस्य की परतें खुलती हैं।")
                appendLine()
                appendLine("【अंक 2 — टकराव और तनाव】")
                appendLine("${palette.locationSecondary} में $second, $lead को एक गंभीर चेतावनी देता है। लेकिन समय हाथ से निकल रहा है। हर कदम पर खतरा और गहरा होता जाता है।")
                appendLine()
                appendLine("【क्लाइमेक्स — निर्णायक क्षण】")
                appendLine("${palette.locationClimax}। ${palette.sfxClimax}। रोशनी और परछाई के बीच $lead को अपने सबसे बड़े डर या कर्तव्य का सामना करना पड़ता है। एक ही फैसला पूरी कहानी का रुख मोड़ देता है।")
                appendLine()
                appendLine("【अंतिम प्रभाव — ${request.endingStyle}】")
                append("अंतिम शॉट धीरे-धीरे वाइड होता है। संगीत थम जाता है, और स्क्रीन काले पर एक गूंजते सवाल के साथ खत्म होती है।")
            }
            StoryLanguage.NEPALI -> buildString {
                appendLine("शीर्षक: $coreTitle")
                appendLine("विधा: ${request.category.displayName} | वातावरण: ${request.atmosphere}")
                appendLine("मुख्य विचार: $ideaSeed")
                appendLine()
                appendLine("【ओपनिङ हुक — पहिलो 3 सेकेन्ड】")
                appendLine("गहिरो सन्नाटाबीच अचानक आवाज। ${palette.sfxHook}। क्यामेरा सिधै $lead को चकित अनुहारमा केन्द्रित हुन्छ।")
                appendLine()
                appendLine("【दृश्य स्थापना】")
                appendLine("${palette.locationPrimary} मा $lead एक अनौठो सत्यको सामना गर्छन्। $second ले चेतावनी दिन्छन् तर नियतिले अर्कै मोड लिइसकेको हुन्छ।")
                appendLine()
                appendLine("【क्लाइमेक्स र अन्त्य — ${request.endingStyle}】")
                append("${palette.locationClimax} मा ${palette.sfxClimax}। गहिरो भावनात्मक प्रभावसँगै अन्तिम शट बिस्तारै कालोमा विलीन हुन्छ।")
            }
            StoryLanguage.ENGLISH -> buildString {
                appendLine("TITLE: $coreTitle")
                appendLine("GENRE: ${request.category.displayName} | ATMOSPHERE: ${request.atmosphere}")
                appendLine("CORE PREMISE: $ideaSeed")
                appendLine()
                appendLine("[OPENING HOOK — FIRST 3 SECONDS]")
                appendLine("Dead silence shatters. ${palette.sfxHook}. Tight close-up locks onto $lead's wide, trembling eyes in ${palette.locationPrimary}.")
                appendLine()
                appendLine("[ACT I — SETUP & UNEASE]")
                appendLine("Guided by ${request.narrationStyle}, the camera tracks $lead moving cautiously through ${palette.locationPrimary}. Every shadow hides the truth behind the premise: $ideaSeed.")
                appendLine()
                appendLine("[ACT II — ESCALATION & CONFRONTATION]")
                appendLine("At ${palette.locationSecondary}, $second confronts $lead with a desperate warning. Tension snaps higher with every breath and silence.")
                appendLine()
                appendLine("[CLIMAX — TURNING POINT]")
                appendLine("Inside ${palette.locationClimax}, ${palette.sfxClimax}. $lead faces the irreversible choice under ${palette.lightingStyle}.")
                appendLine()
                appendLine("[FINAL IMPACT — ${request.endingStyle}]")
                append("Slow pullback as music drops to a single haunting note. Cut to black with a lingering echo.")
            }
        }
        onPartialText(text)
        return text
    }

    override suspend fun generateCastForFilm(
        request: CompleteFilmRequest,
        storySummary: String
    ): List<CharacterProfile> {
        val count = request.characterCount.coerceIn(1, 6)
        val names = defaultNamesFor(request.genre)
        val now = System.currentTimeMillis()
        val isMyth = request.genre.isMythology

        return List(count) { idx ->
            val roleName = names.getOrElse(idx) { "Character ${idx + 1}" }
            val isLead = idx == 0
            val isSecond = idx == 1
            val gender = when {
                isMyth && idx == 0 -> "Male"
                idx % 2 == 1 -> "Female"
                else -> "Male"
            }
            val age = when {
                isLead -> "Late 20s"
                isSecond -> "Mid 20s"
                idx == 2 -> "Late 50s"
                else -> "30s"
            }
            val face = when {
                isMyth && isLead -> "Sharp sculpted features, intense resolute dark eyes, subtle sacred tilak on forehead"
                isLead -> "Defined jawline, expressive deep-set dark brown eyes, faint stubble, tense natural complexion"
                isSecond -> "Warm oval face, alert amber-brown eyes, subtle expressive brow, calm composed gaze"
                else -> "Weathered angular face, deep frown lines, piercing watchful eyes"
            }
            val hair = when {
                isMyth && gender == "Male" -> "Thick dark wavy shoulder-length hair tied back cleanly"
                gender == "Female" -> "Long jet-black wavy hair loosely braided over left shoulder"
                else -> "Short tousled black hair parted slightly to the side"
            }
            val clothing = when {
                isMyth && isLead -> "Weathered crimson-and-gold handwoven dhoti with layered antique brass armlets and raw silk angavastram"
                isMyth -> "Saffron-ivory cotton drape with minimal woven border and sacred rudraksha beads"
                request.genre.isHorror && isLead -> "Dark charcoal canvas utility jacket over muted olive cotton kurta, dust along cuffs"
                isSecond -> "Deep navy embroidered shawl over dark teal cotton tunic, simple silver earrings"
                else -> "Tailored dark slate overcoat layered over charcoal knit collar, subtle worn leather watch"
            }
            val build = when {
                isMyth && isLead -> "Athletic heroic proportions, broad shoulders, steady regal posture"
                isLead -> "Lean average height (5'10\"), poised grounded posture"
                gender == "Female" -> "Slender balanced proportions (5'5\"), graceful alert stance"
                else -> "Broad weathered frame, slightly stooped cautious posture"
            }
            val voice = when {
                isLead -> "Deep steady baritone, measured breathing, restrained emotional tremor in tense moments"
                isSecond -> "Clear warm alto, crisp articulation, urgent whispered cadence under pressure"
                else -> "Gravelly mature voice, slow deliberate pauses, ominous quiet authority"
            }
            CharacterProfile(
                id = UUID.randomUUID().toString(),
                name = roleName,
                ageCategory = age,
                gender = gender,
                faceDescription = face,
                hairstyle = hair,
                clothing = clothing,
                bodyAppearance = build,
                personality = if (isLead) "Determined, observant, secretly haunted" else if (isSecond) "Intuitive, protective, fiercely honest" else "Guarded, enigmatic, knowledgeable",
                voiceDescription = voice,
                specialCharacteristics = if (isMyth) "Subtle antique bronze talisman" else if (isLead) "Worn silver ring on right hand" else "Fine scar near left temple",
                createdAt = now,
                updatedAt = now
            )
        }
    }

    override suspend fun generateScenes(request: SceneGenerationRequest): List<SceneItem> {
        val count = request.sceneCount.coerceIn(1, 10)
        val palette = paletteFor(request.category)
        val lead = request.cast.firstOrNull()
        val second = request.cast.getOrNull(1)
        val castLockText = if (request.cast.isNotEmpty()) {
            request.cast.joinToString(" | ") { it.toConsistencyBlock() }
        } else {
            "Consistent lead protagonist across every frame: Late 20s South Asian film lead, dark layered jacket, sharp expressive eyes, unchanged hair and wardrobe."
        }
        val leadName = lead?.name ?: defaultNamesFor(request.category).first()
        val secondName = second?.name ?: defaultNamesFor(request.category).getOrElse(1) { "Meera" }

        val beats = listOf(
            Triple("Cold Open Hook", palette.locationPrimary, "Extreme Close-Up → Snap Pull-Back"),
            Triple("Atmosphere & Arrival", palette.locationPrimary, "Slow Dolly-In Wide Shot"),
            Triple("First Sign / Encounter", palette.locationSecondary, "Over-the-Shoulder Medium Shot"),
            Triple("Rising Tension", palette.locationSecondary, "Handheld Tracking Close-Up"),
            Triple("Climax Turning Point", palette.locationClimax, "Low-Angle Orbiting Crane Shot"),
            Triple("Haunting Final Impact", palette.locationClimax, "Slow Wide Pull-Out Fade")
        )

        val durations = if (count == 6) {
            listOf(8, 10, 12, 10, 10, 10) // Exact 60 seconds dramatic pacing!
        } else {
            List(count) { request.duration.seconds }
        }

        val hindiLines = listOf(
            "\"यह आवाज़... यहाँ कोई नहीं है।\"",
            "\"यहाँ का हर पत्थर एक पुराना राज़ छुपाए बैठा है।\"",
            "\"रुक जाओ $leadName! आगे जाना सुरक्षित नहीं है।\"",
            "\"अब वापस मुड़ने का वक्त खत्म हो चुका है।\"",
            "\"अगर यही सच है... तो मुझे इसका सामना करना ही होगा!\"",
            "\"कुछ कहानियाँ खत्म नहीं होतीं... बस खामोश हो जाती हैं।\""
        )
        val englishLines = listOf(
            "\"That sound... no one else is supposed to be here.\"",
            "\"Every wall in this place remembers what happened.\"",
            "\"Stop, $leadName. Don't cross that threshold.\"",
            "\"Turning back isn't an option anymore.\"",
            "\"If this is the truth, I face it right now!\"",
            "\"Some stories never end... they only wait in the dark.\""
        )
        val nepaliLines = listOf(
            "\"यो आवाज... यहाँ कोही हुनुहुँदैनथ्यो।\"",
            "\"यो ठाउँको हरेक कुनामा पुरानो रहस्य लुकेको छ।\"",
            "\"रोक $leadName! अगाडि जानु खतरनाक छ।\"",
            "\"अब पछाडि फर्कने समय सकिएको छ।\"",
            "\"यदि यही सत्य हो भने म सामना गर्छु!\"",
            "\"केही कथा अन्त्य हुँदैनन्... केवल शान्त हुन्छन्।\""
        )

        return List(count) { i ->
            val beat = beats[i % beats.size]
            val sec = durations[i]
            val line = when (request.language) {
                StoryLanguage.HINDI -> hindiLines[i % hindiLines.size]
                StoryLanguage.NEPALI -> nepaliLines[i % nepaliLines.size]
                StoryLanguage.ENGLISH -> englishLines[i % englishLines.size]
            }
            val speakerName = if (i == 2) secondName else leadName
            val sfx = when (i) {
                0 -> palette.sfxHook
                count - 2 -> palette.sfxClimax
                else -> palette.soundAmbience
            }
            val action = when (i) {
                0 -> "$leadName freezes mid-step, breath catching as eyes dart toward the unseen disturbance."
                1 -> "$leadName moves slowly forward, one hand steadying the light source while scanning the shadows."
                2 -> "$secondName steps into the frame beside $leadName, pointing urgently toward the focal detail."
                3 -> "$leadName pushes past the threshold with rising determination as the atmosphere tightens."
                count - 2 -> "$leadName confronts the climactic force head-on, holding firm through the surge of light and sound."
                else -> "$leadName stands motionless in the aftermath as smoke and dust settle across the wide frame."
            }
            val expression = when (i) {
                0 -> "Instant startled shock, wide eyes, parted lips"
                1 -> "Quiet alertness, furrowed brow, guarded stillness"
                2 -> "Urgent concern, narrowed eyes, sharp tension"
                3 -> "Steeled resolve battling visible fear"
                count - 2 -> "Raw emotional peak, clenched jaw, luminous eyes"
                else -> "Hushed awe and lingering vulnerability"
            }

            val imagePrompt = buildString {
                append("Photorealistic cinematic film still, ${request.aspectRatio.label} framing (${request.aspectRatio.description}), shot on 35mm anamorphic lens. ")
                append("Scene ${i + 1} (${beat.first}): ${beat.second}. ")
                append("CHARACTER CONSISTENCY LOCK (keep identical): $castLockText. ")
                append("Pose & action: $action Facial expression: $expression. ")
                append("Camera composition: ${beat.third}. Lighting: ${palette.lightingStyle}. Color grade: ${palette.colorGrade}. ")
                append("Natural skin texture, subtle film grain, authentic movie depth of field, NO text overlays, NO subtitles, NO watermarks, NO extra unintended characters.")
            }

            val videoPrompt = buildString {
                append("[SEEDANCE 2.5 | ${request.aspectRatio.label} | ${sec}s | SHOT ${i + 1}: ${beat.first.uppercase()}] ")
                append("Subject lock (verbatim across every shot): $castLockText. ")
                append("Environment: ${beat.second}. ")
                append("Motion choreography: $action Natural human micro-movements, realistic hair and cloth physics, steady breathing. ")
                append("Facial acting: $expression. Accurate lip-sync for $speakerName speaking: $line. ")
                append("Camera movement: ${beat.third}, smooth cinematic inertia, crisp lens focus pull. ")
                append("Lighting & atmosphere: ${palette.lightingStyle}; ${palette.colorGrade}. ")
                append("Audio cues: $sfx; subtle score bed (${palette.musicScore}). ")
                append("Constraints: maintain identical face, hairstyle, outfit and body proportions; zero flickering, zero extra unwanted characters, zero on-screen text or watermarks.")
            }

            SceneItem(
                id = UUID.randomUUID().toString(),
                sceneNumber = i + 1,
                title = beat.first,
                duration = "${sec}s",
                environment = beat.second,
                characterAppearance = castLockText,
                characterPosition = if (i == 2) "$leadName foreground-left, $secondName mid-right" else "$leadName centered slightly off-axis (rule of thirds)",
                characterActions = action,
                facialExpressions = expression,
                cameraAngle = beat.third.substringBefore("→").trim(),
                cameraMovement = beat.third,
                lighting = palette.lightingStyle,
                atmosphere = palette.colorGrade,
                dialogue = "$speakerName: $line",
                voiceInstructions = if (i == 0 || i == 2) "Low urgent whisper, crisp pause before final word" else "Measured dramatic delivery, natural breathing",
                soundEffects = sfx,
                imagePrompt = imagePrompt,
                videoPrompt = videoPrompt
            )
        }
    }

    override suspend fun generateDialogues(request: DialogueGenerationRequest): List<DialogueLine> {
        val count = request.sceneCount.coerceIn(1, 10)
        val castNames = request.cast.map { it.name }.ifEmpty { listOf("Aarav", "Meera") }
        val lines = mutableListOf<DialogueLine>()

        if (request.includeNarrator) {
            lines.add(
                DialogueLine(
                    id = UUID.randomUUID().toString(),
                    sceneNumber = 1,
                    speaker = "Narrator",
                    isNarrator = true,
                    textDevanagari = when (request.language) {
                        StoryLanguage.HINDI -> "हर ख़ामोशी के पीछे एक ऐसी कहानी होती है... जिसे सुनने के बाद रातें पहले जैसी नहीं रहतीं।"
                        StoryLanguage.NEPALI -> "हरेक सन्नाटाको पछाडि एउटा यस्तो कथा हुन्छ... जसले रातलाई सधैंका लागि बदल्छ।"
                        StoryLanguage.ENGLISH -> "Behind every silence lies a story that changes the night forever."
                    },
                    emotion = "Haunting & Commanding",
                    voiceTone = "Deep baritone, slow cadence, 1-second pause after ellipsis",
                    continuityNote = "Opens Scene 1 over cold open ambience"
                )
            )
        }

        for (i in 1..count) {
            val speaker = castNames[(i - 1) % castNames.size]
            val text = when (request.language) {
                StoryLanguage.HINDI -> when (i) {
                    1 -> "यहाँ कुछ ठीक नहीं है... क्या तुमने भी अभी वो आवाज़ सुनी?"
                    2 -> "मैं पीछे नहीं हट सकता। आज मुझे इस सच्चाई का सामना करना ही होगा।"
                    3 -> "ध्यान से सुनो—समय हमारे हाथ से निकल रहा है!"
                    count -> "सब कुछ खत्म हो गया... या शायद अभी शुरुआत हुई है।"
                    else -> "अँधेरे में जो छिपा है, उसे अब बाहर आने दो।"
                }
                StoryLanguage.NEPALI -> when (i) {
                    1 -> "यहाँ केही ठीक छैन... के तिमीले पनि त्यो आवाज सुन्यौ?"
                    2 -> "म पछाडि हट्न सक्दिनँ। आज सत्य पत्ता लगाउनै पर्छ।"
                    3 -> "सावधान—समय सकिन लागेको छ!"
                    count -> "सबै सकियो... कि सायद अब सुरु हुँदैछ?"
                    else -> "छायाँमा लुकेको सत्य अब बाहिर आउँदैछ।"
                }
                StoryLanguage.ENGLISH -> when (i) {
                    1 -> "Something isn't right here... did you just hear that?"
                    2 -> "I can't turn back now. I have to see this through."
                    3 -> "Listen closely—we're running out of time!"
                    count -> "It's finally over... or maybe it just began."
                    else -> "Whatever is hiding in the dark is done waiting."
                }
            }
            lines.add(
                DialogueLine(
                    id = UUID.randomUUID().toString(),
                    sceneNumber = i,
                    speaker = speaker,
                    isNarrator = false,
                    textDevanagari = text,
                    emotion = if (i == count) "Hushed & Unsettled" else if (i == 3) "Urgent & Tense" else "Focused & Emotional",
                    voiceTone = "${request.tone} — natural spoken pace, clear breath before delivery",
                    continuityNote = "Matches Scene $i beat seamlessly"
                )
            )
        }
        return lines
    }

    override suspend fun generateVideoPrompts(request: VideoPromptGenerationRequest): List<VideoPromptItem> {
        val count = request.shotCount.coerceIn(1, 10)
        val castLock = if (request.cast.isNotEmpty()) {
            request.cast.joinToString(" | ") { it.toConsistencyBlock() }
        } else {
            "Consistent South Asian protagonist: locked face, hair, clothing, and proportions across every shot."
        }
        val sceneLines = request.storyOrSceneSummary.lines().filter { it.isNotBlank() }

        return List(count) { i ->
            val summaryLine = sceneLines.getOrNull(i) ?: "Cinematic continuation of ${request.title}, beat ${i + 1}."
            val sec = if (count == 6) listOf(8, 10, 12, 10, 10, 10)[i] else request.duration.seconds
            val camera = listOf(
                "Extreme close-up snap pull-back, 35mm anamorphic",
                "Slow steadicam dolly-in establishing shot, shallow DOF",
                "Over-the-shoulder medium tracking shot, natural handheld micro-shake",
                "Low-angle push-in building dread and urgency",
                "Dynamic orbiting crane reveal at emotional climax",
                "Slow wide pullback holding final frame for dramatic silence"
            )[i % 6]

            val promptText = buildString {
                append("[${request.platform.displayName.uppercase()} | ${request.aspectRatio.label} | ${sec}s | SHOT ${i + 1}]\n")
                append("CHARACTER LOCK: $castLock\n")
                append("ACTION & SCENE: $summaryLine\n")
                append("CAMERA: $camera. Smooth cinematic motion, realistic depth of field, natural film grain.\n")
                append("LIGHTING & LOOK: Rich dramatic contrast, atmospheric haze, consistent color grading across all shots.\n")
                append("AUDIO: Diegetic foley matching visible action, natural lip-sync timing, restrained atmospheric score.\n")
                append("NEGATIVE RULES: No extra unwanted characters, no morphing faces, no wardrobe changes, no flickering, no text overlays or watermarks.")
            }

            VideoPromptItem(
                id = UUID.randomUUID().toString(),
                sceneNumber = i + 1,
                title = "Shot ${i + 1} (${request.platform.displayName})",
                platform = request.platform.displayName,
                aspectRatio = request.aspectRatio.label,
                duration = "${sec}s",
                promptText = promptText,
                cameraInstructions = camera,
                audioAndLipSync = "Sync spoken line naturally with jaw/eye micro-expressions and room ambience",
                consistencyNotes = "Lock exact face, hair, clothing & build from Cast Library across all $count shots"
            )
        }
    }

    override suspend fun enhanceCharacterProfile(
        draft: CharacterProfile,
        genreHint: String
    ): CharacterProfile {
        return draft.copy(
            faceDescription = draft.faceDescription.ifBlank {
                "Expressive dark eyes, defined cheekbones, natural skin texture suited to $genreHint lighting"
            },
            hairstyle = draft.hairstyle.ifBlank {
                "Cleanly styled dark natural hair kept identical in every scene"
            },
            clothing = draft.clothing.ifBlank {
                "Distinct signature dark layered outfit tailored for $genreHint continuity"
            },
            bodyAppearance = draft.bodyAppearance.ifBlank {
                "Balanced filmic proportions, grounded confident posture"
            },
            personality = draft.personality.ifBlank {
                "Sharp, emotionally layered, determined under pressure"
            },
            voiceDescription = draft.voiceDescription.ifBlank {
                "Clear resonant cinematic voice, natural breathing and emotional pauses"
            },
            specialCharacteristics = draft.specialCharacteristics.ifBlank {
                "Signature subtle accessory kept unchanged across every shot"
            },
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun generateAudioCuePlan(
        title: String,
        genre: StoryCategory,
        storyContext: String,
        musicPreference: MusicMoodOption
    ): AudioPlan {
        val palette = paletteFor(genre)
        return AudioPlan(
            musicTheme = "${musicPreference.label} — ${palette.musicScore}",
            musicCueNotes = buildString {
                appendLine("• 0:00–0:08 (Hook): ${palette.sfxHook}; hold sparse sub-drone.")
                appendLine("• 0:08–0:30 (Build): Slowly introduce rhythmic pulse & atmospheric pads.")
                appendLine("• 0:30–0:50 (Climax): Swell percussion/strings to full tension; drop 1 second before peak.")
                append("• 0:50–1:00 (Impact): ${palette.sfxClimax}; fade cleanly into silence.")
            },
            sfxOverview = "${palette.soundAmbience}. Key hits: ${palette.sfxHook}; climax: ${palette.sfxClimax}. Use royalty-free original ambience & foley only.",
            updatedAt = System.currentTimeMillis()
        )
    }

    private fun defaultNamesFor(category: StoryCategory): List<String> = when {
        category == StoryCategory.MAHABHARATA -> listOf("Arjuna", "Krishna", "Draupadi", "Bhishma", "Karna", "Duryodhana")
        category == StoryCategory.RAMAYANA -> listOf("Shri Ram", "Sita", "Lakshman", "Hanuman", "Ravana", "Vibhishana")
        category == StoryCategory.KRISHNA -> listOf("Krishna", "Radha", "Arjuna", "Sudama", "Yashoda", "Balrama")
        category == StoryCategory.MAHADEV -> listOf("Mahadev", "Parvati", "Nandi", "Kartikeya", "Rishi", "Bhairav")
        category == StoryCategory.HANUMAN -> listOf("Hanuman", "Shri Ram", "Sugriva", "Jambavan", "Angad", "Ravana")
        category.isHorror -> listOf("Aarav", "Meera", "Kaka Ji", "Rohan", "Kavya", "Dev")
        else -> listOf("Kabir", "Ananya", "Vikram", "Tara", "Dev", "Riya")
    }
}
