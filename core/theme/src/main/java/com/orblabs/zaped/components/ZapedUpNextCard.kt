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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusCheck
import com.orblabs.zaped.theme.Sub2xs
import com.orblabs.zaped.theme.ZapedTypography

@Composable
fun ZapedUpNextCard(
    subtitle: String,
    title: String,
    details: String,
    barColor: Color,
    modifier: Modifier = Modifier,
    actions: (@Composable () -> Unit)? = null
) {
    val zc = LocalZapedColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(zc.bgWhite0)
            .border(1.dp, zc.strokeSoft200, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                // Left bar
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(RadiusCheck))
                        .background(barColor)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subtitle,
                        style = Sub2xs,
                        color = zc.textSub600
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = title,
                        style = ZapedTypography.titleSmall,
                        color = zc.textStrong950
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = details,
                        style = ZapedTypography.bodySmall,
                        color = zc.textSub600
                    )
                }
            }

            if (actions != null) {
                Spacer(modifier = Modifier.height(12.dp))
                actions()
            }
        }
    }
}
