package com.orblabs.zaped.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.helpers.DateHeader
import com.orblabs.zaped.helpers.dateHeader
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTheme
import java.time.LocalDate

/**
 * Calendar tab content — the base destination of the signed-in shell
 * ([com.orblabs.zaped.navigation.MainScreen]), which hosts the bottom bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { DateHeaderTitle(dateHeader(LocalDate.now())) },
            actions = {
                ProfileChip(
                    initials = "JO", // TODO: derive from the signed-in user
                    onClick = onOpenSettings,
                )
            },
            // Blend into the page background — the header is content, not chrome.
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
    }
}

/** The two-line date header: small subtitle above, big title below. */
@Composable
private fun DateHeaderTitle(
    header: DateHeader,
    modifier: Modifier = Modifier,
) {
    // The default title slot is bottom-aligned; stretch and centre the two
    // lines so they sit balanced in the bar instead of hugging its bottom.
    Column(
        modifier = modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Center,
    ) {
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
        CalendarScreen(onOpenSettings = {})
    }
}

@Composable
@Preview(showBackground = true, backgroundColor = 0xFF171717)
fun CalendarScreenDarkPreview() {
    ZapedTheme(darkTheme = true) {
        CalendarScreen(onOpenSettings = {})
    }
}
