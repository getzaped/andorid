package com.orblabs.zaped.theme

import android.graphics.BlurMaskFilter
import android.graphics.Paint as AndroidPaint
import android.graphics.RectF
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp

/**
 * Draws a CSS-style box shadow behind the content, clipped to [shape].
 * Compose's own `Modifier.shadow` renders tonal elevation, which the design
 * language explicitly avoids — "borders do the work; shadows are a hint".
 *
 * [Shadow.dx], [Shadow.dy] and [Shadow.blurRadius] are interpreted as **dp**.
 * Always pair with an inset border of [ZapedColors.strokeSoft200]; use only
 * `shadowXs` for resting surfaces and `shadowMd` for floating ones.
 */
fun Modifier.zapedShadow(
    shadow: Shadow,
    shape: Shape,
): Modifier = drawBehind {
    if (shadow.color.isUnspecified || shadow.color.alpha <= 0f) return@drawBehind
    val dx = shadow.offset.x.dp.toPx()
    val dy = shadow.offset.y.dp.toPx()
    val blurPx = shadow.blurRadius.dp.toPx()
    val outline = shape.createOutline(size, layoutDirection, this)
    drawIntoCanvas { canvas ->
        val native = canvas.nativeCanvas
        val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = shadow.color.toArgb()
            maskFilter = if (blurPx > 0f) BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL) else null
        }
        native.save()
        native.translate(dx, dy)
        when (outline) {
            is Outline.Rectangle -> native.drawRect(
                outline.rect.left, outline.rect.top, outline.rect.right, outline.rect.bottom, paint,
            )
            is Outline.Rounded -> native.drawRoundRect(
                RectF(
                    outline.roundRect.left,
                    outline.roundRect.top,
                    outline.roundRect.right,
                    outline.roundRect.bottom,
                ),
                outline.roundRect.topLeftCornerRadius.x,
                outline.roundRect.topLeftCornerRadius.x,
                paint,
            )
            is Outline.Generic -> native.drawPath(outline.path.asAndroidPath(), paint)
        }
        native.restore()
    }
}
