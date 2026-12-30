package com.example.core

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * Real Android TextToSpeech wrapper for built-in table-read playback
 * of Hindi (Devanagari), Nepali, and English film scripts and dialogues.
 */
class StudioVoiceReader(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ready = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeUtteranceId = MutableStateFlow<String?>(null)
    val activeUtteranceId: StateFlow<String?> = _activeUtteranceId.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val queue = ArrayDeque<QueuedLine>()
    private var isQueueRunning = false

    private data class QueuedLine(
        val id: String,
        val text: String,
        val localeTag: String,
        val pitch: Float,
        val rate: Float
    )

    init {
        tts = TextToSpeech(appContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                        _activeUtteranceId.value = utteranceId
                    }

                    override fun onDone(utteranceId: String?) {
                        if (isQueueRunning) {
                            speakNextInQueue()
                        } else {
                            _isSpeaking.value = false
                            _activeUtteranceId.value = null
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                        _activeUtteranceId.value = null
                        isQueueRunning = false
                        _statusMessage.value = "Voice playback error on device TTS engine."
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        if (!isQueueRunning) {
                            _isSpeaking.value = false
                            _activeUtteranceId.value = null
                        }
                    }
                })
            } else {
                _statusMessage.value = "Device Text-to-Speech is unavailable."
            }
        }
    }

    data class VoiceReadLine(
        val id: String,
        val text: String,
        val isNarrator: Boolean = false,
        val pitch: Float = if (isNarrator) 0.86f else 1.0f,
        val rate: Float = if (isNarrator) 0.88f else 0.96f
    )

    fun speakSingle(
        lineId: String,
        text: String,
        languageDisplayName: String,
        isNarrator: Boolean = false,
        pitchOverride: Float? = null,
        rateOverride: Float? = null
    ) {
        if (!ready || text.isBlank()) {
            _statusMessage.value = if (!ready) "Voice engine still initializing. Try again." else "Nothing to read."
            return
        }
        queue.clear()
        isQueueRunning = false
        val localeTag = resolveLocaleTag(languageDisplayName)
        applyLocale(localeTag)
        val pitch = pitchOverride ?: if (isNarrator) 0.86f else 1.0f
        val rate = rateOverride ?: if (isNarrator) 0.88f else 0.96f
        tts?.setPitch(pitch.coerceIn(0.6f, 1.5f))
        tts?.setSpeechRate(rate.coerceIn(0.6f, 1.4f))
        _activeUtteranceId.value = lineId
        _isSpeaking.value = true
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, lineId)
    }

    fun speakSequence(
        lines: List<Triple<String, String, Boolean>>,
        languageDisplayName: String
    ) {
        speakCustomSequence(
            lines = lines.map { (id, text, isNarrator) ->
                VoiceReadLine(id = id, text = text, isNarrator = isNarrator)
            },
            languageDisplayName = languageDisplayName
        )
    }

    fun speakCustomSequence(
        lines: List<VoiceReadLine>,
        languageDisplayName: String
    ) {
        if (!ready || lines.isEmpty()) {
            _statusMessage.value = if (!ready) "Voice engine still initializing. Try again." else "No lines to play."
            return
        }
        stop()
        val localeTag = resolveLocaleTag(languageDisplayName)
        lines.forEach { line ->
            if (line.text.isNotBlank()) {
                queue.addLast(
                    QueuedLine(
                        id = line.id.ifBlank { UUID.randomUUID().toString() },
                        text = line.text,
                        localeTag = localeTag,
                        pitch = line.pitch.coerceIn(0.6f, 1.5f),
                        rate = line.rate.coerceIn(0.6f, 1.4f)
                    )
                )
            }
        }
        if (queue.isNotEmpty()) {
            isQueueRunning = true
            speakNextInQueue()
        }
    }

    private fun speakNextInQueue() {
        val next = queue.removeFirstOrNull()
        if (next == null) {
            isQueueRunning = false
            _isSpeaking.value = false
            _activeUtteranceId.value = null
            return
        }
        applyLocale(next.localeTag)
        tts?.setPitch(next.pitch)
        tts?.setSpeechRate(next.rate)
        _activeUtteranceId.value = next.id
        _isSpeaking.value = true
        tts?.speak(next.text, TextToSpeech.QUEUE_FLUSH, null, next.id)
    }

    private fun applyLocale(localeTag: String) {
        val desired = Locale.forLanguageTag(localeTag)
        val result = tts?.setLanguage(desired) ?: TextToSpeech.LANG_MISSING_DATA
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fall back to Hindi for Nepali if device lacks Nepali voice pack
            if (localeTag == "ne-NP") {
                val hiResult = tts?.setLanguage(Locale.forLanguageTag("hi-IN")) ?: TextToSpeech.LANG_MISSING_DATA
                if (hiResult == TextToSpeech.LANG_MISSING_DATA || hiResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale.US)
                    _statusMessage.value = "Nepali/Hindi voice pack not installed; using English voice."
                }
            } else if (localeTag == "hi-IN") {
                tts?.setLanguage(Locale.US)
                _statusMessage.value = "Hindi voice pack not installed; using English voice."
            }
        }
    }

    private fun resolveLocaleTag(languageDisplayName: String): String = when {
        languageDisplayName.contains("Hindi", ignoreCase = true) -> "hi-IN"
        languageDisplayName.contains("Nepali", ignoreCase = true) -> "ne-NP"
        else -> "en-US"
    }

    fun stop() {
        queue.clear()
        isQueueRunning = false
        tts?.stop()
        _isSpeaking.value = false
        _activeUtteranceId.value = null
    }

    fun clearStatus() {
        _statusMessage.value = null
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }
}

fun sharePlainText(context: Context, title: String, body: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share via"))
}
