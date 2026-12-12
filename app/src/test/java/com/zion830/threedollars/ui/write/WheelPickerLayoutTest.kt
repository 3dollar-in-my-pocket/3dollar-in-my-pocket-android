package com.zion830.threedollars.ui.write

import com.zion830.threedollars.ui.write.ui.compose.WheelPickerLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.roundToInt

class WheelPickerLayoutTest {

    @Test
    fun `TH1718_TC1_어떤_화면밀도에서도_휠_높이는_칸_높이의_정확한_배수다`() {
        val densities = (120..640).map { dpi -> dpi / 160f }

        val mismatched = densities.filter { density ->
            val layout = WheelPickerLayout.of(density)
            val itemPx = renderedPx(layout.itemHeightPx, density)
            val viewportPx = renderedPx(layout.viewportHeightPx, density)
            viewportPx != itemPx * layout.visibleItemCount
        }

        assertEquals(emptyList<Float>(), mismatched)
    }

    @Test
    fun `TH1718_TC2_411dpi와_450dpi에서도_오전오후_휠이_오후까지_스크롤된다`() {
        val densities = listOf(411 / 160f, 450 / 160f)
        val periodItemCount = 2

        densities.forEach { density ->
            val layout = WheelPickerLayout.of(density)
            val itemPx = renderedPx(layout.itemHeightPx, density)
            val viewportPx = renderedPx(layout.viewportHeightPx, density)
            val contentPx = (periodItemCount + layout.edgePaddingItemCount * 2) * itemPx

            val maxScrollPx = contentPx - viewportPx

            assertTrue(maxScrollPx >= (periodItemCount - 1) * itemPx)
        }
    }

    private fun renderedPx(px: Int, density: Float): Int = (px / density * density).roundToInt()
}
