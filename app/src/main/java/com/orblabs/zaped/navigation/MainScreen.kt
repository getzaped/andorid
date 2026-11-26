package com.orblabs.zaped.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.components.ZapedBottomBar
import com.orblabs.zaped.components.ZapedSection
import com.orblabs.zaped.feature.askAi.AskAiModal
import com.orblabs.zaped.feature.calendar.CalendarScreen
import com.orblabs.zaped.feature.tasks.TasksScreen

/**
 * Post-auth navigation shell: hosts the floating [ZapedBottomBar] and the
 * active tab screen. Full-screen destinations ([MainNavKey], e.g.
 * [MainNavKey.Settings]) live on the root back stack in [ZapedApp] and are
 * rendered over this shell with the bottom bar hidden.
 *
 * Tapping a tab switches the active screen. ASK_AI is a transient action
 * that opens a modal bottom sheet, so the selected section stays on the
 * active tab while it is open.
 */
@Composable
fun MainScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var askAiModalOpen by rememberSaveable { mutableStateOf(false) }
    var selectedSection by rememberSaveable { mutableStateOf(ZapedSection.CALENDAR) }

    Box(modifier = modifier.fillMaxSize()) {
        when (selectedSection) {
            ZapedSection.CALENDAR -> CalendarScreen(
                onOpenSettings = onOpenSettings,
                modifier = Modifier.fillMaxSize(),
            )
            ZapedSection.TASKS -> TasksScreen(modifier = Modifier.fillMaxSize())
            else -> Unit
        }

        ZapedBottomBar(
            selectedSection = selectedSection,
            onSectionClick = { section ->
                when (section) {
                    ZapedSection.ASK_AI -> askAiModalOpen = true
                    else -> {
                        askAiModalOpen = false
                        selectedSection = section
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp, start = 32.dp, end = 32.dp),
        )
    }

    if (askAiModalOpen) {
        AskAiModal(onDismiss = { askAiModalOpen = false })
    }
}
