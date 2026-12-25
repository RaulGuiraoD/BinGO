package bingo.datos

/** Algo que acaba de pasar en la sala y merece verse en grande. */
sealed interface Suceso {
    val nombre: String

    data class Canta(override val nombre: String, val cante: Cante) : Suceso
    data class LineaCorrecta(override val nombre: String) : Suceso
    data class Incorrecto(override val nombre: String, val cante: Cante) : Suceso
}

/**
 * Compara la sala antes y después de un cambio. Cada móvil lo deduce por su cuenta, sin guardar nada más en el servidor.
 * Un cante solo lo quita el anfitrión: si desaparece sin premio, es que no era correcto.
 */
fun sucesos(antes: Sala, ahora: Sala): List<Suceso> {
    if (antes.codigo != ahora.codigo || antes.partida != ahora.partida || ahora.estado != Estado.JUGANDO) return emptyList()
    val lineaNueva = ahora.linea != null && ahora.linea != antes.linea
    return buildList {
        ahora.cantes.forEach { (id, cante) ->
            if (antes.cantes[id] != cante) ahora.jugador(id)?.let { add(Suceso.Canta(it.nombre, cante)) }
        }
        if (lineaNueva) add(Suceso.LineaCorrecta(ahora.linea))
        antes.cantes.filterKeys { it !in ahora.cantes }.forEach { (id, cante) ->
            val sobraba = cante == Cante.LINEA && lineaNueva
            if (!sobraba) ahora.jugador(id)?.let { add(Suceso.Incorrecto(it.nombre, cante)) }
        }
    }
}

/** El número que acaba de salir, o null. Al entrar en una sala o al empezar otra partida no hay ninguno. */
fun bolaRecienSalida(antes: Sala?, ahora: Sala?): Int? {
    if (antes == null || ahora == null || ahora.estado != Estado.JUGANDO) return null
    if (antes.codigo != ahora.codigo || antes.partida != ahora.partida) return null
    return ahora.bolas.lastOrNull()?.takeIf { it !in antes.bolas }
}
