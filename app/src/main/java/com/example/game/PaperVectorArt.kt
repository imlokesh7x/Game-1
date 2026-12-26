package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.example.ui.theme.BrassEdge
import com.example.ui.theme.BrassShine
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.MarigoldFoil
import com.example.ui.theme.MarigoldLight
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PressedIvory
import com.example.ui.theme.WarmInk
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Draws a handcrafted multi-layered origami creature token with directional paper drop shadow,
 * fold creases, stitched details, and reactive facial expressions.
 */
fun DrawScope.drawPaperCreature(
    skin: PaperSkin,
    dye: PaperDye,
    center: Offset,
    radius: Float,
    rotationDeg: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    expression: PlayerExpression = PlayerExpression.CALM,
    flashAlpha: Float = 0f,
    shadowOffset: Offset = Offset(radius * 0.14f, radius * 0.22f),
    showBadgeRing: Boolean = true,
) {
    // Grounded soft paper shadow (independent of token rotation so craft-lamp direction stays real)
    drawCircle(
        color = Color(0xFF1A1410).copy(alpha = 0.24f),
        radius = radius * 1.06f * ((scaleX + scaleY) * 0.5f),
        center = center + shadowOffset,
    )

    translate(left = center.x, top = center.y) {
        rotate(degrees = rotationDeg) {
            scale(scaleX = scaleX, scaleY = scaleY) {
                // Stitched cardstock backing disc for crystal-clear arena readability & hitbox clarity
                if (showBadgeRing) {
                    drawCircle(
                        color = PressedIvory,
                        radius = radius * 1.02f,
                        center = Offset.Zero,
                    )
                    drawCircle(
                        color = dye.primary,
                        radius = radius * 0.90f,
                        center = Offset.Zero,
                    )
                    drawCircle(
                        color = PressedIvory.copy(alpha = 0.72f),
                        radius = radius * 0.80f,
                        center = Offset.Zero,
                        style = Stroke(
                            width = radius * 0.045f,
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(radius * 0.16f, radius * 0.13f),
                                0f,
                            ),
                        ),
                    )
                }

                when (skin) {
                    PaperSkin.FOX -> drawOrigamiFox(dye, radius, expression)
                    PaperSkin.BEETLE -> drawCardstockBeetle(dye, radius, expression)
                    PaperSkin.MOTH -> drawFeltMoth(dye, radius, expression)
                    PaperSkin.KOI -> drawPaperKoi(dye, radius, expression)
                    PaperSkin.OWL -> drawKraftOwl(dye, radius, expression)
                    PaperSkin.FROG -> drawAccordionFrog(dye, radius, expression)
                }

                // Impact paper-white flash overlay
                if (flashAlpha > 0.01f) {
                    drawCircle(
                        color = PaperWhite.copy(alpha = flashAlpha.coerceIn(0f, 0.85f)),
                        radius = radius * 1.02f,
                        center = Offset.Zero,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawOrigamiFox(dye: PaperDye, r: Float, expr: PlayerExpression) {
    val cream = PaperWhite
    // Left Ear
    val leftEar = Path().apply {
        moveTo(-r * 0.62f, -r * 0.10f)
        lineTo(-r * 0.56f, -r * 0.92f)
        lineTo(-r * 0.12f, -r * 0.44f)
        close()
    }
    drawPath(leftEar, color = dye.primary)
    drawPath(leftEar, color = WarmInk.copy(alpha = 0.55f), style = Stroke(r * 0.055f, join = StrokeJoin.Round))
    val leftInner = Path().apply {
        moveTo(-r * 0.51f, -r * 0.25f)
        lineTo(-r * 0.48f, -r * 0.72f)
        lineTo(-r * 0.23f, -r * 0.43f)
        close()
    }
    drawPath(leftInner, color = cream)

    // Right Ear
    val rightEar = Path().apply {
        moveTo(r * 0.62f, -r * 0.10f)
        lineTo(r * 0.56f, -r * 0.92f)
        lineTo(r * 0.12f, -r * 0.44f)
        close()
    }
    drawPath(rightEar, color = dye.highlight)
    drawPath(rightEar, color = WarmInk.copy(alpha = 0.55f), style = Stroke(r * 0.055f, join = StrokeJoin.Round))
    val rightInner = Path().apply {
        moveTo(r * 0.51f, -r * 0.25f)
        lineTo(r * 0.48f, -r * 0.72f)
        lineTo(r * 0.23f, -r * 0.43f)
        close()
    }
    drawPath(rightInner, color = cream)

    // Origami Fox Head Diamond (left shadow half, right highlight half)
    val leftHead = Path().apply {
        moveTo(0f, -r * 0.52f)
        lineTo(-r * 0.78f, r * 0.04f)
        lineTo(0f, r * 0.66f)
        close()
    }
    val rightHead = Path().apply {
        moveTo(0f, -r * 0.52f)
        lineTo(r * 0.78f, r * 0.04f)
        lineTo(0f, r * 0.66f)
        close()
    }
    drawPath(leftHead, color = dye.primary)
    drawPath(rightHead, color = dye.highlight)

    // Cream Snout Cheeks
    val leftCheek = Path().apply {
        moveTo(-r * 0.78f, r * 0.04f)
        lineTo(-r * 0.20f, r * 0.10f)
        lineTo(0f, r * 0.66f)
        close()
    }
    val rightCheek = Path().apply {
        moveTo(r * 0.78f, r * 0.04f)
        lineTo(r * 0.20f, r * 0.10f)
        lineTo(0f, r * 0.66f)
        close()
    }
    drawPath(leftCheek, color = cream.copy(alpha = 0.94f))
    drawPath(rightCheek, color = cream)

    // Outer outline & center fold crease
    val outline = Path().apply {
        moveTo(0f, -r * 0.52f)
        lineTo(-r * 0.78f, r * 0.04f)
        lineTo(0f, r * 0.66f)
        lineTo(r * 0.78f, r * 0.04f)
        close()
    }
    drawPath(outline, color = WarmInk.copy(alpha = 0.6f), style = Stroke(r * 0.055f, join = StrokeJoin.Round))
    drawLine(
        color = dye.shadow.copy(alpha = 0.45f),
        start = Offset(0f, -r * 0.50f),
        end = Offset(0f, r * 0.58f),
        strokeWidth = r * 0.04f,
    )

    // Nose
    val nose = Path().apply {
        moveTo(-r * 0.14f, r * 0.42f)
        lineTo(r * 0.14f, r * 0.42f)
        lineTo(0f, r * 0.66f)
        close()
    }
    drawPath(nose, color = WarmInk)

    drawPaperEyes(
        leftCenter = Offset(-r * 0.27f, r * 0.02f),
        rightCenter = Offset(r * 0.27f, r * 0.02f),
        eyeRadius = r * 0.095f,
        expr = expr,
    )
}

private fun DrawScope.drawCardstockBeetle(dye: PaperDye, r: Float, expr: PlayerExpression) {
    // Side folded legs
    val legStroke = Stroke(r * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val legColor = dye.shadow
    for (dir in listOf(-1f, 1f)) {
        drawLine(legColor, Offset(dir * r * 0.52f, -r * 0.2f), Offset(dir * r * 0.90f, -r * 0.42f), legStroke.width, StrokeCap.Round)
        drawLine(legColor, Offset(dir * r * 0.56f, r * 0.15f), Offset(dir * r * 0.94f, r * 0.12f), legStroke.width, StrokeCap.Round)
        drawLine(legColor, Offset(dir * r * 0.44f, r * 0.48f), Offset(dir * r * 0.78f, r * 0.74f), legStroke.width, StrokeCap.Round)
    }

    // Pinching Horns (top)
    val leftHorn = Path().apply {
        moveTo(-r * 0.24f, -r * 0.46f)
        lineTo(-r * 0.48f, -r * 0.90f)
        lineTo(-r * 0.14f, -r * 0.80f)
        lineTo(-r * 0.06f, -r * 0.46f)
        close()
    }
    val rightHorn = Path().apply {
        moveTo(r * 0.24f, -r * 0.46f)
        lineTo(r * 0.48f, -r * 0.90f)
        lineTo(r * 0.14f, -r * 0.80f)
        lineTo(r * 0.06f, -r * 0.46f)
        close()
    }
    drawPath(leftHorn, color = BrassShine)
    drawPath(rightHorn, color = MarigoldFoil)
    drawPath(leftHorn, color = BrassEdge, style = Stroke(r * 0.05f, join = StrokeJoin.Round))
    drawPath(rightHorn, color = BrassEdge, style = Stroke(r * 0.05f, join = StrokeJoin.Round))

    // Faceted Shell (left & right wing plates)
    val leftWing = Path().apply {
        moveTo(0f, -r * 0.20f)
        lineTo(-r * 0.58f, -r * 0.10f)
        lineTo(-r * 0.62f, r * 0.36f)
        lineTo(-r * 0.26f, r * 0.72f)
        lineTo(0f, r * 0.76f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(0f, -r * 0.20f)
        lineTo(r * 0.58f, -r * 0.10f)
        lineTo(r * 0.62f, r * 0.36f)
        lineTo(r * 0.26f, r * 0.72f)
        lineTo(0f, r * 0.76f)
        close()
    }
    drawPath(leftWing, color = dye.primary)
    drawPath(rightWing, color = dye.highlight)
    drawPath(leftWing, color = WarmInk.copy(alpha = 0.55f), style = Stroke(r * 0.05f, join = StrokeJoin.Round))
    drawPath(rightWing, color = WarmInk.copy(alpha = 0.55f), style = Stroke(r * 0.05f, join = StrokeJoin.Round))

    // Decorative gold foil stripe on shell
    drawLine(
        color = PaperWhite.copy(alpha = 0.55f),
        start = Offset(-r * 0.24f, r * 0.02f),
        end = Offset(-r * 0.24f, r * 0.56f),
        strokeWidth = r * 0.05f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = PaperWhite.copy(alpha = 0.72f),
        start = Offset(r * 0.24f, r * 0.02f),
        end = Offset(r * 0.24f, r * 0.56f),
        strokeWidth = r * 0.05f,
        cap = StrokeCap.Round,
    )

    // Head Cap
    val head = Path().apply {
        moveTo(-r * 0.42f, -r * 0.16f)
        lineTo(-r * 0.32f, -r * 0.54f)
        lineTo(r * 0.32f, -r * 0.54f)
        lineTo(r * 0.42f, -r * 0.16f)
        close()
    }
    drawPath(head, color = dye.shadow)
    drawPath(head, color = WarmInk.copy(alpha = 0.6f), style = Stroke(r * 0.05f, join = StrokeJoin.Round))

    // Brass brad pin in middle of back
    drawCircle(BrassShine, r * 0.12f, Offset(0f, r * 0.26f))
    drawCircle(BrassEdge, r * 0.12f, Offset(0f, r * 0.26f), style = Stroke(r * 0.035f))

    drawPaperEyes(
        leftCenter = Offset(-r * 0.18f, -r * 0.34f),
        rightCenter = Offset(r * 0.18f, -r * 0.34f),
        eyeRadius = r * 0.085f,
        expr = expr,
        lightSclera = true,
    )
}

private fun DrawScope.drawFeltMoth(dye: PaperDye, r: Float, expr: PlayerExpression) {
    // Scalloped upper wings
    val leftWing = Path().apply {
        moveTo(0f, -r * 0.12f)
        cubicTo(-r * 0.48f, -r * 0.78f, -r * 1.05f, -r * 0.34f, -r * 0.78f, r * 0.22f)
        cubicTo(-r * 0.92f, r * 0.54f, -r * 0.50f, r * 0.80f, -r * 0.10f, r * 0.48f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(0f, -r * 0.12f)
        cubicTo(r * 0.48f, -r * 0.78f, r * 1.05f, -r * 0.34f, r * 0.78f, r * 0.22f)
        cubicTo(r * 0.92f, r * 0.54f, r * 0.50f, r * 0.80f, r * 0.10f, r * 0.48f)
        close()
    }
    drawPath(leftWing, color = dye.primary)
    drawPath(rightWing, color = dye.highlight)
    drawPath(leftWing, color = WarmInk.copy(alpha = 0.5f), style = Stroke(r * 0.05f, join = StrokeJoin.Round))
    drawPath(rightWing, color = WarmInk.copy(alpha = 0.5f), style = Stroke(r * 0.05f, join = StrokeJoin.Round))

    // Wing felt eye-spots
    drawCircle(PaperWhite, r * 0.17f, Offset(-r * 0.48f, -r * 0.02f))
    drawCircle(MarigoldFoil, r * 0.10f, Offset(-r * 0.48f, -r * 0.02f))
    drawCircle(PaperWhite, r * 0.17f, Offset(r * 0.48f, -r * 0.02f))
    drawCircle(MarigoldFoil, r * 0.10f, Offset(r * 0.48f, -r * 0.02f))

    // Feathery antennae
    for (dir in listOf(-1f, 1f)) {
        drawLine(
            color = MarigoldLight,
            start = Offset(dir * r * 0.12f, -r * 0.46f),
            end = Offset(dir * r * 0.38f, -r * 0.88f),
            strokeWidth = r * 0.09f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = WarmInk.copy(alpha = 0.65f),
            start = Offset(dir * r * 0.12f, -r * 0.46f),
            end = Offset(dir * r * 0.38f, -r * 0.88f),
            strokeWidth = r * 0.035f,
            cap = StrokeCap.Round,
        )
    }

    // Fluffy cream thorax/body
    drawRoundRect(
        color = PaperWhite,
        topLeft = Offset(-r * 0.24f, -r * 0.48f),
        size = Size(r * 0.48f, r * 1.12f),
        cornerRadius = CornerRadius(r * 0.24f, r * 0.24f),
    )
    drawRoundRect(
        color = WarmInk.copy(alpha = 0.55f),
        topLeft = Offset(-r * 0.24f, -r * 0.48f),
        size = Size(r * 0.48f, r * 1.12f),
        cornerRadius = CornerRadius(r * 0.24f, r * 0.24f),
        style = Stroke(r * 0.045f),
    )

    // Stitched abdomen ribs
    for (i in 0..2) {
        val y = r * (0.04f + i * 0.18f)
        drawLine(dye.shadow.copy(alpha = 0.45f), Offset(-r * 0.14f, y), Offset(r * 0.14f, y), r * 0.04f, StrokeCap.Round)
    }

    drawPaperEyes(
        leftCenter = Offset(-r * 0.10f, -r * 0.24f),
        rightCenter = Offset(r * 0.10f, -r * 0.24f),
        eyeRadius = r * 0.075f,
        expr = expr,
    )
}

private fun DrawScope.drawPaperKoi(dye: PaperDye, r: Float, expr: PlayerExpression) {
    // Ribbon fan tail
    val tail = Path().apply {
        moveTo(0f, r * 0.46f)
        lineTo(-r * 0.52f, r * 0.90f)
        lineTo(-r * 0.10f, r * 0.72f)
        lineTo(0f, r * 0.92f)
        lineTo(r * 0.10f, r * 0.72f)
        lineTo(r * 0.52f, r * 0.90f)
        close()
    }
    drawPath(tail, color = PaperWhite)
    drawPath(tail, color = dye.primary, style = Stroke(r * 0.055f, join = StrokeJoin.Round))

    // Side pectoral paper fins
    val leftFin = Path().apply {
        moveTo(-r * 0.34f, -r * 0.18f)
        lineTo(-r * 0.88f, r * 0.08f)
        lineTo(-r * 0.52f, r * 0.36f)
        close()
    }
    val rightFin = Path().apply {
        moveTo(r * 0.34f, -r * 0.18f)
        lineTo(r * 0.88f, r * 0.08f)
        lineTo(r * 0.52f, r * 0.36f)
        close()
    }
    drawPath(leftFin, color = dye.highlight)
    drawPath(rightFin, color = dye.primary)
    drawPath(leftFin, color = WarmInk.copy(alpha = 0.5f), style = Stroke(r * 0.045f, join = StrokeJoin.Round))
    drawPath(rightFin, color = WarmInk.copy(alpha = 0.5f), style = Stroke(r * 0.045f, join = StrokeJoin.Round))

    // Body teardrop
    val body = Path().apply {
        moveTo(0f, -r * 0.78f)
        cubicTo(r * 0.62f, -r * 0.44f, r * 0.52f, r * 0.34f, 0f, r * 0.62f)
        cubicTo(-r * 0.52f, r * 0.34f, -r * 0.62f, -r * 0.44f, 0f, -r * 0.78f)
        close()
    }
    drawPath(body, color = PaperWhite)

    // Koi calico paper patches
    val patchTop = Path().apply {
        moveTo(-r * 0.36f, -r * 0.24f)
        lineTo(r * 0.12f, -r * 0.66f)
        lineTo(r * 0.30f, -r * 0.06f)
        lineTo(-r * 0.18f, r * 0.04f)
        close()
    }
    drawPath(patchTop, color = dye.primary)
    val patchMid = Path().apply {
        moveTo(-r * 0.28f, r * 0.20f)
        lineTo(r * 0.26f, r * 0.12f)
        lineTo(r * 0.04f, r * 0.52f)
        close()
    }
    drawPath(patchMid, color = dye.highlight)

    drawPath(body, color = WarmInk.copy(alpha = 0.55f), style = Stroke(r * 0.055f, join = StrokeJoin.Round))

    // Center dorsal ridge
    drawLine(MarigoldFoil, Offset(0f, -r * 0.10f), Offset(0f, r * 0.48f), r * 0.065f, StrokeCap.Round)

    drawPaperEyes(
        leftCenter = Offset(-r * 0.28f, -r * 0.34f),
        rightCenter = Offset(r * 0.28f, -r * 0.34f),
        eyeRadius = r * 0.088f,
        expr = expr,
    )
}

private fun DrawScope.drawKraftOwl(dye: PaperDye, r: Float, expr: PlayerExpression) {
    // Wing flaps
    val leftWing = Path().apply {
        moveTo(-r * 0.44f, -r * 0.24f)
        lineTo(-r * 0.90f, r * 0.26f)
        lineTo(-r * 0.46f, r * 0.62f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(r * 0.44f, -r * 0.24f)
        lineTo(r * 0.90f, r * 0.26f)
        lineTo(r * 0.46f, r * 0.62f)
        close()
    }
    drawPath(leftWing, color = dye.shadow)
    drawPath(rightWing, color = dye.shadow)
    drawPath(leftWing, color = WarmInk.copy(alpha = 0.5f), style = Stroke(r * 0.045f, join = StrokeJoin.Round))
    drawPath(rightWing, color = WarmInk.copy(alpha = 0.5f), style = Stroke(r * 0.045f, join = StrokeJoin.Round))

    // Body hexagon with ear tufts
    val body = Path().apply {
        moveTo(-r * 0.62f, -r * 0.78f)
        lineTo(-r * 0.24f, -r * 0.56f)
        lineTo(r * 0.24f, -r * 0.56f)
        lineTo(r * 0.62f, -r * 0.78f)
        lineTo(r * 0.68f, r * 0.22f)
        lineTo(r * 0.34f, r * 0.72f)
        lineTo(-r * 0.34f, r * 0.72f)
        lineTo(-r * 0.68f, r * 0.22f)
        close()
    }
    drawPath(body, color = dye.primary)
    drawPath(body, color = WarmInk.copy(alpha = 0.55f), style = Stroke(r * 0.055f, join = StrokeJoin.Round))

    // Cream scallop belly
    drawCircle(PaperWhite, r * 0.44f, Offset(0f, r * 0.26f))
    // Feather scallops on belly
    for (row in 0..1) {
        for (col in -1..1) {
            if (row == 1 && col == 0) continue
            val sx = col * r * 0.20f
            val sy = r * (0.20f + row * 0.18f)
            drawArc(
                color = dye.highlight,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(sx - r * 0.09f, sy - r * 0.06f),
                size = Size(r * 0.18f, r * 0.12f),
                style = Stroke(r * 0.045f, cap = StrokeCap.Round),
            )
        }
    }

    // Large cream spectacle discs
    drawCircle(PaperWhite, r * 0.28f, Offset(-r * 0.26f, -r * 0.22f))
    drawCircle(PaperWhite, r * 0.28f, Offset(r * 0.26f, -r * 0.22f))
    drawCircle(WarmInk.copy(alpha = 0.45f), r * 0.28f, Offset(-r * 0.26f, -r * 0.22f), style = Stroke(r * 0.04f))
    drawCircle(WarmInk.copy(alpha = 0.45f), r * 0.28f, Offset(r * 0.26f, -r * 0.22f), style = Stroke(r * 0.04f))

    // Golden folded beak
    val beak = Path().apply {
        moveTo(-r * 0.14f, -r * 0.12f)
        lineTo(r * 0.14f, -r * 0.12f)
        lineTo(0f, r * 0.14f)
        close()
    }
    drawPath(beak, color = BrassShine)
    drawPath(beak, color = BrassEdge, style = Stroke(r * 0.045f, join = StrokeJoin.Round))

    drawPaperEyes(
        leftCenter = Offset(-r * 0.26f, -r * 0.22f),
        rightCenter = Offset(r * 0.26f, -r * 0.22f),
        eyeRadius = r * 0.115f,
        expr = expr,
    )
}

private fun DrawScope.drawAccordionFrog(dye: PaperDye, r: Float, expr: PlayerExpression) {
    // Hind springy accordion legs
    for (dir in listOf(-1f, 1f)) {
        val leg = Path().apply {
            moveTo(dir * r * 0.48f, r * 0.24f)
            lineTo(dir * r * 0.88f, r * 0.10f)
            lineTo(dir * r * 0.72f, r * 0.48f)
            lineTo(dir * r * 0.92f, r * 0.72f)
            lineTo(dir * r * 0.36f, r * 0.66f)
            close()
        }
        drawPath(leg, color = dye.shadow)
        drawPath(leg, color = WarmInk.copy(alpha = 0.5f), style = Stroke(r * 0.045f, join = StrokeJoin.Round))
    }

    // Wide frog face body
    drawOval(
        color = dye.primary,
        topLeft = Offset(-r * 0.76f, -r * 0.44f),
        size = Size(r * 1.52f, r * 1.16f),
    )
    drawOval(
        color = WarmInk.copy(alpha = 0.55f),
        topLeft = Offset(-r * 0.76f, -r * 0.44f),
        size = Size(r * 1.52f, r * 1.16f),
        style = Stroke(r * 0.055f),
    )

    // Cream smiling belly pouch
    drawOval(
        color = PaperWhite,
        topLeft = Offset(-r * 0.52f, r * 0.06f),
        size = Size(r * 1.04f, r * 0.56f),
    )

    // Top-mounted eye bumps
    for (dir in listOf(-1f, 1f)) {
        drawCircle(dye.highlight, r * 0.28f, Offset(dir * r * 0.38f, -r * 0.42f))
        drawCircle(WarmInk.copy(alpha = 0.55f), r * 0.28f, Offset(dir * r * 0.38f, -r * 0.42f), style = Stroke(r * 0.05f))
        drawCircle(PaperWhite, r * 0.20f, Offset(dir * r * 0.38f, -r * 0.42f))
    }

    // Rosy paper-punch cheeks
    drawCircle(Color(0xFFF29AA4).copy(alpha = 0.75f), r * 0.14f, Offset(-r * 0.48f, r * 0.16f))
    drawCircle(Color(0xFFF29AA4).copy(alpha = 0.75f), r * 0.14f, Offset(r * 0.48f, r * 0.16f))

    // Wide stitched grin
    drawArc(
        color = WarmInk,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(-r * 0.34f, -r * 0.10f),
        size = Size(r * 0.68f, r * 0.38f),
        style = Stroke(r * 0.06f, cap = StrokeCap.Round),
    )

    drawPaperEyes(
        leftCenter = Offset(-r * 0.38f, -r * 0.42f),
        rightCenter = Offset(r * 0.38f, -r * 0.42f),
        eyeRadius = r * 0.10f,
        expr = expr,
    )
}

private fun DrawScope.drawPaperEyes(
    leftCenter: Offset,
    rightCenter: Offset,
    eyeRadius: Float,
    expr: PlayerExpression,
    lightSclera: Boolean = false,
) {
    when (expr) {
        PlayerExpression.CALM, PlayerExpression.CELEBRATING -> {
            if (lightSclera) {
                drawCircle(PaperWhite, eyeRadius * 1.25f, leftCenter)
                drawCircle(PaperWhite, eyeRadius * 1.25f, rightCenter)
            }
            drawCircle(WarmInk, eyeRadius, leftCenter)
            drawCircle(WarmInk, eyeRadius, rightCenter)
            drawCircle(PaperWhite, eyeRadius * 0.38f, leftCenter + Offset(-eyeRadius * 0.3f, -eyeRadius * 0.3f))
            drawCircle(PaperWhite, eyeRadius * 0.38f, rightCenter + Offset(-eyeRadius * 0.3f, -eyeRadius * 0.3f))
        }
        PlayerExpression.AIMING -> {
            if (lightSclera) {
                drawCircle(PaperWhite, eyeRadius * 1.25f, leftCenter)
                drawCircle(PaperWhite, eyeRadius * 1.25f, rightCenter)
            }
            drawCircle(WarmInk, eyeRadius * 1.05f, leftCenter)
            drawCircle(WarmInk, eyeRadius * 1.05f, rightCenter)
            // Determined slanted paper brows
            val browW = eyeRadius * 1.55f
            drawLine(
                WarmInk,
                leftCenter + Offset(-browW * 0.65f, -eyeRadius * 1.15f),
                leftCenter + Offset(browW * 0.65f, -eyeRadius * 0.45f),
                eyeRadius * 0.55f,
                StrokeCap.Round,
            )
            drawLine(
                WarmInk,
                rightCenter + Offset(browW * 0.65f, -eyeRadius * 1.15f),
                rightCenter + Offset(-browW * 0.65f, -eyeRadius * 0.45f),
                eyeRadius * 0.55f,
                StrokeCap.Round,
            )
        }
        PlayerExpression.STUNNED -> {
            // Spiral / X paper cutouts!
            val d = eyeRadius * 0.95f
            for (c in listOf(leftCenter, rightCenter)) {
                val strokeColor = if (lightSclera) PaperWhite else WarmInk
                drawLine(strokeColor, c + Offset(-d, -d), c + Offset(d, d), eyeRadius * 0.5f, StrokeCap.Round)
                drawLine(strokeColor, c + Offset(d, -d), c + Offset(-d, d), eyeRadius * 0.5f, StrokeCap.Round)
            }
        }
    }
}

/**
 * Draws one of 4 distinct handcrafted cut-paper shockwave rings.
 */
fun DrawScope.drawShockwaveRing(
    center: Offset,
    radius: Float,
    alpha: Float,
    style: ShockwaveStyle,
    color: Color,
    strokeScale: Float = 1f,
) {
    if (alpha <= 0.01f || radius <= 2f) return
    val baseStroke = (7f * strokeScale).coerceAtLeast(3f)

    when (style) {
        ShockwaveStyle.DOILY -> {
            // Soft outer halo + scalloped lace ring
            drawCircle(
                color = color.copy(alpha = alpha * 0.22f),
                radius = radius,
                center = center,
            )
            val lobes = 18
            val path = Path()
            for (i in 0..lobes * 4) {
                val t = (i.toFloat() / (lobes * 4)) * (2f * PI.toFloat())
                val wave = 1f + 0.07f * sin(t * lobes)
                val px = center.x + cos(t) * radius * wave
                val py = center.y + sin(t) * radius * wave
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color = PaperWhite.copy(alpha = alpha * 0.9f), style = Stroke(baseStroke * 1.45f, join = StrokeJoin.Round))
            drawPath(path, color = color.copy(alpha = alpha), style = Stroke(baseStroke * 0.85f, join = StrokeJoin.Round))
        }
        ShockwaveStyle.SAWTOOTH -> {
            val teeth = 14
            val path = Path()
            for (i in 0 until teeth * 2) {
                val t = (i.toFloat() / (teeth * 2)) * (2f * PI.toFloat())
                val rad = if (i % 2 == 0) radius * 1.09f else radius * 0.88f
                val px = center.x + cos(t) * rad
                val py = center.y + sin(t) * rad
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color = color.copy(alpha = alpha * 0.16f))
            drawPath(path, color = PaperWhite.copy(alpha = alpha * 0.92f), style = Stroke(baseStroke * 1.35f, join = StrokeJoin.Miter))
            drawPath(path, color = color.copy(alpha = alpha), style = Stroke(baseStroke * 0.8f, join = StrokeJoin.Miter))
        }
        ShockwaveStyle.STITCHED -> {
            drawCircle(
                color = PaperWhite.copy(alpha = alpha * 0.8f),
                radius = radius,
                center = center,
                style = Stroke(
                    width = baseStroke * 1.2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f * strokeScale, 14f * strokeScale), 0f),
                ),
            )
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = radius * 0.86f,
                center = center,
                style = Stroke(
                    width = baseStroke * 0.85f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f * strokeScale, 10f * strokeScale), 8f),
                ),
            )
        }
        ShockwaveStyle.STARBURST -> {
            drawCircle(
                color = color.copy(alpha = alpha * 0.65f),
                radius = radius,
                center = center,
                style = Stroke(baseStroke * 0.9f),
            )
            val starCount = 10
            for (i in 0 until starCount) {
                val a = (i.toFloat() / starCount) * 2f * PI.toFloat() + radius * 0.008f
                val sx = center.x + cos(a) * radius
                val sy = center.y + sin(a) * radius
                drawMiniPaperStar(
                    center = Offset(sx, sy),
                    outerRadius = (11f * strokeScale).coerceAtLeast(6f),
                    color = if (i % 2 == 0) BrassShine.copy(alpha = alpha) else color.copy(alpha = alpha),
                    rotationDeg = (a * 180f / PI.toFloat()),
                )
            }
        }
    }
}

private fun DrawScope.drawMiniPaperStar(
    center: Offset,
    outerRadius: Float,
    color: Color,
    rotationDeg: Float = 0f,
) {
    val path = Path()
    for (i in 0 until 8) {
        val ang = ((i * 45f) + rotationDeg) * PI.toFloat() / 180f
        val r = if (i % 2 == 0) outerRadius else outerRadius * 0.42f
        val px = center.x + cos(ang) * r
        val py = center.y + sin(ang) * r
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = color)
}

/**
 * Draws the braided elastic twine slingshot band and dotted launch aim trajectory.
 */
fun DrawScope.drawSlingshotBand(
    tokenCenter: Offset,
    tokenRadius: Float,
    pullVector: Offset, // direction player pulled (launch is opposite!)
    chargeRatio: Float,
    dye: PaperDye,
) {
    val len = sqrt(pullVector.x * pullVector.x + pullVector.y * pullVector.y)
    if (len < 4f) return

    val dirX = pullVector.x / len
    val dirY = pullVector.y / len
    val perpX = -dirY
    val perpY = dirX

    val anchorOffset = tokenRadius * 0.9f
    val leftAnchor = Offset(tokenCenter.x + perpX * anchorOffset, tokenCenter.y + perpY * anchorOffset)
    val rightAnchor = Offset(tokenCenter.x - perpX * anchorOffset, tokenCenter.y - perpY * anchorOffset)
    val pouch = tokenCenter + pullVector

    val isSuperCharged = chargeRatio >= 0.68f
    val bandColor = if (isSuperCharged) BrassShine else PaperWhite
    val outlineColor = if (isSuperCharged) dye.primary else WarmInk.copy(alpha = 0.65f)
    val bandWidth = (tokenRadius * 0.24f * (1.25f - chargeRatio * 0.45f)).coerceAtLeast(5f)

    // Shadow under twine
    drawLine(Color(0xFF1A1410).copy(alpha = 0.2f), leftAnchor + Offset(3f, 5f), pouch + Offset(3f, 5f), bandWidth)
    drawLine(Color(0xFF1A1410).copy(alpha = 0.2f), rightAnchor + Offset(3f, 5f), pouch + Offset(3f, 5f), bandWidth)

    // Braided elastic twine
    drawLine(outlineColor, leftAnchor, pouch, bandWidth + 3.5f, StrokeCap.Round)
    drawLine(outlineColor, rightAnchor, pouch, bandWidth + 3.5f, StrokeCap.Round)
    drawLine(bandColor, leftAnchor, pouch, bandWidth, StrokeCap.Round)
    drawLine(bandColor, rightAnchor, pouch, bandWidth, StrokeCap.Round)

    // Folded kraft leather pouch tab
    rotate(degrees = (kotlin.math.atan2(dirY, dirX) * 180f / PI.toFloat()), pivot = pouch) {
        drawRoundRect(
            color = dye.primary,
            topLeft = Offset(pouch.x - tokenRadius * 0.30f, pouch.y - tokenRadius * 0.36f),
            size = Size(tokenRadius * 0.56f, tokenRadius * 0.72f),
            cornerRadius = CornerRadius(8f, 8f),
        )
        drawRoundRect(
            color = PaperWhite,
            topLeft = Offset(pouch.x - tokenRadius * 0.30f, pouch.y - tokenRadius * 0.36f),
            size = Size(tokenRadius * 0.56f, tokenRadius * 0.72f),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(3f),
        )
    }

    // Launch trajectory preview dots (opposite direction!)
    val launchDx = -dirX
    val launchDy = -dirY
    val dotCount = 5
    for (i in 1..dotCount) {
        val dist = tokenRadius * 1.45f + i * (tokenRadius * 0.78f + chargeRatio * tokenRadius * 0.75f)
        val dotCenter = Offset(tokenCenter.x + launchDx * dist, tokenCenter.y + launchDy * dist)
        val dotR = (tokenRadius * (0.20f - i * 0.024f)).coerceAtLeast(3.5f)
        val alpha = (0.95f - i * 0.14f).coerceAtLeast(0.25f)
        drawCircle(
            color = WarmInk.copy(alpha = alpha * 0.35f),
            radius = dotR + 2f,
            center = dotCenter + Offset(1f, 2f),
        )
        drawCircle(
            color = (if (isSuperCharged) BrassShine else PaperWhite).copy(alpha = alpha),
            radius = dotR,
            center = dotCenter,
        )
    }

    // Super-charge halo around token when shockwave release is primed!
    if (isSuperCharged) {
        drawCircle(
            color = BrassShine.copy(alpha = 0.72f),
            radius = tokenRadius * 1.24f,
            center = tokenCenter,
            style = Stroke(
                width = 4.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), chargeRatio * 30f),
            ),
        )
    }
}

fun DrawScope.drawPinwheelHazard(center: Offset, radius: Float, angleDeg: Float) {
    drawCircle(
        color = Color(0xFF1A1410).copy(alpha = 0.22f),
        radius = radius * 0.96f,
        center = center + Offset(5f, 8f),
    )
    val bladeColors = listOf(
        Color(0xFFD95D39),
        Color(0xFF2A628F),
        Color(0xFF3E8968),
        Color(0xFFE2A03F),
    )
    translate(center.x, center.y) {
        rotate(angleDeg) {
            for (i in 0..3) {
                rotate(i * 90f) {
                    val blade = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(0f, -radius * 1.0f)
                        lineTo(radius * 0.68f, -radius * 0.56f)
                        close()
                    }
                    drawPath(blade, color = bladeColors[i])
                    val fold = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(radius * 0.42f, -radius * 0.28f)
                        lineTo(0f, -radius * 0.52f)
                        close()
                    }
                    drawPath(fold, color = PaperWhite.copy(alpha = 0.35f))
                    drawPath(blade, color = WarmInk.copy(alpha = 0.55f), style = Stroke(3f, join = StrokeJoin.Round))
                }
            }
            // Center brass fastener brad
            drawCircle(BrassShine, radius * 0.26f)
            drawCircle(BrassEdge, radius * 0.26f, style = Stroke(3.5f))
            drawCircle(PaperWhite.copy(alpha = 0.7f), radius * 0.08f, Offset(-radius * 0.07f, -radius * 0.07f))
        }
    }
}

