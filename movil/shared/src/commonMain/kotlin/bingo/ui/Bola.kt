package bingo.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

val TAMANO_BOLA = 168.dp

/** Bola con volumen. El color depende de la decena. [texto] cambia el número por una letra. */
@Composable
fun Bola(numero: Int, tamano: Dp, modifier: Modifier = Modifier, texto: String = "$numero") {
    val color = estilo.bola(numero)
    val cara = estilo.caraBola
    Box(
        modifier.size(tamano).drawBehind {
            val r = size.minDimension / 2
            drawCircle(
                Brush.radialGradient(
                    0f to lerp(color, Color.White, 0.45f), 0.55f to color, 1f to lerp(color, Color.Black, 0.35f),
                    center = Offset(r * 0.65f, r * 0.55f), radius = r * 1.7f,
                ),
            )
            drawCircle(cara, r * 0.68f)
            drawCircle(Color.White, r * 0.1f, Offset(r * 0.52f, r * 0.42f), alpha = 0.7f)
        },
        contentAlignment = Alignment.Center,
    ) {
        // El número va en proporción a la bola, sin depender del tamaño de letra del móvil.
        val letra = with(LocalDensity.current) { (tamano * 0.38f).toSp() }
        Text(texto, color = estilo.textoBola, fontSize = letra, lineHeight = letra, fontWeight = FontWeight.Bold)
    }
}

/** El último número y los cuatro anteriores. [sitio] coloca la bola grande, de donde sale volando hacia el tablero. */
@Composable
fun UltimasBolas(bolas: List<Int>, sitio: Modifier) {
    // Las que ya estaban al entrar en la pantalla no se animan.
    val alEntrar = remember { bolas.size }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val ultima = bolas.lastOrNull()
        Box(
            Modifier.height(TAMANO_BOLA).clearAndSetSemantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = if (ultima == null) "Aún no ha salido ningún número" else "Ha salido el $ultima"
            },
            contentAlignment = Alignment.Center,
        ) {
            if (ultima == null) Text("Esperando el primer número", color = estilo.sobreFondoSuave, fontSize = 18.sp)
            else key(ultima) { BolaQueCae(ultima, animado && bolas.size > alEntrar, sitio) }
        }
        Row(Modifier.height(44.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            bolas.dropLast(1).takeLast(4).reversed().forEach { key(it) { Bola(it, 44.dp, Modifier.alAparecer(desde = 1.6f)) } }
        }
    }
}

/** Cae rodando desde arriba, rebota y suelta una onda de su color. */
@Composable
private fun BolaQueCae(numero: Int, cae: Boolean, sitio: Modifier) {
    val altura = remember { Animatable(if (cae) 1f else 0f) }
    val giro = remember { Animatable(if (cae) -540f else 0f) }
    val onda = remember { Animatable(if (cae) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (!cae) return@LaunchedEffect
        launch { altura.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 140f)) }
        launch { giro.animateTo(0f, tween(850, easing = FastOutSlowInEasing)) }
        onda.animateTo(1f, tween(900, delayMillis = 300, easing = LinearOutSlowInEasing))
    }
    val color = estilo.bola(numero)
    Box(
        sitio.size(TAMANO_BOLA).drawBehind {
            if (onda.value > 0 && onda.value < 1) {
                drawCircle(color, size.minDimension / 2 * (1 + onda.value * 0.7f), alpha = 1 - onda.value, style = Stroke(6.dp.toPx()))
            }
        },
    ) {
        Bola(numero, TAMANO_BOLA, Modifier.graphicsLayer {
            translationY = -altura.value * 420.dp.toPx()
            rotationZ = giro.value
        })
    }
}
