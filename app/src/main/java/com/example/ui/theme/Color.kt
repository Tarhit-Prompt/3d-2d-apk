package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Background
val BgMain = Color(0xFF121214)
val BgViewport = Color(0xFF131316)
val BgHeader = Color(0xFF1A1B1F)
val DividerColor = Color(0xFF2A2C31)

// 3D Space
val SpaceBg = Color(0xFF131316)
val SpaceBgTop = Color(0xFF121214)
val SpaceBgBottom = Color(0xFF141418)
val SpaceVignetteStart = Color(0x00000000)
val SpaceVignetteEnd = Color(0x33000000)

// Text
val TextTitle = Color(0xFFE8E9EC)
val TextMuted = Color(0xFF5E616A)

// Grid & Axis
val GridLine = Color(0xFF2B2F42)
val AxisRed = Color(0xFFE5484D)
val AxisGreen = Color(0xFF4ADE80)
val AxisBlue = Color(0xFF4F7DF3)

// Icons
val IconDefault = Color(0xFFC4C6CC)
val IconActive = Color(0xFFF2F3F5)

// Buttons (natural, low-contrast)
val BtnFillStart = Color(0xFF2E2F34)
val BtnFillEnd = Color(0xFF28292D)
val BtnBorder = Color(0xFF383A40)
val BtnPressed = Color(0xFF34363B)

// Floating Buttons
val FabFill = Color(0xFF2A2B30)
val FabRing = Color(0xFF383A40)

// Bottom Toolbar
val ToolbarBg = Color(0xFF1A1B1F)
val ToolbarBorder = Color(0xFF2E3036)
val ToolActiveBg = Color(0xFF2E3036)

// Shadow & Highlight
val ShadowDark = Color(0x66000000)
val GlowWhite = Color(0x0AFFFFFF)
val RippleOverlay = Color(0x14FFFFFF)

// Semantic aliases aligned to reference palette (zero orange)
val StudioBackground = BgMain
val StudioSurface = BgHeader
val StudioSurfaceElevated = BtnFillEnd
val StudioSurfaceCard = BtnFillStart
val StudioSurfaceHighlight = BtnPressed
val StudioBorder = DividerColor
val StudioBorderBright = BtnBorder

val StudioAccent = IconActive
val StudioAccentSoft = ToolActiveBg
val StudioAccentBorder = BtnBorder

val StudioTextPrimary = TextTitle
val StudioTextSecondary = IconDefault
val StudioTextMuted = TextMuted

val StudioDanger = AxisRed
val StudioSuccess = AxisGreen
