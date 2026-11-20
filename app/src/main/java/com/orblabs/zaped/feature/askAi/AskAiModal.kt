package com.orblabs.zaped.feature.askAi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.components.ZapedAiChatBubbleMe
import com.orblabs.zaped.components.ZapedBadge
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.RadiusInput
import com.orblabs.zaped.theme.RadiusCard
import com.orblabs.zaped.theme.ZapedTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskAiModal(onDismiss: () -> Unit) {
    val zc = LocalZapedColors.current
    var selectedBlock by remember { mutableStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = zc.bgWhite0,
        contentColor = zc.textStrong950,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
        ) {
            // User message (me)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                ZapedAiChatBubbleMe(text = "Find 2 hours for the pitch deck")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Processing steps
            Column(modifier = Modifier.padding(start = 12.dp)) {
                AiStep(text = "Read 24 events this week")
                Spacer(modifier = Modifier.height(8.dp))
                AiStep(text = "Due Fri 13 · P1")
                Spacer(modifier = Modifier.height(8.dp))
                AiStep(text = "Ranked free blocks ≥ 2h")
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Options
            Column {
                AiOption(
                    title = "Today · 14:00 – 16:00",
                    subtitle = "Longest free block",
                    badge = "Best",
                    selected = selectedBlock == 0,
                    onClick = { selectedBlock = 0 }
                )
                Spacer(modifier = Modifier.height(8.dp))
                AiOption(
                    title = "Fri · 12:00 – 14:00",
                    subtitle = "Tight before demo day",
                    badge = null,
                    selected = selectedBlock == 1,
                    onClick = { selectedBlock = 1 }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // CTA Button
            Button(
                onClick = { onDismiss() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(RadiusButton),
                colors = ButtonDefaults.buttonColors(
                    containerColor = zc.bgStrong950,
                    contentColor = zc.textWhite0
                )
            ) {
                Text(
                    text = "Block it",
                    style = ZapedTypography.titleSmall,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Composer
            AiComposer()
        }
    }
}

@Composable
private fun AiStep(text: String) {
    val zc = LocalZapedColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        CheckCircleIcon(
            modifier = Modifier.size(16.dp),
            color = zc.aiBase
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = ZapedTypography.bodyMedium,
            color = zc.textSub600
        )
    }
}

@Composable
private fun CheckCircleIcon(modifier: Modifier = Modifier, color: Color) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 1.5.dp.toPx()
            val startX = size.width * 0.28f
            val startY = size.height * 0.5f
            val midX = size.width * 0.44f
            val midY = size.height * 0.68f
            val endX = size.width * 0.72f
            val endY = size.height * 0.35f
            
            drawLine(
                color = Color.White,
                start = androidx.compose.ui.geometry.Offset(startX, startY),
                end = androidx.compose.ui.geometry.Offset(midX, midY),
                strokeWidth = strokeWidth,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = androidx.compose.ui.geometry.Offset(midX, midY),
                end = androidx.compose.ui.geometry.Offset(endX, endY),
                strokeWidth = strokeWidth,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

@Composable
private fun AiOption(
    title: String,
    subtitle: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val zc = LocalZapedColors.current

    val bgColor = if (selected) zc.bgWeak50 else Color.Transparent
    val borderColor = if (selected) zc.strokeStrong950 else zc.strokeSoft200

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusCard))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(RadiusCard))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Radio button
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 5.dp else 1.5.dp,
                    color = if (selected) zc.textStrong950 else zc.strokeSub300,
                    shape = CircleShape
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Text
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = ZapedTypography.titleMedium,
                color = zc.textStrong950
            )
            Text(
                text = subtitle,
                style = ZapedTypography.bodyMedium,
                color = zc.textSub600
            )
        }

        // Badge
        if (badge != null) {
            ZapedBadge(
                text = badge,
                containerColor = zc.aiBase,
                contentColor = zc.textWhite0
            )
        }
    }
}

@Composable
private fun AiComposer(modifier: Modifier = Modifier) {
    val zc = LocalZapedColors.current
    var text by remember { mutableStateOf("") }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusInput))
            .border(1.dp, zc.strokeSoft200, RoundedCornerShape(RadiusInput))
            .background(zc.bgWhite0)
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sparkle icon
        Text(
            text = "✧",
            color = zc.aiBase,
            style = ZapedTypography.titleMedium
        )

        Spacer(modifier = Modifier.width(12.dp))

        BasicTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            textStyle = ZapedTypography.bodyMedium.copy(color = zc.textStrong950),
            cursorBrush = SolidColor(zc.textStrong950),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (text.isEmpty()) {
                        Text(
                            text = "Ask a follow-up…",
                            style = ZapedTypography.bodyMedium,
                            color = zc.textSub600
                        )
                    }
                    innerTextField()
                }
            }
        )

        // Voice button (btn-lighter)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(RadiusButton))
                .background(zc.bgWeak50)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            MicIcon(
                modifier = Modifier.size(16.dp),
                color = zc.textStrong950
            )
        }
    }
}

@Composable
private fun MicIcon(modifier: Modifier = Modifier, color: Color) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val strokeWidth = 1.5.dp.toPx()

        // Mic body
        val capsuleWidth = size.width * 0.35f
        val capsuleHeight = size.height * 0.55f
        val capsuleLeft = (size.width - capsuleWidth) / 2f
        val capsuleTop = size.height * 0.1f

        drawRoundRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(capsuleLeft, capsuleTop),
            size = androidx.compose.ui.geometry.Size(capsuleWidth, capsuleHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(capsuleWidth / 2, capsuleWidth / 2),
            style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
        )

        // Mic stand curve
        val curveLeft = size.width * 0.15f
        val curveTop = size.height * 0.4f
        val curveWidth = size.width * 0.7f
        val curveHeight = size.height * 0.4f

        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(curveLeft, curveTop),
            size = androidx.compose.ui.geometry.Size(curveWidth, curveHeight),
            style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
        )

        // Mic bottom stand
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width / 2f, curveTop + curveHeight),
            end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height * 0.9f),
            strokeWidth = strokeWidth
        )
    }
}
