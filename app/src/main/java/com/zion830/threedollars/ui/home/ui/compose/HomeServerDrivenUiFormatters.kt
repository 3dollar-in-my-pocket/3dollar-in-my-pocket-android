package com.zion830.threedollars.ui.home.ui.compose

import androidx.compose.ui.text.font.FontWeight
import com.threedollar.common.serverdriven.model.HomeFilterCurrentCategory

internal fun String?.toServerDrivenFontWeight(fallback: FontWeight): FontWeight {
    return when (this?.trim()?.uppercase()?.replace("-", "_")?.replace(" ", "_")) {
        "BLACK", "900" -> FontWeight.Black
        "EXTRA_BOLD", "EXTRABOLD", "800" -> FontWeight.ExtraBold
        "BOLD", "700" -> FontWeight.Bold
        "SEMI_BOLD", "SEMIBOLD", "600" -> FontWeight.SemiBold
        "MEDIUM", "500" -> FontWeight.Medium
        "NORMAL", "REGULAR", "400" -> FontWeight.Normal
        "LIGHT", "300" -> FontWeight.Light
        else -> fallback
    }
}

internal data class HomeFilterTextAppearance(
    val fontSizeDp: Float,
    val fontWeight: FontWeight,
)

internal val DefaultHomeFilterTextAppearance = HomeFilterTextAppearance(
    fontSizeDp = 14f,
    fontWeight = FontWeight.SemiBold,
)

internal fun HomeFilterCurrentCategory?.selectedCategoryTextAppearance(): HomeFilterTextAppearance {
    val serverFontSize = this?.fontSize?.toFloat()?.takeIf { it > 0f }
    return HomeFilterTextAppearance(
        fontSizeDp = serverFontSize ?: DefaultHomeFilterTextAppearance.fontSizeDp,
        fontWeight = this?.fontWeight?.toString().toServerDrivenFontWeight(DefaultHomeFilterTextAppearance.fontWeight),
    )
}
