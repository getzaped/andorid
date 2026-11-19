package com.orblabs.zaped.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.RadiusCheck
import com.orblabs.zaped.theme.Sub2xs
import com.orblabs.zaped.theme.ZapedCategoryColor
import com.orblabs.zaped.theme.ZapedTypography

enum class ZapedEventState {
    DEFAULT, PAST, SELECTED, TENTATIVE, DRAFT
}

@Composable
fun ZapedEventBlock(
    title: String,
    timeRange: String,
    categoryColor: ZapedCategoryColor,
    state: ZapedEventState = ZapedEventState.DEFAULT,
    modifier: Modifier = Modifier,
    isShort: Boolean = false,
) {
    val zc = LocalZapedColors.current

    val baseBg = if (state == ZapedEventState.DRAFT) zc.aiLighter else categoryColor.bg
    val baseFg = if (state == ZapedEventState.DRAFT) zc.aiFg else categoryColor.fg
    val baseBar = if (state == ZapedEventState.DRAFT) zc.aiBase else categoryColor.bar

    // Tentative / Draft backgrounds would ideally use a striped pattern.
    // For now we use the solid color, but we can add an alpha or border.
    val actualBg = baseBg
    val opacity = if (state == ZapedEventState.PAST) 0.55f else 1f

    val outerModifier = modifier
        .alpha(opacity)
        .clip(RoundedCornerShape(RadiusButton))
        .background(actualBg)
        .then(
            if (state == ZapedEventState.SELECTED) {
                Modifier.border(2.dp, baseBar, RoundedCornerShape(RadiusButton))
            } else if (state == ZapedEventState.DRAFT) {
                // Dashed border for draft conceptually, using solid for now
                Modifier.border(1.dp, baseBar, RoundedCornerShape(RadiusButton))
            } else {
                Modifier
            }
        )

    Box(modifier = outerModifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // The left bar
            Box(
                modifier = Modifier
                    .padding(start = 6.dp, top = 6.dp, bottom = 6.dp)
                    .width(3.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(RadiusCheck))
                    .background(baseBar)
            )

            Spacer(modifier = Modifier.width(8.dp))

            if (isShort) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = ZapedTypography.labelMedium,
                        color = baseFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = timeRange,
                        style = Sub2xs,
                        color = baseFg.copy(alpha = 0.72f),
                        maxLines = 1,
                    )
                }
            } else {
                Column(
                    modifier = Modifier.padding(start = 0.dp, top = 8.dp, end = 10.dp, bottom = 8.dp)
                ) {
                    if (state == ZapedEventState.DRAFT) {
                        Text(
                            text = "DRAFT",
                            style = Sub2xs,
                            color = baseBar,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = ZapedTypography.labelMedium,
                        color = baseFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = timeRange,
                        style = Sub2xs,
                        color = baseFg.copy(alpha = 0.72f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
