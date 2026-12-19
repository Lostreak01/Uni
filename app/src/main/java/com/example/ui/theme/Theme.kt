package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalProfilePalette = staticCompositionLocalOf { ProfilePalettes.first() }

private val UniverseShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun LittleUniverseTheme(
    themeId: String = "cotton_candy",
    quietMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = paletteForId(themeId)
    val colorScheme = if (quietMode) {
        darkColorScheme(
            primary = palette.primarySoft,
            onPrimary = DuskBerry,
            primaryContainer = Color(0xFF4A3D61),
            onPrimaryContainer = PureCloud,
            secondary = SoftLavender,
            onSecondary = DuskBerry,
            secondaryContainer = Color(0xFF413655),
            onSecondaryContainer = PureCloud,
            tertiary = SoftSunshine,
            onTertiary = DuskBerry,
            background = DuskBerry,
            onBackground = Color(0xFFF6F1FC),
            surface = DuskSurface,
            onSurface = Color(0xFFF6F1FC),
            surfaceVariant = DuskCard,
            onSurfaceVariant = Color(0xFFD2C7E1),
            outline = Color(0xFF5A4C70),
            outlineVariant = Color(0xFF453958)
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = PureCloud,
            primaryContainer = palette.primarySoft,
            onPrimaryContainer = CocoaInk,
            secondary = palette.secondary,
            onSecondary = PureCloud,
            secondaryContainer = LavenderMist,
            onSecondaryContainer = CocoaInk,
            tertiary = palette.tertiary,
            onTertiary = CocoaInk,
            tertiaryContainer = SoftSunshine,
            onTertiaryContainer = CocoaInk,
            background = WarmCream,
            onBackground = CocoaInk,
            surface = PureCloud,
            onSurface = CocoaInk,
            surfaceVariant = BlushCream,
            onSurfaceVariant = CocoaMuted,
            outline = Color(0xFFD8CBE6),
            outlineVariant = SoftDivider
        )
    }

    CompositionLocalProvider(LocalProfilePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = UniverseShapes,
            content = content
        )
    }
}
