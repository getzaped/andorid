package com.orblabs.zaped.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.R
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.zapedShadow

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
            contentColor = zc.textOnAccent,
        ),
        shape = RoundedCornerShape(RadiusButton),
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
    val shape = RoundedCornerShape(RadiusButton)
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.zapedShadow(zc.shadowXs, shape),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = zc.bgWhite0,
            contentColor = zc.textSub600,
        ),
        border = BorderStroke(1.dp, zc.strokeSoft200),
        shape = shape,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        content()
    }
}

@Composable
fun ZapedButtonGoogle(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    text: String = "Continue with Google",
) {
    val zc = LocalZapedColors.current
    val shape = RoundedCornerShape(RadiusButton)
    OutlinedButton(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier.zapedShadow(zc.shadowXs, shape),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = zc.bgWhite0,
            contentColor = zc.textSub600,
        ),
        border = BorderStroke(1.dp, zc.strokeSoft200),
        shape = shape,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = zc.textSub600,
                strokeWidth = 2.dp,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.google_icon),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleSmall,
                    color = zc.textSub600
                )
            }
        }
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
            contentColor = zc.textSub600,
        ),
        shape = RoundedCornerShape(RadiusButton),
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
        shape = RoundedCornerShape(RadiusButton),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    ) {
        content()
    }
}
