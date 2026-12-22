package bingo.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bingo.datos.Sala
import bingo.red.EstadoMesa

/** Quién ha ganado y con qué cartón. */
@Composable
fun PantallaFinal(estado: EstadoMesa, sala: Sala, otraPartida: () -> Unit) = Pantalla {
    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("¡Bingo!", color = estilo.aviso, fontSize = 56.sp, fontWeight = FontWeight.Bold)
        sala.bingo.forEach { ganador ->
            Text(ganador.nombre, color = estilo.sobreFondo, fontSize = 32.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("Cartón ${ganador.carton}", color = estilo.sobreFondoSuave, fontSize = 18.sp)
        }
        if (sala.linea != null) Text("Línea de ${sala.linea}", Modifier.padding(top = 12.dp), color = estilo.sobreFondo, fontSize = 18.sp)
    }
    if (estado.soyAnfitrion) BotonPrincipal("Jugar otra vez", !estado.ocupado, alPulsar = otraPartida)
    else Text("El anfitrión puede empezar otra partida.", Modifier.fillMaxWidth(), color = estilo.sobreFondo, textAlign = TextAlign.Center)
    Tablero(sala.bolas, sala.maximo)
}
