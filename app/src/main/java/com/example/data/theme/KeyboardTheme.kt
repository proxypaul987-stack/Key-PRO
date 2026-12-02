package com.example.data.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class KeyboardTheme(
    val id: String,
    val name: String,
    val tagline: String,
    val isDark: Boolean,
    val backgroundColor: Color,
    val backgroundSecondaryColor: Color,
    val toolbarBgColor: Color,
    val keyColor: Color,
    val keyPressedColor: Color,
    val specialKeyColor: Color,
    val accentKeyColor: Color,
    val accentKeyTextColor: Color,
    val keyTextColor: Color,
    val secondaryLabelColor: Color,
    val borderColor: Color,
    val suggestionChipColor: Color
)

object KeyboardThemes {
    val MidnightCarbon = KeyboardTheme(
        id = "midnight_carbon",
        name = "Midnight Carbon",
        tagline = "Obsidian & Electric Cyan",
        isDark = true,
        backgroundColor = Color(0xFF0D1117),
        backgroundSecondaryColor = Color(0xFF161B22),
        toolbarBgColor = Color(0xFF12171F),
        keyColor = Color(0xFF21262D),
        keyPressedColor = Color(0xFF30363D),
        specialKeyColor = Color(0xFF171C23),
        accentKeyColor = Color(0xFF06B6D4),
        accentKeyTextColor = Color(0xFF04131A),
        keyTextColor = Color(0xFFF0F6FC),
        secondaryLabelColor = Color(0xFF8B949E),
        borderColor = Color(0xFF30363D),
        suggestionChipColor = Color(0xFF1F2937)
    )

    val EmeraldBangla = KeyboardTheme(
        id = "emerald_bangla",
        name = "Emerald Bangla",
        tagline = "Deep Forest & Warm Gold",
        isDark = true,
        backgroundColor = Color(0xFF06211A),
        backgroundSecondaryColor = Color(0xFF0A2E24),
        toolbarBgColor = Color(0xFF08271E),
        keyColor = Color(0xFF113D31),
        keyPressedColor = Color(0xFF1A5747),
        specialKeyColor = Color(0xFF0B2B22),
        accentKeyColor = Color(0xFFF59E0B),
        accentKeyTextColor = Color(0xFF1E1302),
        keyTextColor = Color(0xFFECFDF5),
        secondaryLabelColor = Color(0xFF86EFAC),
        borderColor = Color(0xFF1E5445),
        suggestionChipColor = Color(0xFF134537)
    )

    val PureFrost = KeyboardTheme(
        id = "pure_frost",
        name = "Pure Frost",
        tagline = "Crisp Porcelain & Cobalt",
        isDark = false,
        backgroundColor = Color(0xFFEEF2F7),
        backgroundSecondaryColor = Color(0xFFE2E8F0),
        toolbarBgColor = Color(0xFFF8FAFC),
        keyColor = Color(0xFFFFFFFF),
        keyPressedColor = Color(0xFFDBEAFE),
        specialKeyColor = Color(0xFFD8E1EC),
        accentKeyColor = Color(0xFF2563EB),
        accentKeyTextColor = Color(0xFFFFFFFF),
        keyTextColor = Color(0xFF0F172A),
        secondaryLabelColor = Color(0xFF64748B),
        borderColor = Color(0xFFCBD5E1),
        suggestionChipColor = Color(0xFFFFFFFF)
    )

    val AmoledPitch = KeyboardTheme(
        id = "amoled_pitch",
        name = "AMOLED Pitch",
        tagline = "True Black & Mint Neon",
        isDark = true,
        backgroundColor = Color(0xFF000000),
        backgroundSecondaryColor = Color(0xFF0A0A0A),
        toolbarBgColor = Color(0xFF050505),
        keyColor = Color(0xFF141414),
        keyPressedColor = Color(0xFF262626),
        specialKeyColor = Color(0xFF0D0D0D),
        accentKeyColor = Color(0xFF10B981),
        accentKeyTextColor = Color(0xFF021710),
        keyTextColor = Color(0xFFFAFAFA),
        secondaryLabelColor = Color(0xFF737373),
        borderColor = Color(0xFF262626),
        suggestionChipColor = Color(0xFF171717)
    )

    val SakuraMist = KeyboardTheme(
        id = "sakura_mist",
        name = "Sakura Mist",
        tagline = "Blush Rose & Berry",
        isDark = false,
        backgroundColor = Color(0xFFFDF2F8),
        backgroundSecondaryColor = Color(0xFFFCE7F3),
        toolbarBgColor = Color(0xFFFFF5FA),
        keyColor = Color(0xFFFFFFFF),
        keyPressedColor = Color(0xFFFBCFE8),
        specialKeyColor = Color(0xFFF5D0E6),
        accentKeyColor = Color(0xFFDB2777),
        accentKeyTextColor = Color(0xFFFFFFFF),
        keyTextColor = Color(0xFF4C0519),
        secondaryLabelColor = Color(0xFF9D174D),
        borderColor = Color(0xFFF9A8D4),
        suggestionChipColor = Color(0xFFFFFFFF)
    )

