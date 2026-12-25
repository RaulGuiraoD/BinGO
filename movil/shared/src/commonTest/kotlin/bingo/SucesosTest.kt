package bingo

import bingo.datos.*
import kotlin.test.Test
import kotlin.test.assertEquals

class SucesosTest {
    private val ana = Jugador("a", "Ana", 1)
    private val luis = Jugador("b", "Luis", 2)
    private val sala = Sala("ABCDEF", "a", 99, 1, Estado.JUGANDO, listOf(ana, luis))

    @Test
    fun alguienCanta() {
        val cantada = sala.copy(cantes = mapOf("b" to Cante.LINEA))
        assertEquals(listOf(Suceso.Canta("Luis", Cante.LINEA)), sucesos(sala, cantada))
        assertEquals(emptyList(), sucesos(cantada, cantada.copy(bolas = listOf(5))))
        // Pasa de cantar línea a cantar bingo.
        assertEquals(listOf(Suceso.Canta("Luis", Cante.BINGO)), sucesos(cantada, sala.copy(cantes = mapOf("b" to Cante.BINGO))))
    }

    @Test
    fun laLineaEsCorrecta() {
        // Los dos cantaban: al dársela a Luis, la de Ana sobra, pero no era incorrecta.
        val cantada = sala.copy(cantes = mapOf("a" to Cante.LINEA, "b" to Cante.LINEA))
        assertEquals(listOf(Suceso.LineaCorrecta("Luis")), sucesos(cantada, sala.copy(linea = "Luis")))
        assertEquals(emptyList(), sucesos(sala.copy(linea = "Luis"), sala))
    }

    @Test
    fun elCanteEsIncorrecto() {
        val cantada = sala.copy(cantes = mapOf("b" to Cante.BINGO))
        assertEquals(listOf(Suceso.Incorrecto("Luis", Cante.BINGO)), sucesos(cantada, sala))
        // Si se va de la sala no hay nada que anunciar.
        assertEquals(emptyList(), sucesos(cantada, sala.copy(jugadores = listOf(ana))))
    }

    @Test
    fun alTerminarOCambiarDePartidaNoSeAnunciaNada() {
        val cantada = sala.copy(cantes = mapOf("b" to Cante.BINGO))
        assertEquals(emptyList(), sucesos(cantada, sala.copy(estado = Estado.TERMINADA)))
        assertEquals(emptyList(), sucesos(cantada, sala.copy(partida = 2)))
        assertEquals(emptyList(), sucesos(cantada, sala.copy(codigo = "ZZZZZZ")))
    }

    @Test
    fun soloSeCantaElNumeroQueAcabaDeSalir() {
        val una = sala.copy(bolas = listOf(5))
        val dos = sala.copy(bolas = listOf(5, 42))
        assertEquals(5, bolaRecienSalida(sala, una))
        assertEquals(42, bolaRecienSalida(una, dos))
        // Cambia otra cosa: no se repite el número.
        assertEquals(null, bolaRecienSalida(dos, dos.copy(cantes = mapOf("b" to Cante.LINEA))))
        // Al entrar en una sala o empezar de nuevo no se canta lo anterior.
        assertEquals(null, bolaRecienSalida(null, dos))
        assertEquals(null, bolaRecienSalida(dos, null))
        assertEquals(null, bolaRecienSalida(sala.copy(codigo = "ZZZZZZ"), dos))
        assertEquals(null, bolaRecienSalida(dos, sala.copy(partida = 2, bolas = listOf(1, 2, 3))))
        assertEquals(null, bolaRecienSalida(una, dos.copy(estado = Estado.ESPERA)))
    }
}
