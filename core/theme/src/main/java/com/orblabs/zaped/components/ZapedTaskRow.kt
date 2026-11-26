package com.orblabs.zaped.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusInput
import com.orblabs.zaped.theme.ZapedTypography

@Composable
fun ZapedTaskRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    metaContent: @Composable () -> Unit = {},
) {
    val zc = LocalZapedColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusInput))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = zc.primaryBase,
                uncheckedColor = zc.strokeSub300,
                checkmarkColor = zc.textOnAccent,
            ),
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = ZapedTypography.titleSmall,
                color = if (checked) zc.textSoft400 else zc.textStrong950,
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
            )

            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .alpha(if (checked) 0.5f else 1f)
            ) {
                metaContent()
            }
        }
    }
}

@Composable
fun ZapedTaskMetaTag(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = ZapedTypography.bodySmall,
            color = LocalZapedColors.current.textSub600
        )
    }
}
