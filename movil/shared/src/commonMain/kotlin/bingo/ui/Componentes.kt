package bingo.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Columna centrada y con desplazamiento que usan todas las pantallas. */
@Composable
fun Pantalla(desplazamiento: ScrollState = rememberScrollState(), contenido: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().verticalScroll(desplazamiento), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = contenido,
        )
    }
}

@Composable
fun Panel(titulo: String? = null, contenido: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = esquinas, color = estilo.panel, contentColor = estilo.texto) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (titulo != null) Text(titulo, Modifier.semantics { heading() }, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            contenido()
        }
    }
}

@Composable
fun BotonPrincipal(texto: String, activo: Boolean = true, modifier: Modifier = Modifier, alPulsar: () -> Unit) {
    val toque = remember { MutableInteractionSource() }
    val pulsado by toque.collectIsPressedAsState()
    val escala by animateFloatAsState(if (pulsado && animado) 0.94f else 1f, spring(dampingRatio = 0.4f, stiffness = 600f))
    Button(
        alPulsar, modifier.fillMaxWidth().heightIn(min = 56.dp).graphicsLayer { scaleX = escala; scaleY = escala },
        enabled = activo, shape = esquinas, interactionSource = toque,
        // Sobre el fondo de la sala, el gris de Material casi no se ve.
        colors = ButtonDefaults.buttonColors(disabledContainerColor = estilo.hueco, disabledContentColor = estilo.textoSuave),
    ) {
        Text(texto, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** Botón secundario. [sobreFondo] si no está dentro de un panel. */
@Composable
fun BotonSecundario(texto: String, modifier: Modifier = Modifier, activo: Boolean = true, sobreFondo: Boolean = false, alPulsar: () -> Unit) {
    val color = if (sobreFondo) estilo.sobreFondo else estilo.texto
    OutlinedButton(
        alPulsar, modifier.heightIn(min = 48.dp), enabled = activo, shape = esquinas,
        border = BorderStroke(1.5.dp, color.copy(alpha = if (activo) 0.6f else 0.2f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color, disabledContentColor = color.copy(alpha = 0.4f)),
    ) { Text(texto, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center) }
}

@Composable
fun CampoTexto(valor: String, etiqueta: String, modifier: Modifier = Modifier, alCambiar: (String) -> Unit) {
    OutlinedTextField(valor, alCambiar, modifier.fillMaxWidth(), label = { Text(etiqueta) }, singleLine = true, shape = esquinas)
}

/** Fila que se elige tocándola entera. [varias] cambia el círculo por una casilla. */
@Composable
fun Opcion(texto: String, detalle: String?, elegida: Boolean, varias: Boolean = false, alElegir: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(esquinas)
            .background(if (elegida) estilo.hueco else estilo.panel)
            .selectable(elegida, role = if (varias) Role.Checkbox else Role.RadioButton, onClick = alElegir)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (varias) Checkbox(elegida, null) else RadioButton(elegida, null)
        Column {
            Text(texto, fontWeight = FontWeight.SemiBold)
            if (detalle != null) Text(detalle, color = estilo.textoSuave, fontSize = 14.sp)
        }
    }
}

/** Pregunta antes de algo que no tiene vuelta atrás. */
@Composable
fun Confirmacion(titulo: String, texto: String, boton: String, alAceptar: () -> Unit, alCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text(titulo, fontWeight = FontWeight.Bold) },
        text = { Text(texto) },
        confirmButton = { TextButton({ alCerrar(); alAceptar() }) { Text(boton) } },
        dismissButton = { TextButton(alCerrar) { Text("Cancelar") } },
    )
}
