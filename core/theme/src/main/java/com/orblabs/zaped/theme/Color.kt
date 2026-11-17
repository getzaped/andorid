package com.orblabs.zaped.theme

import androidx.compose.ui.graphics.Color

// Raw ramps from the zaped foundations (align.css). Never used directly in
// components — always through the semantic tokens in SemanticColors.kt.

// Neutral — AlignUI gray, 0–950.
val Gray0 = Color(0xFFFFFFFF)
val Gray50 = Color(0xFFF7F7F7)
val Gray100 = Color(0xFFF5F5F5)
val Gray200 = Color(0xFFEBEBEB)
val Gray300 = Color(0xFFD1D1D1)
val Gray400 = Color(0xFFA3A3A3)
val Gray500 = Color(0xFF7B7B7B)
val Gray600 = Color(0xFF5C5C5C)
val Gray700 = Color(0xFF333333)
val Gray800 = Color(0xFF292929)
val Gray900 = Color(0xFF1C1C1C)
val Gray950 = Color(0xFF171717)

// Blue — the one primary action.
val Blue50 = Color(0xFFEBF1FF)
val Blue200 = Color(0xFFC0D5FF)
val Blue400 = Color(0xFF6895FF)
val Blue500 = Color(0xFF335CFF)
val Blue700 = Color(0xFF2547D0)
val Blue950 = Color(0xFF122368)

// State and feature accents.
val Orange50 = Color(0xFFFFF3EB)
val Orange200 = Color(0xFFFFD9C0)
val Orange500 = Color(0xFFFA7319)
val Orange950 = Color(0xFF71330A)

val Red50 = Color(0xFFFFEBEC)
val Red200 = Color(0xFFFFC0C5)
val Red500 = Color(0xFFFB3748)
val Red950 = Color(0xFF681219)

val Green50 = Color(0xFFE0FAEC)
val Green200 = Color(0xFFC2F5DA)
val Green500 = Color(0xFF1FC16B)
val Green950 = Color(0xFF0B4627)

val Yellow50 = Color(0xFFFFF4D6)
val Yellow500 = Color(0xFFF6B51E)
val Yellow950 = Color(0xFF624C18)

val Purple50 = Color(0xFFEFEBFF)
val Purple200 = Color(0xFFCAC0FF)
val Purple500 = Color(0xFF7D52F4)
val Purple950 = Color(0xFF351A75)

val Sky50 = Color(0xFFEBF8FF)
val Sky200 = Color(0xFFC0EAFF)
val Sky500 = Color(0xFF47C2FF)
val Sky950 = Color(0xFF124B68)

val Pink50 = Color(0xFFFFEBF4)
val Pink200 = Color(0xFFFFC0DF)
val Pink500 = Color(0xFFFB4BA3)
val Pink950 = Color(0xFF68123D)

val Teal50 = Color(0xFFE4FBF8)
val Teal200 = Color(0xFFC2F5EE)
val Teal500 = Color(0xFF22D3BB)
val Teal950 = Color(0xFF0B463E)

// Primary alpha tints (soft buttons, focus rings).
val PrimaryAlpha10 = Color(0x1A476CFF)
val PrimaryAlpha16 = Color(0x29476CFF)

// Alpha overlays used by dark-mode category fills and badges (literal from align.css).
val OverlayBlue = Color(0x29476CFF)
val OverlayTeal = Color(0x2922D3BB)
val OverlayOrange = Color(0x29FF9147)
val OverlayGreen = Color(0x291FC16B)
val OverlayPink = Color(0x29FB4BA3)
val OverlayRed = Color(0x29FB3748)
val OverlayPurple = Color(0x29784DEF)
