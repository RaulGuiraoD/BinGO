package bingo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.LARGO_CODIGO
import bingo.datos.LARGO_NOMBRE
import bingo.datos.limpiarCodigo

/** Poner el nombre y crear una sala o entrar en una. */
@Composable
fun PantallaInicio(nombreGuardado: String, ocupado: Boolean, crear: (String, Int) -> Unit, unirse: (String, String) -> Unit) = Pantalla {
    var nombre by rememberSaveable { mutableStateOf(nombreGuardado) }
    var codigo by rememberSaveable { mutableStateOf("") }
    var maximo by rememberSaveable { mutableStateOf(99) }
    val listo = !ocupado && nombre.isNotBlank()

    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7, 22, 38, 90).forEach { Bola(it, 52.dp) }
        }
        Text("BinGO", color = estilo.sobreFondo, fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Text("El bingo de la familia", color = estilo.sobreFondoSuave, textAlign = TextAlign.Center)
    }

    Panel { CampoTexto(nombre, "Tu nombre") { nombre = it.take(LARGO_NOMBRE) } }

    Panel("Unirme a una sala") {
        CampoTexto(codigo, "Código de la sala") { codigo = limpiarCodigo(it) }
        BotonPrincipal("Unirme", listo && codigo.length == LARGO_CODIGO) { unirse(codigo, nombre) }
    }

    Panel("Crear una sala") {
        Text("Serás el anfitrión: tú sacas los números.", color = estilo.textoSuave)
        Column {
            Opcion("Del 1 al 99", null, maximo == 99) { maximo = 99 }
            Opcion("Del 1 al 90", "Para cartones del bingo clásico", maximo == 90) { maximo = 90 }
        }
        BotonPrincipal("Crear sala", listo) { crear(nombre, maximo) }
    }
}
