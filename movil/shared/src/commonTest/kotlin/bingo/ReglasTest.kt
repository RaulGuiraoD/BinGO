package bingo

import bingo.datos.*
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReglasTest {
    @Test
    fun salenTodosLosNumerosSinRepetirse() {
        for (maximo in listOf(90, 99)) {
            val bolas = mutableListOf<Int>()
            while (true) bolas += siguienteBola(bolas, maximo, Random(1)) ?: break
            assertEquals((1..maximo).toList(), bolas.sorted())
            assertNull(siguienteBola(bolas, maximo, Random(1)))
        }
    }

    @Test
    fun elCodigoSeLimpiaAntesDeUsarse() {
        assertEquals("ABC234", limpiarCodigo(" abc-234 "))
        assertEquals("ABCDEF", limpiarCodigo("../abc/def?x=1"))
        assertEquals("", limpiarCodigo("0O1IL"))
        repeat(200) { crearCodigo(Random(it)).let { codigo -> assertEquals(codigo, limpiarCodigo(codigo)) } }
    }

    @Test
    fun elNombreSeLimpia() {
        assertEquals("Ana María", limpiarNombre("  Ana   María "))
        assertEquals("", limpiarNombre("   "))
        assertEquals(20, limpiarNombre("a".repeat(50)).length)
    }

    @Test
    fun noPuedeHaberDosNombresIguales() {
        val sala = salaDePrueba(Jugador("a", "Ana", 1))
        assertTrue(nombreRepetido(sala, "ana", "b"))
        assertFalse(nombreRepetido(sala, "Ana", "a"))
        assertFalse(nombreRepetido(sala, "Luis", "b"))
    }

    @Test
    fun compruebaLosCantes() {
        val papel = Jugador("a", "Ana", 1)
        val app = Jugador("b", "Luis", 2, carton = 7)
        val fila = crearCarton(7, 99).filas[0].filterNotNull()
        val sala = salaDePrueba(papel, app)
        assertEquals("Cartón de papel: compruébalo tú", comprobarCante(sala, papel, Cante.LINEA))
        assertEquals("Cartón 7: le faltan 5 números", comprobarCante(sala, app, Cante.LINEA))
        assertEquals("Cartón 7: le falta 1 número", comprobarCante(sala.copy(bolas = fila.drop(1)), app, Cante.LINEA))
        assertEquals("Cartón 7: correcto", comprobarCante(sala.copy(bolas = fila), app, Cante.LINEA))
        assertEquals("Cartón 7: le faltan 10 números", comprobarCante(sala.copy(bolas = fila), app, Cante.BINGO))
    }

    private fun salaDePrueba(vararg jugadores: Jugador) =
        Sala("ABCDEF", "a", 99, 1, Estado.JUGANDO, jugadores.toList())
}
