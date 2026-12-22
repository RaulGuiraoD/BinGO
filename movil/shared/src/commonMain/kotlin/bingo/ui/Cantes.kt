package bingo.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.*
import bingo.red.EstadoMesa
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay

/** Alguien ha cantado: todos ven cómo se comprueba su cartón y el anfitrión decide. */
@Composable
fun PanelCante(estado: EstadoMesa, sala: Sala, jugador: Jugador, cante: Cante, correcto: () -> Unit, incorrecto: () -> Unit) {
    Surface(Modifier.alAparecer().fillMaxWidth(), shape = esquinas, color = estilo.panel, contentColor = estilo.texto) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(Modifier.fillMaxWidth(), color = estilo.aviso, contentColor = estilo.sobreAviso) {
                Text(
                    "${jugador.nombre} canta ${if (cante == Cante.LINEA) "línea" else "bingo"}",
                    Modifier.padding(16.dp, 12.dp), fontSize = 20.sp, fontWeight = FontWeight.Bold,
                )
            }
            Column(Modifier.padding(16.dp, 0.dp, 16.dp, 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (jugador.carton != null) Comprobacion(sala, jugador, cante, crearCarton(jugador.carton, sala.maximo))
                else Text(if (estado.soyAnfitrion) "Cartón de papel: compruébalo tú." else "El anfitrión está comprobando el cartón.")
                if (estado.soyAnfitrion) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BotonResultado("Incorrecto", false, !estado.ocupado, Modifier.weight(1f), incorrecto)
                        BotonResultado("Correcto", true, !estado.ocupado && (cante == Cante.BINGO || sala.linea == null), Modifier.weight(1f), correcto)
                    }
                }
            }
        }
    }
}

@Composable
private fun BotonResultado(texto: String, correcto: Boolean, activo: Boolean, modifier: Modifier, alPulsar: () -> Unit) {
    Button(
        alPulsar, modifier.heightIn(min = 52.dp), enabled = activo, shape = esquinas,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (correcto) estilo.bien else estilo.mal, contentColor = estilo.sobreResultado,
            disabledContainerColor = estilo.hueco, disabledContentColor = estilo.textoSuave,
        ),
    ) { Text(texto, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}

/** Repasa los números del cartón uno a uno y termina con el resultado. */
@Composable
private fun Comprobacion(sala: Sala, jugador: Jugador, cante: Cante, carton: Carton) {
    val numeros = if (cante == Cante.LINEA) carton.mejorFila(sala.bolas) else carton.filas.flatten().filterNotNull()
    val conMovimiento = animado
    var vistos by remember(carton.numero, cante) { mutableIntStateOf(if (conMovimiento) 0 else numeros.size) }
    LaunchedEffect(carton.numero, cante) {
        if (vistos < numeros.size) delay(1200) // Deja leer antes el anuncio de quién canta.
        while (vistos < numeros.size) {
            vistos++
            delay(if (cante == Cante.LINEA) 300 else 150)
        }
    }
    VistaCarton(
        carton,
        comprobado = numeros.take(vistos).associateWith { it in sala.bolas },
    )
    Row(Modifier.heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (vistos < numeros.size) {
            Text("Comprobando el cartón ${carton.numero}…")
        } else {
            Sello(numeros.all { it in sala.bolas }, 44.dp)
            Text(comprobarCante(sala, jugador, cante), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Anuncios a toda pantalla. Duran un par de segundos y no impiden seguir pulsando. */
@Composable
fun Anuncios(sala: Sala?) {
    val cola = remember { Channel<Suceso>(Channel.UNLIMITED) }
    var actual by remember { mutableStateOf<Suceso?>(null) }
    var anterior by remember { mutableStateOf(sala) }
    LaunchedEffect(sala) {
        val antes = anterior
        if (sala != null && antes != null) sucesos(antes, sala).forEach { cola.send(it) }
        anterior = sala
    }
    LaunchedEffect(Unit) {
        for (suceso in cola) {
            actual = suceso
            delay(if (suceso is Suceso.Canta) 1500 else 2300)
            actual = null
            delay(250)
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (actual is Suceso.LineaCorrecta) key(actual) { Confeti() }
        AnimatedContent(
            actual,
            transitionSpec = { fadeIn(tween(120)) togetherWith (fadeOut(tween(220)) + scaleOut(targetScale = 1.3f)) },
            contentAlignment = Alignment.Center,
        ) { suceso ->
            when (suceso) {
                null -> Unit
                is Suceso.Canta -> Cartel(if (suceso.cante == Cante.LINEA) "¡Línea!" else "¡Bingo!", "Canta ${suceso.nombre}")
                is Suceso.LineaCorrecta -> Cartel("¡Línea correcta!", suceso.nombre, true)
                is Suceso.Incorrecto -> Cartel("No es correcto", "${suceso.nombre}, ¡sigue jugando!", false)
            }
        }
    }
}

@Composable
private fun Cartel(titulo: String, detalle: String, correcto: Boolean? = null) {
    Box(Modifier.padding(24.dp)) {
        Surface(
            (if (correcto == false) Modifier.temblor() else Modifier.alAparecer(desde = 0.2f)).semantics { liveRegion = LiveRegionMode.Assertive },
            shape = esquinas, shadowElevation = 16.dp,
            color = if (correcto == null) estilo.aviso else estilo.panel,
            contentColor = if (correcto == null) estilo.sobreAviso else estilo.texto,
        ) {
            Column(
                Modifier.padding(32.dp, 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (correcto != null) Sello(correcto, 88.dp)
                Text(titulo, if (correcto == null) Modifier.latido() else Modifier, fontSize = if (correcto == null) 52.sp else 32.sp, lineHeight = 56.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(detalle, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Crece y encoge un poco sin parar. */
@Composable
private fun Modifier.latido(): Modifier {
    if (!animado) return this
    val escala by rememberInfiniteTransition().animateFloat(0.95f, 1.06f, infiniteRepeatable(tween(300), RepeatMode.Reverse))
    return graphicsLayer { scaleX = escala; scaleY = escala }
}
