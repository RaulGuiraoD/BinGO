package bingo.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val bolasDeSiempre = listOf(
    Color(0xFFC8321F), Color(0xFF1F6FB2), Color(0xFF2E7D32), Color(0xFF7B3FA0), Color(0xFFB4570A),
    Color(0xFF00757F), Color(0xFFB02A6B), Color(0xFF4A4FB5), Color(0xFF6B5A00), Color(0xFF3F4A52),
)

private val clasico = Estilo(
    id = "clasico", nombre = "Clásico",
    fondo = Color(0xFF0B4F4A), fondoAbajo = Color(0xFF073733),
    sobreFondo = Color.White, sobreFondoSuave = Color(0xFFB9DAD5), titulo = Color(0xFFFFC93C),
    panel = Color.White, texto = Color(0xFF14302E), textoSuave = Color(0xFF55706D), hueco = Color(0xFFE6EFED),
    principal = Color(0xFFC8321F), sobrePrincipal = Color.White,
    aviso = Color(0xFFFFC93C), sobreAviso = Color(0xFF14302E),
    bien = Color(0xFF1B7F3B), mal = Color(0xFFB3261E), sobreResultado = Color.White,
    bolas = bolasDeSiempre,
)

private val navidad = Estilo(
    id = "navidad", nombre = "Navidad",
    fondo = Color(0xFF7A1420), fondoAbajo = Color(0xFF430912),
    sobreFondo = Color.White, sobreFondoSuave = Color(0xFFF3C9C4), titulo = Color(0xFFFFD873),
    panel = Color(0xFFFFFCF8), texto = Color(0xFF3A0E12), textoSuave = Color(0xFF7A5054), hueco = Color(0xFFF5E8E2),
    principal = Color(0xFF1B6B3A), sobrePrincipal = Color.White,
    aviso = Color(0xFFF7CB5C), sobreAviso = Color(0xFF3A0E12),
    bien = Color(0xFF1B6B3A), mal = Color(0xFFB3261E), sobreResultado = Color.White,
    textoBola = Color(0xFF3A0E12),
    bolas = listOf(Color(0xFFB3202C), Color(0xFF1B6B3A), Color(0xFF8F5A00), Color(0xFF22577A), Color(0xFF7A2E6B)),
    radio = 20.dp, decorado = Decorado.NIEVE,
)

private val verbena = Estilo(
    id = "verbena", nombre = "Verbena",
    fondo = Color(0xFF1D2160), fondoAbajo = Color(0xFF43195C),
    sobreFondo = Color.White, sobreFondoSuave = Color(0xFFCBCDF6), titulo = Color(0xFFFFD23F),
    panel = Color.White, texto = Color(0xFF1F1B45), textoSuave = Color(0xFF5B5880), hueco = Color(0xFFECEBFA),
    principal = Color(0xFFCB1F66), sobrePrincipal = Color.White,
    aviso = Color(0xFFFFD23F), sobreAviso = Color(0xFF1F1B45),
    bien = Color(0xFF14784A), mal = Color(0xFFB8242F), sobreResultado = Color.White,
    textoBola = Color(0xFF1F1B45),
    bolas = listOf(Color(0xFFCB1F66), Color(0xFF3D4FD1), Color(0xFF0B7A6F), Color(0xFFB45309), Color(0xFF7C3AED)),
    radio = 24.dp, decorado = Decorado.BOMBILLAS,
)

private val neon = Estilo(
    id = "neon", nombre = "Neón",
    fondo = Color(0xFF0A0A14), fondoAbajo = Color(0xFF17102E),
    sobreFondo = Color(0xFFF2F5FF), sobreFondoSuave = Color(0xFFA9B1D3), titulo = Color(0xFFFF6BD6),
    panel = Color(0xFF17172B), texto = Color(0xFFF2F5FF), textoSuave = Color(0xFFA9B1D3), hueco = Color(0xFF292947),
    principal = Color(0xFF19E3C2), sobrePrincipal = Color(0xFF06231E),
    aviso = Color(0xFFFFE14A), sobreAviso = Color(0xFF1A1600),
    bien = Color(0xFF3DF08A), mal = Color(0xFFFF6B86), sobreResultado = Color(0xFF0A0A14),
    caraBola = Color(0xFF0A0A14), textoBola = Color(0xFFF2F5FF), sobreBola = Color(0xFF0A0A14),
    bolas = listOf(Color(0xFFFF6BD6), Color(0xFF4CC9FF), Color(0xFF3DF08A), Color(0xFFFFB347), Color(0xFFB79CFF)),
    radio = 8.dp, decorado = Decorado.REJILLA,
)

private val papel = Estilo(
    id = "papel", nombre = "Papel", claro = true,
    fondo = Color(0xFFE9EEF2), fondoAbajo = Color(0xFFD7E0E8),
    sobreFondo = Color(0xFF17324D), sobreFondoSuave = Color(0xFF455C73), titulo = Color(0xFFB3261E),
    panel = Color.White, texto = Color(0xFF17324D), textoSuave = Color(0xFF52687D), hueco = Color(0xFFE6ECF1),
    principal = Color(0xFF1D4E89), sobrePrincipal = Color.White,
    aviso = Color(0xFFFFD966), sobreAviso = Color(0xFF17324D),
    bien = Color(0xFF1B7F3B), mal = Color(0xFFB3261E), sobreResultado = Color.White,
    textoBola = Color(0xFF17324D),
    bolas = bolasDeSiempre,
    radio = 4.dp, decorado = Decorado.PUNTOS,
)

/** Los que se pueden elegir, en este orden. */
val estilos = listOf(clasico, navidad, verbena, neon, papel)

fun estiloDe(id: String): Estilo = estilos.find { it.id == id } ?: clasico
