package bingo.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.Carton

/**
 * Todos los números: llenos los que han salido y vacíos los que faltan.
 * [enCamino] es la bola que va volando hacia su hueco y [alColocar] dice dónde está ese hueco.
 */
@Composable
fun Tablero(bolas: List<Int>, maximo: Int, enCamino: Int? = null, alColocar: (LayoutCoordinates) -> Unit = {}) {
    val salidas = bolas.toSet()
    Panel("Han salido ${bolas.size} de $maximo") {
        val parte by animateFloatAsState(bolas.size / maximo.toFloat())
        Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(estilo.hueco)) {
            Box(Modifier.fillMaxWidth(parte).fillMaxHeight().background(estilo.principal, CircleShape))
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..maximo).chunked(10).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    fila.forEach { numero ->
                        val sitio = if (numero == enCamino) Modifier.onGloballyPositioned(alColocar) else Modifier
                        CasillaTablero(numero, numero in salidas, numero == bolas.lastOrNull(), sitio.weight(1f))
                    }
                    if (fila.size < 10) Spacer(Modifier.weight((10 - fila.size).toFloat()))
                }
            }
        }
    }
}

@Composable
private fun CasillaTablero(numero: Int, salida: Boolean, ultima: Boolean, modifier: Modifier) {
    val color = estilo.bola(numero)
    Box(
        modifier.golpeAlCambiar(salida, 1.9f).aspectRatio(1f)
            .background(if (salida) color else estilo.panel, CircleShape)
            .border(if (ultima) 3.dp else 1.dp, if (ultima) estilo.aviso else if (salida) color else estilo.hueco, CircleShape)
            .clearAndSetSemantics { contentDescription = "$numero, ${if (salida) "ha salido" else "no ha salido"}" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "$numero", fontSize = 13.sp,
            color = if (salida) estilo.sobreBola else estilo.textoSuave,
            fontWeight = if (salida) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

/**
 * Cartón de la app. Con [alMarcar] los números se tachan tocándolos.
 * Con [comprobado] se enseña qué números han salido (true) y cuáles no (false); el resto se atenúa.
 */
@Composable
fun VistaCarton(
    carton: Carton,
    marcas: Set<Int> = emptySet(),
    comprobado: Map<Int, Boolean>? = null,
    alMarcar: ((Int) -> Unit)? = null,
) {
    val vibracion = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        carton.filas.forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                fila.forEach { numero ->
                    if (numero == null) {
                        Box(Modifier.weight(1f).height(48.dp).background(estilo.hueco, RoundedCornerShape(6.dp)))
                    } else {
                        CasillaCarton(
                            numero, numero in marcas, comprobado?.get(numero),
                            Modifier.weight(1f).alpha(if (comprobado == null || numero in comprobado) 1f else 0.4f),
                            alMarcar?.let {
                                {
                                    vibracion.performHapticFeedback(HapticFeedbackType.LongPress)
                                    it(numero)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CasillaCarton(numero: Int, marcada: Boolean, acierto: Boolean?, modifier: Modifier, alMarcar: (() -> Unit)?) {
    val forma = RoundedCornerShape(6.dp)
    val fondo by animateColorAsState(
        when {
            acierto == true -> estilo.bien
            acierto == false -> estilo.mal
            marcada -> estilo.principal
            else -> estilo.panel
        },
    )
    val color by animateColorAsState(
        if (acierto != null) estilo.sobreResultado else if (marcada) estilo.sobrePrincipal else estilo.texto,
    )
    val casilla = modifier.golpeAlCambiar(marcada to acierto).height(48.dp).clip(forma).background(fondo).border(1.dp, estilo.textoSuave, forma)
    Box(
        if (alMarcar != null) casilla.toggleable(marcada, role = Role.Checkbox) { alMarcar() } else casilla,
        contentAlignment = Alignment.Center,
    ) { Text("$numero", color = color, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}
