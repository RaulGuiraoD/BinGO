package bingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Cada estilo se enseña con sus propios colores y se aplica al tocarlo. */
@Composable
fun SelectorEstilo(actual: Estilo, animaciones: Boolean, cambiar: (String, Boolean) -> Unit, cerrar: () -> Unit) = AlertDialog(
    onDismissRequest = cerrar,
    title = { Text("Estilo", fontWeight = FontWeight.Bold) },
    text = {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            estilos.forEach { opcion ->
                val forma = RoundedCornerShape(opcion.radio)
                val elegido = opcion.id == actual.id
                CompositionLocalProvider(LocalEstilo provides opcion) {
                    Row(
                        Modifier.fillMaxWidth()
                            .border(if (elegido) 4.dp else 1.dp, if (elegido) opcion.principal else opcion.sobreFondoSuave, forma)
                            .clip(forma).background(Brush.horizontalGradient(listOf(opcion.fondo, opcion.fondoAbajo)))
                            .selectable(elegido, role = Role.RadioButton) { cambiar(opcion.id, animaciones) }
                            .padding(16.dp, 10.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(opcion.nombre, color = opcion.sobreFondo, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            if (elegido) Text("En uso", color = opcion.sobreFondoSuave, fontSize = 14.sp)
                        }
                        listOf(7, 15, 22).forEach { Bola(it, 36.dp) }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().clip(esquinas).toggleable(animaciones, role = Role.Switch) { cambiar(actual.id, it) }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Animaciones", Modifier.weight(1f), color = estilo.texto, fontWeight = FontWeight.SemiBold)
                Switch(animaciones, null)
            }
        }
    },
    confirmButton = { TextButton(cerrar) { Text("Listo") } },
)
