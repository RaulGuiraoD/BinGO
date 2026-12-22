package bingo.datos

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull

enum class Estado { ESPERA, JUGANDO, TERMINADA }

enum class Cante { LINEA, BINGO }

/** [carton] es el número del cartón de la app, o null si juega con uno de papel. [aMano]: lo añadió el anfitrión. */
data class Jugador(val id: String, val nombre: String, val entrada: Long, val carton: Int? = null, val aMano: Boolean = false)

data class Ganador(val id: String, val nombre: String, val carton: String)

/** Una sala tal como la ven todos. [bolas] va en el orden en que han salido. */
data class Sala(
    val codigo: String,
    val anfitrion: String,
    val maximo: Int,
    val partida: Int,
    val estado: Estado,
    val jugadores: List<Jugador> = emptyList(),
    val bolas: List<Int> = emptyList(),
    val cantes: Map<String, Cante> = emptyMap(),
    val linea: String? = null,
    val bingo: List<Ganador> = emptyList(),
) {
    fun jugador(id: String?): Jugador? = jugadores.find { it.id == id }
}

/** Convierte lo que guarda el servidor en una [Sala]. Devuelve null si falta algo imprescindible. */
fun leerSala(codigo: String, json: JsonElement?): Sala? {
    val raiz = json as? JsonObject ?: return null
    val info = raiz.hijo("info")
    return Sala(
        codigo = codigo,
        anfitrion = info.texto("anfitrion") ?: return null,
        maximo = info.dato("maximo")?.intOrNull ?: return null,
        partida = info.dato("partida")?.intOrNull ?: return null,
        estado = Estado.entries.find { it.name.lowercase() == info.texto("estado") } ?: return null,
        jugadores = raiz.hijo("jugadores").keys.mapNotNull { id ->
            val datos = raiz.hijo("jugadores").hijo(id)
            Jugador(
                id = id,
                nombre = datos.texto("nombre") ?: return@mapNotNull null,
                entrada = datos.dato("entrada")?.longOrNull ?: 0,
                carton = datos.dato("carton")?.intOrNull,
                aMano = datos.dato("aMano")?.booleanOrNull == true,
            )
        }.sortedWith(compareBy({ it.entrada }, { it.id })),
        bolas = raiz.hijo("bolas")
            .mapNotNull { (clave, momento) ->
                val numero = clave.removePrefix("n").toIntOrNull() ?: return@mapNotNull null
                numero to ((momento as? JsonPrimitive)?.longOrNull ?: 0)
            }
            .sortedBy { it.second }.map { it.first },
        cantes = raiz.hijo("cantes").keys.mapNotNull { id ->
            Cante.entries.find { it.name.lowercase() == raiz.hijo("cantes").texto(id) }?.let { id to it }
        }.toMap(),
        linea = raiz.hijo("premios").hijo("linea").texto("nombre"),
        bingo = raiz.hijo("premios").hijo("bingo").keys.mapNotNull { id ->
            val datos = raiz.hijo("premios").hijo("bingo").hijo(id)
            Ganador(id, datos.texto("nombre") ?: return@mapNotNull null, datos.texto("carton").orEmpty())
        },
    )
}

private fun JsonObject.hijo(clave: String): JsonObject = this[clave] as? JsonObject ?: JsonObject(emptyMap())
private fun JsonObject.dato(clave: String): JsonPrimitive? = this[clave] as? JsonPrimitive
private fun JsonObject.texto(clave: String): String? = dato(clave)?.contentOrNull
