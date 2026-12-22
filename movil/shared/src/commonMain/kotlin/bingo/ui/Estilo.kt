package bingo.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import bingo.recursos.Res
import bingo.recursos.outfit_negrita
import bingo.recursos.outfit_normal
import bingo.recursos.outfit_semi
import org.jetbrains.compose.resources.Font

/**
 * Aspecto completo de la app: colores, forma de las esquinas y dibujo del fondo. Las pantallas nunca usan un color directamente.
 * Para añadir un estilo se crea otro en Estilos.kt y se apunta en la lista.
 */
class Estilo(
    val id: String,
    val nombre: String,
    /** El fondo es claro: la hora y la batería del móvil se ven en oscuro. */
    val claro: Boolean = false,
    val fondo: Color,
    val fondoAbajo: Color,
    val sobreFondo: Color,
    val sobreFondoSuave: Color,
    val titulo: Color,
    val panel: Color,
    val texto: Color,
    val textoSuave: Color,
    val hueco: Color,
    val principal: Color,
    val sobrePrincipal: Color,
    val aviso: Color,
    val sobreAviso: Color,
    val bien: Color,
    val mal: Color,
    val sobreResultado: Color,
    val caraBola: Color = Color.White,
    val textoBola: Color = Color(0xFF14302E),
    val sobreBola: Color = Color.White,
    /** Un color por decena, como las bolas de un bombo. */
    val bolas: List<Color>,
    val radio: Dp = 16.dp,
    val decorado: Decorado = Decorado.NINGUNO,
) {
    fun bola(numero: Int): Color = bolas[numero / 10 % bolas.size]
}

/** Lo que se dibuja detrás de las pantallas (ver Fondo.kt). */
enum class Decorado { NINGUNO, NIEVE, BOMBILLAS, REJILLA, PUNTOS }

val LocalEstilo = staticCompositionLocalOf { estilos.first() }

/** Estilo en uso. */
val estilo: Estilo
    @Composable @ReadOnlyComposable get() = LocalEstilo.current

private val LocalAnimado = staticCompositionLocalOf { true }

/** Si hay que mover las cosas. Se puede quitar en el selector de estilo. */
val animado: Boolean
    @Composable @ReadOnlyComposable get() = LocalAnimado.current

val esquinas: Shape
    @Composable @ReadOnlyComposable get() = RoundedCornerShape(estilo.radio)

@Composable
fun TemaBingo(elegido: Estilo, animaciones: Boolean, contenido: @Composable () -> Unit) {
    val outfit = FontFamily(
        Font(Res.font.outfit_normal, FontWeight.Normal),
        Font(Res.font.outfit_semi, FontWeight.SemiBold),
        Font(Res.font.outfit_negrita, FontWeight.Bold),
    )
    CompositionLocalProvider(LocalEstilo provides elegido, LocalAnimado provides animaciones) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = elegido.principal,
                onPrimary = elegido.sobrePrincipal,
                background = elegido.fondo,
                onBackground = elegido.sobreFondo,
                surface = elegido.panel,
                onSurface = elegido.texto,
                onSurfaceVariant = elegido.textoSuave,
                surfaceContainerHigh = elegido.panel,
                surfaceContainerHighest = elegido.hueco,
                outline = elegido.textoSuave,
                error = elegido.mal,
            ),
            typography = Typography().conLetra(outfit),
            content = contenido,
        )
    }
}

private fun Typography.conLetra(familia: FontFamily): Typography {
    fun TextStyle.f() = copy(fontFamily = familia)
    return Typography(
        displayLarge.f(), displayMedium.f(), displaySmall.f(),
        headlineLarge.f(), headlineMedium.f(), headlineSmall.f(),
        titleLarge.f(), titleMedium.f(), titleSmall.f(),
        bodyLarge.f(), bodyMedium.f(), bodySmall.f(),
        labelLarge.f(), labelMedium.f(), labelSmall.f(),
    )
}
