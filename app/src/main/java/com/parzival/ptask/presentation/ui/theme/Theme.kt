package com.parzival.ptask.presentation.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.parzival.ptask.settings.*
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun PTaskTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    appColor: AppColor = AppColor.DYNAMIC,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        appColor != AppColor.DYNAMIC -> customScheme(appColor, darkTheme)
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalAppDarkTheme provides darkTheme) {
        MaterialTheme(colorScheme = colorScheme, typography = ExpressiveTypography, content = content)
    }
}

private fun customScheme(color: AppColor, dark: Boolean): androidx.compose.material3.ColorScheme {
    // primary / light container / dark primary / dark container
    val palette = when (color) {
        AppColor.BLUE -> listOf(0xFF315DA8, 0xFFD8E2FF, 0xFFADC6FF, 0xFF24457E)
        AppColor.GREEN -> listOf(0xFF386A3B, 0xFFBDF0B9, 0xFFA1D39B, 0xFF245126)
        AppColor.ORANGE -> listOf(0xFF9B421D, 0xFFFFDBCC, 0xFFFFB59A, 0xFF76300F)
        AppColor.PINK -> listOf(0xFF93476B, 0xFFFFD8E9, 0xFFFFB0D1, 0xFF753654)
        AppColor.MONOCHROME -> listOf(0xFF555555, 0xFFE2E2E2, 0xFFC6C6C6, 0xFF414141)
        else -> listOf(0xFF6750A4, 0xFFEADDFF, 0xFFD0BCFF, 0xFF4F378B)
    }.map { Color(it) }
    val p = palette[0]; val lightContainer = palette[1]; val darkPrimary = palette[2]; val darkContainer = palette[3]
    return if (dark) darkColorScheme(primary = darkPrimary, onPrimary = darkContainer,
        primaryContainer = darkContainer, onPrimaryContainer = lightContainer,
        secondary = darkPrimary, onSecondary = darkContainer, secondaryContainer = darkContainer, onSecondaryContainer = lightContainer,
        tertiary = darkPrimary, onTertiary = darkContainer, tertiaryContainer = darkContainer, onTertiaryContainer = lightContainer,
        surface = Color(0xFF141414), background = Color(0xFF141414), surfaceContainer = Color(0xFF222222),
        surfaceContainerLow = Color(0xFF1C1C1C), surfaceContainerHigh = Color(0xFF292929), surfaceContainerHighest = Color(0xFF343434),
        onSurface = Color(0xFFE6E6E6), onSurfaceVariant = Color(0xFFC8C8C8), onBackground = Color(0xFFE6E6E6))
    else lightColorScheme(primary = p, onPrimary = Color.White, primaryContainer = lightContainer, onPrimaryContainer = darkContainer,
        secondary = p, onSecondary = Color.White, secondaryContainer = lightContainer, onSecondaryContainer = darkContainer,
        tertiary = p, onTertiary = Color.White, tertiaryContainer = lightContainer, onTertiaryContainer = darkContainer,
        surface = Color(0xFFFAFAFA), background = Color(0xFFFAFAFA), surfaceContainer = Color(0xFFF0F0F0),
        surfaceContainerLow = Color(0xFFF5F5F5), surfaceContainerHigh = Color(0xFFEAEAEA), surfaceContainerHighest = Color(0xFFE2E2E2),
        onSurface = Color(0xFF202020), onSurfaceVariant = Color(0xFF505050), onBackground = Color(0xFF202020))
}
