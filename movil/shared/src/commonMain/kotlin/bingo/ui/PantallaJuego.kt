package bingo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.*
import bingo.red.EstadoMesa

/** La partida. El anfitrión tiene los botones de sacar número, línea y bingo; los demás, los de cantar. */
@Composable
fun PantallaJuego(
    estado: EstadoMesa,
    sala: Sala,
    sacarNumero: () -> Unit,
    darLinea: (Jugador) -> Unit,
    anularLinea: () -> Unit,
    darBingo: (Map<Jugador, String>) -> Unit,
    cantar: (Cante) -> Unit,
    descartar: (String) -> Unit,
    marcar: (Int) -> Unit,
) {
    var dandoLinea by remember { mutableStateOf(false) }
    var dandoBingo by remember { mutableStateOf(false) }
    val libre = !estado.ocupado

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            Pantalla {
                sala.cantes.forEach { (id, cante) ->
                    sala.jugador(id)?.let { AvisoCante(estado, sala, it, cante) { descartar(id) } }
                }
                UltimasBolas(sala.bolas)
                if (sala.linea != null) {
                    Text(
                        "Línea de ${sala.linea}", Modifier.fillMaxWidth(), color = estilo.aviso,
                        fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    )
                }
                estado.yo?.carton?.let { numero ->
                    Panel("Tu cartón, el $numero") {
                        VistaCarton(remember(numero, sala.maximo) { crearCarton(numero, sala.maximo) }, estado.marcas, marcar)
                    }
                }
                Tablero(sala.bolas, sala.maximo)
                if (estado.soyAnfitrion && sala.linea != null) {
                    BotonSecundario("Anular la línea", Modifier.fillMaxWidth(), libre, sobreFondo = true, alPulsar = anularLinea)
                }
            }
        }

        // Los botones se quedan abajo, siempre a mano.
        Column(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 560.dp).fillMaxWidth().padding(16.dp, 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val hayBolas = sala.bolas.isNotEmpty()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (estado.soyAnfitrion) {
                    BotonSecundario("Línea", Modifier.weight(1f), libre && hayBolas && sala.linea == null, true) { dandoLinea = true }
                    BotonSecundario("Bingo", Modifier.weight(1f), libre && hayBolas, true) { dandoBingo = true }
                } else {
                    BotonSecundario("Cantar línea", Modifier.weight(1f), libre && hayBolas && sala.linea == null, true) { cantar(Cante.LINEA) }
                    BotonSecundario("Cantar bingo", Modifier.weight(1f), libre && hayBolas, true) { cantar(Cante.BINGO) }
                }
            }
            if (estado.soyAnfitrion) {
                val quedan = sala.bolas.size < sala.maximo
                BotonPrincipal(if (quedan) "Sacar número" else "No quedan números", libre && quedan && estado.conectada, alPulsar = sacarNumero)
            }
        }
    }

    if (dandoLinea) DialogoLinea(sala, darLinea) { dandoLinea = false }
    if (dandoBingo) DialogoBingo(sala, darBingo) { dandoBingo = false }
}

/** Todos ven quién canta. El anfitrión ve además si el cartón es correcto. */
@Composable
private fun AvisoCante(estado: EstadoMesa, sala: Sala, jugador: Jugador, cante: Cante, descartar: () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = esquinas, color = estilo.aviso, contentColor = estilo.sobreAviso) {
        Row(Modifier.padding(16.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${jugador.nombre} canta ${if (cante == Cante.LINEA) "línea" else "bingo"}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (estado.soyAnfitrion) Text(comprobarCante(sala, jugador, cante))
            }
            if (estado.soyAnfitrion || jugador.id == estado.miId) {
                TextButton(descartar, enabled = !estado.ocupado, colors = ButtonDefaults.textButtonColors(contentColor = estilo.sobreAviso)) {
                    Text("Descartar")
                }
            }
        }
    }
}

/** Los que han cantado, primero. */
private fun Sala.candidatos(cante: Cante) = jugadores.sortedByDescending { cantes[it.id] == cante }

@Composable
private fun DialogoLinea(sala: Sala, aceptar: (Jugador) -> Unit, cerrar: () -> Unit) {
    var elegido by remember { mutableStateOf(sala.cantes.entries.find { it.value == Cante.LINEA }?.key) }
    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text("¿Quién ha cantado línea?", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                sala.candidatos(Cante.LINEA).forEach { jugador ->
                    val marcado = jugador.id == elegido
                    Opcion(jugador.nombre, if (marcado) comprobarCante(sala, jugador, Cante.LINEA) else null, marcado) { elegido = jugador.id }
                }
            }
        },
        confirmButton = {
            val jugador = sala.jugador(elegido)
            TextButton({ jugador?.let(aceptar); cerrar() }, enabled = jugador != null) { Text("Dar línea") }
        },
        dismissButton = { TextButton(cerrar) { Text("Cancelar") } },
    )
}

@Composable
private fun DialogoBingo(sala: Sala, aceptar: (Map<Jugador, String>) -> Unit, cerrar: () -> Unit) {
    // Cada ganador con su cartón: el de la app se rellena solo y el de papel lo escribe el anfitrión.
    var cartones by remember {
        mutableStateOf(sala.cantes.filterValues { it == Cante.BINGO }.keys.associateWith { sala.jugador(it)?.carton?.toString().orEmpty() })
    }
    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text("¿Quién ha ganado?", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Puedes marcar a varios si han cantado a la vez. La partida terminará.", color = estilo.textoSuave)
                sala.candidatos(Cante.BINGO).forEach { jugador ->
                    val marcado = jugador.id in cartones
                    Opcion(jugador.nombre, if (marcado) comprobarCante(sala, jugador, Cante.BINGO) else null, marcado, varias = true) {
                        cartones = if (marcado) cartones - jugador.id else cartones + (jugador.id to jugador.carton?.toString().orEmpty())
                    }
                    if (marcado && jugador.carton == null) {
                        CampoTexto(cartones[jugador.id].orEmpty(), "Número del cartón (opcional)") {
                            cartones = cartones + (jugador.id to it.take(LARGO_NOMBRE))
                        }
                    }
                }
            }
        },
        confirmButton = {
            val ganadores = cartones.mapNotNull { (id, carton) -> sala.jugador(id)?.let { it to carton } }.toMap()
            TextButton({ aceptar(ganadores); cerrar() }, enabled = ganadores.isNotEmpty()) { Text("Dar bingo") }
        },
        dismissButton = { TextButton(cerrar) { Text("Cancelar") } },
    )
}
