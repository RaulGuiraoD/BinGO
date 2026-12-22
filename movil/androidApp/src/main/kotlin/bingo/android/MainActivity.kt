package bingo.android

import android.app.Application
import android.content.Intent
import android.graphics.Color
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
import bingo.red.Mesa
import bingo.red.TransporteAndroid
import bingo.ui.App
import kotlinx.coroutines.launch

/** La mesa es única mientras la app vive, aunque la pantalla se gire o se recree. */
class BingoApp : Application() {
    val mesa by lazy { Mesa(AlmacenAndroid(this), TransporteAndroid()) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val oscuro = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = oscuro, navigationBarStyle = oscuro)
        super.onCreate(savedInstanceState)
        val mesa = (application as BingoApp).mesa
        // Solo con la app a la vista: al volver se conecta de nuevo y recibe lo que haya cambiado.
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { mesa.sincronizar() } }
        setContent { App(mesa, ::compartir, ::mantenerEncendida) }
    }

    private fun compartir(texto: String) {
        val envio = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto)
        startActivity(Intent.createChooser(envio, null))
    }

    private fun mantenerEncendida(encendida: Boolean) {
        if (encendida) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
