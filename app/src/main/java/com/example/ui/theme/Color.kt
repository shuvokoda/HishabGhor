package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Luminous Pearl-Aurora Glass Palette (Midnight Sapphire + Royal Cyan + Emerald + Soft Gold)
val SoftWarmPaper = Color(0xFFEEF4F8)
val PureWhite = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFD5E4EE)
val SubtleSurface = Color(0xFFE3EDF4)

// Hero Aurora Deep Sapphire -> Royal Indigo -> Electric Cyan
val HeroSapphire = Color(0xFF0A1E3D)
val HeroIndigo = Color(0xFF123B63)
val HeroCyan = Color(0xFF0E7490)
val HeroGlowCyan = Color(0xFF22D3EE)
val HeroGlowMint = Color(0xFF34D399)
val HeroGlowIndigo = Color(0xFF818CF8)
val WarmGold = Color(0xFFF59E0B)
val WarmGoldTint = Color(0xFFFEF3C7)

// Primary Brand Tokens (mapped onto theme semantic slots)
val CalmTeal = Color(0xFF0E7490)
val CalmTealDark = Color(0xFF0A1E3D)
val CalmTealDeep = Color(0xFF0D4F6C)
val CalmTealTint = Color(0xFFCFFAFE)
val CalmTealSoft = Color(0xFFECFEFF)
val UpdateAccentTeal = Color(0xFF0F766E)
val UpdateAccentTealTint = Color(0xFFCCFBF1)
val SwitchOffTrack = Color(0xFFCBD5E1)
val SwitchOffBorder = Color(0xFF64748B)

// Soft Aurora Ambient Canvas Blobs (behind frosted glass cards)
val AuroraMintBlob = Color(0xFF6EE7B7)
val AuroraCyanBlob = Color(0xFF67E8F9)
val AuroraIndigoBlob = Color(0xFFA5B4FC)
val AuroraGoldBlob = Color(0xFFFDE68A)

// Semantic Credit / Cash In ("পাবো / পেলাম")
val SoftEmerald = Color(0xFF059669)
val SoftEmeraldTint = Color(0xFFECFDF5)
val SoftEmeraldBorder = Color(0xFFA7F3D0)

// Semantic Debit / Due ("দিবো / দিলাম")
val SoftCoral = Color(0xFFE11D48)
val SoftCoralTint = Color(0xFFFFF1F2)
val SoftCoralBorder = Color(0xFFFECDD3)

// WhatsApp brand accent
val WhatsAppGreen = Color(0xFF16A34A)
val WhatsAppTint = Color(0xFFDCFCE7)

// Crisp Fintech Ink Colors
val InkPrimary = Color(0xFF0A1E38)
val InkSecondary = Color(0xFF425B76)
val InkMuted = Color(0xFF7089A3)
val InkOnTeal = Color(0xFFFFFFFF)
val InkOnTealMuted = Color(0xFFCBE8F5)

// Jewel-toned Pastel Avatar Palette (Background, Foreground)
data class AvatarTone(val background: Color, val content: Color)

val CalmAvatarTones = listOf(
    AvatarTone(Color(0xFFCFFAFE), Color(0xFF0E7490)), // Electric Cyan
    AvatarTone(Color(0xFFE0E7FF), Color(0xFF3730A3)), // Royal Indigo
    AvatarTone(Color(0xFFFEF3C7), Color(0xFFB45309)), // Champagne Gold
    AvatarTone(Color(0xFFD1FAE5), Color(0xFF047857)), // Jewel Emerald
    AvatarTone(Color(0xFFEDE9FE), Color(0xFF6D28D9)), // Aurora Violet
    AvatarTone(Color(0xFFE0F2FE), Color(0xFF0369A1)), // Sapphire Sky
    AvatarTone(Color(0xFFFFEDD5), Color(0xFFC2410C)), // Warm Amber
    AvatarTone(Color(0xFFF1F5F9), Color(0xFF334155))  // Cool Slate
)
