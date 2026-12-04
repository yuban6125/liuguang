package com.shiningmemory.cards.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.shiningmemory.cards.model.ArtworkPreset
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws atmospheric procedural illustrations inside the portrait frame when a user has not yet
 * picked a custom gallery photo, ensuring sample cards and quick drafts look vivid out of the box.
 */
fun DrawScope.drawProceduralMemoryArt(preset: ArtworkPreset) {
    val w = size.width
    val h = size.height

    when (preset) {
        ArtworkPreset.SUNSET_OCEAN -> {
            // Warm sunset sky gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2B244D),
                        Color(0xFF7B3B69),
                        Color(0xFFE56B55),
                        Color(0xFFFFB86B),
                        Color(0xFFFFE59D)
                    ),
                    startY = 0f,
                    endY = h * 0.64f
                )
            )
            // Glowing sun
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFBE0), Color(0xFFFFC86B), Color.Transparent),
                    center = Offset(w * 0.52f, h * 0.48f),
                    radius = w * 0.36f
                ),
                radius = w * 0.36f,
                center = Offset(w * 0.52f, h * 0.48f)
            )
            drawCircle(
                color = Color(0xFFFFF6CC),
                radius = w * 0.14f,
                center = Offset(w * 0.52f, h * 0.48f)
            )
            // Shimmering ocean
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFD96552),
                        Color(0xFF6F3558),
                        Color(0xFF231F3E)
                    ),
                    startY = h * 0.60f,
                    endY = h
                ),
                topLeft = Offset(0f, h * 0.60f),
                size = Size(w, h * 0.40f)
            )
            // Golden sun reflections on waves
            for (i in 0..8) {
                val wy = h * (0.63f + i * 0.038f)
                val rw = w * (0.28f - i * 0.022f).coerceAtLeast(0.05f)
                drawLine(
                    color = Color(0xCCFFE39F),
                    start = Offset(w * 0.52f - rw * 0.5f, wy),
                    end = Offset(w * 0.52f + rw * 0.5f, wy),
                    strokeWidth = (h * 0.008f).coerceAtLeast(1.5f)
                )
            }
            // Distant coastal hills silhouette
            val hill = Path().apply {
                moveTo(0f, h * 0.60f)
                quadraticTo(w * 0.22f, h * 0.53f, w * 0.42f, h * 0.60f)
                quadraticTo(w * 0.78f, h * 0.56f, w, h * 0.59f)
                lineTo(w, h * 0.62f)
                lineTo(0f, h * 0.62f)
                close()
            }
            drawPath(hill, Color(0xFF261833))
        }

        ArtworkPreset.STARRY_FIREWORKS -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0B0E26),
                        Color(0xFF1F163D),
                        Color(0xFF471B47),
                        Color(0xFF1A1026)
                    )
                )
            )
            // Firework bursts
            val centers = listOf(
                Triple(Offset(w * 0.48f, h * 0.34f), w * 0.28f, Color(0xFFFFD670)),
                Triple(Offset(w * 0.72f, h * 0.48f), w * 0.19f, Color(0xFFFF758F)),
                Triple(Offset(w * 0.28f, h * 0.45f), w * 0.16f, Color(0xFF80ED99))
            )
            centers.forEach { (center, radius, color) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.45f), Color.Transparent),
                        center = center,
                        radius = radius * 1.2f
                    ),
                    radius = radius * 1.2f,
                    center = center
                )
                for (ray in 0 until 16) {
                    val angle = (ray * Math.PI * 2.0 / 16.0).toFloat()
                    val inner = Offset(
                        center.x + cos(angle) * radius * 0.18f,
                        center.y + sin(angle) * radius * 0.18f
                    )
                    val outer = Offset(
                        center.x + cos(angle) * radius,
                        center.y + sin(angle) * radius
                    )
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White, color, Color.Transparent),
                            start = inner,
                            end = outer
                        ),
                        start = inner,
                        end = outer,
                        strokeWidth = (w * 0.014f).coerceAtLeast(1.5f)
                    )
                }
            }
            // City skyline silhouette
            val skylineHeights = listOf(0.16f, 0.24f, 0.19f, 0.30f, 0.22f, 0.27f, 0.18f)
            val barW = w / skylineHeights.size
            skylineHeights.forEachIndexed { idx, bh ->
                drawRect(
                    color = Color(0xFF090814),
                    topLeft = Offset(idx * barW, h * (1f - bh)),
                    size = Size(barW + 1f, h * bh)
                )
            }
        }

        ArtworkPreset.SNOW_MOUNTAIN -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A2A4A),
                        Color(0xFF3E5B88),
                        Color(0xFFD68C72),
                        Color(0xFFF6D096)
                    )
                )
            )
            // Back mountain range
            val backPeak = Path().apply {
                moveTo(0f, h * 0.72f)
                lineTo(w * 0.28f, h * 0.42f)
                lineTo(w * 0.56f, h * 0.64f)
                lineTo(w * 0.84f, h * 0.38f)
                lineTo(w, h * 0.58f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(backPeak, Color(0xFF2B3B5C))

            // Main Golden Peak (日照金山)
            val mainPeak = Path().apply {
                moveTo(-w * 0.05f, h * 0.85f)
                lineTo(w * 0.50f, h * 0.28f)
                lineTo(w * 1.05f, h * 0.85f)
                lineTo(w * 1.05f, h)
                lineTo(-w * 0.05f, h)
                close()
            }
            drawPath(
                path = mainPeak,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFEA9F),
                        Color(0xFFF2A359),
                        Color(0xFF4B4E6D),
                        Color(0xFF1F2438)
                    ),
                    startY = h * 0.28f,
                    endY = h * 0.92f
                )
            )
            // Lit sunlit left ridge
            val sunlitFacet = Path().apply {
                moveTo(w * 0.50f, h * 0.28f)
                lineTo(w * 0.16f, h * 0.64f)
                lineTo(w * 0.44f, h * 0.60f)
                lineTo(w * 0.54f, h * 0.46f)
                close()
            }
            drawPath(sunlitFacet, Color(0xCCFFF4C2))
        }

        ArtworkPreset.SAKURA_BREEZE -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFA8D8EA),
                        Color(0xFFD6E5FA),
                        Color(0xFFFCE2EC),
                        Color(0xFFFFC6DF)
                    )
                )
            )
            // Soft sunlit bokeh circles
            val bokeh = listOf(
                Triple(0.25f, 0.30f, 0.18f),
                Triple(0.74f, 0.24f, 0.22f),
                Triple(0.62f, 0.66f, 0.25f),
                Triple(0.28f, 0.72f, 0.16f)
            )
            bokeh.forEach { (bx, by, br) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.32f),
                    radius = w * br,
                    center = Offset(w * bx, h * by)
                )
            }
            // Floating sakura petals
            val petals = listOf(
                Offset(0.20f, 0.22f), Offset(0.45f, 0.18f), Offset(0.78f, 0.32f),
                Offset(0.34f, 0.44f), Offset(0.64f, 0.48f), Offset(0.22f, 0.62f),
                Offset(0.52f, 0.70f), Offset(0.80f, 0.68f), Offset(0.40f, 0.84f)
            )
            petals.forEachIndexed { idx, p ->
                drawOval(
                    color = if (idx % 2 == 0) Color(0xFFFF8FAB) else Color(0xFFFFB3C6),
                    topLeft = Offset(w * p.x, h * p.y),
                    size = Size(w * 0.07f, h * 0.035f)
                )
            }
        }
    }
}
