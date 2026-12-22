@file:OptIn(ExperimentalWasmJsInterop::class)

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import bingo.AlmacenWeb
import bingo.red.Mesa
import bingo.red.TransporteWeb
import bingo.ui.App

// Las funciones de "navegador" están en arranque.js.
private fun quitarPantallaDeCarga(): Unit = js("{ document.getElementById('carga')?.remove(); }")
private fun compartir(texto: String): Unit = js("{ navegador.compartir(texto); }")
private fun mantenerEncendida(encendida: Boolean): Unit = js("{ navegador.mantenerEncendida(encendida); }")

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val mesa = Mesa(AlmacenWeb(), TransporteWeb())
    ComposeViewport("app") {
        LaunchedEffect(Unit) { quitarPantallaDeCarga() }
        LaunchedEffect(Unit) { mesa.sincronizar() }
        App(mesa, ::compartir, ::mantenerEncendida)
    }
}
