package com.zion830.threedollars.ui.storeDetail.user.viewModel

import com.threedollar.domain.home.data.store.ImageContentModel
import com.threedollar.domain.home.data.store.SaveImagesModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentlyUploadedStoreImagesTest {

    @Test
    fun `TH1684_TC15_새로_올린_사진은_올린_순서대로_기존_사진보다_앞에_온다`() {
        val first = RecentlyUploadedStoreImages().prepend(listOf(saved(1), saved(2)))

        val second = first.prepend(listOf(saved(3)))

        assertEquals(listOf(3, 1, 2), second.images.map { it.imageId })
        assertEquals("url-3", second.images.first().url)
    }

    @Test
    fun `TH1684_TC15_같은_사진이_다시_오면_한번만_맨앞에_둔다`() {
        val uploaded = RecentlyUploadedStoreImages().prepend(listOf(saved(1), saved(2)))

        val again = uploaded.prepend(listOf(saved(2)))

        assertEquals(listOf(2, 1), again.images.map { it.imageId })
    }

    @Test
    fun `TH1684_TC15_서버목록에_있는_같은_사진은_올린_사진으로_판별해_중복을_막는다`() {
        val uploaded = RecentlyUploadedStoreImages().prepend(listOf(saved(5)))

        assertTrue(uploaded.isUploadedHere(ImageContentModel(imageId = 5)))
        assertFalse(uploaded.isUploadedHere(ImageContentModel(imageId = 6)))
    }

    @Test
    fun `TH1684_TC15_삭제한_사진은_맨앞_목록에서도_빠진다`() {
        val uploaded = RecentlyUploadedStoreImages().prepend(listOf(saved(1), saved(2)))

        val removed = uploaded.remove(1)

        assertEquals(listOf(2), removed.images.map { it.imageId })
    }

    private fun saved(id: Int) = SaveImagesModel(imageId = id, url = "url-$id")
}
