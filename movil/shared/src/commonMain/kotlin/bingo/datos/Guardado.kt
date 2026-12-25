package bingo.datos

import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Lo poco que recuerda el móvil. [llave] renueva la identidad anónima y [sala] permite volver tras cerrar la app. */
@Serializable
data class Guardado(
    val nombre: String = "",
    val llave: String? = null,
    val sala: String? = null,
    val marcas: Marcas = Marcas(),
    val estilo: String = "",
    val animaciones: Boolean = true,
    /** null mientras no se haya tocado el ajuste. */
    val sonido: Boolean? = null,
)

/** Números tachados en el cartón de la app. Solo valen para esa partida y ese cartón. */
@Serializable
data class Marcas(val sala: String = "", val partida: Int = 0, val carton: Int = 0, val numeros: Set<Int> = emptySet())

/** Dónde se guarda el texto en cada sistema. */
interface Almacen {
    fun leer(): String?
    fun guardar(texto: String)
}

private val formato = Json { ignoreUnknownKeys = true }

fun Almacen.leerGuardado(): Guardado = try {
    leer()?.let { formato.decodeFromString<Guardado>(it) } ?: Guardado()
} catch (_: SerializationException) {
    Guardado()
} catch (_: IllegalArgumentException) {
    Guardado()
}

fun Almacen.escribirGuardado(datos: Guardado) = guardar(formato.encodeToString(datos))
