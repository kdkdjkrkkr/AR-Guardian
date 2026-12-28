package com.abdurrahman.arguardian.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

enum class SakinahThemeMode(val id: String, val bn: String, val en: String) {
    SYSTEM("SYSTEM", "সিস্টেম", "System"),
    LIGHT("LIGHT", "লাইট", "Light"),
    DARK("DARK", "ডার্ক", "Dark");

    companion object {
        fun fromId(id: String): SakinahThemeMode =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: DARK
    }
}

enum class SakinahPalettePreset(
    val id: String,
    val bn: String,
    val en: String,
    val isLight: Boolean,
    val swatch: Color
) {
    CLASSIC_IVORY("CLASSIC_IVORY", "ক্লাসিক আইভরি", "Classic Ivory", true, Color(0xFF1F5E4B)),
    SOFT_MINT("SOFT_MINT", "সফট মিন্ট", "Soft Mint", true, Color(0xFF2E7D62)),
    WARM_PARCHMENT("WARM_PARCHMENT", "ওয়ার্ম পার্চমেন্ট", "Warm Parchment", true, Color(0xFF8B6F47)),
    ROYAL_OLIVE("ROYAL_OLIVE", "রয়্যাল অলিভ", "Royal Olive", false, Color(0xFFC6A15B)),
    PURE_AMOLED("PURE_AMOLED", "পিওর অ্যামোলেড", "Pure AMOLED", false, Color(0xFF34A882)),
    MIDNIGHT_BLUE("MIDNIGHT_BLUE", "মিডনাইট ব্লু", "Midnight Blue", false, Color(0xFF60A5FA));

    companion object {
        fun fromId(id: String): SakinahPalettePreset =
            entries.find { it.id.equals(id, ignoreCase = true) } ?: ROYAL_OLIVE
    }
}

data class SakinahPalette(
    val isLight: Boolean,
    val background: Color,
    val surface: Color,
    val card: Color,
    val border: Color,
    val primary: Color,
    val highlight: Color,
    val muted: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentGreen: Color,
    val warnAmber: Color,
    val dangerRed: Color
)

private val ClassicIvoryPalette = SakinahPalette(
    isLight = true,
    background = Color(0xFFFAF8F4),
    surface = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    border = Color(0xFFE2DCCE),
    primary = Color(0xFF1F5E4B),
    highlight = Color(0xFF8C6B2A),
    muted = Color(0xFFB08A45),
    onPrimary = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF1C2420),
    textSecondary = Color(0xFF5A6560),
    accentGreen = Color(0xFF1E7E58),
    warnAmber = Color(0xFFB7791F),
    dangerRed = Color(0xFFC53030)
)

private val SoftMintPalette = SakinahPalette(
    isLight = true,
    background = Color(0xFFF3F8F5),
    surface = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    border = Color(0xFFD2E3DA),
    primary = Color(0xFF2E7D62),
    highlight = Color(0xFF1F5A45),
    muted = Color(0xFF3D5A4C),
    onPrimary = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF192B24),
    textSecondary = Color(0xFF4F6B60),
    accentGreen = Color(0xFF247A53),
    warnAmber = Color(0xFFB7791F),
    dangerRed = Color(0xFFC53030)
)

private val WarmParchmentPalette = SakinahPalette(
    isLight = true,
    background = Color(0xFFF4ECD8),
    surface = Color(0xFFFAF4E6),
    card = Color(0xFFFAF4E6),
    border = Color(0xFFDACBB0),
    primary = Color(0xFF5B4636),
    highlight = Color(0xFF6E5338),
    muted = Color(0xFF8B6F47),
    onPrimary = Color(0xFFFAF4E6),
    textPrimary = Color(0xFF2F241B),
    textSecondary = Color(0xFF6B5847),
    accentGreen = Color(0xFF3E6B48),
    warnAmber = Color(0xFF9C6615),
    dangerRed = Color(0xFFA63A3A)
)

