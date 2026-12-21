package io.github.linwinfan.openbox.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** 墨绿 + 琥珀的"百宝箱"配色 */
private val LightColors = lightColorScheme(
    primary = Color(0xFF00695C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF00201C),
    secondary = Color(0xFF6D4C41),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7C0B8),
    onSecondaryContainer = Color(0xFF261A14),
    tertiary = Color(0xFFFFB300),
    onTertiary = Color(0xFF3E2C00),
    background = Color(0xFFFFFBF5),
    onBackground = Color(0xFF1C1B1A),
    surface = Color(0xFFFFFBF5),
    onSurface = Color(0xFF1C1B1A),
    surfaceVariant = Color(0xFFEDE7E0),
    onSurfaceVariant = Color(0xFF4C453E),
    outline = Color(0xFF7E766E),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF80CBC4),
    onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF005048),
    onPrimaryContainer = Color(0xFFB2DFDB),
    secondary = Color(0xFFD7C0B8),
    onSecondary = Color(0xFF3B2921),
    secondaryContainer = Color(0xFF54433B),
    onSecondaryContainer = Color(0xFFD7C0B8),
    tertiary = Color(0xFFFFD54F),
    onTertiary = Color(0xFF3E2C00),
    background = Color(0xFF1A1C1A),
    onBackground = Color(0xFFE3E2DE),
    surface = Color(0xFF1A1C1A),
    onSurface = Color(0xFFE3E2DE),
    surfaceVariant = Color(0xFF4C453E),
    onSurfaceVariant = Color(0xFFD0C5BC),
    outline = Color(0xFF998F86),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

@Composable
fun OpenBoxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
