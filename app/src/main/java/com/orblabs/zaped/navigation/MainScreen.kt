package com.orblabs.zaped.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch

/**
 * Tab pages of the signed-in shell, in swipe order. The [HorizontalPager]
 * pages and [ZapedBottomBar]'s navigable sections must stay in sync with
 * this list.
 */
private val tabSections = listOf(ZapedSection.CALENDAR, ZapedSection.TASKS)

/**
 * Post-auth navigation shell: hosts the floating [ZapedBottomBar] and a
 * [HorizontalPager] of the tab screens. Full-screen destinations
 * ([MainNavKey], e.g. [MainNavKey.Settings]) live on the root back stack in
 * [ZapedApp] and are rendered over this shell with the bottom bar hidden.
 *
 * Swiping moves between tabs and moves the bar's selection with it; tapping
 * a tab animates the pager to that page. ASK_AI is a transient action that
 * opens a modal bottom sheet, so the bar's selection stays on the active tab
 * while it is open.
 */
@Composable
fun MainScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var askAiModalOpen by rememberSaveable { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { tabSections.size })
    val scope = rememberCoroutineScope()

    Box(modifier = modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            when (tabSections[page]) {
                ZapedSection.CALENDAR -> CalendarScreen(onOpenSettings = onOpenSettings)
                ZapedSection.TASKS -> TasksScreen()
                else -> Unit
            }
        }

        ZapedBottomBar(
            selectedSection = tabSections[pagerState.currentPage],
            onSectionClick = { section ->
                when (section) {
                    ZapedSection.ASK_AI -> askAiModalOpen = true
                    else -> {
                        askAiModalOpen = false
                        scope.launch {
                            pagerState.animateScrollToPage(
                                tabSections.indexOf(section),
                            )
                        }
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp, start = 32.dp, end = 32.dp),
        )
    }

    if (askAiModalOpen) {
        AskAiModal(onDismiss = { askAiModalOpen = false })
    }
}
