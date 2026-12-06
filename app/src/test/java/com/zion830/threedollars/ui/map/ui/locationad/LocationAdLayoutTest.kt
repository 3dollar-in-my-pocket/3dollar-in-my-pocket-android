package com.zion830.threedollars.ui.map.ui.locationad

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationAdLayoutTest {

    private val delta = 0.001f

    private fun alphaMap(opaque: PixelBounds): (Int, Int) -> Int = { x, y ->
        if (x in opaque.left until opaque.right && y in opaque.top until opaque.bottom) 255 else 0
    }

    @Test
    fun `TH1661_TC7_투명_가장자리가_있으면_알파가_0보다_큰_픽셀만_감싼다`() {
        val opaque = PixelBounds(left = 3, top = 2, right = 8, bottom = 6)

        val bounds = findOpaqueBounds(10, 10, alphaMap(opaque))

        assertEquals(opaque, bounds)
    }

    @Test
    fun `TH1661_TC7_알파가_1인_반투명_픽셀도_불투명_영역에_포함한다`() {
        val bounds = findOpaqueBounds(5, 5) { x, y -> if (x == 4 && y == 0) 1 else 0 }

        assertEquals(PixelBounds(left = 4, top = 0, right = 5, bottom = 1), bounds)
    }

    @Test
    fun `TH1661_TC8_완전히_투명한_이미지는_불투명_영역이_없다`() {
        assertNull(findOpaqueBounds(4, 4) { _, _ -> 0 })
    }

    @Test
    fun `TH1661_TC8_불투명_영역이_없으면_자르지_않고_원본_그대로_기준점은_가운데다`() {
        val displaySize = SizePx(width = 90f, height = 98f)

        val placement = trimmedPlacement(sourceWidth = 500, sourceHeight = 545, opaqueBounds = null, displaySize = displaySize)

        assertEquals(PixelBounds.full(500, 545), placement.crop)
        assertEquals(displaySize, placement.displaySize)
        assertEquals(AnchorFraction.CENTER, placement.anchor)
    }

    @Test
    fun `TH1661_TC8_서버_크기가_없거나_0이면_자르지_않고_44x48dp를_쓴다`() {
        listOf(0 to 0, 90 to 0, 0 to 98, -1 to 98).forEach { (width, height) ->
            val spec = advertisementIconSpec(serverWidthDp = width, serverHeightDp = height)

            assertEquals(SizePx(width = 44f, height = 48f), spec.displaySizeDp)
            assertFalse(spec.shouldTrim)
        }
    }

    @Test
    fun `TH1661_TC6_서버_크기가_있으면_그_크기를_dp로_쓰고_자른다`() {
        val spec = advertisementIconSpec(serverWidthDp = 90, serverHeightDp = 98)

        assertEquals(SizePx(width = 90f, height = 98f), spec.displaySizeDp)
        assertTrue(spec.shouldTrim)
    }

    @Test
    fun `TH1661_TC6_표시_크기는_서버_크기_곱하기_잘라낸_비율이다`() {
        val opaque = PixelBounds(left = 0, top = 24, right = 500, bottom = 288)

        val placement = trimmedPlacement(500, 545, opaque, SizePx(width = 90f, height = 98f))

        assertEquals(90f, placement.displaySize.width, delta)
        assertEquals(98f * 264f / 545f, placement.displaySize.height, delta)
        assertEquals(opaque, placement.crop)
    }

    @Test
    fun `TH1661_TC6_기준점은_원본_이미지_중앙이_있던_자리다`() {
        val opaque = PixelBounds(left = 0, top = 24, right = 500, bottom = 288)

        val placement = trimmedPlacement(500, 545, opaque, SizePx(width = 90f, height = 98f))

        assertEquals(0.5f, placement.anchor.x, delta)
        assertEquals((272.5f - 24f) / 264f, placement.anchor.y, delta)
    }

    @Test
    fun `TH1661_TC6_잘라낸_뒤에도_화면상_원본_중앙의_위치는_그대로다`() {
        val opaque = PixelBounds(left = 40, top = 24, right = 460, bottom = 288)
        val display = SizePx(width = 90f, height = 98f)

        val placement = trimmedPlacement(500, 545, opaque, display)

        val trimmedTopLeftInOriginalDisplayX = display.width * opaque.left / 500f
        val trimmedTopLeftInOriginalDisplayY = display.height * opaque.top / 545f
        val centerX = trimmedTopLeftInOriginalDisplayX + placement.anchor.x * placement.displaySize.width
        val centerY = trimmedTopLeftInOriginalDisplayY + placement.anchor.y * placement.displaySize.height
        assertEquals(display.width / 2f, centerX, delta)
        assertEquals(display.height / 2f, centerY, delta)
    }

    private val advertisement = TrimmedPlacement(
        crop = PixelBounds(left = 0, top = 24, right = 500, bottom = 288),
        displaySize = SizePx(width = 236f, height = 124f),
        anchor = AnchorFraction(x = 0.5f, y = 0.94f),
    )

    private val dot = TrimmedPlacement(
        crop = PixelBounds.full(63, 63),
        displaySize = SizePx(width = 63f, height = 63f),
        anchor = AnchorFraction.CENTER,
    )

    @Test
    fun `TH1661_TC9_점_중심은_광고_꼬리이고_캔버스는_점_중심_대칭이다`() {
        val layout = composeLocationAdLayout(advertisement, dot)

        val canvasCenterX = layout.canvasSize.width / 2f
        val canvasCenterY = layout.canvasSize.height / 2f
        assertEquals(canvasCenterX, (layout.dotRect.left + layout.dotRect.right) / 2f, delta)
        assertEquals(canvasCenterY, (layout.dotRect.top + layout.dotRect.bottom) / 2f, delta)
        assertEquals(canvasCenterX, layout.advertisementRect.left + 0.5f * 236f, delta)
        assertEquals(canvasCenterY, layout.advertisementRect.top + 0.94f * 124f, delta)
    }

    @Test
    fun `TH1661_TC9_캔버스는_광고와_점을_모두_담는_가장_작은_대칭_크기다`() {
        val layout = composeLocationAdLayout(advertisement, dot)

        assertEquals(236f, layout.canvasSize.width, delta)
        assertEquals(0.94f * 124f * 2f, layout.canvasSize.height, delta)
        assertEquals(0f, layout.advertisementRect.top, delta)
        assertEquals(0f, layout.advertisementRect.left, delta)
    }

    @Test
    fun `TH1661_TC9_점이_광고보다_넓으면_캔버스_폭은_점_폭이다`() {
        val narrowAdvertisement = advertisement.copy(displaySize = SizePx(width = 20f, height = 124f))

        val layout = composeLocationAdLayout(narrowAdvertisement, dot)

        assertEquals(63f, layout.canvasSize.width, delta)
    }

    @Test
    fun `TH1661_TC4_말풍선_위를_탭하면_보이는_영역_안이다`() {
        val layout = composeLocationAdLayout(advertisement, dot)

        assertTrue(layout.isVisibleAreaHit(offsetFromDotX = 0f, offsetFromDotY = -100f, iconRotationDegrees = 0f, tolerancePx = 0f))
        assertTrue(layout.isVisibleAreaHit(offsetFromDotX = 110f, offsetFromDotY = -110f, iconRotationDegrees = 0f, tolerancePx = 0f))
    }

    @Test
    fun `TH1661_TC4_파란_점을_탭하면_보이는_영역_안이다`() {
        val layout = composeLocationAdLayout(advertisement, dot)

        assertTrue(layout.isVisibleAreaHit(offsetFromDotX = 0f, offsetFromDotY = 25f, iconRotationDegrees = 0f, tolerancePx = 0f))
    }

    @Test
    fun `TH1661_TC5_점_아래_투명_영역을_탭하면_보이는_영역_밖이다`() {
        val layout = composeLocationAdLayout(advertisement, dot)

        assertFalse(layout.isVisibleAreaHit(offsetFromDotX = 0f, offsetFromDotY = 60f, iconRotationDegrees = 0f, tolerancePx = 5f))
        assertFalse(layout.isVisibleAreaHit(offsetFromDotX = 100f, offsetFromDotY = 40f, iconRotationDegrees = 0f, tolerancePx = 5f))
    }

    @Test
    fun `TH1661_TC5_허용_오차만큼은_보이는_영역_바깥도_안으로_본다`() {
        val layout = composeLocationAdLayout(advertisement, dot)

        assertFalse(layout.isVisibleAreaHit(offsetFromDotX = 0f, offsetFromDotY = 35f, iconRotationDegrees = 0f, tolerancePx = 0f))
        assertTrue(layout.isVisibleAreaHit(offsetFromDotX = 0f, offsetFromDotY = 35f, iconRotationDegrees = 0f, tolerancePx = 5f))
    }

    @Test
    fun `TH1661_TC5_아이콘이_180도_돌면_말풍선은_점_아래에_있다`() {
        val layout = composeLocationAdLayout(advertisement, dot)

        assertTrue(layout.isVisibleAreaHit(offsetFromDotX = 0f, offsetFromDotY = 100f, iconRotationDegrees = 180f, tolerancePx = 0f))
        assertFalse(layout.isVisibleAreaHit(offsetFromDotX = 0f, offsetFromDotY = -100f, iconRotationDegrees = 180f, tolerancePx = 0f))
    }

    @Test
    fun `TH1661_TC5_아이콘이_시계방향_90도_돌면_말풍선은_점_오른쪽에_있다`() {
        val layout = composeLocationAdLayout(advertisement, dot)

        assertTrue(layout.isVisibleAreaHit(offsetFromDotX = 100f, offsetFromDotY = 0f, iconRotationDegrees = 90f, tolerancePx = 0f))
        assertFalse(layout.isVisibleAreaHit(offsetFromDotX = -100f, offsetFromDotY = 0f, iconRotationDegrees = 90f, tolerancePx = 0f))
    }
}
