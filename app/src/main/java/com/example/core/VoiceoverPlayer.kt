package com.example.core

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

private const val TAG = "VoiceoverPlayer"

data class VoiceEngineState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val hindiSupported: Boolean = false,
    val indianEnglishSupported: Boolean = false,
    val statusMessage: String = "Initializing device voice engine...",
    val activeLocaleLabel: String = "en-IN",
    val errorMessage: String? = null
)

class VoiceoverPlayer(context: Context) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null

    private val _state = MutableStateFlow(VoiceEngineState())
    val state: StateFlow<VoiceEngineState> = _state.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Unable to construct TextToSpeech engine", e)
            _state.value = VoiceEngineState(
                isReady = false,
                statusMessage = "Device voice engine unavailable.",
                errorMessage = "Text-to-Speech could not start on this device."
            )
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            _state.value = VoiceEngineState(
                isReady = false,
                statusMessage = "Voice engine failed to initialize.",
                errorMessage = "Install or enable Google Speech Services in Android settings to hear voiceovers."
            )
            return
        }

        val engine = tts ?: return
        val hindiRes = engine.isLanguageAvailable(Locale("hi", "IN"))
        val inEnRes = engine.isLanguageAvailable(Locale("en", "IN"))
        val hasHindi = hindiRes >= TextToSpeech.LANG_AVAILABLE
        val hasInEn = inEnRes >= TextToSpeech.LANG_AVAILABLE

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.value = _state.value.copy(
                    isSpeaking = true,
                    errorMessage = null,
                    statusMessage = "Playing deep male voiceover..."
                )
            }

            override fun onDone(utteranceId: String?) {
                _state.value = _state.value.copy(
                    isSpeaking = false,
                    statusMessage = "Playback complete."
                )
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.value = _state.value.copy(
                    isSpeaking = false,
                    errorMessage = "Voiceover playback failed on this device.",
                    statusMessage = "Ready"
                )
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.e(TAG, "TTS error code=$errorCode")
                _state.value = _state.value.copy(
                    isSpeaking = false,
                    errorMessage = "Voiceover playback error (code $errorCode).",
                    statusMessage = "Ready"
                )
            }
        })

        _state.value = VoiceEngineState(
            isReady = true,
            hindiSupported = hasHindi,
            indianEnglishSupported = hasInEn,
            statusMessage = if (hasHindi) {
                "On-device TTS ready (Hindi & English supported, free)."
            } else {
                "On-device TTS ready. Hindi voice pack not detected — download in Android Settings for native Hindi accent."
            },
            activeLocaleLabel = if (hasHindi) "hi-IN" else if (hasInEn) "en-IN" else "en-US"
        )
    }

    fun speak(
        text: String,
        language: String,
        pitch: Float,
        rate: Float
    ) {
        val engine = tts
        if (engine == null || !_state.value.isReady) {
            _state.value = _state.value.copy(
                errorMessage = "Device Text-to-Speech is not ready yet."
            )
            return
        }

        val cleanedText = text
            .replace(Regex("\\[pause[^]]*]", RegexOption.IGNORE_CASE), "... ")
            .replace(Regex("\\[.*?]"), " ")
            .trim()

        if (cleanedText.isBlank()) {
            _state.value = _state.value.copy(
                errorMessage = "Add voiceover text before playing."
            )
            return
        }

        val preferredLocale = when {
            language.equals("Hindi", ignoreCase = true) && _state.value.hindiSupported -> Locale("hi", "IN")
            _state.value.indianEnglishSupported -> Locale("en", "IN")
            _state.value.hindiSupported -> Locale("hi", "IN")
            else -> Locale.US
        }

        val langResult = engine.setLanguage(preferredLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.language = Locale.US
        }

        // Clamp values to safe deep-voice range
        val clampedPitch = pitch.coerceIn(0.55f, 1.35f)
        val clampedRate = rate.coerceIn(0.65f, 1.45f)
        engine.setPitch(clampedPitch)
        engine.setSpeechRate(clampedRate)

        val params = Bundle()
        val utteranceId = UUID.randomUUID().toString()
        _state.value = _state.value.copy(
            activeLocaleLabel = "${preferredLocale.language}-${preferredLocale.country}",
            errorMessage = null,
            statusMessage = "Starting playback..."
        )
        engine.speak(cleanedText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    fun stop() {
        tts?.stop()
        _state.value = _state.value.copy(
            isSpeaking = false,
            statusMessage = "Stopped."
        )
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
