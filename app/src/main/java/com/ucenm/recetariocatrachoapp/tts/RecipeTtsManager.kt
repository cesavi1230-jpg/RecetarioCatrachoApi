package com.ucenm.recetariocatrachoapp.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class RecipeTtsManager(context: Context, private val onInitListener: ((Boolean) -> Unit)? = null) {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale("es", "ES"))
                isInitialized = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
                onInitListener?.invoke(isInitialized)
                if (!isInitialized) {
                    Log.e("RecipeTtsManager", "Español no soportado en TTS del dispositivo")
                }
            } else {
                isInitialized = false
                onInitListener?.invoke(false)
                Log.e("RecipeTtsManager", "Falló la inicialización de TextToSpeech")
            }
        }
    }

    fun speak(text: String, queueMode: Int = TextToSpeech.QUEUE_FLUSH) {
        if (isInitialized) {
            tts?.speak(text, queueMode, null, null)
        }
    }

    fun readRecipe(nombre: String, ingredientes: List<String>, pasos: List<String>) {
        if (!isInitialized) return
        val sb = StringBuilder()
        sb.append("Receta: $nombre. ")
        sb.append("Ingredientes: ")
        ingredientes.forEach { sb.append("$it, ") }
        sb.append("Pasos de preparación: ")
        pasos.forEachIndexed { index, paso ->
            sb.append("Paso ${index + 1}: $paso. ")
        }
        speak(sb.toString(), TextToSpeech.QUEUE_FLUSH)
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}
