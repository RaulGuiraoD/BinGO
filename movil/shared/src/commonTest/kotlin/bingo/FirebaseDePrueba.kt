package bingo

import bingo.datos.Almacen
import bingo.red.Aviso
import bingo.red.ErrorDeRed
import bingo.red.Transporte
import bingo.red.con
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformWhile
import kotlinx.coroutines.yield
import kotlinx.serialization.json.*

/** Imita a Firebase en memoria, sin las reglas de seguridad: esas se prueban con servidor/probar_reglas.py. */
class FirebaseDePrueba {
    val raiz = MutableStateFlow<JsonElement>(JsonNull)
    var sinConexion = false
    private var hora = 1000L
    private var usuarios = 0

    fun en(ruta: String): JsonElement =
        ruta.split('/').fold(raiz.value) { nodo, clave -> (nodo as? JsonObject)?.get(clave) ?: JsonNull }

    fun transporte() = object : Transporte {
        override suspend fun pedir(metodo: String, url: String, cuerpo: String?): String {
            if (sinConexion) throw ErrorDeRed("Sin conexión")
            if ("accounts:signUp" in url) {
                val n = ++usuarios
                return """{"idToken":"t$n","localId":"u$n","refreshToken":"r$n","expiresIn":"3600"}"""
            }
            if ("/v1/token?" in url) {
                val n = Json.parseToJsonElement(cuerpo!!).jsonObject["refresh_token"]!!.jsonPrimitive.content.drop(1)
                return """{"id_token":"t$n","user_id":"u$n","refresh_token":"r$n","expires_in":"3600"}"""
            }
            val ruta = ruta(url)
            val valor = cuerpo?.let { conHora(Json.parseToJsonElement(it)) }
            when (metodo) {
                "GET" -> return en(ruta).toString()
                "PUT" -> raiz.value = raiz.value.con(ruta, valor!!)
                "PATCH" -> raiz.value = valor!!.jsonObject.entries.fold(raiz.value) { todo, (k, v) -> todo.con("$ruta/$k", v) }
                "DELETE" -> {
                    raiz.value = raiz.value.con(ruta, JsonNull)
                    yield() // Como en Firebase, el aviso del cambio puede llegar antes que la respuesta.
                }
            }
            return ""
        }

        override fun escuchar(url: String): Flow<Aviso> = raiz.transformWhile {
            if (sinConexion) throw ErrorDeRed("Sin conexión")
            emit(Unit)
            true
        }.map { Aviso("put", """{"path":"/","data":${en(ruta(url))}}""") }
    }

    private fun ruta(url: String) = url.substringAfter("https://prueba/").substringBefore(".json")

    private fun conHora(valor: JsonElement): JsonElement = when {
        valor is JsonObject && ".sv" in valor -> JsonPrimitive(++hora)
        valor is JsonObject -> JsonObject(valor.mapValues { conHora(it.value) })
        else -> valor
    }
}

class AlmacenDePrueba(var texto: String? = null) : Almacen {
    override fun leer() = texto
    override fun guardar(texto: String) {
        this.texto = texto
    }
}
