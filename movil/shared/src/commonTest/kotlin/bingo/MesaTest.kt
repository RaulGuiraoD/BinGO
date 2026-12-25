package bingo

import bingo.datos.Cante
import bingo.datos.Estado
import bingo.datos.crearCarton
import bingo.red.Mesa
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import bingo.red.con
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MesaTest {
    private val firebase = FirebaseDePrueba()

    private fun TestScope.movil(almacen: AlmacenDePrueba = AlmacenDePrueba()): Mesa =
        Mesa(almacen, firebase.transporte(), "https://prueba", "clave").also { mesa ->
            backgroundScope.launch { mesa.sincronizar() }
        }

    /** Ana es la anfitriona y Luis se une con el código. */
    private suspend fun TestScope.dosJugadores(maximo: Int = 99, luis: Mesa = movil()): Pair<Mesa, Mesa> {
        val ana = movil()
        ana.crearSala("Ana", maximo)
        runCurrent()
        luis.unirse(ana.estado.value.codigo!!.lowercase(), "Luis")
        runCurrent()
        return ana to luis
    }

    @Test
    fun partidaCompletaYRevancha() = runTest {
        val (ana, luis) = dosJugadores(maximo = 90)
        assertTrue(ana.estado.value.soyAnfitrion)
        assertFalse(luis.estado.value.soyAnfitrion)
        ana.anadirJugador("Abuela")
        ana.empezar()
        repeat(95) { ana.sacarNumero(); runCurrent() }
        val sala = luis.estado.value.sala!!
        assertEquals(Estado.JUGANDO, sala.estado)
        assertEquals((1..90).toList(), sala.bolas.sorted())
        assertEquals(sala, ana.estado.value.sala)

        luis.cantar(Cante.LINEA)
        runCurrent()
        assertEquals(Cante.LINEA, ana.estado.value.sala!!.cantes[luis.estado.value.miId])
        ana.darLinea(ana.estado.value.sala!!.jugadores.first { it.nombre == "Luis" })
        runCurrent()
        assertEquals("Luis", luis.estado.value.sala!!.linea)
        assertTrue(ana.estado.value.sala!!.cantes.isEmpty())

        val abuela = ana.estado.value.sala!!.jugadores.first { it.nombre == "Abuela" }
        assertTrue(abuela.aMano)
        ana.darBingo(mapOf(abuela to "42", ana.estado.value.yo!! to ""))
        runCurrent()
        assertEquals(Estado.TERMINADA, luis.estado.value.sala!!.estado)
        assertEquals(setOf("Abuela" to "42", "Ana" to "de papel"), luis.estado.value.sala!!.bingo.map { it.nombre to it.carton }.toSet())

        ana.otraPartida()
        runCurrent()
        val nueva = luis.estado.value.sala!!
        assertEquals(listOf("Ana", "Luis", "Abuela"), nueva.jugadores.map { it.nombre })
        assertEquals(90, nueva.maximo)
        assertEquals(2, nueva.partida)
        assertEquals(Estado.ESPERA, nueva.estado)
        assertTrue(nueva.bolas.isEmpty() && nueva.linea == null && nueva.bingo.isEmpty())
    }

    @Test
    fun siSaleElAnfitrionSalenTodos() = runTest {
        val (ana, luis) = dosJugadores()
        ana.salir()
        runCurrent()
        assertNull(ana.estado.value.codigo)
        assertNull(ana.estado.value.aviso)
        assertNull(luis.estado.value.codigo)
        assertEquals("El anfitrión ha cerrado la sala.", luis.estado.value.aviso)
        assertEquals(JsonNull, firebase.raiz.value)
    }

    @Test
    fun siSaleUnJugadorLosDemasSiguen() = runTest {
        val (ana, luis) = dosJugadores()
        luis.salir()
        runCurrent()
        assertNull(luis.estado.value.codigo)
        assertNull(luis.estado.value.aviso)
        assertEquals(listOf("Ana"), ana.estado.value.sala!!.jugadores.map { it.nombre })
    }

    @Test
    fun elAnfitrionPuedeEcharAAlguien() = runTest {
        val (ana, luis) = dosJugadores()
        ana.quitarJugador(luis.estado.value.miId!!)
        runCurrent()
        assertNull(luis.estado.value.codigo)
        assertEquals("Ya no estás en la sala.", luis.estado.value.aviso)
    }

    @Test
    fun avisaSiElCodigoOElNombreNoValen() = runTest {
        val (ana, _) = dosJugadores()
        val eva = movil()
        eva.unirse("AB", "Eva")
        assertEquals("El código tiene 6 letras y números.", eva.estado.value.aviso)
        eva.unirse("ZZZZZZ", "Eva")
        assertEquals("No hay ninguna sala con ese código.", eva.estado.value.aviso)
        eva.unirse(ana.estado.value.codigo!!, "ana")
        assertEquals("Ya hay alguien que se llama ana. Usa otro nombre.", eva.estado.value.aviso)
        eva.unirse(ana.estado.value.codigo!!, "  ")
        assertEquals("Escribe tu nombre.", eva.estado.value.aviso)
        assertNull(eva.estado.value.codigo)
    }

    @Test
    fun alCerrarLaAppSeVuelveALaSalaConElCartonMarcado() = runTest {
        val almacen = AlmacenDePrueba()
        val (ana, luis) = dosJugadores(luis = movil(almacen))
        luis.elegirCarton(7)
        ana.empezar()
        runCurrent()
        val numero = crearCarton(7, 99).filas[0].firstNotNullOf { it }
        luis.marcar(numero)
        luis.cambiarAspecto("neon", animaciones = false)

        val otraVez = movil(AlmacenDePrueba(almacen.texto))
        runCurrent()
        assertEquals(luis.estado.value.miId, otraVez.estado.value.miId)
        assertEquals(7, otraVez.estado.value.yo?.carton)
        assertEquals(setOf(numero), otraVez.estado.value.marcas)
        assertEquals("neon" to false, otraVez.estado.value.run { estilo to animaciones })

        ana.otraPartida()
        runCurrent()
        assertEquals(7, otraVez.estado.value.yo?.carton)
        assertTrue(otraVez.estado.value.marcas.isEmpty())
    }

    @Test
    fun dosPersonasNoPuedenTenerElMismoCarton() = runTest {
        val (ana, luis) = dosJugadores()
        ana.elegirCarton(7)
        runCurrent()
        luis.elegirCarton(7)
        runCurrent()
        assertNull(luis.estado.value.yo?.carton)
        assertNotNull(luis.estado.value.aviso)
    }

    @Test
    fun sinConexionElAnfitrionNoCierraASuEspaldaYLuegoSeRecupera() = runTest {
        val (ana, luis) = dosJugadores()
        firebase.sinConexion = true
        firebase.raiz.value = firebase.raiz.value.con("otro", JsonPrimitive(1)) // Despierta a los que escuchan.
        runCurrent()
        assertFalse(luis.estado.value.conectada)
        ana.salir()
        assertEquals("No hay conexión. Vuelve a intentarlo.", ana.estado.value.aviso)
        assertNotNull(ana.estado.value.codigo)

        firebase.sinConexion = false
        advanceTimeBy(3000)
        assertTrue(luis.estado.value.conectada)
        assertNotNull(luis.estado.value.sala)
    }

    @Test
    fun deEntradaSoloSuenaElMovilDelAnfitrion() = runTest {
        val almacen = AlmacenDePrueba()
        val (ana, luis) = dosJugadores(luis = movil(almacen))
        assertTrue(ana.estado.value.sonido)
        assertFalse(luis.estado.value.sonido)

        // Cada móvil puede cambiarlo y se recuerda.
        luis.cambiarSonido(true)
        ana.cambiarSonido(false)
        assertTrue(luis.estado.value.sonido)
        assertFalse(ana.estado.value.sonido)
        val otraVez = movil(AlmacenDePrueba(almacen.texto))
        runCurrent()
        assertTrue(otraVez.estado.value.sonido)
    }
}
