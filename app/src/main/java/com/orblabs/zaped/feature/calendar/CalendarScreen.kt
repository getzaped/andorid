package com.orblabs.zaped.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.orblabs.zaped.helpers.DateHeader
import com.orblabs.zaped.helpers.dateHeader
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTheme
import java.time.LocalDate

/**
 * Calendar tab content — the base destination of the signed-in shell
 * ([com.orblabs.zaped.navigation.MainScreen]), which hosts the bottom bar.
 */
@Composable
fun CalendarScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarContent(
        uiState = uiState,
        onOpenSettings = onOpenSettings,
        modifier = modifier,
    )
}

/** Stateless body of the calendar tab, so previews can pass sample state. */
@Composable
private fun CalendarContent(
    uiState: CalendarUiState,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DateHeaderTitle(uiState.dateHeader)
            ProfileChip(
                initials = uiState.initials,
                onClick = onOpenSettings,
            )
        }
    }
}

/** The two-line date header: small subtitle above, big title below. */
@Composable
private fun DateHeaderTitle(
    header: DateHeader,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = header.title,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = header.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = LocalZapedColors.current.textSub600,
        )
    }
}

/** Circular profile chip with the user's initials — opens settings. */
@Composable
private fun ProfileChip(
    initials: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zapedColors = LocalZapedColors.current
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(zapedColors.aiLighter)
            .semantics { contentDescription = "Open settings" }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall,
            color = zapedColors.aiBase,
        )
    }
}

@Composable
@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
fun CalendarScreenPreview() {
    ZapedTheme {
        CalendarContent(
            uiState = CalendarUiState(
                dateHeader = dateHeader(LocalDate.now()),
                initials = "JO",
            ),
            onOpenSettings = {},
        )
    }
}

@Composable
@Preview(showBackground = true, backgroundColor = 0xFF171717)
fun CalendarScreenDarkPreview() {
    ZapedTheme(darkTheme = true) {
        CalendarContent(
            uiState = CalendarUiState(
                // A past date renders as the weekday name, e.g. "Monday".
                dateHeader = dateHeader(LocalDate.of(2026, 11, 16)),
                initials = "AM",
            ),
            onOpenSettings = {},
        )
    }
}
