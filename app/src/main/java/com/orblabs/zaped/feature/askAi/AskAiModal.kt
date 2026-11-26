package com.orblabs.zaped.feature.askAi

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orblabs.zaped.components.ZapedAiChatBubbleBot
import com.orblabs.zaped.components.ZapedAiChatBubbleMe
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusButton
import com.orblabs.zaped.theme.ZapedTypography
import kotlinx.coroutines.launch

private val Suggestions = listOf(
    "What's on my calendar today?",
    "Plan my day around my tasks",
    "Add a task to call Mom tomorrow",
    "Move my next meeting by 30 minutes",
)

/**
 * Ask Zaped chat sheet. Closing keeps the conversation (it lives in the ViewModel); "New
 * chat" clears it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskAiModal(
    onDismiss: () -> Unit,
    viewModel: AskAiViewModel = hiltViewModel(),
) {
    val zc = LocalZapedColors.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var composerText by rememberSaveable { mutableStateOf("") }

    fun send(text: String) {
        if (text.isBlank() || uiState.isLoading) return
        composerText = ""
        viewModel.sendMessage(text)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = zc.bgWhite0,
        contentColor = zc.textStrong950,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .imePadding()
        ) {
            ChatHeader(
                showNewChat = uiState.messages.isNotEmpty(),
                onNewChat = viewModel::newChat,
                onClose = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
                },
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (uiState.messages.isEmpty()) {
                    Welcome(onSuggestion = ::send)
                } else {
                    ChatMessages(
                        messages = uiState.messages,
                        onRetry = viewModel::retry,
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                AiHabitInput(
                    query = composerText,
                    onQueryChange = { composerText = it },
                    onGenerate = { send(composerText) },
                    onClear = { composerText = "" },
                    onStop = viewModel::stop,
                    isGenerating = uiState.isLoading,
                    canGenerate = composerText.isNotBlank() && !uiState.isLoading,
                    placeholder = if (uiState.messages.isEmpty()) "Ask anything…" else "Ask a follow-up…",
                )
            }
        }
    }
}

@Composable
private fun ChatHeader(
    showNewChat: Boolean,
    onNewChat: () -> Unit,
    onClose: () -> Unit,
) {
    val zc = LocalZapedColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AiMark(size = 28)
        Text(
            text = "Ask Zaped",
            style = TextStyle(
                fontFamily = ZapedTypography.titleMedium.fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                letterSpacing = (-0.27).sp
            ),
            color = zc.textStrong950
        )
        Spacer(modifier = Modifier.weight(1f))
        if (showNewChat) {
            TextButton(onClick = onNewChat, contentPadding = PaddingValues(horizontal = 10.dp)) {
                Text("New chat", style = ZapedTypography.labelLarge, color = zc.textSub600)
            }
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(zc.bgWeak50)
                .clickable(onClickLabel = "Close", onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = CloseIcon,
                contentDescription = "Close",
                tint = zc.textSub600,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun AiMark(size: Int) {
    val zc = LocalZapedColors.current
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(zc.aiBase),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "✧", color = Color.White, style = ZapedTypography.labelSmall)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Welcome(onSuggestion: (String) -> Unit) {
    val zc = LocalZapedColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "How can I ease your day?",
            style = TextStyle(
                fontFamily = ZapedTypography.titleMedium.fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 30.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.16).sp
            ),
            color = zc.textStrong950
        )
        Text(
            text = "I can look up and change your tasks and calendar.",
            style = ZapedTypography.bodyMedium,
            color = zc.textSub600,
        )
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Suggestions.forEach { suggestion ->
                SuggestionChip(text = suggestion, onClick = { onSuggestion(suggestion) })
            }
        }
    }
}

@Composable
private fun ChatMessages(
    messages: List<ChatMessage>,
    onRetry: () -> Unit,
) {
    val listState = rememberLazyListState()
    val last = messages.lastOrNull()

    // A new message (question or reply) always scrolls into view.
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }
    // While a reply streams in, keep its bottom in view, unless the user has scrolled up
    // to read something earlier.
    LaunchedEffect(last?.text?.length, last?.actions?.size, last?.isStreaming) {
        val lastIndex = messages.lastIndex
        if (lastIndex < 0) return@LaunchedEffect
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return@LaunchedEffect
        if (lastVisible >= lastIndex) listState.scrollToItem(lastIndex, FOLLOW_OFFSET)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(messages, key = { it.id }) { message ->
            Box(modifier = Modifier.animateItem()) {
                when (message.sender) {
                    MessageSender.USER -> Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        ZapedAiChatBubbleMe(text = message.text, modifier = Modifier.widthIn(max = 300.dp))
                    }
                    MessageSender.AI -> AiReply(
                        message = message,
                        onRetry = if (message.isError && message == last) onRetry else null,
                    )
                }
            }
        }
    }
}

/** Scroll offset large enough to land on the end of the last item (the list clamps it). */
private const val FOLLOW_OFFSET = 100_000

