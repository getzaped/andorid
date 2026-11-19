package com.orblabs.zaped.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusCard
import com.orblabs.zaped.theme.RadiusCheck
import com.orblabs.zaped.theme.ZapedCategoryColor
import com.orblabs.zaped.theme.ZapedTypography

@Composable
fun ZapedEventPopover(
    title: String,
    timeRange: String,
    categoryColor: ZapedCategoryColor,
    modifier: Modifier = Modifier,
    bodyContent: @Composable () -> Unit,
    footerContent: @Composable () -> Unit
) {
    val zc = LocalZapedColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusCard))
            .background(zc.bgWhite0)
            .border(1.dp, zc.strokeSoft200, RoundedCornerShape(RadiusCard))
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .width(4.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(RadiusCheck))
                    .background(categoryColor.bar)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = ZapedTypography.titleMedium,
                    color = zc.textStrong950
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeRange,
                    style = ZapedTypography.bodySmall,
                    color = zc.textSub600
                )
            }
        }

        HorizontalDivider(color = zc.strokeSoft200)

        // Body
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            bodyContent()
        }

        HorizontalDivider(color = zc.strokeSoft200)

        // Footer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(zc.bgWeak50)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            footerContent()
        }
    }
}
