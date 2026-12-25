package bingo.ui

import androidx.compose.runtime.*
import bingo.datos.Sala
import bingo.datos.bolaRecienSalida

/** Lo que se dice en voz alta al salir un número. */
fun cantar(numero: Int) = "El $numero"

/** Dice cada número nuevo con [decir], que pone la voz de cada sistema. */
@Composable
fun VozDeLasBolas(sala: Sala?, activa: Boolean, decir: (String) -> Unit) {
    var anterior by remember { mutableStateOf(sala) }
    LaunchedEffect(sala) {
        val numero = bolaRecienSalida(anterior, sala)
        anterior = sala
        if (activa && numero != null) decir(cantar(numero))
    }
}
