package com.shiningmemory.cards.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

@Serializable
enum class CardRarity(
    val displayNameCn: String,
    val subtitleCn: String,
    val badgeTitleEn: String,
    val badgeSubtitleEn: String,
    val foilLightHex: Long,
    val foilMidHex: Long,
    val foilDeepHex: Long,
    val diamondFacetAHex: Long,
    val diamondFacetBHex: Long,
    val accentHex: Long,
    val ambientGlowHex: Long,
    val frameColorsHex: List<Long>
) {
    GOLD(
        displayNameCn = "璀璨金",
        subtitleCn = "非凡绝伦",
        badgeTitleEn = "GOLD",
        badgeSubtitleEn = "EXCEEDINGLY RARE",
        foilLightHex = 0xFFF5EDD8,
        foilMidHex = 0xFFE6D4A6,
        foilDeepHex = 0xFFC79632,
        diamondFacetAHex = 0xFFE3D1A1,
        diamondFacetBHex = 0xFFD7C087,
        accentHex = 0xFFF4B728,
        ambientGlowHex = 0xFFD99B26,
        frameColorsHex = listOf(0xFFC89128, 0xFFFFEA9F, 0xFFB07818, 0xFFFCE08B, 0xFFC89128)
    ),
    RED(
        displayNameCn = "隐秘红",
        subtitleCn = "传世隐秘",
        badgeTitleEn = "COVERT",
        badgeSubtitleEn = "EXTRAORDINARY RED",
        foilLightHex = 0xFFFAE6E7,
        foilMidHex = 0xFFECBABC,
        foilDeepHex = 0xFFC83A4B,
        diamondFacetAHex = 0xFFE6B1B4,
        diamondFacetBHex = 0xFFD9959A,
        accentHex = 0xFFEB4B4B,
        ambientGlowHex = 0xFFE03E4E,
        frameColorsHex = listOf(0xFFB82436, 0xFFFF919B, 0xFF8C1523, 0xFFFFB8BF, 0xFFB82436)
    ),
    PINK(
        displayNameCn = "保密粉",
        subtitleCn = "珍稀保密",
        badgeTitleEn = "CLASSIFIED",
        badgeSubtitleEn = "LUMINOUS ROSE",
        foilLightHex = 0xFFFAE8F6,
        foilMidHex = 0xFFEBBEE1,
        foilDeepHex = 0xFFC74BA6,
        diamondFacetAHex = 0xFFE4B4D9,
        diamondFacetBHex = 0xFFD598C7,
        accentHex = 0xFFE03FD8,
        ambientGlowHex = 0xFFD63CB2,
        frameColorsHex = listOf(0xFFB53592, 0xFFFFA1E5, 0xFF8A1E6C, 0xFFFFC4EE, 0xFFB53592)
    ),
    PURPLE(
        displayNameCn = "受限紫",
        subtitleCn = "典藏受限",
        badgeTitleEn = "RESTRICTED",
        badgeSubtitleEn = "MYTHIC TWILIGHT",
        foilLightHex = 0xFFEEE8FA,
        foilMidHex = 0xFFD0C2F0,
        foilDeepHex = 0xFF7B4CE2,
        diamondFacetAHex = 0xFFC7B7EC,
        diamondFacetBHex = 0xFFB39EE2,
        accentHex = 0xFF8B4BFF,
        ambientGlowHex = 0xFF8446F5,
        frameColorsHex = listOf(0xFF6236C9, 0xFFC0A8FF, 0xFF451FA1, 0xFFD9CAFF, 0xFF6236C9)
    ),
    BLUE(
        displayNameCn = "稀有蓝",
        subtitleCn = "精选稀有",
        badgeTitleEn = "MIL-SPEC",
        badgeSubtitleEn = "SAPPHIRE EDITION",
        foilLightHex = 0xFFE6F0FA,
        foilMidHex = 0xFFBCD4F0,
        foilDeepHex = 0xFF3976D6,
        diamondFacetAHex = 0xFFB3CCE9,
        diamondFacetBHex = 0xFF98B9E0,
        accentHex = 0xFF4B7BFF,
        ambientGlowHex = 0xFF3B74E8,
        frameColorsHex = listOf(0xFF2860BC, 0xFF9EC6FF, 0xFF194491, 0xFFC4DEFF, 0xFF2860BC)
    ),
    PRISMATIC(
        displayNameCn = "棱镜彩",
        subtitleCn = "永恒璀璨",
        badgeTitleEn = "PRISMATIC",
        badgeSubtitleEn = "ETERNAL HOLOGRAPH",
        foilLightHex = 0xFFF4F7FC,
        foilMidHex = 0xFFDDE6F5,
        foilDeepHex = 0xFF6BBFE6,
        diamondFacetAHex = 0xFFD9E3F2,
        diamondFacetBHex = 0xFFC6D5EA,
        accentHex = 0xFF2EE2C8,
        ambientGlowHex = 0xFF5AD6E8,
        frameColorsHex = listOf(0xFFFF8EB8, 0xFFFFE28A, 0xFF7CF2D4, 0xFF8BB8FF, 0xFFD49CFF, 0xFFFF8EB8)
    );

    val foilLight: Color get() = Color(foilLightHex)
    val foilMid: Color get() = Color(foilMidHex)
    val foilDeep: Color get() = Color(foilDeepHex)
    val diamondFacetA: Color get() = Color(diamondFacetAHex)
    val diamondFacetB: Color get() = Color(diamondFacetBHex)
    val accent: Color get() = Color(accentHex)
    val ambientGlow: Color get() = Color(ambientGlowHex)
    val frameColors: List<Color> get() = frameColorsHex.map { Color(it) }
}
