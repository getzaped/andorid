package com.orblabs.zaped.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusCard
import com.orblabs.zaped.theme.ZapedTypography

@Composable
fun ZapedContextMenu(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val zc = LocalZapedColors.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(RadiusCard))
            .background(zc.bgWhite0)
            .border(1.dp, zc.strokeSoft200, RoundedCornerShape(RadiusCard))
            .padding(vertical = 8.dp)
    ) {
        content()
    }
}

@Composable
fun ZapedMenuGroup(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = ZapedTypography.labelSmall, // Maps to sub-xs
        color = LocalZapedColors.current.textSub600,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

@Composable
fun ZapedMenuItem(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {},
    trailing: @Composable () -> Unit = {},
    isDestructive: Boolean = false
) {
    val zc = LocalZapedColors.current
    val contentColor = if (isDestructive) MaterialTheme.colorScheme.error else zc.textStrong950

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = ZapedTypography.bodyMedium,
            color = contentColor,
            modifier = Modifier.weight(1f)
        )
        trailing()
    }
}

@Composable
fun ZapedMenuDivider(
    modifier: Modifier = Modifier
) {
    HorizontalDivider(
        color = LocalZapedColors.current.strokeSoft200,
        modifier = modifier.padding(vertical = 4.dp)
    )
}
