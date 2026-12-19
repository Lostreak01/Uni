package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Magical Pastel Palette
val BabyPink = Color(0xFFFFC8DD)
val BabyPinkDeep = Color(0xFFE582AC)
val BlushCream = Color(0xFFFFF1F6)
val SoftLavender = Color(0xFFD8C7FF)
val LavenderDeep = Color(0xFF8B6FD9)
val LavenderMist = Color(0xFFF3EEFF)
val MintGreen = Color(0xFFBDEED6)
val MintDeep = Color(0xFF53A882)
val PowderBlue = Color(0xFFBFE3FF)
val SkyDeep = Color(0xFF5D9FD6)
val PeachGlow = Color(0xFFFFD6BA)
val PeachDeep = Color(0xFFE28E5C)
val WarmCream = Color(0xFFFFFBF4)
val PureCloud = Color(0xFFFFFFFF)
val SoftSunshine = Color(0xFFFFEBA1)
val StarGold = Color(0xFFF2B63D)
val CocoaInk = Color(0xFF423650)
val CocoaMuted = Color(0xFF7A6D89)
val SoftDivider = Color(0xFFEDE4F6)
val DuskBerry = Color(0xFF2B2238)
val DuskCard = Color(0xFF3A2F4A)
val DuskSurface = Color(0xFF322840)

// Profile-specific theme accent pairs
data class ProfilePalette(
    val id: String,
    val label: String,
    val primary: Color,
    val primarySoft: Color,
    val secondary: Color,
    val tertiary: Color,
    val backgroundTop: Color,
    val backgroundBottom: Color
)

val ProfilePalettes = listOf(
    ProfilePalette(
        id = "cotton_candy",
        label = "Cotton Candy",
        primary = BabyPinkDeep,
        primarySoft = BabyPink,
        secondary = LavenderDeep,
        tertiary = StarGold,
        backgroundTop = Color(0xFFFFEDF5),
        backgroundBottom = Color(0xFFF2EEFF)
    ),
    ProfilePalette(
        id = "lavender_dream",
        label = "Lavender Dream",
        primary = LavenderDeep,
        primarySoft = SoftLavender,
        secondary = BabyPinkDeep,
        tertiary = MintDeep,
        backgroundTop = Color(0xFFF2ECFF),
        backgroundBottom = Color(0xFFE9F5FF)
    ),
    ProfilePalette(
        id = "mint_meadow",
        label = "Mint Meadow",
        primary = MintDeep,
        primarySoft = MintGreen,
        secondary = SkyDeep,
        tertiary = PeachDeep,
        backgroundTop = Color(0xFFECFAF3),
        backgroundBottom = Color(0xFFFFF8EC)
    ),
    ProfilePalette(
        id = "sky_sorbet",
        label = "Sky Sorbet",
        primary = SkyDeep,
        primarySoft = PowderBlue,
        secondary = LavenderDeep,
        tertiary = StarGold,
        backgroundTop = Color(0xFFEDF7FF),
        backgroundBottom = Color(0xFFF6EEFF)
    ),
    ProfilePalette(
        id = "peach_blossom",
        label = "Peach Blossom",
        primary = PeachDeep,
        primarySoft = PeachGlow,
        secondary = BabyPinkDeep,
        tertiary = StarGold,
        backgroundTop = Color(0xFFFFF2EA),
        backgroundBottom = Color(0xFFFFF8E8)
    ),
    ProfilePalette(
        id = "starlight_cream",
        label = "Starlight Cream",
        primary = Color(0xFFC5963D),
        primarySoft = SoftSunshine,
        secondary = LavenderDeep,
        tertiary = BabyPinkDeep,
        backgroundTop = Color(0xFFFFFBEF),
        backgroundBottom = Color(0xFFF4EFFF)
    )
)

fun paletteForId(id: String): ProfilePalette =
    ProfilePalettes.firstOrNull { it.id == id } ?: ProfilePalettes.first()