private val RoyalOliveDarkPalette = SakinahPalette(
    isLight = false,
    background = Color(0xFF101713),
    surface = Color(0xFF151F1A),
    card = Color(0xFF1B2721),
    border = Color(0xFF263B30),
    primary = Color(0xFFC6A15B),
    highlight = Color(0xFFE5CD98),
    muted = Color(0xFFA68B55),
    onPrimary = Color(0xFF101713),
    textPrimary = Color(0xFFF3EBDD),
    textSecondary = Color(0xFFB5BDB4),
    accentGreen = Color(0xFF4CAF7A),
    warnAmber = Color(0xFFE5A93C),
    dangerRed = Color(0xFFE06C75)
)

private val PureAmoledDarkPalette = SakinahPalette(
    isLight = false,
    background = Color(0xFF000000),
    surface = Color(0xFF0E0E0E),
    card = Color(0xFF161616),
    border = Color(0xFF2A2A2A),
    primary = Color(0xFF34A882),
    highlight = Color(0xFFD4AF6A),
    muted = Color(0xFF2B7A60),
    onPrimary = Color(0xFF000000),
    textPrimary = Color(0xFFF2F2F2),
    textSecondary = Color(0xFFA3A3A3),
    accentGreen = Color(0xFF34A882),
    warnAmber = Color(0xFFE5A93C),
    dangerRed = Color(0xFFE06C75)
)

private val MidnightBlueDarkPalette = SakinahPalette(
    isLight = false,
    background = Color(0xFF0F172A),
    surface = Color(0xFF162033),
    card = Color(0xFF1E293B),
    border = Color(0xFF334155),
    primary = Color(0xFF60A5FA),
    highlight = Color(0xFFD6B46C),
    muted = Color(0xFF475569),
    onPrimary = Color(0xFF0F172A),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    accentGreen = Color(0xFF34D399),
    warnAmber = Color(0xFFFBBF24),
    dangerRed = Color(0xFFF87171)
)

fun paletteForPreset(preset: SakinahPalettePreset): SakinahPalette = when (preset) {
    SakinahPalettePreset.CLASSIC_IVORY -> ClassicIvoryPalette
    SakinahPalettePreset.SOFT_MINT -> SoftMintPalette
    SakinahPalettePreset.WARM_PARCHMENT -> WarmParchmentPalette
    SakinahPalettePreset.ROYAL_OLIVE -> RoyalOliveDarkPalette
    SakinahPalettePreset.PURE_AMOLED -> PureAmoledDarkPalette
    SakinahPalettePreset.MIDNIGHT_BLUE -> MidnightBlueDarkPalette
}

fun resolveSakinahPalette(
    modeId: String,
    paletteId: String,
    systemDark: Boolean,
    sepiaLegacy: Boolean = false
): SakinahPalette {
    val mode = SakinahThemeMode.fromId(modeId)
    val preset = SakinahPalettePreset.fromId(paletteId)
    val wantLight = when (mode) {
        SakinahThemeMode.SYSTEM -> !systemDark
        SakinahThemeMode.LIGHT -> true
        SakinahThemeMode.DARK -> false
    }
    val effectivePreset = when {
        wantLight && preset.isLight -> preset
        wantLight && sepiaLegacy -> SakinahPalettePreset.WARM_PARCHMENT
        wantLight -> SakinahPalettePreset.CLASSIC_IVORY
        !wantLight && !preset.isLight -> preset
        else -> SakinahPalettePreset.ROYAL_OLIVE
    }
    return paletteForPreset(effectivePreset)
}

// Compose SnapshotState palette backing dynamic theme updates across all screens
var currentPalette by mutableStateOf(RoyalOliveDarkPalette)

val MatteBlack: Color get() = currentPalette.background
val SurfaceDark: Color get() = currentPalette.surface
val CardDark: Color get() = currentPalette.card
val CardBorder: Color get() = currentPalette.border
val GoldPrimary: Color get() = currentPalette.primary
val GoldHighlight: Color get() = currentPalette.highlight
val GoldMuted: Color get() = currentPalette.muted
val OnPrimaryColor: Color get() = currentPalette.onPrimary
val TextPrimary: Color get() = currentPalette.textPrimary
val TextSecondary: Color get() = currentPalette.textSecondary
val OfflineGreen: Color get() = currentPalette.accentGreen
val WarnAmber: Color get() = currentPalette.warnAmber
val DangerRed: Color get() = currentPalette.dangerRed
