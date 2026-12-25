package vn.lichgiadinh.calendar

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

val Jade = Color(0xFF00695B)
val JadeBright = Color(0xFF39C9AE)
val Ink = Color(0xFF132D29)
val Paper = Color(0xFFF4F8F6)

enum class AppThemeMode(val label: String) {
    SYSTEM("Theo hệ thống"),
    LIGHT("Sáng"),
    DARK("Tối")
}

enum class AppPalette(
    val label: String,
    val lightPrimary: Color,
    val darkPrimary: Color
) {
    DO_SON("Đỏ son", Color(0xFFB3261E), Color(0xFFFFB4AB)),
    HO_PHACH("Hổ phách", Color(0xFF9A5B00), Color(0xFFFFCB8A)),
    HONG_SEN("Hồng sen", Color(0xFFA33B5B), Color(0xFFFFB1C8)),
    TIM_HUE("Tím Huế", Color(0xFF6B3FA0), Color(0xFFD6BBFA)),
    XANH_LAM("Xanh lam", Color(0xFF245C9E), Color(0xFFA6C8FF)),
    XANH_NGOC("Xanh ngọc", Jade, JadeBright),
    XANH_TRUC("Xanh trúc", Color(0xFF396A3B), Color(0xFFA2D5A5)),
    NAU_TRAM("Nâu trầm", Color(0xFF6E503A), Color(0xFFD9BBA3))
}

@Composable
fun CalendarTheme(
    mode: AppThemeMode = AppThemeMode.SYSTEM,
    palette: AppPalette = AppPalette.XANH_NGOC,
    content: @Composable () -> Unit
) {
    val dark = when (mode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
    val base = if (dark) Color(0xFF0F1514) else Color(0xFFF6F8F7)
    val background = if (dark) {
        palette.darkPrimary.copy(alpha = 0.06f).compositeOver(base)
    } else {
        palette.lightPrimary.copy(alpha = 0.04f).compositeOver(base)
    }
    val surface = if (dark) {
        palette.darkPrimary.copy(alpha = 0.09f).compositeOver(base)
    } else {
        palette.lightPrimary.copy(alpha = 0.015f).compositeOver(Color.White)
    }
    val primary = if (dark) palette.darkPrimary else palette.lightPrimary
    val onPrimary = if (dark) Color(0xFF0B1A18) else Color.White
    val primaryContainer = if (dark) {
        palette.darkPrimary.copy(alpha = 0.22f).compositeOver(surface)
    } else {
        palette.lightPrimary.copy(alpha = 0.14f).compositeOver(Color.White)
    }
    val onPrimaryContainer = if (dark) palette.darkPrimary else palette.lightPrimary
    val surfaceVariant = if (dark) {
        palette.darkPrimary.copy(alpha = 0.16f).compositeOver(surface)
    } else {
        palette.lightPrimary.copy(alpha = 0.10f).compositeOver(Color.White)
    }
    val onSurface = if (dark) Color(0xFFE3EEEB) else Ink
    val onSurfaceVariant = if (dark) Color(0xFFB7CBC5) else Color(0xFF405852)
    val outline = if (dark) {
        palette.darkPrimary.copy(alpha = 0.55f).compositeOver(surface)
    } else {
        palette.lightPrimary.copy(alpha = 0.55f).compositeOver(Color.White)
    }
    val colors = if (dark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            background = background,
            onBackground = onSurface,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            error = Color(0xFFFFB4A9)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            background = background,
            onBackground = onSurface,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            error = Color(0xFFB3261E)
        )
    }
    val themed = colors.copy(
        secondary = primary,
        onSecondary = onPrimary,
        secondaryContainer = primaryContainer,
        onSecondaryContainer = onPrimaryContainer,
        tertiary = primary,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceVariant
    )
    MaterialTheme(colorScheme = themed, content = content)
}
