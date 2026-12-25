package bingo.android

import android.app.Application
import android.content.Intent
import android.graphics.Color
import android.media.AudioManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import bingo.AlmacenAndroid
import bingo.VozAndroid
import bingo.red.Mesa
import bingo.red.TransporteAndroid
import bingo.ui.App
import bingo.ui.Estilo
import kotlinx.coroutines.launch

/** La mesa es única mientras la app vive, aunque la pantalla se gire o se recree. */
class BingoApp : Application() {
    val mesa by lazy { Mesa(AlmacenAndroid(this), TransporteAndroid()) }
    val voz by lazy { VozAndroid(this) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as BingoApp
        val mesa = app.mesa
        val voz = app.voz // Se prepara ya, para que esté lista con el primer número.
        volumeControlStream = AudioManager.STREAM_MUSIC // Los botones de volumen ajustan la voz.
        // Solo con la app a la vista: al volver se conecta de nuevo y recibe lo que haya cambiado.
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { mesa.sincronizar() } }
        setContent { App(mesa, voz::decir, ::compartir, ::mantenerEncendida, ::pintarBarras) }
    }

    private fun compartir(texto: String) {
        val envio = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto)
        startActivity(Intent.createChooser(envio, null))
    }

    /** Con fondo claro, la hora y la batería se ven en oscuro. */
    private fun pintarBarras(estilo: Estilo) {
        val barras = if (estilo.claro) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT) else SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(barras, barras)
    }

    private fun mantenerEncendida(encendida: Boolean) {
        if (encendida) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
