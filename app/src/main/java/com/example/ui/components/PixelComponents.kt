package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PixelBorderDark
import com.example.ui.theme.PixelBorderLight
import com.example.ui.theme.PixelFontFamily
import com.example.ui.theme.VaultBlack
import com.example.ui.theme.VaultNavy
import com.example.ui.theme.VaultSurface

@Composable
fun PixelVaultBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VaultBlack)
            .drawBehind {
                val cell = 20.dp.toPx()
                val cols = (size.width / cell).toInt() + 1
                val rows = (size.height / cell).toInt() + 1
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        if ((r + c) % 2 == 0) {
                            drawRect(
                                color = Color(0xFF0E101E),
                                topLeft = Offset(c * cell, r * cell),
                                size = Size(cell, cell)
                            )
                        }
                        if ((r * 7 + c * 13) % 29 == 0) {
                            drawRect(
                                color = Color(0x2200E5FF),
                                topLeft = Offset(c * cell + cell * 0.35f, r * cell + cell * 0.35f),
                                size = Size(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }
                }
            },
        content = content
    )
}

@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = VaultSurface,
    borderColor: Color = PixelBorderLight,
    shadowColor: Color = PixelBorderDark,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .drawBehind {
                val shadowPx = 4.dp.toPx()
                drawRect(
                    color = shadowColor,
                    topLeft = Offset(shadowPx, shadowPx),
                    size = size
                )
            }
            .background(backgroundColor, RectangleShape)
            .border(2.dp, borderColor, RectangleShape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun PixelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    borderColor: Color = Color(0xFFFFF3B0),
    testTag: String? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val bg = if (enabled) backgroundColor else VaultNavy
    val fg = if (enabled) contentColor else Color(0xFF6B749E)
    val border = if (enabled) borderColor else Color(0xFF282D49)
    val tagMod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    Box(
        modifier = modifier
            .then(tagMod)
            .minimumInteractiveComponentSize()
            .drawBehind {
                val offset = 3.dp.toPx()
                drawRect(
                    color = PixelBorderDark,
                    topLeft = Offset(offset, offset),
                    size = size
                )
            }
            .background(bg, RectangleShape)
            .border(2.dp, border, RectangleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun PixelProgressBar(
    progress: Float,
    fillColor: Color,
    trackColor: Color = VaultBlack,
    borderColor: Color = PixelBorderLight,
    height: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .border(2.dp, borderColor, RectangleShape)
            .background(trackColor, RectangleShape)
            .padding(2.dp)
    ) {
        val blocks = 20
        val gap = 2.dp.toPx()
        val blockW = ((size.width - gap * (blocks - 1)) / blocks).coerceAtLeast(1f)
        val activeBlocks = (clamped * blocks).toInt()
        for (i in 0 until blocks) {
            val left = i * (blockW + gap)
            val color = if (i < activeBlocks) fillColor else Color(0xFF1E223A)
            drawRect(
                color = color,
                topLeft = Offset(left, 0f),
                size = Size(blockW, size.height)
            )
            if (i < activeBlocks) {
                drawRect(
                    color = Color.White.copy(alpha = 0.25f),
                    topLeft = Offset(left, 0f),
                    size = Size(blockW, size.height * 0.3f)
                )
            }
        }
    }
}

@Composable
fun PixelRarityChip(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.16f), RectangleShape)
            .border(1.5.dp, color, RectangleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PixelNumberText(
    text: String,
    color: Color = MaterialTheme.colorScheme.onBackground,
    fontSize: Int = 18,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        color = color,
        fontFamily = PixelFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize.sp,
        modifier = modifier
    )
}

fun formatCompactNumber(value: Long): String {
    return when {
        value >= 1_000_000_000L -> String.format("%.2fB", value / 1_000_000_000.0)
        value >= 1_000_000L -> String.format("%.2fM", value / 1_000_000.0)
        value >= 10_000L -> String.format("%,d", value)
        else -> String.format("%,d", value)
    }
}
