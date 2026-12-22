package bingo.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

/** Rebote de casi todo lo que aparece. */
fun <T> rebote() = spring<T>(dampingRatio = 0.5f, stiffness = 350f)

/** Entra creciendo y con un rebote. [retraso] en milisegundos, para que varias cosas entren en fila. */
@Composable
fun Modifier.alAparecer(retraso: Int = 0, desde: Float = 0.6f): Modifier {
    if (!animado) return this
    val avance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(retraso.toLong())
        avance.animateTo(1f, rebote())
    }
    return graphicsLayer {
        val escala = desde + (1 - desde) * avance.value
        scaleX = escala
        scaleY = escala
        alpha = avance.value.coerceIn(0f, 1f)
    }
}

/** Da un golpe de tamaño cada vez que cambia [valor], pero no la primera vez. */
@Composable
fun Modifier.golpeAlCambiar(valor: Any?, tamano: Float = 1.4f): Modifier {
    if (!animado) return this
    val escala = remember { Animatable(1f) }
    val primero = remember { valor }
    var cambiado by remember { mutableStateOf(false) }
    LaunchedEffect(valor) {
        if (valor != primero) cambiado = true
        if (cambiado) {
            escala.snapTo(tamano)
            escala.animateTo(1f, rebote())
        }
    }
    return graphicsLayer { scaleX = escala.value; scaleY = escala.value }
}

/** Tiembla de lado a lado una vez, como quien dice que no. */
@Composable
fun Modifier.temblor(): Modifier {
    if (!animado) return this
    val avance = remember { Animatable(0f) }
    LaunchedEffect(Unit) { avance.animateTo(1f, tween(700, easing = LinearEasing)) }
    return graphicsLayer { translationX = sin(avance.value * 25f) * (1 - avance.value) * 18.dp.toPx() }
}

private class Papelillo(azar: Random, val color: Color) {
    val x = azar.nextFloat()
    val salida = azar.nextFloat() * 0.35f
    val velocidad = 1.1f + azar.nextFloat() * 0.9f
    val deriva = azar.nextFloat() * 0.3f - 0.15f
    val giro = azar.nextFloat() * 1400 - 700
    val ancho = 5 + azar.nextFloat() * 6
}

/** Lluvia de confeti sobre toda la pantalla. No impide pulsar lo que hay debajo. */
@Composable
fun Confeti(cantidad: Int = 90, milisegundos: Int = 3500) {
    if (!animado) return
    val colores = estilo.bolas + estilo.aviso
    val papelillos = remember { List(cantidad) { Papelillo(Random, colores.random()) } }
    val tiempo = remember { Animatable(0f) }
    LaunchedEffect(Unit) { tiempo.animateTo(1f, tween(milisegundos, easing = LinearEasing)) }
    if (tiempo.value == 1f) return
    Canvas(Modifier.fillMaxSize()) {
        val t = tiempo.value
        papelillos.forEach { p ->
            if (t <= p.salida) return@forEach // Aún no le toca caer.
            val avance = (t - p.salida) / (1 - p.salida)
            val centro = Offset((p.x + p.deriva * avance) * size.width, (avance * p.velocidad - 0.05f) * size.height)
            val lado = p.ancho.dp.toPx()
            rotate(p.giro * avance, centro) {
                drawRect(p.color, centro - Offset(lado / 2, lado / 4), Size(lado, lado / 2), alpha = if (t > 0.8f) (1 - t) * 5 else 1f)
            }
        }
    }
}

/** Círculo con un visto o una cruz que se dibuja sola. */
@Composable
fun Sello(correcto: Boolean, tamano: Dp) {
    val fondo = if (correcto) estilo.bien else estilo.mal
    val trazo = estilo.sobreResultado
    val conMovimiento = animado
    val avance = remember { Animatable(if (conMovimiento) 0f else 1f) }
    LaunchedEffect(Unit) { avance.animateTo(1f, tween(450, delayMillis = 150)) }
    Canvas(Modifier.alAparecer(desde = 1.8f).size(tamano)) {
        drawCircle(fondo)
        fun punto(x: Float, y: Float) = Offset(x * size.width, y * size.height)
        // Dos rayas, una detrás de otra.
        fun raya(de: Offset, a: Offset, parte: Float) {
            if (parte > 0) drawLine(trazo, de, de + (a - de) * parte.coerceAtMost(1f), size.width * 0.1f, StrokeCap.Round)
        }
        val primera = avance.value * 2
        val segunda = avance.value * 2 - 1
        if (correcto) {
            raya(punto(0.28f, 0.52f), punto(0.44f, 0.68f), primera)
            raya(punto(0.44f, 0.68f), punto(0.73f, 0.35f), segunda)
        } else {
            raya(punto(0.32f, 0.32f), punto(0.68f, 0.68f), primera)
            raya(punto(0.68f, 0.32f), punto(0.32f, 0.68f), segunda)
        }
    }
}