fun DrawScope.drawBumperHazard(center: Offset, radius: Float, bounceFlash: Float) {
    val pulse = 1f + bounceFlash * 0.22f
    val r = radius * pulse
    drawCircle(Color(0xFF1A1410).copy(alpha = 0.22f), r * 1.04f, center + Offset(4f, 7f))
    drawCircle(PressedIvory, r, center)
    drawCircle(Color(0xFFD95D39).copy(alpha = 0.9f), r * 0.86f, center, style = Stroke(r * 0.22f))
    drawCircle(BrassShine, r * 0.52f, center)
    drawCircle(BrassEdge, r * 0.52f, center, style = Stroke(3f))
    drawCircle(PaperWhite.copy(alpha = 0.78f), r * 0.16f, center + Offset(-r * 0.14f, -r * 0.14f))
    if (bounceFlash > 0.02f) {
        drawCircle(BrassShine.copy(alpha = bounceFlash * 0.75f), r * 1.38f, center, style = Stroke(5f))
    }
}

fun DrawScope.drawSpikeHazard(center: Offset, radius: Float, isWarning: Boolean, isActive: Boolean) {
    // Cut-paper slit slot
    drawCircle(WarmInk.copy(alpha = 0.25f), radius * 0.95f, center)
    drawCircle(
        color = when {
            isActive -> DangerCrimson.copy(alpha = 0.45f)
            isWarning -> MarigoldFoil.copy(alpha = 0.65f)
            else -> WarmInk.copy(alpha = 0.25f)
        },
        radius = radius * 1.02f,
        center = center,
        style = Stroke(
            width = 3.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
        ),
    )
    if (isActive) {
        val star = Path()
        val points = 6
        for (i in 0 until points * 2) {
            val a = (i * 360f / (points * 2)) * PI.toFloat() / 180f
            val rad = if (i % 2 == 0) radius * 1.15f else radius * 0.46f
            val px = center.x + cos(a) * rad
            val py = center.y + sin(a) * rad
            if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
        }
        star.close()
        drawPath(star, color = Color(0xFF7D4866))
        drawPath(star, color = DangerCrimson, style = Stroke(3.5f, join = StrokeJoin.Round))
        drawCircle(PaperWhite, radius * 0.24f, center)
    } else if (isWarning) {
        drawCircle(MarigoldFoil, radius * 0.42f, center)
    }
}

