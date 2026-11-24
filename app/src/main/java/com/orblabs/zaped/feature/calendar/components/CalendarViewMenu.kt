package com.orblabs.zaped.feature.calendar.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.orblabs.zaped.feature.calendar.model.CalendarViewMode
import com.orblabs.zaped.theme.LocalZapedColors
import com.orblabs.zaped.theme.RadiusInput
import com.orblabs.zaped.theme.RadiusModal
import com.orblabs.zaped.theme.ZapedTheme
import com.orblabs.zaped.theme.ZapedTypography
import com.orblabs.zaped.theme.zapedShadow

/** Height of the collapsed view menu trigger, used to anchor the dropdown. */
internal val CalendarViewMenuTriggerHeight = 48.dp

// Fixed dark palette from the calendar-view dropdown design. Unlike the
// adaptive semantic tokens, this surface stays dark in both themes.
private val MenuSurface = Color(0xFF1B1B1B)
private val MenuSelectedSurface = Color(0xFF282828)
private val MenuIcon = Color(0xFF5C5C5C)
private val MenuBorder = Color(0xFF5C5C5C)

/**
 * Collapsed trigger for [CalendarViewMenu].
 *
 * Shows the active view mode and a chevron that flips while [expanded]. The
 * caller owns the expanded state and renders the menu beneath the trigger.
 */
@Composable
internal fun CalendarViewMenuTrigger(
    currentMode: CalendarViewMode,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "calendar-menu-chevron",
    )

    Row(
        modifier = modifier
            .widthIn(min = 150.dp)
            .height(CalendarViewMenuTriggerHeight)
            .clip(RoundedCornerShape(RadiusInput))
            .background(MenuSurface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp)
            .semantics {
                stateDescription = if (expanded) "Expanded" else "Collapsed"
            },
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = CalendarScheduledIcon,
            contentDescription = null,
            tint = MenuIcon,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = currentMode.triggerLabel(),
            style = ZapedTypography.titleMedium,
            color = Color.White,
            maxLines = 1,
        )
        Icon(
            imageVector = ChevronDownIcon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer { rotationZ = chevronRotation },
        )
    }
}

/**
 * Dark dropdown with the calendar view modes and the date/profile actions that
 * used to live in the top bar.
 */
@Composable
internal fun CalendarViewMenu(
    currentMode: CalendarViewMode,
    onModeSelected: (CalendarViewMode) -> Unit,
    onPickDate: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zc = LocalZapedColors.current
    val shape = RoundedCornerShape(RadiusModal)

    CompositionLocalProvider(LocalContentColor provides Color.White) {
        Column(
            modifier = modifier
                .width(240.dp)
                .zapedShadow(zc.shadowMd, shape)
                .clip(shape)
                .background(MenuSurface)
                .border(1.5.dp, MenuBorder, shape)
                .padding(12.dp),
        ) {
            CalendarViewMenuRow(
                label = "Scheduled",
                icon = CalendarScheduledIcon,
                selected = currentMode == CalendarViewMode.SCHEDULED,
                onClick = { onModeSelected(CalendarViewMode.SCHEDULED) },
            )
            CalendarViewMenuRow(
                label = "Days",
                icon = CalendarDaysIcon,
                selected = currentMode == CalendarViewMode.DAY_1 ||
                    currentMode == CalendarViewMode.DAYS_3,
                onClick = { onModeSelected(CalendarViewMode.DAY_1) },
            )
            CalendarViewMenuRow(
                label = "Pick a date",
                icon = CalendarPickDateIcon,
                selected = false,
                onClick = onPickDate,
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 12.dp),
                thickness = 1.dp,
                color = MenuBorder.copy(alpha = 0.4f),
            )
            CalendarViewMenuRow(
                label = "Profile",
                icon = ProfileIcon,
                selected = false,
                onClick = onOpenProfile,
            )
        }
    }
}

@Composable
private fun CalendarViewMenuRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(RadiusInput))
            .background(if (selected) MenuSelectedSurface else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MenuIcon,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = ZapedTypography.titleLarge,
            color = Color.White,
            maxLines = 1,
        )
    }
}

