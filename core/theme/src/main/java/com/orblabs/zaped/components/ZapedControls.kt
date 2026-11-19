package com.orblabs.zaped.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusFull
import com.orblabs.zaped.theme.RadiusInput
import com.orblabs.zaped.theme.RadiusTag
import com.orblabs.zaped.theme.ZapedTypography

@Composable
fun ZapedSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val zc = LocalZapedColors.current

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(RadiusInput))
            .background(zc.bgWeak50)
            .height(IntrinsicSize.Min)
            .padding(2.dp)
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(RadiusInput - 2.dp))
                    .background(if (isSelected) zc.bgWhite0 else Color.Transparent)
                    .clickable { onOptionSelected(index) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    style = ZapedTypography.labelMedium,
                    color = if (isSelected) zc.textStrong950 else zc.textSub600
                )
            }
        }
    }
}

@Composable
fun ZapedStatusDot(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RadiusFull)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = ZapedTypography.bodyMedium,
            color = LocalZapedColors.current.textStrong950
        )
    }
}

@Composable
fun ZapedBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(RadiusTag))
            .background(containerColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = ZapedTypography.labelSmall,
            color = contentColor
        )
    }
}
