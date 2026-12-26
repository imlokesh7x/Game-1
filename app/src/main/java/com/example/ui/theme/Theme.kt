package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PaperLightColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = PaperWhite,
    primaryContainer = ColorContainerTerracotta,
    onPrimaryContainer = TerracottaDark,
    secondary = CobaltInk,
    onSecondary = PaperWhite,
    secondaryContainer = ColorContainerCobalt,
    onSecondaryContainer = CobaltDark,
    tertiary = SageFern,
    onTertiary = PaperWhite,
    tertiaryContainer = ColorContainerSage,
    onTertiaryContainer = SageDark,
    background = CreamCardstock,
    onBackground = WarmInk,
    surface = PressedIvory,
    onSurface = WarmInk,
    surfaceVariant = KraftTan,
    onSurfaceVariant = SoftInk,
    outline = StitchedBrown,
    outlineVariant = KraftShadow,
    error = DangerCrimson,
    onError = PaperWhite,
)

private val ColorContainerTerracotta get() = androidx.compose.ui.graphics.Color(0xFFFBE1D6)
private val ColorContainerCobalt get() = androidx.compose.ui.graphics.Color(0xFFD9E9F4)
private val ColorContainerSage get() = androidx.compose.ui.graphics.Color(0xFFD9EEE4)

val PaperShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PapercrashTheme(
    content: @Composable () -> Unit,
) {
    // Intentionally preserve our cohesive sunlit paper diorama light palette
    MaterialTheme(
        colorScheme = PaperLightColorScheme,
        typography = Typography,
        shapes = PaperShapes,
        content = content,
    )
}
