package com.orblabs.zaped

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.orblabs.zaped.data.model.CalendarConnectReturn
import com.orblabs.zaped.data.repository.CalendarConnectionRepository
import com.orblabs.zaped.navigation.ZapedApp
import com.orblabs.zaped.theme.ZapedTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var calendarConnectionRepository: CalendarConnectionRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Only on a fresh launch: after a config change the intent is the same old link.
        if (savedInstanceState == null) handleCalendarConnectReturn(intent)
        enableEdgeToEdge()
        setContent {
            ZapedTheme {
                ZapedApp(modifier = Modifier.fillMaxSize())
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleCalendarConnectReturn(intent)
    }

    /**
     * The server sends Google's OAuth result back as
     * `zaped://integrations/google?state=…&code=…` (or `&error=…`).
     */
    private fun handleCalendarConnectReturn(intent: Intent?) {
        val uri = intent?.takeIf { it.action == Intent.ACTION_VIEW }?.data ?: return
        if (uri.scheme !in CALENDAR_RETURN_SCHEMES ||
            uri.host != CALENDAR_RETURN_HOST ||
            uri.path != CALENDAR_RETURN_PATH
        ) return
        val state = uri.getQueryParameter("state") ?: return
        calendarConnectionRepository.onConnectReturn(
            CalendarConnectReturn(
                state = state,
                code = uri.getQueryParameter("code"),
                error = uri.getQueryParameter("error"),
            )
        )
    }

    private companion object {
        val CALENDAR_RETURN_SCHEMES = setOf("zaped", "com.orblabs.zaped")
        const val CALENDAR_RETURN_HOST = "integrations"
        const val CALENDAR_RETURN_PATH = "/google"
    }
}
