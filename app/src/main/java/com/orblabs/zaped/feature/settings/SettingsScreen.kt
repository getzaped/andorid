package com.orblabs.zaped.feature.settings

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orblabs.zaped.data.model.CalendarAccessRole
import com.orblabs.zaped.data.model.CalendarConnection
import com.orblabs.zaped.data.model.CalendarConnectionStatus
import com.orblabs.zaped.data.model.ConnectedCalendar
import com.orblabs.zaped.feature.calendar.model.parseCalendarColor
import java.time.Instant

/** Status green for an active connection; the theme has no success token yet. */
private val ActiveGreen = Color(0xFF1DAF61)

/**
 * Full-screen settings, rendered over the signed-in shell
 * ([com.orblabs.zaped.navigation.MainScreen]) with the bottom bar hidden.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onThemeChange: (String) -> Unit,
    onConnectGoogleCalendar: () -> Unit,
    onRetryIntegrations: () -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(com.orblabs.zaped.theme.R.drawable.arrow_back),
                            contentDescription = "Navigate up"
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
//            SettingsAppearanceSection(
//                themeMode = uiState.themeMode,
//                onThemeChange = onThemeChange
//            )
            SettingsIntegrationSection(
                integrations = uiState.integrations,
                isConnecting = uiState.isConnecting,
                onConnect = onConnectGoogleCalendar,
                onRetry = onRetryIntegrations,
            )

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onBackground,
                    contentColor = MaterialTheme.colorScheme.background
                )
            ) {
                Text(text = "Log out", fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
fun SectionContainer(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
//            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
//            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
fun SegmentedControl(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                    .clickable { onOptionSelected(option) }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SettingsAppearanceSection(
    themeMode: String,
    onThemeChange: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        SectionTitle(text = "Appearance")

        SectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Theme",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "System follows your device.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                SegmentedControl(
                    options = listOf("Light", "Dark", "System"),
                    selectedOption = themeMode,
                    onOptionSelected = onThemeChange
                )
            }
        }
    }
}

@Composable
fun SettingsIntegrationSection(
    integrations: IntegrationsState,
    isConnecting: Boolean,
    onConnect: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {


        SectionContainer {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Calendar Integration",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Show events from your other calendars next to your task. Read-only for now",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                when (integrations) {
                    IntegrationsState.Loading -> Box(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    }

                    IntegrationsState.Failed -> Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Couldn't load your calendars.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IntegrationButton(
                            text = "Try again",
                            textColor = MaterialTheme.colorScheme.onSurface,
                            onClick = onRetry,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    is IntegrationsState.Loaded -> {
                        if (integrations.connections.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "No calendars connected yet.",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                IntegrationButton(
                                    text = if (isConnecting) "Connecting…" else "Connect Google Calendar",
                                    textColor = MaterialTheme.colorScheme.onSurface,
                                    onClick = onConnect,
                                    enabled = !isConnecting,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        integrations.connections.forEachIndexed { index, connection ->
                            if (index > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                            ConnectionCard(
                                connection = connection,
                                isConnecting = isConnecting,
                                onReconnect = onConnect,
                            )
                        }
                    }
                }

//                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

//                IntegrationConnectRow(title = "Outlook")

//                IntegrationButton(
//                    text = "Connect another account",
//                    textColor = MaterialTheme.colorScheme.onSurfaceVariant,
//                    modifier = Modifier.fillMaxWidth()
//                )
            }
        }
    }
}

@Composable
private fun ConnectionCard(
    connection: CalendarConnection,
    isConnecting: Boolean,
    onReconnect: () -> Unit,
) {
    val calendars = connection.listedCalendars
    Column(
        modifier = Modifier
            .fillMaxWidth()
//                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(11.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Google Calendar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (connection.needsReconnect) {
                    Badge(
                        text = "Needs reconnecting",
                        textColor = MaterialTheme.colorScheme.error,
                        backgroundColor = MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                    )
                } else {
                    Badge(
                        text = "Active",
                        textColor = ActiveGreen,
                        backgroundColor = ActiveGreen.copy(alpha = 0.16f)
                    )
                }
            }
            Text(
                text = connection.email,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${calendarCountLabel(calendars.size)} · ${syncedLabel(connection.lastSyncedAt)}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
//
//                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
//                        IntegrationButton(
//                            text = "Sync now",
//                            textColor = Color(0xFF1DAF61),
//                            modifier = Modifier.weight(1f)
//                        )
//                        IntegrationButton(
//                            text = "Disconnect",
//                            textColor = MaterialTheme.colorScheme.error,
//                            modifier = Modifier.weight(1f)
//                        )
//                    }

        if (connection.needsReconnect) {
            IntegrationButton(
                text = if (isConnecting) "Connecting…" else "Reconnect",
                textColor = MaterialTheme.colorScheme.onSurface,
                onClick = onReconnect,
                enabled = !isConnecting,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (calendars.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            calendars.forEach { calendar -> SubCalendarRow(calendar = calendar) }
        }
    }
}

private fun calendarCountLabel(count: Int) = if (count == 1) "1 calendar" else "$count calendars"

private fun syncedLabel(lastSyncedAt: Instant?): String {
    if (lastSyncedAt == null) return "Not synced yet"
    val relative = DateUtils.getRelativeTimeSpanString(
        lastSyncedAt.toEpochMilli(),
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    )
    return "Synced $relative"
}

@Composable
fun SubCalendarRow(calendar: ConnectedCalendar) {
    val badgeColor = parseCalendarColor(calendar.colorHex) ?: MaterialTheme.colorScheme.primary
    val badges = buildList {
        if (calendar.isPrimary) add("Primary")
        if (!calendar.isWritable) add("Read-only")
    }
    val checked = calendar.isVisible
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.size(10.dp).background(badgeColor, RoundedCornerShape(2.dp)))
            Text(
                text = calendar.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            badges.forEach { badgeText ->
                val isPrimary = badgeText == "Primary"
                Badge(
                    text = badgeText,
                    textColor = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    backgroundColor = if (isPrimary) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
                    borderColor = if (isPrimary) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
//        Switch(
//            checked = checked,
//            onCheckedChange = null,
//            modifier = Modifier.scale(0.7f)
//        )
    }
}

@Composable
fun Badge(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    borderColor: Color = Color.Transparent
) {
    Box(
        modifier = Modifier
            .border(1.dp, borderColor, RoundedCornerShape(50.dp))
            .background(backgroundColor, RoundedCornerShape(50.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            color = textColor
        )
    }
}

@Composable
fun IntegrationButton(
    text: String,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) textColor else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
@Preview(showBackground = true)
fun SettingsScreenPreview() {
    SettingsScreen(
        uiState = SettingsUiState(
            themeMode = "System",
            integrations = IntegrationsState.Loaded(
                listOf(
                    CalendarConnection(
                        id = "preview",
                        email = "user@example.com",
                        status = CalendarConnectionStatus.ACTIVE,
                        lastError = null,
                        lastSyncedAt = Instant.now().minusSeconds(300),
                        calendars = listOf(
                            ConnectedCalendar(
                                id = "primary",
                                name = "user@example.com",
                                colorHex = "#9FE1E7",
                                accessRole = CalendarAccessRole.OWNER,
                                isPrimary = true,
                                isVisible = true,
                                isDefault = true,
                            ),
                            ConnectedCalendar(
                                id = "holidays",
                                name = "Holidays",
                                colorHex = "#1DAF61",
                                accessRole = CalendarAccessRole.READER,
                                isPrimary = false,
                                isVisible = true,
                                isDefault = false,
                            ),
                        ),
                    )
                )
            ),
        ),
        onThemeChange = {},
        onConnectGoogleCalendar = {},
        onRetryIntegrations = {},
        onBack = {},
        onLogout = {},
    )
}
