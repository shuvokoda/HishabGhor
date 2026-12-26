package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class HishabSemanticColors(
    val canvas: Color = SoftWarmPaper,
    val card: Color = PureWhite,
    val glassSurface: Color = PureWhite.copy(alpha = 0.80f),
    val glassSurfaceStrong: Color = PureWhite.copy(alpha = 0.90f),
    val cardBorder: Color = SoftBorder,
    val glassHighlight: Color = PureWhite.copy(alpha = 0.95f),
    val subtleSurface: Color = SubtleSurface,
    val heroStart: Color = HeroSapphire,
    val heroMid: Color = HeroIndigo,
    val heroEnd: Color = HeroCyan,
    val heroGlowCyan: Color = HeroGlowCyan,
    val heroGlowMint: Color = HeroGlowMint,
    val heroGlowIndigo: Color = HeroGlowIndigo,
    val gold: Color = WarmGold,
    val goldTint: Color = WarmGoldTint,
    val teal: Color = CalmTeal,
    val tealDark: Color = CalmTealDark,
    val tealDeep: Color = CalmTealDeep,
    val tealTint: Color = CalmTealTint,
    val tealSoft: Color = CalmTealSoft,
    val updateTeal: Color = UpdateAccentTeal,
    val updateTealTint: Color = UpdateAccentTealTint,
    val switchOffTrack: Color = SwitchOffTrack,
    val switchOffBorder: Color = SwitchOffBorder,
    val credit: Color = SoftEmerald,
    val creditTint: Color = SoftEmeraldTint,
    val creditBorder: Color = SoftEmeraldBorder,
    val debit: Color = SoftCoral,
    val debitTint: Color = SoftCoralTint,
    val debitBorder: Color = SoftCoralBorder,
    val whatsApp: Color = WhatsAppGreen,
    val whatsAppTint: Color = WhatsAppTint,
    val inkPrimary: Color = InkPrimary,
    val inkSecondary: Color = InkSecondary,
    val inkMuted: Color = InkMuted,
    val onTeal: Color = InkOnTeal,
    val onTealMuted: Color = InkOnTealMuted,
    val auroraMint: Color = AuroraMintBlob,
    val auroraCyan: Color = AuroraCyanBlob,
    val auroraIndigo: Color = AuroraIndigoBlob,
    val auroraGold: Color = AuroraGoldBlob
)

val LocalHishabColors = staticCompositionLocalOf { HishabSemanticColors() }

private val HishabLightColorScheme = lightColorScheme(
    primary = CalmTeal,
    onPrimary = PureWhite,
    primaryContainer = CalmTealTint,
    onPrimaryContainer = CalmTealDeep,
    secondary = SoftEmerald,
    onSecondary = PureWhite,
    secondaryContainer = SoftEmeraldTint,
    onSecondaryContainer = SoftEmerald,
    tertiary = WarmGold,
    onTertiary = HeroSapphire,
    tertiaryContainer = WarmGoldTint,
    onTertiaryContainer = HeroSapphire,
    error = SoftCoral,
    onError = PureWhite,
    errorContainer = SoftCoralTint,
    onErrorContainer = SoftCoral,
    background = SoftWarmPaper,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SubtleSurface,
    onSurfaceVariant = InkSecondary,
    outline = SoftBorder,
    outlineVariant = SoftBorder
)

val HishabShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

object HishabTheme {
    val colors: HishabSemanticColors
        @Composable get() = LocalHishabColors.current
}

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    val semanticColors = HishabSemanticColors()
    CompositionLocalProvider(LocalHishabColors provides semanticColors) {
        MaterialTheme(
            colorScheme = HishabLightColorScheme,
            typography = AppTypography,
            shapes = HishabShapes,
            content = content
        )
    }
}
