package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.PaperDye
import com.example.game.PaperSkin
import com.example.game.PlayerExpression
import com.example.game.ShockwaveStyle
import com.example.game.drawPaperCreature
import com.example.game.drawShockwaveRing
import com.example.ui.theme.BrassEdge
import com.example.ui.theme.BrassShine
import com.example.ui.theme.KraftShadow
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PressedIvory
import com.example.ui.theme.StitchedBrown
import com.example.ui.theme.WarmInk

/**
 * Tactile cut-cardstock card with layered offset drop shadow and optional stitched edge.
 */
@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = PressedIvory,
    borderColor: Color = StitchedBrown.copy(alpha = 0.45f),
    shadowColor: Color = WarmInk.copy(alpha = 0.14f),
    cornerRadius: Dp = 20.dp,
    shadowOffsetDp: Dp = 4.dp,
    stitched: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier) {
        // Cut-paper offset shadow slab
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffsetDp * 0.5f, y = shadowOffsetDp)
                .background(shadowColor, RoundedCornerShape(cornerRadius)),
        )
        Surface(
            color = backgroundColor,
            shape = RoundedCornerShape(cornerRadius),
            border = BorderStroke(1.5.dp, borderColor),
            modifier = Modifier
                .fillMaxSizeIfNeeded(false)
                .let { base ->
                    if (stitched) {
                        base.drawBehind {
                            val pad = 6.dp.toPx()
                            drawRoundRect(
                                color = borderColor.copy(alpha = 0.45f),
                                topLeft = Offset(pad, pad),
                                size = Size(size.width - pad * 2, size.height - pad * 2),
                                cornerRadius = CornerRadius((cornerRadius - 4.dp).toPx()),
                                style = Stroke(
                                    width = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
                                ),
                            )
                        }
                    } else base
                },
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(contentPadding),
                content = content,
            )
        }
    }
}

private fun Modifier.fillMaxSizeIfNeeded(needed: Boolean) = if (needed) fillMaxSize() else this

/**
 * Tactile 3D paper-stack button with spring depress feedback and guaranteed >= 48dp hit target.
 */
@Composable
fun PaperButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = PaperWhite,
    shadowColor: Color = WarmInk.copy(alpha = 0.35f),
    icon: ImageVector? = null,
    height: Dp = 54.dp,
    cornerRadius: Dp = 18.dp,
    testTag: String = "",
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val offsetY by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = spring(stiffness = 600f),
        label = "btn_press",
    )
    val baseHeight = height.coerceAtLeast(48.dp)

    Box(
        modifier = modifier
            .height(baseHeight + 4.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    ) {
        // Bottom cardstock thickness ledge
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .background(
                    if (enabled) shadowColor else KraftShadow,
                    RoundedCornerShape(cornerRadius),
                ),
        )
        // Top tactile face
        Surface(
            color = if (enabled) containerColor else KraftShadow,
            contentColor = contentColor,
            shape = RoundedCornerShape(cornerRadius),
            border = BorderStroke(1.5.dp, PaperWhite.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp)
                .offset(y = offsetY)
                .clip(RoundedCornerShape(cornerRadius))
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = PaperWhite),
                    onClick = onClick,
                ),
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 18.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Brass brad circular icon button with guaranteed 48dp touch target.
 */
@Composable
fun BrassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = WarmInk,
    backgroundColor: Color = BrassShine,
    borderColor: Color = BrassEdge,
    visualSize: Dp = 40.dp,
    testTag: String = "",
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription },
    ) {
        Box(
            modifier = Modifier
                .size(visualSize)
                .offset(y = 2.dp)
                .background(WarmInk.copy(alpha = 0.25f), CircleShape),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(visualSize)
                .background(backgroundColor, CircleShape)
                .border(2.dp, borderColor, CircleShape),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun SkinPreviewCanvas(
    skin: PaperSkin,
    dye: PaperDye,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    expression: PlayerExpression = PlayerExpression.CALM,
    rotationDeg: Float = 0f,
    showBadgeRing: Boolean = true,
) {
    Canvas(modifier = modifier) {
        val r = (minOf(size.width, size.height) * 0.42f) * scale
        drawPaperCreature(
            skin = skin,
            dye = dye,
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            radius = r,
            rotationDeg = rotationDeg,
            expression = expression,
            shadowOffset = Offset(r * 0.12f, r * 0.18f),
            showBadgeRing = showBadgeRing,
        )
    }
}

@Composable
fun ShockwavePreviewCanvas(
    style: ShockwaveStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val r = minOf(size.width, size.height) * 0.37f
        drawShockwaveRing(
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            radius = r,
            alpha = 0.95f,
            style = style,
            color = color,
            strokeScale = 0.65f,
        )
    }
}

/**
 * Subtle cutting-mat & cream craft paper grain backdrop drawn natively for zero bloat.
 */
fun Modifier.craftTableBackdrop(): Modifier = this.drawBehind {
    val gridStep = 28.dp.toPx()
    var x = 0f
    while (x < size.width) {
        drawLine(
            color = Color(0xFF9E876C).copy(alpha = 0.08f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1.dp.toPx(),
        )
        x += gridStep
    }
    var y = 0f
    while (y < size.height) {
        drawLine(
            color = Color(0xFF9E876C).copy(alpha = 0.08f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
        )
        y += gridStep
    }
    // Warm sunlit vignette corners
    drawCircle(
        color = Color(0xFFE7D3B5).copy(alpha = 0.35f),
        radius = size.maxDimension * 0.45f,
        center = Offset(size.width * 0.1f, size.height * 0.05f),
    )
    drawCircle(
        color = Color(0xFFFBE9D0).copy(alpha = 0.42f),
        radius = size.maxDimension * 0.42f,
        center = Offset(size.width * 0.92f, size.height * 0.88f),
    )
}
