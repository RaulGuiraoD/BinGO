package bingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.Carton

/** Todos los números: llenos los que han salido y vacíos los que faltan. */
@Composable
fun Tablero(bolas: List<Int>, maximo: Int) {
    val salidas = bolas.toSet()
    Panel("Han salido ${bolas.size} de $maximo") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..maximo).chunked(10).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    fila.forEach { CasillaTablero(it, it in salidas, it == bolas.lastOrNull(), Modifier.weight(1f)) }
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
        modifier.aspectRatio(1f)
            .background(if (salida) color else estilo.panel, CircleShape)
            .border(if (ultima) 3.dp else 1.dp, if (ultima) estilo.aviso else if (salida) color else estilo.hueco, CircleShape)
            .clearAndSetSemantics { contentDescription = "$numero, ${if (salida) "ha salido" else "no ha salido"}" },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "$numero", fontSize = 13.sp,
            color = if (salida) estilo.sobrePrincipal else estilo.textoSuave,
            fontWeight = if (salida) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

/** Cartón de la app. Con [alMarcar] los números se tachan tocándolos. */
@Composable
fun VistaCarton(carton: Carton, marcas: Set<Int> = emptySet(), alMarcar: ((Int) -> Unit)? = null) {
    val forma = RoundedCornerShape(6.dp)
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        carton.filas.forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                fila.forEach { numero ->
                    val marcada = numero != null && numero in marcas
                    val casilla = Modifier.weight(1f).height(48.dp).clip(forma)
                        .background(if (marcada) estilo.principal else if (numero == null) estilo.hueco else estilo.panel)
                        .border(1.dp, if (numero == null) estilo.hueco else estilo.textoSuave, forma)
                    Box(
                        if (numero != null && alMarcar != null) casilla.toggleable(marcada, role = Role.Checkbox) { alMarcar(numero) } else casilla,
                        contentAlignment = Alignment.Center,
                    ) {
                        if (numero != null) {
                            Text("$numero", color = if (marcada) estilo.sobrePrincipal else estilo.texto, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
