package com.orblabs.zaped.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.Red500

val ZapedCurrentTimeColor = Red500 // --red-500 from align.css

/**
 * Standard Zaped current time indicator line with circle dot.
 */
@Composable
fun ZapedCurrentTimeIndicator(
    modifier: Modifier = Modifier,
    color: Color = ZapedCurrentTimeColor,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(color)
        )
        Box(
            modifier = Modifier
                .offset(x = (-4).dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * DrawScope extension to draw the exact same current time indicator on a Canvas.
 */
fun DrawScope.drawZapedCurrentTimeIndicator(
    startX: Float,
    endX: Float,
    y: Float,
    dotRadius: Float = 4.dp.toPx(),
    lineWidth: Float = 2.dp.toPx(),
    color: Color = ZapedCurrentTimeColor,
) {
    drawLine(
        color = color,
        start = Offset(startX, y),
        end = Offset(endX, y),
        strokeWidth = lineWidth
    )
    drawCircle(
        color = color,
        radius = dotRadius,
        center = Offset(startX, y)
    )
}
