package com.silverguard.app.core

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Wraps Android TextToSpeech for voice playback.
 * Initialized with Chinese language (Locale.CHINA).
 * Default speech rate is 0.8f (slightly slower for elderly users).
 * Uses QUEUE_ADD so messages don't interrupt each other.
 */
class VoiceSpeaker(context: Context) {

    var isReady: Boolean = false
        private set

    private var tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            val result = this.tts.setLanguage(Locale.CHINA)
            isReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
        } else {
            isReady = false
        }
    }

    private var currentSpeechRate: Float = 0.8f
    private var currentPitch: Float = 1.0f

    private var onSpeakStartCallback: ((String?) -> Unit)? = null
    private var onSpeakDoneCallback: ((String?) -> Unit)? = null

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                onSpeakStartCallback?.invoke(utteranceId)
            }

            override fun onDone(utteranceId: String?) {
                onSpeakDoneCallback?.invoke(utteranceId)
            }

            @Deprecated("Deprecated in API")
            override fun onError(utteranceId: String?) {
                onSpeakDoneCallback?.invoke(utteranceId)
            }
        })
        tts.setSpeechRate(currentSpeechRate)
        tts.setPitch(currentPitch)
    }

    /**
     * Speak text aloud.
     * @param text The text to speak
     * @param utteranceId Optional unique ID for tracking this utterance
     */
    fun speak(text: String, utteranceId: String? = null) {
        if (!isReady) return
        val id = utteranceId ?: "tts_${System.currentTimeMillis()}"
        tts.speak(text, TextToSpeech.QUEUE_ADD, null, id)
    }

    /**
     * Stop current speech and clear the queue.
     */
    fun stop() {
        tts.stop()
    }

    /**
     * Check if TTS is currently speaking.
     */
    fun isSpeaking(): Boolean {
        return tts.isSpeaking
    }

    /**
     * Set speech rate. Default is 0.8f (slightly slower for elderly users).
     * @param rate Speech rate, 1.0 is normal, 0.8 is slightly slower
     */
    fun setSpeechRate(rate: Float) {
        currentSpeechRate = rate
        tts.setSpeechRate(rate)
    }

    /**
     * Set pitch. Default is 1.0f.
     * @param pitch Pitch, 1.0 is normal
     */
    fun setPitch(pitch: Float) {
        currentPitch = pitch
        tts.setPitch(pitch)
    }

    /**
     * Set callbacks for speak start/done events.
     */
    fun setOnSpeakListeners(
        onStart: ((String?) -> Unit)? = null,
        onDone: ((String?) -> Unit)? = null
    ) {
        onSpeakStartCallback = onStart
        onSpeakDoneCallback = onDone
    }

    /**
     * Release TTS resources. Call when the application is being destroyed.
     */
    fun shutdown() {
        tts.stop()
        tts.shutdown()
        isReady = false
        onSpeakStartCallback = null
        onSpeakDoneCallback = null
    }
}
