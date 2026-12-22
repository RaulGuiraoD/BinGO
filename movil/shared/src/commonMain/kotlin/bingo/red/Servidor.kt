package bingo.red

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** No se ha podido hablar con el servidor. [rechazado] si ha contestado que no, y repetirlo igual no servirá. */
class ErrorDeRed(mensaje: String, val rechazado: Boolean = false) : Exception(mensaje)

/** Aviso que manda el servidor por la conexión abierta, tal como llega. */
data class Aviso(val tipo: String, val contenido: String)

/** Lo que cambia entre Android y el navegador. Las dos funciones lanzan [ErrorDeRed] si fallan. */
interface Transporte {
    suspend fun pedir(metodo: String, url: String, cuerpo: String? = null): String
    /** Deja abierta una conexión que avisa de cada cambio. Termina con error si se corta. */
    fun escuchar(url: String): Flow<Aviso>
}

/** Cambio que llega del servidor. */
sealed interface Novedad {
    /** [ruta] pasa a valer [valor]; la raíz es "". */
    data class Sustituir(val ruta: String, val valor: JsonElement) : Novedad
    data object SigueAbierta : Novedad
}

/** Firebase lo sustituye por la hora del servidor, igual para todos. */
val HORA_DEL_SERVIDOR = JsonObject(mapOf(".sv" to JsonPrimitive("timestamp")))

/** Acceso a las salas de Firebase (Realtime Database) por su interfaz web, igual en Android y en el navegador. */
class Servidor(private val direccion: String, private val transporte: Transporte, private val identidad: Identidad) {
    private suspend fun url(codigo: String, ruta: String = "") =
        "${direccion.trimEnd('/')}/salas/$codigo${if (ruta.isEmpty()) "" else "/$ruta"}.json?auth=${identidad.permiso()}"

    /** Todo lo de una sala, o null si no existe. */
    suspend fun leer(codigo: String): JsonElement? =
        leerJson(transporte.pedir("GET", url(codigo))).takeIf { it !is JsonNull }

    suspend fun guardar(codigo: String, ruta: String, valor: JsonElement) {
        transporte.pedir("PUT", "${url(codigo, ruta)}&print=silent", valor.toString())
    }

    /** Cambia varias rutas a la vez: o se aplican todas o ninguna. Con [JsonNull] se borran. */
    suspend fun cambiar(codigo: String, cambios: Map<String, JsonElement>) {
        transporte.pedir("PATCH", "${url(codigo)}&print=silent", JsonObject(cambios).toString())
    }

    suspend fun borrar(codigo: String, ruta: String = "") {
        transporte.pedir("DELETE", "${url(codigo, ruta)}&print=silent")
    }

    suspend fun escuchar(codigo: String): Flow<List<Novedad>> = transporte.escuchar(url(codigo)).mapear()
}

/** Devuelve una copia con [valor] en [ruta]. Con [JsonNull] la borra. */
fun JsonElement.con(ruta: String, valor: JsonElement): JsonElement {
    if (ruta.isEmpty()) return valor
    val clave = ruta.substringBefore('/')
    val resto = ruta.substringAfter('/', "")
    val hijos = (this as? JsonObject).orEmpty()
    val nuevo = (hijos[clave] ?: JsonNull).con(resto, valor)
    // Firebase no guarda objetos vacíos: al quitar lo último, desaparece el padre.
    val copia = if (nuevo is JsonNull || (nuevo is JsonObject && nuevo.isEmpty())) hijos - clave else hijos + (clave to nuevo)
    return if (copia.isEmpty()) JsonNull else JsonObject(copia)
}
