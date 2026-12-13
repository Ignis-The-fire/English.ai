package com.example.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class TtsManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeUtteranceId = MutableStateFlow<String?>(null)
    val activeUtteranceId: StateFlow<String?> = _activeUtteranceId.asStateFlow()

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return
            val result = engine.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale.ENGLISH)
            }
            engine.setSpeechRate(0.85f)
            engine.setPitch(1.05f)
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                    _activeUtteranceId.value = utteranceId
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    if (_activeUtteranceId.value == utteranceId) {
                        _activeUtteranceId.value = null
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    _activeUtteranceId.value = null
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                    _activeUtteranceId.value = null
                }
            })
            isReady = true
        }
    }

    fun speak(text: String, speechRate: Float = 0.85f, tagId: String? = null) {
        val engine = tts ?: return
        if (!isReady) return
        val cleanText = stripEmojisForSpeech(text)
        if (cleanText.isBlank()) return
        val utteranceId = tagId ?: UUID.randomUUID().toString()
        engine.setSpeechRate(speechRate)
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
        _activeUtteranceId.value = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
        _isSpeaking.value = false
        _activeUtteranceId.value = null
    }

    private fun stripEmojisForSpeech(input: String): String {
        // Keep letters, digits, basic punctuation, spaces, and apostrophes so TTS reads cleanly
        val sb = StringBuilder()
        var i = 0
        while (i < input.length) {
            val cp = input.codePointAt(i)
            val charCount = Character.charCount(cp)
            val type = Character.getType(cp)
            val keep = Character.isLetterOrDigit(cp) ||
                Character.isWhitespace(cp) ||
                cp == '.'.code || cp == ','.code || cp == '!'.code ||
                cp == '?'.code || cp == '\''.code || cp == '-'.code ||
                cp == ':'.code || cp == '('.code || cp == ')'.code
            if (keep && type != Character.OTHER_SYMBOL.toInt()) {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }
}
