package bingo.red

import bingo.datos.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

/**
 * Lo que necesitan las pantallas. [codigo] es la sala en la que está este móvil y [sala] lo que se sabe de ella:
 * es null mientras se conecta. [ocupado] evita pulsar dos veces mientras contesta el servidor.
 */
data class EstadoMesa(
    val nombre: String = "",
    val codigo: String? = null,
    val sala: Sala? = null,
    val miId: String? = null,
    val conectada: Boolean = false,
    val ocupado: Boolean = false,
    val marcas: Set<Int> = emptySet(),
    val aviso: String? = null,
    val estilo: String = "",
    val animaciones: Boolean = true,
    val sonidoElegido: Boolean? = null,
) {
    /** Si no se ha elegido, solo suena el móvil del anfitrión: varios a la vez en la misma mesa se pisarían. */
    val sonido: Boolean get() = sonidoElegido ?: soyAnfitrion
    val soyAnfitrion: Boolean get() = sala != null && sala.anfitrion == miId
    val yo: Jugador? get() = sala?.jugador(miId)
}

/** Une las pantallas con el servidor: cada botón llama a una función de aquí y los cambios vuelven por [estado]. */
class Mesa(
    private val almacen: Almacen,
    transporte: Transporte,
    private val direccion: String = DIRECCION_SERVIDOR,
    claveApi: String = CLAVE_API,
    private val azar: Random = AzarSeguro,
) {
    private var guardado = almacen.leerGuardado()
    private var saliendo = false
    private val identidad = Identidad(transporte, claveApi, { guardado.llave }, { llave -> guardar { copy(llave = llave) } })
    private val servidor = Servidor(direccion, transporte, identidad)

    private val _estado = MutableStateFlow(
        EstadoMesa(
            nombre = guardado.nombre, codigo = guardado.sala,
            estilo = guardado.estilo, animaciones = guardado.animaciones, sonidoElegido = guardado.sonido,
        ),
    )
    val estado: StateFlow<EstadoMesa> = _estado.asStateFlow()

    // ---------- Conexión ----------

    /** Mantiene la sala al día mientras la app está a la vista. No termina: se cancela al ocultarla. */
    suspend fun sincronizar() {
        _estado.map { it.codigo }.distinctUntilChanged().collectLatest { codigo ->
            if (codigo != null) mantenerConexion(codigo)
        }
    }

    private suspend fun mantenerConexion(codigo: String) {
        var rechazos = 0
        while (true) {
            try {
                val miId = identidad.miId()
                var json: JsonElement = JsonNull
                servidor.escuchar(codigo).collect { novedades ->
                    val cambios = novedades.filterIsInstance<Novedad.Sustituir>()
                    if (cambios.isEmpty()) return@collect
                    rechazos = 0
                    cambios.forEach { json = json.con(it.ruta, it.valor) }
                    recibir(codigo, miId, leerSala(codigo, json))
                }
            } catch (error: ErrorDeRed) {
                if (error.rechazado) {
                    // Puede haber caducado el permiso. Si con uno nuevo tampoco deja, la sala ha caducado.
                    identidad.olvidarPermiso()
                    if (++rechazos >= 2) return dejarSala(codigo, "Esta sala ha caducado.")
                }
            }
            _estado.update { if (it.codigo == codigo) it.copy(conectada = false) else it }
            delay(2.seconds)
        }
    }

    private fun recibir(codigo: String, miId: String, sala: Sala?) {
        when {
            sala == null -> dejarSala(codigo, "El anfitrión ha cerrado la sala.")
            sala.jugador(miId) == null -> dejarSala(codigo, "Ya no estás en la sala.")
            else -> _estado.update {
                if (it.codigo != codigo) it
                else it.copy(sala = sala, miId = miId, conectada = true, marcas = marcasDe(sala, miId))
            }
        }
    }

    private fun dejarSala(codigo: String, aviso: String? = null) {
        if (_estado.value.codigo != codigo) return
        guardar { copy(sala = null, marcas = Marcas()) }
        // A quien sale por su cuenta no hay que explicarle por qué está fuera.
        _estado.update { it.copy(codigo = null, sala = null, conectada = false, marcas = emptySet(), aviso = aviso.takeIf { !saliendo }) }
    }

    // ---------- Entrar y salir ----------

    suspend fun crearSala(nombre: String, maximo: Int) = hacer {
        val limpio = ponerNombre(nombre) ?: return@hacer
        val miId = identidad.miId()
        fun sala() = objeto(
            "info" to objeto(
                "anfitrion" to JsonPrimitive(miId),
                "creadaEn" to HORA_DEL_SERVIDOR,
                "maximo" to JsonPrimitive(maximo),
                "partida" to JsonPrimitive(1),
                "estado" to JsonPrimitive("espera"),
            ),
            "jugadores" to objeto(miId to objeto("nombre" to JsonPrimitive(limpio), "entrada" to HORA_DEL_SERVIDOR)),
        )
        var codigo = crearCodigo(azar)
        try {
            servidor.guardar(codigo, "", sala())
        } catch (error: ErrorDeRed) {
            // Rechazado: lo normal es que ese código ya esté en uso. Se prueba con otro una vez.
            if (!error.rechazado) throw error
            codigo = crearCodigo(azar)
            servidor.guardar(codigo, "", sala())
        }
        entrar(codigo)
    }

    suspend fun unirse(codigo: String, nombre: String) = hacer {
        val limpio = ponerNombre(nombre) ?: return@hacer
        val buscado = limpiarCodigo(codigo)
        if (buscado.length != LARGO_CODIGO) return@hacer avisar("El código tiene $LARGO_CODIGO letras y números.")
        val miId = identidad.miId()
        val sala = try {
            leerSala(buscado, servidor.leer(buscado))
        } catch (error: ErrorDeRed) {
            if (error.rechazado) null else throw error
        } ?: return@hacer avisar("No hay ninguna sala con ese código.")
        if (nombreRepetido(sala, limpio, miId)) return@hacer avisar("Ya hay alguien que se llama $limpio. Usa otro nombre.")
        val datos = mapOf("jugadores/$miId/nombre" to JsonPrimitive(limpio))
        // Si ya estaba, conserva su cartón y su sitio.
        servidor.cambiar(buscado, if (sala.jugador(miId) != null) datos else datos + ("jugadores/$miId/entrada" to HORA_DEL_SERVIDOR))
        entrar(buscado)
    }

    /** Si sale el anfitrión, se borra la sala y salen todos. */
    suspend fun salir() = hacer {
        val actual = _estado.value
        val codigo = actual.codigo ?: return@hacer
        saliendo = true
        try {
            when {
                actual.soyAnfitrion -> servidor.borrar(codigo)
                actual.miId != null -> try {
                    servidor.borrar(codigo, "jugadores/${actual.miId}")
                } catch (_: ErrorDeRed) {
                    // Un jugador puede irse aunque no tenga conexión.
                }
            }
            dejarSala(codigo)
        } finally {
            saliendo = false
        }
    }

    private fun entrar(codigo: String) {
        guardar { copy(sala = codigo, marcas = Marcas()) }
        _estado.update { it.copy(codigo = codigo, sala = null) }
    }

    private fun ponerNombre(nombre: String): String? {
        val limpio = limpiarNombre(nombre)
        if (limpio.isEmpty()) {
            avisar("Escribe tu nombre.")
            return null
        }
        guardar { copy(nombre = limpio) }
        _estado.update { it.copy(nombre = limpio) }
        return limpio
    }

    // ---------- Jugadores ----------

    /** [numero] es el cartón de la app, o null para jugar con uno de papel. */
    suspend fun elegirCarton(numero: Int?) = enSala { sala, miId ->
        if (numero != null && sala.jugadores.any { it.id != miId && it.carton == numero }) {
            return@enSala avisar("Ese cartón ya lo tiene otra persona.")
        }
        servidor.cambiar(sala.codigo, mapOf("jugadores/$miId/carton" to (numero?.let(::JsonPrimitive) ?: JsonNull)))
    }

    suspend fun cantar(cante: Cante) = enSala { sala, miId ->
        servidor.guardar(sala.codigo, "cantes/$miId", JsonPrimitive(cante.name.lowercase()))
    }

    /** Tacha o destacha un número del cartón de la app. Se queda en este móvil. */
    fun marcar(numero: Int) {
        val actual = _estado.value
        val sala = actual.sala ?: return
        val carton = actual.yo?.carton ?: return
        val nuevas = if (numero in actual.marcas) actual.marcas - numero else actual.marcas + numero
        guardar { copy(marcas = Marcas(sala.codigo, sala.partida, carton, nuevas)) }
        _estado.update { it.copy(marcas = nuevas) }
    }

    private fun marcasDe(sala: Sala, miId: String): Set<Int> {
        val marcas = guardado.marcas
        val valen = marcas.sala == sala.codigo && marcas.partida == sala.partida && marcas.carton == sala.jugador(miId)?.carton
        return if (valen) marcas.numeros else emptySet()
    }

    // ---------- Anfitrión. El servidor comprueba que lo es. ----------

    suspend fun anadirJugador(nombre: String) = enSala { sala, _ ->
        val limpio = limpiarNombre(nombre)
        if (limpio.isEmpty()) return@enSala
        if (nombreRepetido(sala, limpio, null)) return@enSala avisar("Ya hay alguien que se llama $limpio.")
        val id = "mano-${crearCodigo(azar)}"
        servidor.guardar(
            sala.codigo, "jugadores/$id",
            objeto("nombre" to JsonPrimitive(limpio), "entrada" to HORA_DEL_SERVIDOR, "aMano" to JsonPrimitive(true)),
        )
    }

    suspend fun quitarJugador(id: String) = enSala { sala, _ ->
        servidor.cambiar(sala.codigo, mapOf("jugadores/$id" to JsonNull, "cantes/$id" to JsonNull))
    }

    suspend fun empezar() = enSala { sala, _ ->
        servidor.cambiar(sala.codigo, mapOf("info/estado" to JsonPrimitive("jugando")))
    }

    suspend fun sacarNumero() = enSala { sala, _ ->
        val numero = siguienteBola(sala.bolas, sala.maximo, azar) ?: return@enSala avisar("Ya han salido todos los números.")
        servidor.guardar(sala.codigo, "bolas/n$numero", HORA_DEL_SERVIDOR)
    }

    suspend fun darLinea(jugador: Jugador) = enSala { sala, _ ->
        servidor.cambiar(
            sala.codigo,
            mapOf(
                "premios/linea" to objeto("jugador" to JsonPrimitive(jugador.id), "nombre" to JsonPrimitive(jugador.nombre)),
                // La línea ya está dada: los demás avisos de línea sobran.
                *sala.cantes.filterValues { it == Cante.LINEA }.keys.map { "cantes/$it" to JsonNull }.toTypedArray(),
            ),
        )
    }

    suspend fun anularLinea() = enSala { sala, _ -> servidor.borrar(sala.codigo, "premios/linea") }

    suspend fun descartarCante(id: String) = enSala { sala, _ -> servidor.borrar(sala.codigo, "cantes/$id") }

    /** Termina la partida. [cartones] relaciona cada ganador con su cartón. */
    suspend fun darBingo(cartones: Map<Jugador, String>) = enSala { sala, _ ->
        if (cartones.isEmpty()) return@enSala
        val ganadores = cartones.map { (jugador, carton) ->
            jugador.id to objeto("nombre" to JsonPrimitive(jugador.nombre), "carton" to JsonPrimitive(limpiarNombre(carton).ifEmpty { "de papel" }))
        }
        servidor.cambiar(
            sala.codigo,
            mapOf("premios/bingo" to JsonObject(ganadores.toMap()), "info/estado" to JsonPrimitive("terminada"), "cantes" to JsonNull),
        )
    }

    /** Vuelve a la sala de espera con los mismos jugadores, reglas y cartones. */
    suspend fun otraPartida() = enSala { sala, _ ->
        servidor.cambiar(
            sala.codigo,
            mapOf(
                "info/estado" to JsonPrimitive("espera"),
                "info/partida" to JsonPrimitive(sala.partida + 1),
                "bolas" to JsonNull,
                "premios" to JsonNull,
                "cantes" to JsonNull,
            ),
        )
    }

    // ---------- Común ----------

    /** El aspecto es de cada móvil: no se comparte con la sala. */
    fun cambiarAspecto(estilo: String, animaciones: Boolean) {
        guardar { copy(estilo = estilo, animaciones = animaciones) }
        _estado.update { it.copy(estilo = estilo, animaciones = animaciones) }
    }

    fun cambiarSonido(sonido: Boolean) {
        guardar { copy(sonido = sonido) }
        _estado.update { it.copy(sonidoElegido = sonido) }
    }

    fun avisoVisto() = _estado.update { it.copy(aviso = null) }

    private fun avisar(texto: String) = _estado.update { it.copy(aviso = texto) }

    private suspend fun enSala(accion: suspend (Sala, String) -> Unit) = hacer {
        val actual = _estado.value
        accion(actual.sala ?: return@hacer, actual.miId ?: return@hacer)
    }

    /** Hace una cosa cada vez y convierte los fallos en avisos. */
    private suspend fun hacer(accion: suspend () -> Unit) {
        if (_estado.value.ocupado) return
        if (direccion.isEmpty()) return avisar("Falta conectar la app con Firebase (ver servidor/README.md).")
        _estado.update { it.copy(ocupado = true, aviso = null) }
        try {
            accion()
        } catch (error: CancellationException) {
            throw error
        } catch (error: ErrorDeRed) {
            avisar(if (error.rechazado) "El servidor no lo ha permitido. Vuelve a intentarlo." else "No hay conexión. Vuelve a intentarlo.")
        } finally {
            _estado.update { it.copy(ocupado = false) }
        }
    }

    private fun guardar(cambio: Guardado.() -> Guardado) {
        guardado = guardado.cambio()
        almacen.escribirGuardado(guardado)
    }
}

private fun objeto(vararg campos: Pair<String, JsonElement>) = JsonObject(campos.toMap())
