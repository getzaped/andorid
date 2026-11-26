package com.orblabs.zaped.feature.askAi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTypography

@Composable
fun AiHabitInput(
    query: String,
    onQueryChange: (String) -> Unit,
    onGenerate: () -> Unit,
    onClear: () -> Unit,
    isGenerating: Boolean = false,
    canGenerate: Boolean = false,
    showClose: Boolean = false,
    focusRequestKey: Int = 0,
    onFocusChange: (Boolean) -> Unit = {},
    placeholder: String = "Ask anything…",
    onStop: () -> Unit = {},
) {
    val zc = LocalZapedColors.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val isInputEnabled = true
    var isExpanded by remember { mutableStateOf(false) }
    var expansionThreshold by remember { mutableIntStateOf(Int.MAX_VALUE) }

    LaunchedEffect(query) {
        if (query.isEmpty()) {
            isExpanded = false
            expansionThreshold = Int.MAX_VALUE
        }
    }

    LaunchedEffect(focusRequestKey) {
        if (focusRequestKey > 0) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    BasicTextField(
        value = query,
        onValueChange = { value ->
            if (isExpanded && value.length < expansionThreshold) {
                isExpanded = false
                expansionThreshold = Int.MAX_VALUE
            }
            onQueryChange(value)
        },
        enabled = isInputEnabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp, max = 200.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { onFocusChange(it.isFocused) }
            .clip(RoundedCornerShape(28.dp))
            .background(zc.bgWeak50),
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Default
        ),
        textStyle = ZapedTypography.titleMedium.copy(
            color = zc.textStrong950.copy(
                alpha = if (isInputEnabled) 1f else 0.38f,
            )
        ),
        cursorBrush = SolidColor(zc.aiBase),
        singleLine = false,
        minLines = 1,
        maxLines = 5,
        onTextLayout = { textLayoutResult ->
            if (!isExpanded && textLayoutResult.lineCount > 1) {
                expansionThreshold = query.length.coerceAtLeast(1)
                isExpanded = true
            }
        },
        decorationBox = { innerTextField ->
            if (isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                ) {
                    AiHabitInputText(
                        query = query,
                        placeholder = placeholder,
                        innerTextField = innerTextField,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 40.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AiHabitInputWand()
                        Spacer(modifier = Modifier.weight(1f))
                        AiHabitInputActions(
                            query = query,
                            showClose = showClose,
                            canGenerate = canGenerate,
                            isGenerating = isGenerating,
                            onClear = onClear,
                            onGenerate = onGenerate,
                            onStop = onStop,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    AiHabitInputWand()
                    Spacer(modifier = Modifier.width(4.dp))
                    AiHabitInputText(
                        query = query,
                        placeholder = placeholder,
                        innerTextField = innerTextField,
                        modifier = Modifier.weight(1f),
                    )
                    AiHabitInputActions(
                        query = query,
                        showClose = showClose,
                        canGenerate = canGenerate,
                        isGenerating = isGenerating,
                        onClear = onClear,
                        onGenerate = onGenerate,
                        onStop = onStop,
                        modifier = Modifier.heightIn(min = 40.dp),
                    )
                }
            }
        },
    )
}

@Composable
private fun AiHabitInputWand() {
    val zc = LocalZapedColors.current
    Box(
        modifier = Modifier.size(40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "✧",
            color = zc.aiBase,
            style = ZapedTypography.titleMedium
        )
    }
}

@Composable
private fun AiHabitInputText(
    query: String,
    placeholder: String,
    innerTextField: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zc = LocalZapedColors.current
    Box(
        modifier = modifier.heightIn(min = 40.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (query.isEmpty()) {
            Text(
                text = placeholder,
                style = ZapedTypography.titleMedium,
                color = zc.textSub600.copy(alpha = 0.5f),
            )
        }
        innerTextField()
    }
}

@Composable
private fun AiHabitInputActions(
    query: String,
    showClose: Boolean,
    canGenerate: Boolean,
    isGenerating: Boolean,
    onClear: () -> Unit,
    onGenerate: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zc = LocalZapedColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showClose) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(zc.bgWhite0)
                    .clickable { onClear() },
                contentAlignment = Alignment.Center
            ) {
                Text("×", color = zc.textSub600)
            }
        } else if (isGenerating) {
            // While a reply streams, the button stops it.
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(zc.textStrong950)
                    .clickable(onClickLabel = "Stop answering") { onStop() },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(zc.bgWhite0)
                )
            }
        } else {
            val isGenerateEnabled = canGenerate && !isGenerating
            val containerColor = when {
                isGenerating -> zc.aiBase.copy(alpha = 0.5f)
                isGenerateEnabled -> zc.aiBase
                else -> zc.aiBase.copy(alpha = 0.4f)
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(containerColor)
                    .clickable(enabled = isGenerateEnabled) { onGenerate() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "→",
                    color = Color.White.copy(alpha = if (isGenerateEnabled) 1f else 0.6f)
                )
            }
        }
    }
}
