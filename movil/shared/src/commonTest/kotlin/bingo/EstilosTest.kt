package bingo

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import bingo.ui.estiloDe
import bingo.ui.estilos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EstilosTest {
    /** Si un estilo nuevo se lee mal, falla aquí. 4,5 es el mínimo recomendado para textos. */
    @Test
    fun todosLosTextosSeLeenBien() {
        for (e in estilos) {
            val parejas = listOf(
                "fondo" to (e.sobreFondo to e.fondo), "fondo abajo" to (e.sobreFondo to e.fondoAbajo),
                "suave" to (e.sobreFondoSuave to e.fondo), "suave abajo" to (e.sobreFondoSuave to e.fondoAbajo),
                "título" to (e.titulo to e.fondo), "panel" to (e.texto to e.panel), "panel suave" to (e.textoSuave to e.panel),
                "opción elegida" to (e.textoSuave to e.hueco), "botón" to (e.sobrePrincipal to e.principal),
                "texto de botón" to (e.principal to e.panel), "aviso" to (e.sobreAviso to e.aviso),
                "bien" to (e.sobreResultado to e.bien), "mal" to (e.sobreResultado to e.mal), "bola" to (e.textoBola to e.caraBola),
            ) + e.bolas.mapIndexed { i, color -> "tablero $i" to (e.sobreBola to color) }
            for ((nombre, par) in parejas) {
                val contraste = contraste(par.first, par.second)
                assertTrue(contraste >= 4.5f, "${e.nombre}, $nombre: $contraste")
            }
        }
    }

    @Test
    fun cadaEstiloSeEncuentraPorSuNombre() {
        assertEquals(estilos.size, estilos.map { it.id }.toSet().size)
        estilos.forEach { assertEquals(it, estiloDe(it.id)) }
        assertEquals("clasico", estiloDe("no existe").id)
    }

    private fun contraste(a: Color, b: Color): Float {
        val (clara, oscura) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (clara + 0.05f) / (oscura + 0.05f)
    }
}
