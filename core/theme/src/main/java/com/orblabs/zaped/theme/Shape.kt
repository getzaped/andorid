package com.orblabs.zaped.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Radius ladder — nested surfaces step down: card 16 → control 10 → chip 6 → checkbox 4.
val RadiusCheck = 4.dp // kbd, checkbox
val RadiusTag = 6.dp // tag, status
val RadiusButton = 8.dp // button, event
val RadiusInput = 10.dp // input, segmented control
val RadiusRamp = 12.dp // --r-xl
val RadiusCard = 16.dp // card, menu
val RadiusModal = 20.dp // modal

/** Pills, badges, switches. */
val RadiusFull = RoundedCornerShape(percent = 50)

/** M3 [Shapes] so stock Material components inherit the ladder. */
val ZapedShapes = Shapes(
    extraSmall = RoundedCornerShape(RadiusCheck),
    small = RoundedCornerShape(RadiusButton),
    medium = RoundedCornerShape(RadiusInput),
    large = RoundedCornerShape(RadiusCard),
    extraLarge = RoundedCornerShape(RadiusModal),
)
