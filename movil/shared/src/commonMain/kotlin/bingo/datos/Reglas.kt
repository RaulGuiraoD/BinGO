package bingo.datos

import kotlin.random.Random

const val LARGO_CODIGO = 6
const val LARGO_NOMBRE = 20

/** Sin letras ni números que se confundan al leerlos en voz alta: 0/O, 1/I/L. */
private const val LETRAS_CODIGO = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

fun crearCodigo(azar: Random): String = CharArray(LARGO_CODIGO) { LETRAS_CODIGO.random(azar) }.concatToString()

/** Deja solo las letras válidas de un código. Lo que se escribe acaba en una dirección web, así que no se fía de nada. */
fun limpiarCodigo(texto: String): String = texto.uppercase().filter { it in LETRAS_CODIGO }.take(LARGO_CODIGO)

fun limpiarNombre(texto: String): String = texto.trim().replace(Regex("\\s+"), " ").take(LARGO_NOMBRE).trim()

/** Un número que aún no ha salido, o null si han salido todos. */
fun siguienteBola(bolas: Collection<Int>, maximo: Int, azar: Random): Int? =
    (1..maximo).filter { it !in bolas }.randomOrNull(azar)

/** Con dos personas del mismo nombre no se sabría quién ha ganado. */
fun nombreRepetido(sala: Sala, nombre: String, id: String?): Boolean =
    sala.jugadores.any { it.id != id && it.nombre.equals(nombre, ignoreCase = true) }

/** Lo que ve el anfitrión al comprobar un cante. */
fun comprobarCante(sala: Sala, jugador: Jugador, cante: Cante): String {
    val numero = jugador.carton ?: return "Cartón de papel: compruébalo tú"
    val carton = crearCarton(numero, sala.maximo)
    val faltan = if (cante == Cante.LINEA) carton.faltanParaLinea(sala.bolas) else carton.faltanParaBingo(sala.bolas)
    return when (faltan) {
        0 -> "Cartón $numero: correcto"
        1 -> "Cartón $numero: le falta 1 número"
        else -> "Cartón $numero: le faltan $faltan números"
    }
}
