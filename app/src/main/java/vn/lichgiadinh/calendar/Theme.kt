package vn.lichgiadinh.calendar

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Jade = Color(0xFF00695B)
val JadeBright = Color(0xFF39C9AE)
val Ink = Color(0xFF132D29)
val Paper = Color(0xFFF4F8F6)
private val night = Color(0xFF0F1E1B)
private val nightInk = Color(0xFFE3EEEB)

@Composable
fun CalendarTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colors = if (dark) darkColorScheme(
        primary = JadeBright, onPrimary = night, primaryContainer = Color(0xFF15473F),
        onPrimaryContainer = Color(0xFFC5F1E7), background = night, onBackground = nightInk,
        surface = night, onSurface = nightInk, surfaceVariant = Color(0xFF253935), onSurfaceVariant = Color(0xFFB7CBC5),
        outline = Color(0xFF6A8C83), error = Color(0xFFFFB4A9)
    ) else lightColorScheme(
        primary = Jade, onPrimary = Color.White, primaryContainer = Color(0xFFC3ECDF),
        onPrimaryContainer = Color(0xFF073C34), background = Paper, onBackground = Ink,
        surface = Color.White, onSurface = Ink, surfaceVariant = Color(0xFFE1EBE7), onSurfaceVariant = Color(0xFF405852),
        outline = Color(0xFF708780), error = Color(0xFFB3261E)
    )
    val themed = colors.copy(
        secondaryContainer = colors.primaryContainer,
        onSecondaryContainer = colors.onPrimaryContainer,
        secondary = colors.primary,
        surfaceContainer = colors.surface,
        surfaceContainerHigh = colors.surfaceVariant
    )
    MaterialTheme(colorScheme = themed, content = content)
}
