package bingo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.Ganador
import bingo.datos.Sala
import bingo.datos.crearCarton
import bingo.red.EstadoMesa

/** Quién ha ganado y con qué cartón. */
@Composable
fun PantallaFinal(estado: EstadoMesa, sala: Sala, otraPartida: () -> Unit) = Box(Modifier.fillMaxSize()) {
    Pantalla {
        // Las letras entran una a una, cada una en su bola.
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp).clearAndSetSemantics { contentDescription = "¡Bingo!" },
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            "BINGO".forEachIndexed { i, letra -> Bola(i * 10 + 1, 62.dp, Modifier.alAparecer(i * 130, desde = 3f), "$letra") }
        }
        sala.bingo.forEachIndexed { i, ganador -> TarjetaGanador(ganador, sala, 800 + i * 300) }
        if (sala.linea != null) {
            Text("Línea de ${sala.linea}", Modifier.fillMaxWidth(), color = estilo.sobreFondo, fontSize = 18.sp, textAlign = TextAlign.Center)
        }
        if (estado.soyAnfitrion) BotonPrincipal("Jugar otra vez", !estado.ocupado, alPulsar = otraPartida)
        else Text("El anfitrión puede empezar otra partida.", Modifier.fillMaxWidth(), color = estilo.sobreFondo, textAlign = TextAlign.Center)
        Tablero(sala.bolas, sala.maximo)
    }
    Confeti(cantidad = 160, milisegundos = 6000)
}

@Composable
private fun TarjetaGanador(ganador: Ganador, sala: Sala, retraso: Int) = Box(Modifier.alAparecer(retraso)) {
    Panel {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Sello(true, 64.dp)
            Text(ganador.nombre, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("Cartón ${ganador.carton}", color = estilo.textoSuave, fontSize = 18.sp)
        }
        // Si ganó con un cartón de la app, se enseña.
        sala.jugador(ganador.id)?.carton?.let { numero ->
            val carton = remember(numero, sala.maximo) { crearCarton(numero, sala.maximo) }
            VistaCarton(carton, comprobado = carton.filas.flatten().filterNotNull().associateWith { it in sala.bolas })
        }
    }
}
