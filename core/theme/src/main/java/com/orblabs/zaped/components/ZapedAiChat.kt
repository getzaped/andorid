package com.orblabs.zaped.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusCard
import com.orblabs.zaped.theme.RadiusRamp
import com.orblabs.zaped.theme.RadiusTag
import com.orblabs.zaped.theme.ZapedTypography

@Composable
fun ZapedAiSuggestionCard(
    title: String,
    timeLabel: String,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val zc = LocalZapedColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusCard))
            .background(zc.bgWhite0)
            .border(1.dp, zc.strokeSoft200, RoundedCornerShape(RadiusCard))
    ) {
        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(zc.aiLighter, Color.Transparent)
                    )
                )
        )

        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // AI Mark
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(RadiusTag))
                        .background(zc.aiBase),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✧", color = Color.White, style = ZapedTypography.labelSmall)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = ZapedTypography.labelSmall,
                    color = zc.textStrong950
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = timeLabel,
                    style = ZapedTypography.bodySmall,
                    color = zc.textSoft400
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun ZapedAiChatBubbleMe(
    text: String,
    modifier: Modifier = Modifier
) {
    val zc = LocalZapedColors.current

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = RadiusRamp, topEnd = RadiusRamp, bottomEnd = 4.dp, bottomStart = RadiusRamp))
            .background(zc.bgStrong950)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = ZapedTypography.bodyMedium,
            color = zc.textWhite0
        )
    }
}

@Composable
fun ZapedAiChatBubbleBot(
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val zc = LocalZapedColors.current

    Row(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(RadiusTag))
                .background(zc.aiBase),
            contentAlignment = Alignment.Center
        ) {
            Text("✧", color = Color.White, style = ZapedTypography.labelSmall)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}
