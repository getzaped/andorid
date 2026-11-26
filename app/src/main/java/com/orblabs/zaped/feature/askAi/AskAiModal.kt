package com.orblabs.zaped.feature.askAi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.orblabs.zaped.components.ZapedAiChatBubbleBot
import com.orblabs.zaped.components.ZapedAiChatBubbleMe
import com.orblabs.zaped.components.ZapedEventBlock
import com.orblabs.zaped.components.ZapedEventState
import com.orblabs.zaped.components.ZapedTaskRow
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTypography

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AskAiModal(
    onDismiss: () -> Unit,
    viewModel: AskAiViewModel = hiltViewModel(),
) {
    val zc = LocalZapedColors.current
    val uiState by viewModel.uiState.collectAsState()

    val suggestions = listOf(
        "Prioritize my tasks for today",
        "How does my day look?",
        "Add task Buy groceries tomorrow",
        "Add event Team Meeting today 3 PM",
    )

    var composerText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = zc.bgWhite0,
        contentColor = zc.textStrong950,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(zc.aiBase),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✧",
                        color = Color.White,
                        style = ZapedTypography.labelSmall
                    )
                }
                Text(
                    text = "Ask Zaped",
                    style = TextStyle(
                        fontFamily = ZapedTypography.titleMedium.fontFamily,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.27).sp
                    ),
                    color = zc.textStrong950
                )

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(zc.bgWeak50)
                        .clickable {
                            viewModel.cancelAndReset()
                            onDismiss()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "×",
                        color = zc.textSub600,
                        style = ZapedTypography.titleMedium
                    )
                }
            }

            // Chat Messages / Welcome Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(horizontal = 20.dp)
            ) {
                if (uiState.messages.isEmpty()) {
                    Column(
                        modifier = Modifier.padding(top = 24.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "How can I ease your day?",
                            style = TextStyle(
                                fontFamily = ZapedTypography.titleMedium.fontFamily,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                                fontSize = 32.sp,
                                lineHeight = 40.sp,
                                letterSpacing = (-0.16).sp
                            ),
                            color = zc.textStrong950
                        )

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            suggestions.forEach { suggestion ->
                                SuggestionChip(
                                    text = suggestion,
                                    onClick = {
                                        composerText = ""
                                        viewModel.sendMessage(suggestion)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.messages) { message ->
                            when (message.sender) {
                                MessageSender.USER -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        ZapedAiChatBubbleMe(text = message.text)
                                    }
                                }
                                MessageSender.AI -> {
                                    ZapedAiChatBubbleBot(
                                        content = {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (message.text.isNotBlank()) {
                                                    Text(
                                                        text = message.text,
                                                        style = ZapedTypography.bodyMedium,
                                                        color = zc.textStrong950
                                                    )
                                                } else if (message.isStreaming) {
                                                    Text(
                                                        text = "Thinking...",
                                                        style = ZapedTypography.bodyMedium,
                                                        color = zc.textSoft400
                                                    )
                                                }

                                                // Render AI-to-UI components cleanly
                                                message.renderableUis.forEach { ui ->
                                                    when (ui) {
                                                        is RenderableUi.TaskCard -> {
                                                            var checked by remember { mutableStateOf(false) }
                                                            ZapedTaskRow(
                                                                title = ui.title,
                                                                checked = checked,
                                                                onCheckedChange = { checked = it }
                                                            )
                                                        }
                                                        is RenderableUi.EventCard -> {
                                                            ZapedEventBlock(
                                                                title = ui.title,
                                                                timeRange = ui.timeRange,
                                                                categoryColor = zc.categories.work,
                                                                state = ZapedEventState.DEFAULT
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Input Composer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                AiHabitInput(
                    query = composerText,
                    onQueryChange = { composerText = it },
                    onGenerate = {
                        val text = composerText
                        if (text.isNotBlank()) {
                            composerText = ""
                            viewModel.sendMessage(text)
                        }
                    },
                    onClear = { composerText = "" },
                    isGenerating = uiState.isLoading,
                    canGenerate = composerText.isNotBlank() && !uiState.isLoading,
                )
            }
        }
    }
}

@Composable
private fun SuggestionChip(text: String, onClick: () -> Unit) {
    val zc = LocalZapedColors.current

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(zc.bgWhite0)
            .border(1.dp, zc.strokeSoft200, RoundedCornerShape(999.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp)
            .height(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = ZapedTypography.bodyMedium.fontFamily,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.084).sp
            ),
            color = zc.textSub600
        )
    }
}
