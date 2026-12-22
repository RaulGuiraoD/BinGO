package bingo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.LARGO_CODIGO
import bingo.datos.LARGO_NOMBRE
import bingo.datos.limpiarCodigo
import kotlinx.coroutines.launch

/** Poner el nombre y crear una sala o entrar en una. */
@Composable
fun PantallaInicio(nombreGuardado: String, ocupado: Boolean, crear: (String, Int) -> Unit, unirse: (String, String) -> Unit) = Pantalla {
    var nombre by rememberSaveable { mutableStateOf(nombreGuardado) }
    var codigo by rememberSaveable { mutableStateOf("") }
    var maximo by rememberSaveable { mutableStateOf(99) }
    val listo = !ocupado && nombre.isNotBlank()

    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7, 22, 38, 90).forEachIndexed { i, numero -> BolaJuguete(numero, i) }
        }
        Text("BinGO", color = estilo.titulo, fontSize = 48.sp, fontWeight = FontWeight.Bold)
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

/** Bola de adorno: al tocarla salta y sale otro número. */
@Composable
private fun BolaJuguete(inicial: Int, puesto: Int) {
    var numero by rememberSaveable { mutableStateOf(inicial) }
    val salto = remember { Animatable(0f) }
    val giro = remember { Animatable(0f) }
    val alcance = rememberCoroutineScope()
    val conMovimiento = animado
    Bola(
        numero, 52.dp,
        Modifier.alAparecer(puesto * 90, desde = 0f).graphicsLayer {
            translationY = -salto.value * 28.dp.toPx()
            rotationZ = giro.value
        }.pointerInput(conMovimiento) {
            detectTapGestures {
                numero = (1..99).random()
                if (conMovimiento) alcance.launch {
                    launch {
                        giro.snapTo(0f)
                        giro.animateTo(360f, tween(500))
                    }
                    salto.animateTo(1f, tween(150))
                    salto.animateTo(0f, rebote())
                }
            }
        },
    )
}
