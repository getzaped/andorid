package com.orblabs.zaped.feature.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTheme

/**
 * Segmented view mode selector component for toggling calendar layout views.
 *
 * @param currentMode Currently active [CalendarViewMode].
 * @param onModeSelected Callback when a mode is selected.
 * @param modifier Optional modifier.
 */
@Composable
fun ViewModeSelector(
    currentMode: CalendarViewMode,
    onModeSelected: (CalendarViewMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(zapedColors.bgWeak50)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(CalendarViewMode.SCHEDULED, CalendarViewMode.DAY_1).forEach { mode ->
            val isSelected = mode == currentMode
            val label = when (mode) {
                CalendarViewMode.SCHEDULED -> "Scheduled"
                else -> "Days"
            }

            val pillBg = if (isSelected) zapedColors.primaryBase else androidx.compose.ui.graphics.Color.Transparent
            val textColor = if (isSelected) zapedColors.textOnAccent else zapedColors.textSub600

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(pillBg)
                    .clickable(
                        role = Role.Button,
                        onClick = { onModeSelected(mode) },
                    )
                    .semantics { contentDescription = "Switch to $label view" }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = textColor,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ViewModeSelectorPreview() {
    ZapedTheme {
        ViewModeSelector(
            currentMode = CalendarViewMode.DAY_1,
            onModeSelected = {},
        )
    }
}
