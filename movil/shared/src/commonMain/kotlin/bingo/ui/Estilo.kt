package bingo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import bingo.recursos.Res
import bingo.recursos.outfit_negrita
import bingo.recursos.outfit_normal
import bingo.recursos.outfit_semi
import org.jetbrains.compose.resources.Font

/**
 * Todos los colores de la app. Para añadir un estilo se crea otro [Estilo] y se pasa a [TemaBingo]:
 * las pantallas nunca usan un color directamente.
 */
class Estilo(
    val fondo: Color,
    val sobreFondo: Color,
    val sobreFondoSuave: Color,
    val panel: Color,
    val texto: Color,
    val textoSuave: Color,
    val hueco: Color,
    val principal: Color,
    val sobrePrincipal: Color,
    val aviso: Color,
    val sobreAviso: Color,
    val error: Color,
    /** Un color por decena, como las bolas de un bombo. */
    val bolas: List<Color>,
) {
    fun bola(numero: Int): Color = bolas[numero / 10 % bolas.size]
}

val estiloClasico = Estilo(
    fondo = Color(0xFF0B4F4A),
    sobreFondo = Color.White,
    sobreFondoSuave = Color(0xFFB9DAD5),
    panel = Color.White,
    texto = Color(0xFF14302E),
    textoSuave = Color(0xFF55706D),
    hueco = Color(0xFFE6EFED),
    principal = Color(0xFFC8321F),
    sobrePrincipal = Color.White,
    aviso = Color(0xFFFFC93C),
    sobreAviso = Color(0xFF14302E),
    error = Color(0xFFB3261E),
    bolas = listOf(
        Color(0xFFC8321F), Color(0xFF1F6FB2), Color(0xFF2E7D32), Color(0xFF7B3FA0), Color(0xFFB4570A),
        Color(0xFF00757F), Color(0xFFB02A6B), Color(0xFF4A4FB5), Color(0xFF6B5A00), Color(0xFF3F4A52),
    ),
)

private val LocalEstilo = staticCompositionLocalOf { estiloClasico }

/** Estilo en uso. */
val estilo: Estilo
    @Composable @ReadOnlyComposable get() = LocalEstilo.current

@Composable
fun TemaBingo(elegido: Estilo = estiloClasico, contenido: @Composable () -> Unit) {
    val outfit = FontFamily(
        Font(Res.font.outfit_normal, FontWeight.Normal),
        Font(Res.font.outfit_semi, FontWeight.SemiBold),
        Font(Res.font.outfit_negrita, FontWeight.Bold),
    )
    CompositionLocalProvider(LocalEstilo provides elegido) {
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
                error = elegido.error,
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
