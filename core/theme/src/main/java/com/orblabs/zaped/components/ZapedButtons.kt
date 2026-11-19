package com.orblabs.zaped.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton

@Composable
fun ZapedButtonPrimary(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val zc = LocalZapedColors.current
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = zc.primaryBase,
            contentColor = zc.textWhite0,
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(RadiusButton),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        content()
    }
}

@Composable
fun ZapedButtonStroke(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val zc = LocalZapedColors.current
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = zc.textStrong950,
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, zc.strokeSoft200),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(RadiusButton),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        content()
    }
}

@Composable
fun ZapedButtonLighter(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val zc = LocalZapedColors.current
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = zc.bgWeak50,
            contentColor = zc.textStrong950,
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(RadiusButton),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        content()
    }
}

@Composable
fun ZapedButtonGhost(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val zc = LocalZapedColors.current
    TextButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(
            contentColor = zc.textSub600,
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(RadiusButton),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        content()
    }
}
