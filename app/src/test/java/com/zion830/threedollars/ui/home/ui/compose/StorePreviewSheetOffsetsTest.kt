package com.zion830.threedollars.ui.home.ui.compose

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class StorePreviewSheetOffsetsTest {

    private val offsets = StorePreviewSheetOffsets(detailOffset = 100f, previewOffset = 1000f, collapsedOffset = 1600f)

    @Test
    fun `TH1684_TC4_미리보기에서_아래로_끌어_놓으면_접힘에_멈춘다`() {
        val releasedOffset = 1450f

        val value = offsets.settleValue(currentOffset = releasedOffset, velocityY = 0f, from = StorePreviewSheetValue.Preview)

        assertEquals(StorePreviewSheetValue.Collapsed, value)
    }

    @Test
    fun `TH1684_TC4_접힘에서_조금만_끌어올려도_위로_빠르게_놓으면_미리보기로_돌아온다`() {
        val releasedOffset = 1550f
        val upwardFling = -1200f

        val value = offsets.settleValue(currentOffset = releasedOffset, velocityY = upwardFling, from = StorePreviewSheetValue.Collapsed)

        assertEquals(StorePreviewSheetValue.Preview, value)
    }

    @Test
    fun `TH1684_TC4_미리보기와_상세_사이는_기존처럼_가까운쪽에_멈춘다`() {
        val nearDetail = 400f
        val nearPreview = 700f

        val values = listOf(nearDetail, nearPreview).map {
            offsets.settleValue(currentOffset = it, velocityY = 0f, from = StorePreviewSheetValue.Preview)
        }

        assertEquals(listOf(StorePreviewSheetValue.Detail, StorePreviewSheetValue.Preview), values)
    }

    @Test
    fun `TH1684_TC4_칩줄높이를_아직_모르면_접힘없이_미리보기에_멈춘다`() {
        val collapsedOffset = StorePreviewSheetOffsets.collapsedOffset(
            containerHeightPx = 2000,
            collapsedVisibleHeightPx = null,
            previewOffset = 1000f,
        )
        val unmeasured = StorePreviewSheetOffsets(detailOffset = 100f, previewOffset = 1000f, collapsedOffset = collapsedOffset)

        val value = unmeasured.settleValue(currentOffset = 1000f, velocityY = 3000f, from = StorePreviewSheetValue.Preview)

        assertFalse(unmeasured.canCollapse)
        assertEquals(StorePreviewSheetValue.Preview, value)
        assertEquals(1000f, unmeasured.offsetOf(StorePreviewSheetValue.Collapsed))
    }

    @Test
    fun `TH1684_TC4_세게_튕겨도_시작단계의_바로_옆단계까지만_간다`() {
        val strongFling = 20000f

        val fromDetail = offsets.settleValue(currentOffset = 100f, velocityY = strongFling, from = StorePreviewSheetValue.Detail)
        val fromCollapsed = offsets.settleValue(currentOffset = 1600f, velocityY = -strongFling, from = StorePreviewSheetValue.Collapsed)

        assertEquals(StorePreviewSheetValue.Preview, fromDetail)
        assertEquals(StorePreviewSheetValue.Preview, fromCollapsed)
    }

    @Test
    fun `TH1684_TC4_접힘위치는_칩줄까지_보이는_높이로_정해진다`() {
        val containerHeightPx = 2000
        val chipRowBottomPx = 300

        val collapsedOffset = StorePreviewSheetOffsets.collapsedOffset(
            containerHeightPx = containerHeightPx,
            collapsedVisibleHeightPx = chipRowBottomPx,
            previewOffset = 1000f,
        )

        assertEquals(1700f, collapsedOffset)
    }
}