@Composable
private fun AiReply(message: ChatMessage, onRetry: (() -> Unit)?) {
    val zc = LocalZapedColors.current
    ZapedAiChatBubbleBot(
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when {
                    message.text.isBlank() && message.isStreaming -> TypingIndicator()
                    message.text.isNotBlank() -> {
                        val codeBackground = zc.bgWeak50
                        val styled = remember(message.text) { chatMarkdown(message.text, codeBackground) }
                        Text(
                            text = styled,
                            style = ZapedTypography.bodyMedium,
                            color = if (message.isError) MaterialTheme.colorScheme.error else zc.textStrong950,
                        )
                    }
                }
                message.actions.forEach { action -> ActionCard(action) }
                if (onRetry != null) {
                    TextButton(onClick = onRetry, contentPadding = PaddingValues(horizontal = 0.dp)) {
                        Text("Try again", style = ZapedTypography.labelLarge, color = zc.aiBase)
                    }
                }
            }
        }
    )
}

/** Three dots pulsing in turn while the first words of a reply are on their way. */
@Composable
private fun TypingIndicator() {
    val zc = LocalZapedColors.current
    val transition = rememberInfiniteTransition(label = "typing")
    Row(
        modifier = Modifier.height(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(3) { index ->
            val alpha by transition.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 500, delayMillis = index * 150),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "typingDot$index",
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(alpha)
                    .clip(CircleShape)
                    .background(zc.textSoft400)
            )
        }
    }
}

/** A change the assistant made (or tried to), so the user can see exactly what happened. */
@Composable
private fun ActionCard(action: AiAction) {
    val zc = LocalZapedColors.current
    val error = MaterialTheme.colorScheme.error
    val shape = RoundedCornerShape(RadiusButton)
    val accent = when {
        action.failed -> error
        action.kind.isEvent -> zc.categories.work.bar
        else -> zc.aiBase
    }
    val deleted = action.kind == AiAction.Kind.TASK_DELETED || action.kind == AiAction.Kind.EVENT_DELETED
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(zc.bgWhite0)
            .border(1.dp, if (action.failed) error.copy(alpha = 0.4f) else zc.strokeSoft200, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (action.kind.isEvent) EventIcon else TaskIcon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = action.title,
                style = ZapedTypography.labelLarge,
                color = zc.textStrong950,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (deleted && !action.failed) TextDecoration.LineThrough else null,
            )
            action.detail?.let { detail ->
                Text(
                    text = detail,
                    style = ZapedTypography.bodySmall,
                    color = if (action.failed) error else zc.textSub600,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (action.failed) "Failed" else action.kind.label,
            style = ZapedTypography.labelSmall,
            color = accent,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(accent.copy(alpha = 0.1f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
        )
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
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .height(34.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = ZapedTypography.bodyMedium.fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                letterSpacing = (-0.084).sp
            ),
            color = zc.textSub600
        )
    }
}

// --- Icons ---

private val CloseIcon: ImageVector by lazy {
    ImageVector.Builder("Close", 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
            moveTo(6f, 6f); lineTo(18f, 18f)
            moveTo(18f, 6f); lineTo(6f, 18f)
        }
    }.build()
}

private val TaskIcon: ImageVector by lazy {
    ImageVector.Builder("Task", 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(12f, 3f); arcTo(9f, 9f, 0f, false, true, 12f, 21f); arcTo(9f, 9f, 0f, false, true, 12f, 3f)
            moveTo(8f, 12.5f); lineTo(11f, 15.5f); lineTo(16.5f, 9.5f)
        }
    }.build()
}

private val EventIcon: ImageVector by lazy {
    ImageVector.Builder("Event", 24.dp, 24.dp, 24f, 24f).apply {
        path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
            moveTo(6f, 5f); lineTo(18f, 5f); quadTo(20f, 5f, 20f, 7f); lineTo(20f, 19f); quadTo(20f, 21f, 18f, 21f)
            lineTo(6f, 21f); quadTo(4f, 21f, 4f, 19f); lineTo(4f, 7f); quadTo(4f, 5f, 6f, 5f); close()
            moveTo(4f, 10f); lineTo(20f, 10f)
            moveTo(8f, 3f); lineTo(8f, 7f)
            moveTo(16f, 3f); lineTo(16f, 7f)
        }
    }.build()
}
