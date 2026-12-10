package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NegeriMorfologiColorScheme = lightColorScheme(
    primary = PastelPurpleDeep,
    onPrimary = PureWhite,
    primaryContainer = PastelPurpleSoft,
    onPrimaryContainer = TextPrimary,
    secondary = SkyBlueDeep,
    onSecondary = PureWhite,
    secondaryContainer = SkyBlueSoft,
    onSecondaryContainer = TextPrimary,
    tertiary = SunnyYellowDeep,
    onTertiary = PureWhite,
    tertiaryContainer = SunnyYellow,
    onTertiaryContainer = TextPrimary,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = PastelPurpleSoft,
    onSurfaceVariant = TextSecondary,
    error = SoftPinkDeep,
    onError = PureWhite,
    errorContainer = SoftPinkSoft,
    onErrorContainer = TextPrimary,
    outline = TrailBorder
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun NegeriMorfologiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NegeriMorfologiColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
