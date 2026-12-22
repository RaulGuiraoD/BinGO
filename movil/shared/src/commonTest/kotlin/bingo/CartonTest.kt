package bingo

import bingo.datos.crearCarton
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class CartonTest {
    @Test
    fun todosLosCartonesEstanBienHechos() {
        for (maximo in listOf(90, 99)) for (numero in 1..9999) {
            val carton = crearCarton(numero, maximo)
            val numeros = carton.filas.flatten().filterNotNull()
            assertEquals(3, carton.filas.size)
            carton.filas.forEach { fila -> assertEquals(5, fila.count { it != null }, "Fila del cartón $numero") }
            assertEquals(15, numeros.toSet().size)
            assertTrue(numeros.all { it in 1..maximo })
            for (columna in carton.filas[0].indices) {
                val enColumna = carton.filas.mapNotNull { it[columna] }
                assertTrue(enColumna.isNotEmpty() && enColumna == enColumna.sorted())
                assertTrue(enColumna.all { it / 10 == columna || (maximo == 90 && it == 90 && columna == 8) })
            }
        }
    }

    @Test
    fun elMismoNumeroDaSiempreElMismoCarton() {
        assertEquals(crearCarton(1234, 99), crearCarton(1234, 99))
        assertNotEquals(crearCarton(1234, 99).filas, crearCarton(1235, 99).filas)
        // Android y la web deben crear el mismo cartón. Si esto falla, los cartones ya elegidos cambiarían.
        assertEquals(FIJO, crearCarton(1, 99).filas.map { it.filterNotNull() })
    }

    @Test
    fun cuentaLoQueFalta() {
        val carton = crearCarton(7, 90)
        val primera = carton.filas[0].filterNotNull()
        assertEquals(5, carton.faltanParaLinea(emptyList()))
        assertEquals(1, carton.faltanParaLinea(primera.drop(1)))
        assertEquals(0, carton.faltanParaLinea(primera))
        assertEquals(10, carton.faltanParaBingo(primera))
        assertEquals(0, carton.faltanParaBingo(carton.filas.flatten().filterNotNull()))
    }

    private companion object {
        val FIJO = listOf(
            listOf(12, 23, 30, 50, 98),
            listOf(25, 40, 54, 72, 87),
            listOf(1, 36, 43, 57, 65),
        )
    }
}
