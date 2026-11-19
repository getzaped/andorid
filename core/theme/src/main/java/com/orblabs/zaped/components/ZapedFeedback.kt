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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusRamp
import com.orblabs.zaped.theme.ZapedTypography

@Composable
fun ZapedToast(
    message: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {},
    action: @Composable () -> Unit = {}
) {
    val zc = LocalZapedColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusRamp))
            .background(zc.bgStrong950)
            .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = message,
            style = ZapedTypography.labelSmall,
            color = zc.textWhite0,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        action()
    }
}

@Composable
fun ZapedEmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    illustration: @Composable () -> Unit = {}
) {
    val zc = LocalZapedColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(bottom = 8.dp)
                .size(64.dp)
                .clip(CircleShape)
                .background(zc.bgWeak50)
                .border(1.dp, zc.strokeSoft200, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            illustration()
        }

        Text(
            text = title,
            style = ZapedTypography.labelSmall,
            color = zc.textStrong950
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subtitle,
            style = ZapedTypography.bodySmall,
            color = zc.textSub600
        )
    }
}
