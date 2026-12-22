package bingo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.*
import bingo.red.EstadoMesa
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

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

    // Los cantes salen arriba: si alguien canta, se sube para verlos.
    val desplazamiento = rememberScrollState()
    LaunchedEffect(sala.cantes) { if (sala.cantes.isNotEmpty()) desplazamiento.animateScrollTo(0) }

    // Una bola nueva cae arriba y luego vuela a su hueco: hasta que llega, el tablero no la da por salida.
    val sitios = remember { Sitios() }
    val vuelo = remember { Animatable(0f) }
    var colocadas by remember { mutableIntStateOf(sala.bolas.size) }
    val conMovimiento = animado
    LaunchedEffect(sala.bolas.size) {
        if (conMovimiento && sala.bolas.size > colocadas) {
            colocadas = sala.bolas.size - 1
            vuelo.snapTo(0f)
            delay(900)
            vuelo.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        colocadas = sala.bolas.size
    }
    val enCamino = sala.bolas.lastOrNull()?.takeIf { colocadas < sala.bolas.size }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).clipToBounds().onGloballyPositioned { sitios.raiz = it }) {
            Pantalla(desplazamiento) {
                sala.cantes.forEach { (id, cante) ->
                    sala.jugador(id)?.let { jugador ->
                        key(id, cante) {
                            PanelCante(
                                estado, sala, jugador, cante,
                                // Con el bingo se abre el diálogo: puede haber más ganadores y hay que apuntar el cartón.
                                correcto = { if (cante == Cante.LINEA) darLinea(jugador) else dandoBingo = true },
                                incorrecto = { descartar(id) },
                            )
                        }
                    }
                }
                UltimasBolas(sala.bolas, Modifier.onGloballyPositioned { sitios.bola = it })
                if (sala.linea != null) {
                    Surface(Modifier.align(Alignment.CenterHorizontally).alAparecer(), shape = CircleShape, color = estilo.aviso, contentColor = estilo.sobreAviso) {
                        Text("Línea de ${sala.linea}", Modifier.padding(20.dp, 8.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
                estado.yo?.carton?.let { numero ->
                    Panel("Tu cartón, el $numero") {
                        VistaCarton(remember(numero, sala.maximo) { crearCarton(numero, sala.maximo) }, estado.marcas, alMarcar = marcar)
                    }
                }
                Tablero(sala.bolas.take(colocadas), sala.maximo, enCamino) { sitios.hueco = it }
                if (estado.soyAnfitrion && sala.linea != null) {
                    BotonSecundario("Anular la línea", Modifier.fillMaxWidth(), libre, sobreFondo = true, alPulsar = anularLinea)
                }
            }
            if (enCamino != null) BolaEnVuelo(enCamino, { vuelo.value }, sitios)
        }

        // Los botones se quedan abajo, siempre a mano.
        Column(
            Modifier.align(Alignment.CenterHorizontally).widthIn(max = 560.dp).fillMaxWidth().padding(16.dp, 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // No se apagan mientras contesta el servidor, para que no parpadeen: Mesa ya ignora la segunda pulsación.
            val hayBolas = sala.bolas.isNotEmpty()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (estado.soyAnfitrion) {
                    BotonSecundario("Línea", Modifier.weight(1f), hayBolas && sala.linea == null, true) { dandoLinea = true }
                    BotonSecundario("Bingo", Modifier.weight(1f), hayBolas, true) { dandoBingo = true }
                } else {
                    BotonSecundario("Cantar línea", Modifier.weight(1f), hayBolas && sala.linea == null, true) { cantar(Cante.LINEA) }
                    BotonSecundario("Cantar bingo", Modifier.weight(1f), hayBolas, true) { cantar(Cante.BINGO) }
                }
            }
            if (estado.soyAnfitrion) {
                val quedan = sala.bolas.size < sala.maximo
                BotonPrincipal(if (quedan) "Sacar número" else "No quedan números", quedan && estado.conectada, alPulsar = sacarNumero)
            }
        }
    }

    if (dandoLinea) DialogoLinea(sala, darLinea) { dandoLinea = false }
    if (dandoBingo) DialogoBingo(sala, darBingo) { dandoBingo = false }
}

/** La bola que va de su sitio, arriba, a su hueco del tablero. Se calcula en cada fotograma por si se mueve la pantalla. */
@Composable
private fun BolaEnVuelo(numero: Int, avance: () -> Float, sitios: Sitios) = Bola(numero, TAMANO_BOLA, Modifier.graphicsLayer {
    val desde = sitios.centro(sitios.bola)
    val hasta = sitios.centro(sitios.hueco)
    val t = avance()
    if (desde == null || hasta == null || t == 0f) {
        alpha = 0f
        return@graphicsLayer
    }
    val punto = lerp(desde, hasta, t)
    val escala = 1 + ((sitios.hueco?.size?.width ?: 0) / size.width - 1) * t
    translationX = punto.x - size.width / 2
    translationY = punto.y - size.height / 2 - sin(t * PI.toFloat()) * 50.dp.toPx()
    scaleX = escala
    scaleY = escala
    rotationZ = 360 * t
})

/** Dónde está cada cosa en la pantalla. No es un estado: solo se lee al dibujar. */
private class Sitios {
    var raiz: LayoutCoordinates? = null
    var bola: LayoutCoordinates? = null
    var hueco: LayoutCoordinates? = null

    fun centro(sitio: LayoutCoordinates?): Offset? {
        val base = raiz?.takeIf { it.isAttached } ?: return null
        if (sitio == null || !sitio.isAttached) return null
        return base.localPositionOf(sitio, Offset(sitio.size.width / 2f, sitio.size.height / 2f))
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
