package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val AlHaqqDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = EmeraldObsidian,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = GoldBright,
    secondary = EmeraldJade,
    onSecondary = EmeraldObsidian,
    secondaryContainer = EmeraldCardElevated,
    onSecondaryContainer = EmeraldMint,
    tertiary = AmberWarm,
    onTertiary = Color.White,
    background = EmeraldObsidian,
    onBackground = TextOnDark,
    surface = EmeraldSurface,
    onSurface = TextOnDark,
    surfaceVariant = EmeraldCard,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = EmeraldObsidian,
    surfaceContainerLow = EmeraldDeep,
    surfaceContainer = EmeraldSurface,
    surfaceContainerHigh = EmeraldCard,
    surfaceContainerHighest = EmeraldCardElevated,
    outline = EmeraldOutline,
    outlineVariant = Color(0xFF1A3A31),
    error = ErrorDark,
    onError = Color.White,
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFCA5A5)
)

private val AlHaqqLightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = GoldAccentLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = AmberWarm,
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = TextOnLight,
    surface = IvorySurface,
    onSurface = TextOnLight,
    surfaceVariant = IvoryCardVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = IvoryCard,
    surfaceContainerLow = IvorySurface,
    surfaceContainer = IvoryBackground,
    surfaceContainerHigh = IvoryCardVariant,
    surfaceContainerHighest = Color(0xFFE5DEC9),
    outline = IvoryOutline,
    outlineVariant = Color(0xFFE6DEC8),
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

val AlHaqqShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlHaqqTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AlHaqqDarkColorScheme else AlHaqqLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AlHaqqTypography,
        shapes = AlHaqqShapes,
        content = content
    )
}
