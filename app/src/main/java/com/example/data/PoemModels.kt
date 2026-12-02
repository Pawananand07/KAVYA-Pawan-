package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.AntiqueGoldAccent
import com.example.ui.theme.MonsoonForestInk
import com.example.ui.theme.MoonlightIvoryInk
import com.example.ui.theme.SunsetDeepInk
import com.example.ui.theme.WarmParchmentInk
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Poem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val authorName: String = "",
    val category: String = PoemCategory.PREM.key,
    val backgroundTheme: String = PoemBackground.PARCHMENT.key,
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val categoryEnum: PoemCategory
        get() = PoemCategory.fromKey(category)

    val backgroundEnum: PoemBackground
        get() = PoemBackground.fromKey(backgroundTheme)
}

enum class PoemCategory(
    val key: String,
    val hindiLabel: String,
    val englishHint: String
) {
    PREM("prem", "प्रेम", "Prem"),
    PRAKRITI("prakriti", "प्रकृति", "Prakriti"),
    JEEVAN("jeevan", "जीवन", "Jeevan"),
    PRERNA("prerna", "प्रेरणा", "Prerna"),
    DESHBHAKTI("deshbhakti", "देशभक्ति", "Deshbhakti"),
    BHAKTI("bhakti", "भक्ति", "Bhakti"),
    VIRAH("virah", "विरह", "Virah"),
    ANYA("anya", "अन्य", "Anya");

    companion object {
        fun fromKey(raw: String?): PoemCategory =
            entries.firstOrNull { it.key == raw } ?: ANYA
    }
}

enum class PoemBackground(
    val key: String,
    val hindiName: String,
    @DrawableRes val drawableRes: Int?,
    val gradientStart: Color,
    val gradientMid: Color,
    val gradientEnd: Color,
    val inkColor: Color,
    val secondaryInkColor: Color,
    val accentColor: Color,
    val scrimColor: Color,
    val isDark: Boolean
) {
    PARCHMENT(
        key = "parchment",
        hindiName = "पांडुलिपि",
        drawableRes = R.drawable.img_bg_parchment_1796175818557,
        gradientStart = Color(0xFFFBF3E4),
        gradientMid = Color(0xFFF6E7CC),
        gradientEnd = Color(0xFFEED7B1),
        inkColor = WarmParchmentInk,
        secondaryInkColor = Color(0xFF6B4F3B),
        accentColor = Color(0xFF9E3A24),
        scrimColor = Color(0x7AFBF5E8),
        isDark = false
    ),
    LOTUS_DAWN(
        key = "lotus_dawn",
        hindiName = "कमल प्रभात",
        drawableRes = R.drawable.img_bg_lotus_dawn_1796175827677,
        gradientStart = Color(0xFFFFF1EC),
        gradientMid = Color(0xFFFDE4D8),
        gradientEnd = Color(0xFFF6D2C5),
        inkColor = Color(0xFF3A1D24),
        secondaryInkColor = Color(0xFF7B4852),
        accentColor = Color(0xFFA8334A),
        scrimColor = Color(0x70FFF6F2),
        isDark = false
    ),
    MOONLIT_NIGHT(
        key = "moonlit_night",
        hindiName = "चाँदनी रात",
        drawableRes = R.drawable.img_bg_moonlit_night_1796175816888,
        gradientStart = Color(0xFF101C33),
        gradientMid = Color(0xFF172744),
        gradientEnd = Color(0xFF0C1526),
        inkColor = MoonlightIvoryInk,
        secondaryInkColor = Color(0xFFD5CCB8),
        accentColor = AntiqueGoldAccent,
        scrimColor = Color(0x660A1324),
        isDark = true
    ),
    MONSOON_MIST(
        key = "monsoon_mist",
        hindiName = "सावन मेघ",
        drawableRes = R.drawable.img_bg_monsoon_mist_1796175826007,
        gradientStart = Color(0xFFEAF3EE),
        gradientMid = Color(0xFFDCEBE4),
        gradientEnd = Color(0xFFC5DDD3),
        inkColor = MonsoonForestInk,
        secondaryInkColor = Color(0xFF3F6158),
        accentColor = Color(0xFF1E635B),
        scrimColor = Color(0x78EEF6F2),
        isDark = false
    ),
    SUNSET_RAAG(
        key = "sunset_raag",
        hindiName = "संध्या राग",
        drawableRes = null,
        gradientStart = Color(0xFFFCE2C8),
        gradientMid = Color(0xFFF4BC9C),
        gradientEnd = Color(0xFFD98774),
        inkColor = SunsetDeepInk,
        secondaryInkColor = Color(0xFF5D2A2E),
        accentColor = Color(0xFF8C1D2C),
        scrimColor = Color(0x33FFF3E6),
        isDark = false
    ),
    SANDALWOOD_GOLD(
        key = "sandalwood_gold",
        hindiName = "चंदन स्वर्ण",
        drawableRes = null,
        gradientStart = Color(0xFF2B1218),
        gradientMid = Color(0xFF441925),
        gradientEnd = Color(0xFF1E0B10),
        inkColor = Color(0xFFFAF1DF),
        secondaryInkColor = Color(0xFFE2C89E),
        accentColor = Color(0xFFE8B866),
        scrimColor = Color(0x26000000),
        isDark = true
    );

    companion object {
        fun fromKey(raw: String?): PoemBackground =
            entries.firstOrNull { it.key == raw } ?: PARCHMENT
    }
}
