package com.silverguard.app.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import android.speech.RecognizerIntent

/**
 * Wraps Android SpeechRecognizer to provide a simple callback-based API for voice recognition.
 * Configured for Chinese (zh-CN) language with free-form language model.
 */
class VoiceRecognizer(private val context: Context) {

    enum class State {
        IDLE, LISTENING, PROCESSING, ERROR
    }

    var state: State = State.IDLE
        private set

    private var speechRecognizer: SpeechRecognizer? = null
    private var onResultCallback: ((String) -> Unit)? = null
    private var onErrorCallback: ((String) -> Unit)? = null
    private var onStateChanged: ((State) -> Unit)? = null

    private val recognitionListener = object : RecognitionListener {

        override fun onReadyForSpeech(params: Bundle?) {
            setState(State.LISTENING)
        }

        override fun onBeginningOfSpeech() {
            setState(State.LISTENING)
        }

        override fun onRmsChanged(rmsdB: Float) {
            // Audio level changed - could be used for visual feedback
        }

        override fun onBufferReceived(buffer: ByteArray?) {
            // More audio received
        }

        override fun onEndOfSpeech() {
            setState(State.PROCESSING)
        }

        override fun onError(error: Int) {
            setState(State.ERROR)
            val message = errorToMessage(error)
            onErrorCallback?.invoke(message)
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val text = matches?.firstOrNull() ?: ""
            if (text.isNotBlank()) {
                onResultCallback?.invoke(text)
            } else {
                onErrorCallback?.invoke("未能识别语音内容，请重试")
            }
            setState(State.IDLE)
        }

        override fun onPartialResults(partialResults: Bundle?) {
            // Partial results available - could show real-time text
        }

        override fun onEvent(eventType: Int, params: Bundle?) {
            // Reserved for future use
        }
    }

    /**
     * Check if SpeechRecognizer is available on this device.
     */
    fun isAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    /**
     * Start listening for voice input.
     * @param onResult Called with the recognized text
     * @param onError Called with a user-friendly Chinese error message
     * @param onStateChanged Optional callback for state changes (listening, processing, error, idle)
     */
    fun startListening(
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
        onStateChanged: ((State) -> Unit)? = null
    ) {
        if (!isAvailable()) {
            onError("此设备不支持语音识别功能")
            return
        }

        this.onResultCallback = onResult
        this.onErrorCallback = onError
        this.onStateChanged = onStateChanged

        stopListening()

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(recognitionListener)
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        setState(State.LISTENING)
        speechRecognizer?.startListening(intent)
    }

    /**
     * Stop listening for voice input.
     */
    fun stopListening() {
        speechRecognizer?.stopListening()
        speechRecognizer?.destroy()
        speechRecognizer = null
        if (state != State.IDLE) {
            setState(State.IDLE)
        }
    }

    /**
     * Release all resources.
     */
    fun destroy() {
        stopListening()
        onResultCallback = null
        onErrorCallback = null
        onStateChanged = null
    }

    private fun setState(newState: State) {
        state = newState
        onStateChanged?.invoke(newState)
    }

    private fun errorToMessage(error: Int): String {
        return when (error) {
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "网络超时，请检查网络连接"
            SpeechRecognizer.ERROR_NETWORK -> "网络不可用，请检查网络设置"
            SpeechRecognizer.ERROR_AUDIO -> "音频录制出现问题，请重试"
            SpeechRecognizer.ERROR_SERVER -> "语音服务暂时不可用，请稍后重试"
            SpeechRecognizer.ERROR_CLIENT -> "语音识别出现错误，请重试"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "没有检测到语音输入，请靠近麦克风说话"
            SpeechRecognizer.ERROR_NO_MATCH -> "未能识别语音内容，请重试"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "语音识别忙，请稍后重试"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "缺少录音权限，请在设置中开启"
            else -> "语音识别出现问题，请重试"
        }
    }
}
