package com.aftab.studio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aftab.studio.ui.theme.StudioColors

/**
 * Custom vector crest matching the AK Studio app icon:
 * Obsidian-gold circular crest with crown diamond spark, crisp "AK" monogram, and minimalist Open Book.
 */
@Composable
fun StudioCrestEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    glowAlpha: Float = 0.35f
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)
        val outerRadius = w * 0.44f

        // Ambient golden aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    StudioColors.BurnishedGold.copy(alpha = glowAlpha),
                    Color.Transparent
                ),
                center = center,
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = center
        )

        // Obsidian crest disc
        drawCircle(
            color = StudioColors.DeepPanel,
            radius = outerRadius,
            center = center
        )

        // Burnished gold outer ring
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(StudioColors.BurnishedGold, StudioColors.Copper, StudioColors.BurnishedGold)
            ),
            radius = outerRadius,
            center = center,
            style = Stroke(width = w * 0.026f)
        )

        // Inner copper hairline
        drawCircle(
            color = StudioColors.Copper.copy(alpha = 0.65f),
            radius = outerRadius * 0.89f,
            center = center,
            style = Stroke(width = w * 0.01f)
        )

        // Regal diamond spark at top
        val diamond = Path().apply {
            moveTo(w * 0.50f, h * 0.145f)
            lineTo(w * 0.538f, h * 0.195f)
            lineTo(w * 0.50f, h * 0.24f)
            lineTo(w * 0.462f, h * 0.195f)
            close()
        }
        drawPath(diamond, color = StudioColors.WarmInk)

        val leftCrown = Path().apply {
            moveTo(w * 0.39f, h * 0.205f)
            lineTo(w * 0.425f, h * 0.178f)
            lineTo(w * 0.442f, h * 0.222f)
            close()
        }
        drawPath(leftCrown, color = StudioColors.BurnishedGold)

        val rightCrown = Path().apply {
            moveTo(w * 0.61f, h * 0.205f)
            lineTo(w * 0.575f, h * 0.178f)
            lineTo(w * 0.558f, h * 0.222f)
            close()
        }
        drawPath(rightCrown, color = StudioColors.BurnishedGold)

        // Sharp golden "AK" monogram
        val strokeWidth = w * 0.032f
        val letterA = Path().apply {
            moveTo(w * 0.315f, h * 0.475f)
            lineTo(w * 0.39f, h * 0.29f)
            lineTo(w * 0.465f, h * 0.475f)
        }
        drawPath(
            letterA,
            color = StudioColors.BurnishedGold,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(
            color = StudioColors.BurnishedGold,
            start = Offset(w * 0.345f, h * 0.415f),
            end = Offset(w * 0.435f, h * 0.415f),
            strokeWidth = strokeWidth * 0.85f,
            cap = StrokeCap.Round
        )

        // Letter K
        drawLine(
            color = StudioColors.BurnishedGold,
            start = Offset(w * 0.545f, h * 0.29f),
            end = Offset(w * 0.545f, h * 0.475f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        val kArms = Path().apply {
            moveTo(w * 0.675f, h * 0.29f)
            lineTo(w * 0.552f, h * 0.382f)
            lineTo(w * 0.682f, h * 0.475f)
        }
        drawPath(
            kArms,
            color = StudioColors.BurnishedGold,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Minimalist Open Book below monogram
        val bookStroke = w * 0.023f
        val leftPage = Path().apply {
            moveTo(w * 0.50f, h * 0.58f)
            cubicTo(w * 0.42f, h * 0.54f, w * 0.32f, h * 0.545f, w * 0.255f, h * 0.575f)
            lineTo(w * 0.255f, h * 0.755f)
            cubicTo(w * 0.32f, h * 0.725f, w * 0.42f, h * 0.725f, w * 0.50f, h * 0.77f)
            close()
        }
        drawPath(leftPage, color = StudioColors.ElevatedPanel)
        drawPath(
            leftPage,
            color = StudioColors.BurnishedGold,
            style = Stroke(width = bookStroke, join = StrokeJoin.Round)
        )

        val rightPage = Path().apply {
            moveTo(w * 0.50f, h * 0.58f)
            cubicTo(w * 0.58f, h * 0.54f, w * 0.68f, h * 0.545f, w * 0.745f, h * 0.575f)
            lineTo(w * 0.745f, h * 0.755f)
            cubicTo(w * 0.68f, h * 0.725f, w * 0.58f, h * 0.725f, w * 0.50f, h * 0.77f)
            close()
        }
        drawPath(rightPage, color = StudioColors.ElevatedPanel)
        drawPath(
            rightPage,
            color = StudioColors.BurnishedGold,
            style = Stroke(width = bookStroke, join = StrokeJoin.Round)
        )

        // Book center spine
        drawLine(
            color = StudioColors.WarmInk,
            start = Offset(w * 0.50f, h * 0.58f),
            end = Offset(w * 0.50f, h * 0.775f),
            strokeWidth = bookStroke * 0.9f,
            cap = StrokeCap.Round
        )

        // Delicate page lines
        val lineStroke = w * 0.013f
        drawLine(
            color = StudioColors.Copper.copy(alpha = 0.85f),
            start = Offset(w * 0.305f, h * 0.625f),
            end = Offset(w * 0.45f, h * 0.635f),
            strokeWidth = lineStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = StudioColors.Copper.copy(alpha = 0.85f),
            start = Offset(w * 0.305f, h * 0.68f),
            end = Offset(w * 0.45f, h * 0.69f),
            strokeWidth = lineStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = StudioColors.Copper.copy(alpha = 0.85f),
            start = Offset(w * 0.695f, h * 0.625f),
            end = Offset(w * 0.55f, h * 0.635f),
            strokeWidth = lineStroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = StudioColors.Copper.copy(alpha = 0.85f),
            start = Offset(w * 0.695f, h * 0.68f),
            end = Offset(w * 0.55f, h * 0.69f),
            strokeWidth = lineStroke,
            cap = StrokeCap.Round
        )
    }
}
