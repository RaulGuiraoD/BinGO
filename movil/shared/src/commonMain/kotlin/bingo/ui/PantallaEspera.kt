package bingo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.*
import bingo.red.EstadoMesa

/** Antes de empezar: código, jugadores y cartón. */
@Composable
fun PantallaEspera(
    estado: EstadoMesa,
    sala: Sala,
    compartir: () -> Unit,
    empezar: () -> Unit,
    elegirCarton: (Int?) -> Unit,
    anadirJugador: (String) -> Unit,
    quitarJugador: (Jugador) -> Unit,
) = Pantalla {
    Panel("Código de la sala") {
        SelectionContainer { Text(sala.codigo, fontSize = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = 6.sp) }
        Text("Números del 1 al ${sala.maximo}", color = estilo.textoSuave)
        BotonSecundario("Compartir el código", Modifier.fillMaxWidth(), alPulsar = compartir)
    }

    if (estado.soyAnfitrion) BotonPrincipal("Empezar la partida", !estado.ocupado, alPulsar = empezar)
    else Text("Esperando a que el anfitrión empiece la partida.", color = estilo.sobreFondo)

    Panel("Jugadores (${sala.jugadores.size})") {
        Column { sala.jugadores.forEach { key(it.id) { FilaJugador(it, sala, estado, quitarJugador) } } }
        if (estado.soyAnfitrion) {
            var nuevo by rememberSaveable { mutableStateOf("") }
            CampoTexto(nuevo, "Añadir a alguien sin móvil") { nuevo = it.take(LARGO_NOMBRE) }
            BotonSecundario("Añadir", Modifier.fillMaxWidth(), activo = nuevo.isNotBlank() && !estado.ocupado) {
                anadirJugador(nuevo)
                nuevo = ""
            }
        }
    }

    ElegirCarton(estado, sala, elegirCarton)
}

@Composable
private fun FilaJugador(jugador: Jugador, sala: Sala, estado: EstadoMesa, quitar: (Jugador) -> Unit) {
    Row(Modifier.alAparecer().fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                if (jugador.id == estado.miId) "${jugador.nombre} (tú)" else jugador.nombre,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            val papel = if (jugador.id == sala.anfitrion) "Anfitrión" else if (jugador.aMano) "Sin móvil" else null
            val carton = jugador.carton?.let { "Cartón $it" } ?: "Cartón de papel"
            Text(listOfNotNull(papel, carton).joinToString(" · "), color = estilo.textoSuave, fontSize = 14.sp)
        }
        if (estado.soyAnfitrion && jugador.id != estado.miId) {
            TextButton({ quitar(jugador) }, enabled = !estado.ocupado) { Text("Quitar") }
        }
    }
}

@Composable
private fun ElegirCarton(estado: EstadoMesa, sala: Sala, elegir: (Int?) -> Unit) {
    val mio = estado.yo?.carton
    // Tres cartones al azar que no tenga nadie. Cambian al pulsar "Ver otros".
    var ofrecidos by rememberSaveable { mutableStateOf(emptyList<Int>()) }
    fun ofrecer() {
        val usados = sala.jugadores.mapNotNull { it.carton }
        ofrecidos = generateSequence { (1..ULTIMO_CARTON).random() }.filter { it !in usados }.distinct().take(3).toList()
    }

    Panel("Tu cartón") {
        if (mio == null) {
            Text("Juegas con un cartón de papel. Si no tienes, elige uno de la app.", color = estilo.textoSuave)
        } else {
            Text("Cartón $mio", fontWeight = FontWeight.SemiBold)
            VistaCarton(remember(mio, sala.maximo) { crearCarton(mio, sala.maximo) })
            BotonSecundario("Jugar con cartón de papel", Modifier.fillMaxWidth(), activo = !estado.ocupado) { elegir(null) }
        }
        ofrecidos.filter { it != mio }.forEach { numero ->
            VistaCarton(remember(numero, sala.maximo) { crearCarton(numero, sala.maximo) })
            BotonSecundario("Elegir el cartón $numero", Modifier.fillMaxWidth(), activo = !estado.ocupado) {
                elegir(numero)
                ofrecidos = emptyList()
            }
        }
        BotonSecundario(if (ofrecidos.isEmpty()) "Ver cartones de la app" else "Ver otros", Modifier.fillMaxWidth()) { ofrecer() }
    }
}
