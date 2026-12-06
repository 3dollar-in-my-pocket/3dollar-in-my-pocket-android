package com.zion830.threedollars.ui.home.ui.compose

import androidx.compose.ui.text.font.FontWeight
import com.threedollar.common.serverdriven.model.HomeFilterCurrentCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeServerDrivenUiFormattersTest {

    @Test
    fun toServerDrivenFontWeight_mapsServerFontWeightAliases() {
        assertEquals(FontWeight.Normal, "NORMAL".toServerDrivenFontWeight(FontWeight.Bold))
        assertEquals(FontWeight.Normal, "400".toServerDrivenFontWeight(FontWeight.Bold))
        assertEquals(FontWeight.SemiBold, "SEMI_BOLD".toServerDrivenFontWeight(FontWeight.Normal))
        assertEquals(FontWeight.SemiBold, "600".toServerDrivenFontWeight(FontWeight.Normal))
        assertEquals(FontWeight.Bold, "BOLD".toServerDrivenFontWeight(FontWeight.Normal))
        assertEquals(FontWeight.Bold, "700".toServerDrivenFontWeight(FontWeight.Normal))
    }

    @Test
    fun `TH1668_TC3_서버가_fontSize12_fontWeight500을주면_선택칩글자를_12dp_Medium으로그린다`() {
        val current = HomeFilterCurrentCategory(
            fontColor = "#FF8181",
            style = null,
            clickLog = null,
            fontSize = 12.0,
            fontWeight = 500,
        )

        val appearance = current.selectedCategoryTextAppearance()

        assertEquals(12f, appearance.fontSizeDp)
        assertEquals(FontWeight.Medium, appearance.fontWeight)
    }

    @Test
    fun `TH1668_TC4_fontSize와fontWeight가없으면_선택칩글자는_기존14dp_SemiBold를쓴다`() {
        val withoutFontFields = HomeFilterCurrentCategory(fontColor = "#FF8181", style = null, clickLog = null)

        assertEquals(DefaultHomeFilterTextAppearance, withoutFontFields.selectedCategoryTextAppearance())
        assertEquals(DefaultHomeFilterTextAppearance, null.selectedCategoryTextAppearance())
        assertEquals(14f, DefaultHomeFilterTextAppearance.fontSizeDp)
        assertEquals(FontWeight.SemiBold, DefaultHomeFilterTextAppearance.fontWeight)
    }
}
