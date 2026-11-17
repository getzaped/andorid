package com.orblabs.zaped.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orblabs.zaped.components.ZapedBottomBar
import com.orblabs.zaped.components.ZapedSection
import com.orblabs.zaped.feature.askAi.AskAiModal
import com.orblabs.zaped.feature.tasks.TasksModal

/**
 * Home (Calendar) screen — hosts the floating [ZapedBottomBar].
 *
 * CALENDAR is this screen itself, so selecting it is a no-op that just closes
 * any open modal. TASKS and ASK_AI open placeholder modal bottom sheets; the
 * bar's selected section stays CALENDAR the whole time.
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit
) {
    var activeModal by rememberSaveable { mutableStateOf<ZapedSection?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 84.dp), // keep content clear of the floating bar
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Home Screen",
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )

            Text(
                text = "Welcome to the home screen",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )

            Button(
                onClick = onLogout,
                modifier = Modifier.padding(top = 32.dp)
            ) {
                Text(text = "Log out", fontSize = 16.sp)
            }
        }

        ZapedBottomBar(
            selectedSection = ZapedSection.CALENDAR,
            onSectionClick = { section ->
                when (section) {
                    ZapedSection.CALENDAR -> activeModal = null
                    else -> activeModal = section
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp, start = 32.dp, end = 32.dp),
        )
    }

    when (activeModal) {
        ZapedSection.TASKS -> TasksModal(onDismiss = { activeModal = null })
        ZapedSection.ASK_AI -> AskAiModal(onDismiss = { activeModal = null })
        ZapedSection.CALENDAR, null -> Unit
    }
}

@Composable
@Preview(showBackground = true)
fun HomeScreenPreview() {
    HomeScreen(onLogout = {})
}