fun DrawScope.drawWindVent(
    start: Offset,
    dir: Offset,
    length: Float,
    width: Float,
    phase: Float,
) {
    val perp = Offset(-dir.y, dir.x)
    // Faint drifting breeze corridor
    val path = Path().apply {
        moveTo(start.x - perp.x * width * 0.48f, start.y - perp.y * width * 0.48f)
        lineTo(start.x + dir.x * length - perp.x * width * 0.56f, start.y + dir.y * length - perp.y * width * 0.56f)
        lineTo(start.x + dir.x * length + perp.x * width * 0.56f, start.y + dir.y * length + perp.y * width * 0.56f)
        lineTo(start.x + perp.x * width * 0.48f, start.y + perp.y * width * 0.48f)
        close()
    }
    drawPath(path, color = PaperWhite.copy(alpha = 0.14f))

    // Animated paper breeze ribbons
    for (lane in -1..1) {
        val laneOffset = perp * (lane * width * 0.28f)
        val t = (phase + lane * 0.31f).let { it - kotlin.math.floor(it) }
        val segStart = start + laneOffset + dir * (t * length * 0.72f)
        val segEnd = segStart + dir * (length * 0.26f)
        val ribbonAlpha = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.75f
        drawLine(
            color = PaperWhite.copy(alpha = ribbonAlpha),
            start = segStart,
            end = segEnd,
            strokeWidth = 5f,
            cap = StrokeCap.Round,
        )
    }

    // Small accordion vent cap
    val capColor = Color(0xFF2A628F)
    drawLine(
        color = capColor,
        start = start - perp * (width * 0.42f),
        end = start + perp * (width * 0.42f),
        strokeWidth = 10f,
        cap = StrokeCap.Round,
    )
}