    val SunsetCoral = KeyboardTheme(
        id = "sunset_coral",
        name = "Sunset Coral",
        tagline = "Dusk Plum & Coral",
        isDark = true,
        backgroundColor = Color(0xFF241123),
        backgroundSecondaryColor = Color(0xFF331831),
        toolbarBgColor = Color(0xFF2B142A),
        keyColor = Color(0xFF42213F),
        keyPressedColor = Color(0xFF5A2E56),
        specialKeyColor = Color(0xFF31172F),
        accentKeyColor = Color(0xFFFF6B6B),
        accentKeyTextColor = Color(0xFF220505),
        keyTextColor = Color(0xFFFFF1F2),
        secondaryLabelColor = Color(0xFFFDA4AF),
        borderColor = Color(0xFF5C3158),
        suggestionChipColor = Color(0xFF4B2647)
    )

    val OceanicTeal = KeyboardTheme(
        id = "oceanic_teal",
        name = "Oceanic Teal",
        tagline = "Deep Marine & Seafoam",
        isDark = true,
        backgroundColor = Color(0xFF071E2E),
        backgroundSecondaryColor = Color(0xFF0B2A40),
        toolbarBgColor = Color(0xFF092336),
        keyColor = Color(0xFF12364F),
        keyPressedColor = Color(0xFF1D4F72),
        specialKeyColor = Color(0xFF0D293D),
        accentKeyColor = Color(0xFF2DD4BF),
        accentKeyTextColor = Color(0xFF031B18),
        keyTextColor = Color(0xFFF0FDFA),
        secondaryLabelColor = Color(0xFF7DD3FC),
        borderColor = Color(0xFF1E4C6E),
        suggestionChipColor = Color(0xFF15405E)
    )

    val LavenderHaze = KeyboardTheme(
        id = "lavender_haze",
        name = "Lavender Haze",
        tagline = "Soft Lilac & Violet",
        isDark = false,
        backgroundColor = Color(0xFFF3EEFF),
        backgroundSecondaryColor = Color(0xFFE9E0FF),
        toolbarBgColor = Color(0xFFF8F5FF),
        keyColor = Color(0xFFFFFFFF),
        keyPressedColor = Color(0xFFDDD6FE),
        specialKeyColor = Color(0xFFE0D4FC),
        accentKeyColor = Color(0xFF7C3AED),
        accentKeyTextColor = Color(0xFFFFFFFF),
        keyTextColor = Color(0xFF2E1065),
        secondaryLabelColor = Color(0xFF6D28D9),
        borderColor = Color(0xFFC4B5FD),
        suggestionChipColor = Color(0xFFFFFFFF)
    )

    val CyberNeon = KeyboardTheme(
        id = "cyber_neon",
        name = "Cyber Neon",
        tagline = "Synthwave & Magenta",
        isDark = true,
        backgroundColor = Color(0xFF120B24),
        backgroundSecondaryColor = Color(0xFF1B1136),
        toolbarBgColor = Color(0xFF160E2B),
        keyColor = Color(0xFF241744),
        keyPressedColor = Color(0xFF392569),
        specialKeyColor = Color(0xFF1A1033),
        accentKeyColor = Color(0xFFE879F9),
        accentKeyTextColor = Color(0xFF1F0424),
        keyTextColor = Color(0xFFF5F3FF),
        secondaryLabelColor = Color(0xFF22D3EE),
        borderColor = Color(0xFF4C1D95),
        suggestionChipColor = Color(0xFF2C1D54)
    )

    val PaperClassic = KeyboardTheme(
        id = "paper_classic",
        name = "Paper Classic",
        tagline = "Warm Cream & Terracotta",
        isDark = false,
        backgroundColor = Color(0xFFF5EFE6),
        backgroundSecondaryColor = Color(0xFFEAE0D0),
        toolbarBgColor = Color(0xFFFAF6EE),
        keyColor = Color(0xFFFFFDF9),
        keyPressedColor = Color(0xFFE6D5C3),
        specialKeyColor = Color(0xFFE4D8C8),
        accentKeyColor = Color(0xFFC2410C),
        accentKeyTextColor = Color(0xFFFFFFFF),
        keyTextColor = Color(0xFF292524),
        secondaryLabelColor = Color(0xFF78716C),
        borderColor = Color(0xFFD6C7B2),
        suggestionChipColor = Color(0xFFFFFDF9)
    )

    val all: List<KeyboardTheme> = listOf(
        MidnightCarbon,
        EmeraldBangla,
        PureFrost,
        AmoledPitch,
        SakuraMist,
        SunsetCoral,
        OceanicTeal,
        LavenderHaze,
        CyberNeon,
        PaperClassic
    )

    fun byId(id: String): KeyboardTheme = all.firstOrNull { it.id == id } ?: MidnightCarbon
}
