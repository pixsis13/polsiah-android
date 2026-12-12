package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.CoinSkin
import kotlin.math.sqrt

@Composable
fun PixelCoinCanvas(
    skin: CoinSkin,
    modifier: Modifier = Modifier,
    coinSize: Dp = 210.dp,
    showAura: Boolean = true,
    shinePhase: Float = 0f
) {
    Canvas(modifier = modifier.size(coinSize)) {
        val grid = 24
        val px = size.width / grid
        val py = size.height / grid
        val center = (grid - 1) / 2f
        val palette = skin.palette

        if (showAura) {
            // Stepped pixel aura corners
            val auraColor = palette.aura.copy(alpha = 0.22f)
            for (y in 0 until grid) {
                for (x in 0 until grid) {
                    val dx = x - center
                    val dy = y - center
                    val dist = sqrt(dx * dx + dy * dy)
                    if (dist in 10.6f..12.1f && (x + y) % 2 == 0) {
                        drawRect(
                            color = auraColor,
                            topLeft = Offset(x * px, y * py),
                            size = Size(px + 0.5f, py + 0.5f)
                        )
                    }
                }
            }
        }

        // Draw circular 24x24 pixel coin body
        for (y in 0 until grid) {
            for (x in 0 until grid) {
                val dx = x - center
                val dy = y - center
                val dist = sqrt(dx * dx + dy * dy)
                if (dist > 11.2f) continue

                val baseColor = when {
                    dist > 10.1f -> Color(0xFF05060B) // Crisp black pixel outline
                    dist > 9.0f -> if (dx + dy < 0) palette.innerRim else palette.outerRim
                    dist > 7.9f -> if ((x + y + skin.index) % 3 == 0) palette.outerRim else palette.innerRim
                    else -> {
                        val isShadowSide = dx + dy > 4.2f
                        val checker = ((x + y) % 2 == 0) && (skin.index % 3 == 0)
                        when {
                            isShadowSide -> palette.faceShadow
                            checker -> palette.facePrimary.copy(alpha = 0.92f)
                            else -> palette.facePrimary
                        }
                    }
                }
                drawRect(
                    color = baseColor,
                    topLeft = Offset(x * px, y * py),
                    size = Size(px + 0.6f, py + 0.6f)
                )
            }
        }

        // Draw 12x12 center pixel motif at offset (6, 6)
        val motifGrid = skin.motif.grid
        for (my in motifGrid.indices) {
            val row = motifGrid[my]
            for (mx in row.indices) {
                val ch = row[mx]
                if (ch == '.') continue
                val color = if (ch == '1') palette.emblemPrimary else palette.emblemAccent
                drawRect(
                    color = color,
                    topLeft = Offset((mx + 6) * px, (my + 6) * py),
                    size = Size(px + 0.6f, py + 0.6f)
                )
            }
        }

        // Diagonal pixel shine sweep
        if (shinePhase > 0f) {
            val band = shinePhase * 32f - 6f
            for (y in 2 until grid - 2) {
                for (x in 2 until grid - 2) {
                    val dx = x - center
                    val dy = y - center
                    if (sqrt(dx * dx + dy * dy) <= 8.8f) {
                        val diag = (x + y).toFloat()
                        if (diag in band..(band + 2.2f)) {
                            drawRect(
                                color = Color.White.copy(alpha = 0.28f),
                                topLeft = Offset(x * px, y * py),
                                size = Size(px + 0.5f, py + 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}