fun DrawScope.drawConfettiParticle(p: ConfettiParticle, center: Offset, pixelScale: Float) {
    val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
    val s = p.size * pixelScale
    val flip = 0.35f + 0.65f * kotlin.math.abs(cos(p.flipPhase))
    translate(center.x, center.y) {
        rotate(p.rotationDeg) {
            scale(scaleX = 1f, scaleY = flip) {
                when (p.shape) {
                    ConfettiShape.TRIANGLE -> {
                        val path = Path().apply {
                            moveTo(0f, -s)
                            lineTo(s * 0.85f, s * 0.7f)
                            lineTo(-s * 0.85f, s * 0.7f)
                            close()
                        }
                        drawPath(path, p.color.copy(alpha = alpha))
                    }
                    ConfettiShape.CIRCLE -> {
                        drawCircle(p.color.copy(alpha = alpha), s * 0.65f)
                    }
                    ConfettiShape.STAR -> {
                        drawMiniPaperStar(Offset.Zero, s * 0.9f, p.color.copy(alpha = alpha))
                    }
                    ConfettiShape.RIBBON -> {
                        drawRect(p.color.copy(alpha = alpha), Offset(-s * 0.9f, -s * 0.32f), Size(s * 1.8f, s * 0.64f))
                    }
                }
            }
        }
    }
}
