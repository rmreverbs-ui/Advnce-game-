package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MathraColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestLeafLight,
    onPrimaryContainer = ForestDeep,
    secondary = SunGold,
    onSecondary = InkForest,
    secondaryContainer = WoodCream,
    onSecondaryContainer = WoodBark,
    tertiary = SkyAzure,
    onTertiary = Color.White,
    background = SkyCream,
    onBackground = InkForest,
    surface = WoodCream,
    onSurface = InkForest,
    surfaceVariant = Color(0xFFE2F4E6),
    onSurfaceVariant = MutedMoss,
    error = BerryCoral,
    onError = Color.White
)

private val MathraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun MathraAdventureTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MathraColorScheme,
        typography = Typography,
        shapes = MathraShapes,
        content = content
    )
}
