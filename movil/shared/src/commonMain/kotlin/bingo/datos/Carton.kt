package bingo.datos

import kotlin.random.Random

const val ULTIMO_CARTON = 9999
private const val FILAS = 3
private const val POR_FILA = 5

/** Cartón de tres filas. Cada columna es una decena y null es un hueco. */
data class Carton(val numero: Int, val filas: List<List<Int?>>) {
    /** La fila a la que menos le falta: es la que se comprueba al cantar línea. */
    fun mejorFila(bolas: Collection<Int>): List<Int> =
        filas.map { it.filterNotNull() }.minBy { fila -> fila.count { it !in bolas } }

    fun faltanParaLinea(bolas: Collection<Int>): Int = mejorFila(bolas).count { it !in bolas }
    fun faltanParaBingo(bolas: Collection<Int>): Int = filas.flatten().count { it != null && it !in bolas }
}

/**
 * Crea el cartón [numero]. Con el mismo número y máximo sale siempre igual, así que basta con compartir el número.
 * Del 1 al 90 tiene 9 columnas (la última va del 80 al 90) y del 1 al 99 tiene 10.
 */
fun crearCarton(numero: Int, maximo: Int): Carton {
    val azar = Random(numero * 100 + maximo)
    val columnas = if (maximo == 90) 9 else 10

    // Una casilla por columna y el resto repartidas, sin pasar de tres.
    val cantidades = IntArray(columnas) { 1 }
    repeat(FILAS * POR_FILA - columnas) {
        cantidades[cantidades.indices.filter { cantidades[it] < FILAS }.random(azar)]++
    }

    // Las columnas más llenas se colocan primero, en las filas con más sitio: así todas acaban con cinco números.
    val filas = List(FILAS) { arrayOfNulls<Int>(columnas) }
    val libres = IntArray(FILAS) { POR_FILA }
    cantidades.indices.shuffled(azar).sortedByDescending { cantidades[it] }.forEach { columna ->
        val elegidas = (0 until FILAS).shuffled(azar).sortedByDescending { libres[it] }.take(cantidades[columna]).sorted()
        val desde = maxOf(1, columna * 10)
        val hasta = if (columna == columnas - 1) maximo else columna * 10 + 9
        val numeros = (desde..hasta).shuffled(azar).take(elegidas.size).sorted()
        elegidas.forEachIndexed { i, fila ->
            filas[fila][columna] = numeros[i]
            libres[fila]--
        }
    }
    return Carton(numero, filas.map { it.toList() })
}
