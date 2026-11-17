package com.orblabs.zaped.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orblabs.zaped.theme.ZapedTheme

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
 * The three destinations surfaced by [ZapedBottomBar].
 *
 * Only [CALENDAR] is a real screen (the home destination). [TASKS] and
 * [ASK_AI] are transient actions that open modals — they never persist as the
 * selected section; the bar returns to [CALENDAR] when their modals close.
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
 * Floating pill-shaped bottom bar (288x60dp, fully-rounded ends, translucent
 * scrim — mirrors drawable/nav.xml in light theme and adapts to dark theme via
 * the theme surface color).
 *
 * Stateless and navigation-free: the caller decides what a click does
 * (navigate for [ZapedSection.CALENDAR], open a modal for the others) and owns
 * [selectedSection], which should stay [ZapedSection.CALENDAR] while a modal
 * is open.
 */
@Composable
fun ZapedBottomBar(
    selectedSection: ZapedSection,
    onSectionClick: (ZapedSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .widthIn(min = 288.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ZapedSection.entries.forEach { section ->
                ZapedBottomBarItem(
                    section = section,
                    selected = section == selectedSection,
                    onClick = { onSectionClick(section) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ZapedBottomBarItem(
    section: ZapedSection,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "bottomBarItemColor",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.7f,
        label = "bottomBarItemAlpha",
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .semantics {
                role = Role.Tab
                this.selected = selected
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = section.icon,
            contentDescription = null, // label below carries the meaning
            tint = contentColor,
            modifier = Modifier
                .size(22.dp)
                .alpha(contentAlpha),
        )
        Text(
            text = section.label,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier
                .padding(top = 2.dp)
                .alpha(contentAlpha),
        )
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
            )
        }
    }
}
