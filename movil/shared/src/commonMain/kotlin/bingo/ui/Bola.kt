package bingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Bola con su número. El color depende de la decena. */
@Composable
fun Bola(numero: Int, tamano: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(tamano).background(estilo.panel, CircleShape).border(tamano / 9, estilo.bola(numero), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text("$numero", color = estilo.texto, fontSize = (tamano.value * 0.42f).sp, fontWeight = FontWeight.Bold)
    }
}

/** El último número y los cuatro anteriores. Aquí irá la animación cuando salga uno nuevo. */
@Composable
fun UltimasBolas(bolas: List<Int>) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val ultima = bolas.lastOrNull()
        Box(
            Modifier.height(168.dp).clearAndSetSemantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = if (ultima == null) "Aún no ha salido ningún número" else "Ha salido el $ultima"
            },
            contentAlignment = Alignment.Center,
        ) {
            if (ultima == null) Text("Esperando el primer número", color = estilo.sobreFondoSuave, fontSize = 18.sp)
            else Bola(ultima, 168.dp)
        }
        Row(Modifier.height(44.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            bolas.dropLast(1).takeLast(4).reversed().forEach { Bola(it, 44.dp) }
        }
    }
}
