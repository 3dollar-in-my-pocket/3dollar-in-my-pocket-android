package com.zion830.threedollars.ui.home.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeMapControlsVisibilityPolicyTest {

    @Test
    fun `TH1401_TC12_지도공간이_충분하면_컨트롤을_표시한다`() {
        val sheetTopPx = 700
        val headerBottomPx = 200

        val visible = HomeMapControlsVisibilityPolicy.isVisible(
            sheetTopPx = sheetTopPx,
            headerBottomPx = headerBottomPx,
            controlsHeightPx = 100,
            gapFromSheetPx = 12,
            isStorePreviewShowing = false,
        )

        assertTrue(visible)
    }

    @Test
    fun `TH1401_TC12_접힌시트를_전체로_올리면_컨트롤을_숨긴다`() {
        val headerBottomPx = 200

        val collapsed = HomeMapControlsVisibilityPolicy.isVisible(700, headerBottomPx, 100, 12, false)
        val full = HomeMapControlsVisibilityPolicy.isVisible(200, headerBottomPx, 100, 12, false)

        assertTrue(collapsed)
        assertFalse(full)
    }

    @Test
    fun `TH1401_TC12_드래그중_컨트롤이_헤더경계에_닿으면_표시하고_침범하면_숨긴다`() {
        val headerBottomPx = 200
        val controlsHeightPx = 100
        val gapFromSheetPx = 12

        val atBoundary = HomeMapControlsVisibilityPolicy.isVisible(312, headerBottomPx, controlsHeightPx, gapFromSheetPx, false)
        val overlapsHeader = HomeMapControlsVisibilityPolicy.isVisible(311, headerBottomPx, controlsHeightPx, gapFromSheetPx, false)
        val largerPixelGap = HomeMapControlsVisibilityPolicy.isVisible(312, headerBottomPx, controlsHeightPx, 24, false)

        assertTrue(atBoundary)
        assertFalse(overlapsHeader)
        assertFalse(largerPixelGap)
    }

    @Test
    fun `TH1401_TC12_가게미리보기중에는_숨기고_닫으면_지도공간에_맞춰_복원한다`() {
        val sheetTopPx = 700
        val headerBottomPx = 200

        val preview = HomeMapControlsVisibilityPolicy.isVisible(sheetTopPx, headerBottomPx, 100, 12, true)
        val closed = HomeMapControlsVisibilityPolicy.isVisible(sheetTopPx, headerBottomPx, 100, 12, false)

        assertFalse(preview)
        assertTrue(closed)
    }

    @Test
    fun `TH1401_TC12_같은지도공간에서_키큰컨트롤이_헤더를_침범하면_숨긴다`() {
        val sheetTopPx = 500
        val headerBottomPx = 250

        val shortControls = HomeMapControlsVisibilityPolicy.isVisible(sheetTopPx, headerBottomPx, 100, 12, false)
        val tallControls = HomeMapControlsVisibilityPolicy.isVisible(sheetTopPx, headerBottomPx, 260, 12, false)

        assertTrue(shortControls)
        assertFalse(tallControls)
    }

    @Test
    fun `TH1401_TC12_컨트롤높이가_아직_측정되지_않았으면_숨긴다`() {
        val sheetTopPx = 700
        val headerBottomPx = 200

        val unmeasured = HomeMapControlsVisibilityPolicy.isVisible(sheetTopPx, headerBottomPx, 0, 12, false)
        val invalidHeight = HomeMapControlsVisibilityPolicy.isVisible(sheetTopPx, headerBottomPx, -1, 12, false)

        assertFalse(unmeasured)
        assertFalse(invalidHeight)
    }
}
