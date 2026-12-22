package bingo.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Fondo de toda la app con el dibujo del estilo elegido. */
@Composable
fun Fondo(contenido: @Composable BoxScope.() -> Unit) {
    val actual = estilo
    val seMueve = animado && actual.decorado in listOf(Decorado.NIEVE, Decorado.BOMBILLAS, Decorado.REJILLA)
    // Una vuelta completa cada 24 segundos. Solo se lee al dibujar, así que no rehace las pantallas.
    val vuelta: State<Float> = if (seMueve) {
        rememberInfiniteTransition().animateFloat(0f, 1f, infiniteRepeatable(tween(24_000, easing = LinearEasing)))
    } else {
        remember { mutableFloatStateOf(0.3f) }
    }
    val copos = remember { List(45) { Copo(Random) } }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(actual.fondo, actual.fondoAbajo))).drawBehind {
            when (actual.decorado) {
                Decorado.NINGUNO -> Unit
                Decorado.NIEVE -> nieve(copos, vuelta.value)
                Decorado.BOMBILLAS -> bombillas(actual.bolas + actual.aviso, vuelta.value)
                Decorado.REJILLA -> rejilla(actual.bolas[1], vuelta.value)
                Decorado.PUNTOS -> puntos(actual.sobreFondo)
            }
        },
        content = contenido,
    )
}

private class Copo(azar: Random) {
    val x = azar.nextFloat()
    val y = azar.nextFloat()
    val radio = 1.5f + azar.nextFloat() * 2.5f
    // Vueltas enteras, para que no se note el salto al volver a empezar.
    val caidas = azar.nextInt(1, 4)
    val vaiven = azar.nextInt(2, 5)
}

private fun DrawScope.nieve(copos: List<Copo>, vuelta: Float) = copos.forEach {
    val x = it.x + 0.02f * sin(vuelta * it.vaiven * 2 * PI.toFloat())
    val y = (it.y + vuelta * it.caidas) % 1f
    drawCircle(Color.White, it.radio.dp.toPx(), Offset(x * size.width, y * size.height), alpha = 0.55f)
}

/** Guirnaldas de verbena. Las bombillas suben y bajan de brillo despacio, sin destellos. */
private fun DrawScope.bombillas(colores: List<Color>, vuelta: Float) {
    val separacion = 210.dp.toPx()
    val porTira = 9
    var alto = 70.dp.toPx()
    var tira = 0
    while (alto < size.height + separacion) {
        fun punto(i: Int): Offset {
            val x = i / (porTira - 1f)
            return Offset(x * size.width, alto + sin(x * PI.toFloat()) * 46.dp.toPx())
        }
        for (i in 0 until porTira - 1) drawLine(Color.White, punto(i), punto(i + 1), 1.dp.toPx(), alpha = 0.2f)
        for (i in 0 until porTira) {
            val brillo = 0.55f + 0.35f * sin((vuelta * 8 + i * 0.37f + tira * 0.2f) * 2 * PI.toFloat())
            val color = colores[(i + tira) % colores.size]
            drawCircle(color, 11.dp.toPx(), punto(i), alpha = brillo * 0.25f)
            drawCircle(color, 5.dp.toPx(), punto(i), alpha = brillo)
        }
        alto += separacion
        tira++
    }
}

private fun DrawScope.rejilla(color: Color, vuelta: Float) {
    val paso = 44.dp.toPx()
    var x = 0f
    while (x < size.width) {
        drawLine(color, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx(), alpha = 0.13f)
        x += paso
    }
    var y = (vuelta * 12 % 1f) * paso
    while (y < size.height) {
        drawLine(color, Offset(0f, y), Offset(size.width, y), 1.dp.toPx(), alpha = 0.13f)
        y += paso
    }
}

private fun DrawScope.puntos(color: Color) {
    val paso = 22.dp.toPx()
    var y = paso / 2
    while (y < size.height) {
        var x = paso / 2
        while (x < size.width) {
            drawCircle(color, 1.dp.toPx(), Offset(x, y), alpha = 0.16f)
            x += paso
        }
        y += paso
    }
}
