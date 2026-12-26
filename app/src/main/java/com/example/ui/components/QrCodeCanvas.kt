package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Composable
fun SimulatedQrCode(
    seedText: String,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    qrSize: Dp = 180.dp
) {
    val modules = 21
    val matrix = remember(seedText) { buildQrPattern(seedText, modules) }

    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(18.dp))
            .padding(14.dp)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Canvas(modifier = Modifier.size(qrSize)) {
            val cell = size.width / modules
            for (r in 0 until modules) {
                for (c in 0 until modules) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = Color(0xFF0B0E14),
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell + 0.5f, cell + 0.5f)
                        )
                    }
                }
            }
        }
    }
}

private fun buildQrPattern(seedText: String, n: Int): Array<BooleanArray> {
    val grid = Array(n) { BooleanArray(n) }

    fun drawFinder(row: Int, col: Int) {
        for (dr in 0 until 7) {
            for (dc in 0 until 7) {
                val border = dr == 0 || dr == 6 || dc == 0 || dc == 6
                val center = dr in 2..4 && dc in 2..4
                grid[row + dr][col + dc] = border || center
            }
        }
    }

    drawFinder(0, 0)
    drawFinder(0, n - 7)
    drawFinder(n - 7, 0)

    var hash = abs(seedText.hashCode()).toLong() + 17L
    for (r in 0 until n) {
        for (c in 0 until n) {
            val inTopLeft = r < 8 && c < 8
            val inTopRight = r < 8 && c >= n - 8
            val inBottomLeft = r >= n - 8 && c < 8
            if (inTopLeft || inTopRight || inBottomLeft) continue

            if (r == 6 || c == 6) {
                grid[r][c] = (r + c) % 2 == 0
            } else {
                hash = (hash * 6364136223846793005L + 1442695040888963407L) and 0x7FFFFFFFFFFFFFFFL
                grid[r][c] = ((hash shr 20) and 1L) == 1L
            }
        }
    }
    return grid
}
