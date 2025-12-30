package cn.programcx.austlogin.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import cn.programcx.austlogin.data.model.DarkMode
import cn.programcx.austlogin.data.model.ThemeColor

// 蓝色主题
private val BlueLightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    secondary = BlueGrey40,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7E3F8),
    onSecondaryContainer = Color(0xFF101C2B),
    tertiary = Color(0xFF6B5778),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF2DAFF),
    onTertiaryContainer = Color(0xFF251431),
    error = ErrorRed,
    background = Color(0xFFFDFCFF),
    onBackground = Color(0xFF1A1C1E),
    surface = Color(0xFFFDFCFF),
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFDFE2EB),
    onSurfaceVariant = Color(0xFF43474E)
)

private val BlueDarkColorScheme = darkColorScheme(
    primary = Blue80,
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF004880),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = BlueGrey80,
    onSecondary = Color(0xFF253140),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD7E3F8),
    tertiary = Color(0xFFD6BEE4),
    onTertiary = Color(0xFF3B2948),
    tertiaryContainer = Color(0xFF523F5F),
    onTertiaryContainer = Color(0xFFF2DAFF),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF1A1C1E),
    onBackground = Color(0xFFE2E2E6),
    surface = Color(0xFF1A1C1E),
    onSurface = Color(0xFFE2E2E6),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C6CF)
)

// 紫色主题
private val PurpleLightColorScheme = lightColorScheme(
    primary = Purple40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3E5F5),
    onPrimaryContainer = Color(0xFF4A0072),
    secondary = PurpleGrey40,
    onSecondary = Color.White,
    error = ErrorRed,
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F)
)

private val PurpleDarkColorScheme = darkColorScheme(
    primary = Purple80,
    onPrimary = Color(0xFF4A0072),
    primaryContainer = Color(0xFF6A1B9A),
    onPrimaryContainer = Color(0xFFF3E5F5),
    secondary = PurpleGrey80,
    onSecondary = Color(0xFF332D41),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF1C1B1F),
    surface = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5)
)

// 绿色主题
private val GreenLightColorScheme = lightColorScheme(
    primary = Green40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF1B5E20),
    secondary = GreenGrey40,
    onSecondary = Color.White,
    error = ErrorRed,
    background = Color(0xFFFDFDF5),
    surface = Color(0xFFFDFDF5),
    onBackground = Color(0xFF1A1C18),
    onSurface = Color(0xFF1A1C18)
)

private val GreenDarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = Color(0xFF1B5E20),
    primaryContainer = Color(0xFF2E7D32),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = GreenGrey80,
    onSecondary = Color(0xFF2D3B2D),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF1A1C18),
    surface = Color(0xFF1A1C18),
    onBackground = Color(0xFFE2E3DB),
    onSurface = Color(0xFFE2E3DB)
)

// 橙色主题
private val OrangeLightColorScheme = lightColorScheme(
    primary = Orange40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0B2),
    onPrimaryContainer = Color(0xFFE65100),
    secondary = OrangeGrey40,
    onSecondary = Color.White,
    error = ErrorRed,
    background = Color(0xFFFFFBF7),
    surface = Color(0xFFFFFBF7),
    onBackground = Color(0xFF1F1B16),
    onSurface = Color(0xFF1F1B16)
)

private val OrangeDarkColorScheme = darkColorScheme(
    primary = Orange80,
    onPrimary = Color(0xFFE65100),
    primaryContainer = Color(0xFFEF6C00),
    onPrimaryContainer = Color(0xFFFFE0B2),
    secondary = OrangeGrey80,
    onSecondary = Color(0xFF3D3228),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF1F1B16),
    surface = Color(0xFF1F1B16),
    onBackground = Color(0xFFEAE1D9),
    onSurface = Color(0xFFEAE1D9)
)

// 粉色主题
private val PinkLightColorScheme = lightColorScheme(
    primary = Pink40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE4EC),
    onPrimaryContainer = Color(0xFF880E4F),
    secondary = PinkGrey40,
    onSecondary = Color.White,
    error = ErrorRed,
    background = Color(0xFFFFFBFF),
    surface = Color(0xFFFFFBFF),
    onBackground = Color(0xFF1F1A1D),
    onSurface = Color(0xFF1F1A1D)
)

private val PinkDarkColorScheme = darkColorScheme(
    primary = Pink80,
    onPrimary = Color(0xFF880E4F),
    primaryContainer = Color(0xFFAD1457),
    onPrimaryContainer = Color(0xFFFCE4EC),
    secondary = PinkGrey80,
    onSecondary = Color(0xFF492532),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF1F1A1D),
    surface = Color(0xFF1F1A1D),
    onBackground = Color(0xFFEAE0E4),
    onSurface = Color(0xFFEAE0E4)
)

// 青碧色主题
private val TealLightColorScheme = lightColorScheme(
    primary = Teal40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF004D40),
    secondary = TealGrey40,
    onSecondary = Color.White,
    error = ErrorRed,
    background = Color(0xFFFAFDFC),
    surface = Color(0xFFFAFDFC),
    onBackground = Color(0xFF191C1C),
    onSurface = Color(0xFF191C1C)
)

private val TealDarkColorScheme = darkColorScheme(
    primary = Teal80,
    onPrimary = Color(0xFF004D40),
    primaryContainer = Color(0xFF00695C),
    onPrimaryContainer = Color(0xFFB2DFDB),
    secondary = TealGrey80,
    onSecondary = Color(0xFF2D3B39),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF191C1C),
    surface = Color(0xFF191C1C),
    onBackground = Color(0xFFE0E3E2),
    onSurface = Color(0xFFE0E3E2)
)

@Composable
fun AUSTLoginTheme(
    themeColor: ThemeColor = ThemeColor.BLUE,
    darkMode: DarkMode = DarkMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDarkTheme = when (darkMode) {
        DarkMode.LIGHT -> false
        DarkMode.DARK -> true
        DarkMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when (themeColor) {
        ThemeColor.BLUE -> if (isDarkTheme) BlueDarkColorScheme else BlueLightColorScheme
        ThemeColor.PURPLE -> if (isDarkTheme) PurpleDarkColorScheme else PurpleLightColorScheme
        ThemeColor.GREEN -> if (isDarkTheme) GreenDarkColorScheme else GreenLightColorScheme
        ThemeColor.ORANGE -> if (isDarkTheme) OrangeDarkColorScheme else OrangeLightColorScheme
        ThemeColor.PINK -> if (isDarkTheme) PinkDarkColorScheme else PinkLightColorScheme
        ThemeColor.TEAL -> if (isDarkTheme) TealDarkColorScheme else TealLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}