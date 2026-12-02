package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PoemBackground
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PoemArtSurface(
    background: PoemBackground,
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 1f,
    showOrnamentalArcs: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        val drawableRes = background.drawableRes
        if (drawableRes != null) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = stringResource(R.string.cd_poem_background),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                background.scrimColor.copy(alpha = (background.scrimColor.alpha * scrimAlpha).coerceIn(0f, 0.92f)),
                                background.scrimColor.copy(alpha = (background.scrimColor.alpha * 0.72f * scrimAlpha).coerceIn(0f, 0.92f)),
                                background.scrimColor.copy(alpha = (background.scrimColor.alpha * 1.15f * scrimAlpha).coerceIn(0f, 0.94f))
                            )
                        )
                    )
            )
        } else {
            // Rich procedural artistic background for Sunset Raag & Sandalwood Gold
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                background.gradientStart,
                                background.gradientMid,
                                background.gradientEnd
                            )
                        )
                    )
            )
            if (showOrnamentalArcs) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val accent = background.accentColor
                    val glowRadius = size.minDimension * 0.65f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = if (background.isDark) 0.22f else 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.16f),
                            radius = glowRadius
                        ),
                        radius = glowRadius,
                        center = Offset(size.width * 0.85f, size.height * 0.16f)
                    )

                    // Subtle mandala petal rings in lower corner
                    val mandalaCenter = Offset(size.width * 0.12f, size.height * 0.92f)
                    val ringRadii = listOf(
                        size.minDimension * 0.16f,
                        size.minDimension * 0.25f,
                        size.minDimension * 0.34f
                    )
                    ringRadii.forEachIndexed { idx, r ->
                        drawCircle(
                            color = accent.copy(alpha = if (background.isDark) 0.18f - idx * 0.04f else 0.14f - idx * 0.03f),
                            radius = r,
                            center = mandalaCenter,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                    }
                    val dotCount = 16
                    val dotRing = size.minDimension * 0.205f
                    for (i in 0 until dotCount) {
                        val angle = (i * (360.0 / dotCount)) * Math.PI / 180.0
                        val x = mandalaCenter.x + (dotRing * cos(angle)).toFloat()
                        val y = mandalaCenter.y + (dotRing * sin(angle)).toFloat()
                        drawCircle(
                            color = accent.copy(alpha = 0.24f),
                            radius = 2.2.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
        content()
    }
}

@Composable
fun KavyaFlourishDivider(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.height(18.dp)) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val diamondSize = 5.dp.toPx()

        // Left tapering line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color.copy(alpha = 0.8f)),
                startX = 0f,
                endX = midX - diamondSize * 2.2f
            ),
            start = Offset(0f, midY),
            end = Offset(midX - diamondSize * 2.2f, midY),
            strokeWidth = 1.2.dp.toPx()
        )

        // Right tapering line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(color.copy(alpha = 0.8f), Color.Transparent),
                startX = midX + diamondSize * 2.2f,
                endX = size.width
            ),
            start = Offset(midX + diamondSize * 2.2f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.2.dp.toPx()
        )

        // Central literary diamond ornament
        val diamondPath = Path().apply {
            moveTo(midX, midY - diamondSize)
            lineTo(midX + diamondSize * 1.15f, midY)
            lineTo(midX, midY + diamondSize)
            lineTo(midX - diamondSize * 1.15f, midY)
            close()
        }
        drawPath(path = diamondPath, color = color)

        // Side dots
        drawCircle(
            color = color.copy(alpha = 0.75f),
            radius = 2.dp.toPx(),
            center = Offset(midX - diamondSize * 2.2f, midY)
        )
        drawCircle(
            color = color.copy(alpha = 0.75f),
            radius = 2.dp.toPx(),
            center = Offset(midX + diamondSize * 2.2f, midY)
        )
    }
}
