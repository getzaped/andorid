package com.orblabs.zaped.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.ZapedTheme
import com.orblabs.zaped.theme.zapedShadow

// Placeholder glyphs drawn inline (no icon dependency) until a real icon set
// is chosen — swap these ImageVectors for the final ones without touching the
// rest of the component.
private val CalendarIconPlaceholder: ImageVector by lazy {
    placeholderIcon("CalendarPlaceholder") {
        path(fill = SolidColor(Color.Black)) { // top bar
            moveTo(3f, 5f); lineTo(21f, 5f); lineTo(21f, 9f); lineTo(3f, 9f); close()
        }
        path(fill = SolidColor(Color.Black)) { // hanging pins
            moveTo(7f, 2f); lineTo(9f, 2f); lineTo(9f, 5f); lineTo(7f, 5f); close()
            moveTo(15f, 2f); lineTo(17f, 2f); lineTo(17f, 5f); lineTo(15f, 5f); close()
        }
        path(fill = SolidColor(Color.Black)) { // body with rounded bottom corners
            moveTo(3f, 10f); lineTo(21f, 10f); lineTo(21f, 19f)
            arcTo(2f, 2f, 0f, false, true, 19f, 21f); lineTo(5f, 21f)
            arcTo(2f, 2f, 0f, false, true, 3f, 19f); close()
        }
    }
}

private val TasksIconPlaceholder: ImageVector by lazy {
    placeholderIcon("TasksPlaceholder") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 5f); lineTo(21f, 5f); lineTo(21f, 7.5f); lineTo(3f, 7.5f); close()
            moveTo(3f, 10.75f); lineTo(21f, 10.75f); lineTo(21f, 13.25f); lineTo(3f, 13.25f); close()
            moveTo(3f, 16.5f); lineTo(21f, 16.5f); lineTo(21f, 19f); lineTo(3f, 19f); close()
        }
    }
}

private val AskAiIconPlaceholder: ImageVector by lazy {
    placeholderIcon("AskAiPlaceholder") {
        path(fill = SolidColor(Color.Black)) { // large four-point star
            moveTo(12f, 2f); lineTo(13.5f, 8.5f); lineTo(20f, 10f); lineTo(13.5f, 11.5f)
            lineTo(12f, 18f); lineTo(10.5f, 11.5f); lineTo(4f, 10f); lineTo(10.5f, 8.5f); close()
        }
        path(fill = SolidColor(Color.Black)) { // small companion star
            moveTo(18.5f, 14.5f); lineTo(19.2f, 17.3f); lineTo(22f, 18f); lineTo(19.2f, 18.7f)
            lineTo(18.5f, 21.5f); lineTo(17.8f, 18.7f); lineTo(15f, 18f); lineTo(17.8f, 17.3f); close()
        }
    }
}

private val PillShape = RoundedCornerShape(percent = 50)

private inline fun placeholderIcon(
    name: String,
    block: ImageVector.Builder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply(block).build()

/**
 * The sections surfaced by [ZapedBottomBar].
 *
 * [CALENDAR] and [TASKS] are real tab destinations — the caller keeps
 * [selectedSection] in sync with its navigation state. [ASK_AI] is a
 * transient action that opens a modal, so it never persists as the selected
 * section. It renders as a separate call-to-action instead of a nav item.
 */
enum class ZapedSection(
    val label: String,
    val icon: ImageVector,
) {
    CALENDAR("Calendar", CalendarIconPlaceholder),
    TASKS("Tasks", TasksIconPlaceholder),
    ASK_AI("Ask AI", AskAiIconPlaceholder),
}

/**
 * Floating translucent bar: a pill-shaped Material
 * [NavigationBar] with the navigable sections, plus a separate Ask AI
 * call-to-action pill.
 *
 * The glass follows the design's `.pill` rule: bg-white-0 at 82% with a
 * stroke-soft-200 ring and shadow-md, in both light and dark mode.
 *
 * Stateless and navigation-free: the caller decides what a click does
 * (navigate for the tab sections, open a modal for [ZapedSection.ASK_AI]) and
 * owns [selectedSection], which mirrors the active tab while the Ask AI
 * modal is open.
 */
@Composable
fun ZapedBottomBar(
    selectedSection: ZapedSection,
    onSectionClick: (ZapedSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val zc = LocalZapedColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            // Bounded height so the Ask AI pill can stretch to match the
            // NavigationBar via fillMaxHeight().
            .height(IntrinsicSize.Max),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Material NavigationBar restyled into the floating pill: glass
        // surface, no tonal elevation, no extra window insets (the host
        // Scaffold already applies system bar insets).
        NavigationBar(
            containerColor = zc.bgWhite0.copy(alpha = 0.82f),
            tonalElevation = 0.dp,
            windowInsets = WindowInsets(0, 0, 0, 0),
            modifier = Modifier
                .weight(1f)
                .zapedShadow(zc.shadowMd, PillShape)
                .clip(PillShape)
                .border(1.dp, zc.strokeSoft200, PillShape),
        ) {
            listOf(ZapedSection.CALENDAR, ZapedSection.TASKS).forEach { section ->
                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = section.icon,
                            contentDescription = null, // label carries the meaning
                        )
                    },
                    label = { Text(section.label) },
                    selected = section == selectedSection,
                    onClick = { onSectionClick(section) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = zc.textStrong950,
                        selectedTextColor = zc.textStrong950,
                        indicatorColor = zc.bgWeak50,
                        unselectedIconColor = zc.textSoft400,
                        unselectedTextColor = zc.textSoft400,
                    ),
                )
            }
        }

        AskAiCta(
            onAskAiClick = { onSectionClick(ZapedSection.ASK_AI) },
            modifier = Modifier.fillMaxHeight(),
        )
    }
}

/**
 * Separate pill-shaped call-to-action for Ask AI — visually distinct from the
 * nav items so it reads as an action, not a destination.
 */
@Composable
private fun AskAiCta(
    onAskAiClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zc = LocalZapedColors.current
    Surface(
        shape = PillShape,
        color = zc.bgWhite0.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, zc.strokeSoft200),
        modifier = modifier.zapedShadow(zc.shadowMd, PillShape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(min = 100.dp)
                .clickable(role = Role.Button, onClick = onAskAiClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Same icon size, vertical stack and label typography as a
            // NavigationBarItem — only the tint differs (it's an action).
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = ZapedSection.ASK_AI.icon,
                    contentDescription = null, // label carries the meaning
                    tint = zc.aiBase,
                )
                Text(
                    text = ZapedSection.ASK_AI.label,
                    color = zc.aiBase,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFEFEFF4)
@Composable
private fun ZapedBottomBarPreview() {
    ZapedTheme {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ZapedBottomBar(
                selectedSection = ZapedSection.CALENDAR,
                onSectionClick = {},
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1C1B1F)
@Composable
private fun ZapedBottomBarDarkPreview() {
    ZapedTheme(darkTheme = true) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ZapedBottomBar(
                selectedSection = ZapedSection.CALENDAR,
                onSectionClick = {},
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
            )
        }
    }
}
