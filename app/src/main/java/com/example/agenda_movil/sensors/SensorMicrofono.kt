package com.example.agenda_movil.sensors

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SensorMicrofono(private val context: Context) {

    private var reconocedor: SpeechRecognizer? = null

    private val _texto = MutableStateFlow("")
    val texto: StateFlow<String> = _texto

    private val _escuchando = MutableStateFlow(false)
    val escuchando: StateFlow<Boolean> = _escuchando

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun iniciarEscucha() {
        reconocedor = SpeechRecognizer.createSpeechRecognizer(context)

        reconocedor?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _escuchando.value = true
            }
            override fun onResults(results: Bundle?) {
                val lista = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                _texto.value = lista?.firstOrNull() ?: ""
                _escuchando.value = false
            }
            override fun onError(error: Int) {
                _error.value = "Error, no se escucha nada"
                _escuchando.value = false
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Di algo")
        }

        reconocedor?.startListening(intent)
    }

    fun detenerEscucha() {
        reconocedor?.stopListening()
        reconocedor?.destroy()
        _escuchando.value = false
    }
}