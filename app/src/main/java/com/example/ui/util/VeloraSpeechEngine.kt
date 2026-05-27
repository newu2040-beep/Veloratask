package com.example.ui.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

object VeloraSpeechEngine {
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingSpeech: String? = null

    fun speak(context: Context, text: String) {
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isInitialized = true
                    tts?.language = Locale.getDefault()
                    pendingSpeech?.let { pending ->
                        speakOut(pending)
                        pendingSpeech = null
                    }
                } else {
                    Log.e("VeloraSpeechEngine", "Initialization of TextToSpeech failed")
                }
            }
        }

        if (isInitialized) {
            speakOut(text)
        } else {
            pendingSpeech = text
        }
    }

    private fun speakOut(text: String) {
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "velora_speech_id")
        } catch (e: Exception) {
            Log.e("VeloraSpeechEngine", "Error in speakOut: ${e.message}")
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.e("VeloraSpeechEngine", "Error shutting down TextToSpeech: ${e.message}")
        }
        tts = null
        isInitialized = false
    }
}
