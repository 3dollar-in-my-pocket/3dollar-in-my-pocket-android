package com.zion830.threedollars.ui.storeDetail.user.viewModel

import com.threedollar.domain.home.data.store.ImageContentModel
import com.threedollar.domain.home.data.store.SaveImagesModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StoreImageLocalChangesTest {

    @Test
    fun `TH1684_TC15_새로_올린_사진은_서버처럼_최신순으로_기존_사진보다_앞에_온다`() {
        val first = StoreImageLocalChanges().prependUploaded(listOf(saved(1), saved(2)))

        val second = first.prependUploaded(listOf(saved(3)))

        assertEquals(listOf(3, 2, 1), second.uploadedImages.map { it.imageId })
        assertEquals("url-3", second.uploadedImages.first().url)
    }

    @Test
    fun `TH1684_TC15_같은_사진이_다시_오면_한번만_맨앞에_둔다`() {
        val uploaded = StoreImageLocalChanges().prependUploaded(listOf(saved(1), saved(2)))

        val again = uploaded.prependUploaded(listOf(saved(1)))

        assertEquals(listOf(1, 2), again.uploadedImages.map { it.imageId })
    }

    @Test
    fun `TH1684_TC15_서버목록의_같은_사진은_숨겨_중복을_막는다`() {
        val uploaded = StoreImageLocalChanges().prependUploaded(listOf(saved(5)))

        assertTrue(uploaded.hidesFromServerList(ImageContentModel(imageId = 5)))
        assertFalse(uploaded.hidesFromServerList(ImageContentModel(imageId = 6)))
    }

    @Test
    fun `TH1684_TC15_삭제한_사진은_맨앞_목록과_서버목록_모두에서_빠진다`() {
        val uploaded = StoreImageLocalChanges().prependUploaded(listOf(saved(1), saved(2)))

        val deleted = uploaded.delete(1).delete(9)

        assertEquals(listOf(2), deleted.uploadedImages.map { it.imageId })
        assertTrue(deleted.hidesFromServerList(ImageContentModel(imageId = 1)))
        assertTrue(deleted.hidesFromServerList(ImageContentModel(imageId = 9)))
    }

    private fun saved(id: Int) = SaveImagesModel(imageId = id, url = "url-$id")
}