private fun CalendarViewMode.triggerLabel(): String = when (this) {
    CalendarViewMode.SCHEDULED -> "Schedule"
    CalendarViewMode.DAY_1, CalendarViewMode.DAYS_3 -> "Days"
}

// --- Icons ---

private inline fun menuIcon(
    name: String,
    block: ImageVector.Builder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply(block).build()

private val CalendarScheduledIcon: ImageVector by lazy {
    menuIcon("CalendarScheduled") {
        calendarOutline()
        menuStroke {
            // Small "1", matching the design's calendar glyph.
            moveTo(13.25f, 12.75f)
            lineTo(14.5f, 11.5f)
            lineTo(14.5f, 17f)
            moveTo(13f, 17f)
            lineTo(16f, 17f)
        }
    }
}

private val CalendarDaysIcon: ImageVector by lazy {
    menuIcon("CalendarDays") {
        calendarOutline()
        menuStroke {
            // Clock face.
            moveTo(15.7f, 15.5f)
            arcTo(3.2f, 3.2f, 0f, false, true, 9.3f, 15.5f)
            arcTo(3.2f, 3.2f, 0f, false, true, 15.7f, 15.5f)
            moveTo(12.5f, 13.8f)
            lineTo(12.5f, 15.5f)
            lineTo(13.7f, 16.2f)
        }
    }
}

private val CalendarPickDateIcon: ImageVector by lazy {
    menuIcon("CalendarPickDate") {
        calendarOutline()
        menuStroke {
            moveTo(15.5f, 13.5f)
            lineTo(15.5f, 17.5f)
            moveTo(13.5f, 15.5f)
            lineTo(17.5f, 15.5f)
        }
    }
}

private val ProfileIcon: ImageVector by lazy {
    menuIcon("Profile") {
        menuStroke {
            // Head.
            moveTo(15.5f, 8.25f)
            arcTo(3.5f, 3.5f, 0f, false, true, 8.5f, 8.25f)
            arcTo(3.5f, 3.5f, 0f, false, true, 15.5f, 8.25f)
            // Shoulders.
            moveTo(5.5f, 20f)
            quadTo(5.5f, 14.75f, 12f, 14.75f)
            quadTo(18.5f, 14.75f, 18.5f, 20f)
        }
    }
}

private val ChevronDownIcon: ImageVector by lazy {
    menuIcon("ChevronDown") {
        menuStroke(width = 2f) {
            moveTo(7f, 10f)
            lineTo(12f, 15f)
            lineTo(17f, 10f)
        }
    }
}

private fun ImageVector.Builder.calendarOutline() {
    menuStroke {
        // Body.
        moveTo(7f, 6.5f)
        lineTo(17f, 6.5f)
        quadTo(19.5f, 6.5f, 19.5f, 9f)
        lineTo(19.5f, 18f)
        quadTo(19.5f, 20.5f, 17f, 20.5f)
        lineTo(7f, 20.5f)
        quadTo(4.5f, 20.5f, 4.5f, 18f)
        lineTo(4.5f, 9f)
        quadTo(4.5f, 6.5f, 7f, 6.5f)
        close()
        // Header line.
        moveTo(4.5f, 10f)
        lineTo(19.5f, 10f)
        // Binding pins.
        moveTo(8.5f, 3.5f)
        lineTo(8.5f, 7.5f)
        moveTo(15.5f, 3.5f)
        lineTo(15.5f, 7.5f)
    }
}

private fun ImageVector.Builder.menuStroke(
    width: Float = 1.75f,
    block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit,
) {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF7F7F7)
@Composable
private fun CalendarViewMenuPreview() {
    ZapedTheme {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.End,
        ) {
            CalendarViewMenuTrigger(
                currentMode = CalendarViewMode.SCHEDULED,
                expanded = false,
                onClick = {},
            )
            CalendarViewMenu(
                currentMode = CalendarViewMode.SCHEDULED,
                onModeSelected = {},
                onPickDate = {},
                onOpenProfile = {},
            )
        }
    }
}
