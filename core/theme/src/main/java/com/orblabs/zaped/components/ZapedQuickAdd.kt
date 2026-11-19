package com.orblabs.zaped.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusRamp

@Composable
fun ZapedQuickAddContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val zc = LocalZapedColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusRamp))
            .background(zc.bgWhite0)
            .border(1.dp, zc.strokeSoft200, RoundedCornerShape(RadiusRamp))
            .padding(12.dp)
    ) {
        Column {
            content()
        }
    }
}
