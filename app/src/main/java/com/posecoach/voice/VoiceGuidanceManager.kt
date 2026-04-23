package com.posecoach.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceGuidanceManager(context: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context, this)
    private var enabled: Boolean = true
    private var lastMessage: String = ""
    private var lastSpokenAt: Long = 0L

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.US
            tts.setSpeechRate(0.95f)
        }
    }

    fun setEnabled(value: Boolean) {
        enabled = value
    }

    fun speak(message: String, cooldownMs: Long = 2500L) {
        if (!enabled || message.isBlank()) return
        val now = System.currentTimeMillis()
        if (message == lastMessage && now - lastSpokenAt < cooldownMs) return

        lastMessage = message
        lastSpokenAt = now
        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "pose-guidance")
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
