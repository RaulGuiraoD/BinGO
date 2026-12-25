package bingo

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** La voz del propio Android, en español. Tarda un momento en arrancar: lo que se pida antes se dice al estar lista. */
class VozAndroid(contexto: Context) {
    private var lista = false
    private var pendiente: String? = null
    private val motor: TextToSpeech = TextToSpeech(contexto.applicationContext) { resultado ->
        if (resultado == TextToSpeech.SUCCESS) preparar()
    }

    private fun preparar() {
        motor.language = Locale.forLanguageTag("es-ES")
        lista = true
        pendiente?.let(::decir)
        pendiente = null
    }

    fun decir(texto: String) {
        // Si sale otro número antes de terminar, se corta el anterior.
        if (lista) motor.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "bola")
        else pendiente = texto
    }
}
