package com.orblabs.zaped.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.R
import com.orblabs.zaped.theme.zapedShadow

@Composable
fun ZapedHeaderLogo(
    modifier: Modifier = Modifier,
    size: Dp = 45.dp,
) {
    val zc = LocalZapedColors.current
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = modifier
            .size(size)
            .zapedShadow(zc.shadowMd, shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.zaped_logo),
            contentDescription = "Zaped Logo",
            modifier = Modifier
                .size(size)
                .clip(shape)
        )
    }
}
