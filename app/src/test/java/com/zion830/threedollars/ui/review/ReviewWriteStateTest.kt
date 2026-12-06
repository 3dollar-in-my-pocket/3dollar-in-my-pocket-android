package com.zion830.threedollars.ui.review

import com.threedollar.domain.home.data.store.UploadFileModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewWriteStateTest {

    private val existingPhoto = ReviewPhoto.Uploaded(UploadFileModel("https://storage.threedollars.co.kr/review/1.png", 300, 400, 0.75))

    private fun uris(count: Int, prefix: String = "content://media/picker/") = (1..count).map { "$prefix$it" }

    @Test
    fun `TH1422_TC3_별점만_또는_내용만_있으면_등록할수_없다`() {
        val empty = ReviewWriteState(storeId = 1)

        val ratingOnly = empty.withRating(4)
        val contentsOnly = empty.withContents("맛있어요")
        val blankContents = empty.withRating(4).withContents("   ")

        assertFalse(ratingOnly.canSubmit)
        assertFalse(contentsOnly.canSubmit)
        assertFalse(blankContents.canSubmit)
    }

    @Test
    fun `TH1422_TC4_별점과_내용이_있으면_사진이_없어도_등록할수_있다`() {
        val state = ReviewWriteState(storeId = 1)

        val filled = state.withRating(5).withContents("맛있어요")

        assertTrue(filled.photos.isEmpty())
        assertTrue(filled.canSubmit)
        assertFalse(filled.copy(isSubmitting = true).canSubmit)
    }

    @Test
    fun `TH1422_TC5_사진은_10장까지만_붙고_10장이면_더_추가할수_없다`() {
        val state = ReviewWriteState(storeId = 1, photos = listOf(existingPhoto))

        val added = state.addPickedPhotos(uris(12))

        assertEquals(ReviewWriteState.MAX_PHOTO_COUNT, added.photos.size)
        assertEquals(existingPhoto, added.photos.first())
        assertFalse(added.canAddPhoto)
        assertEquals(added, added.addPickedPhotos(uris(1, prefix = "content://media/other/")))
    }

    @Test
    fun `TH1422_TC5_같은_사진을_다시_골라도_한번만_붙는다`() {
        val state = ReviewWriteState(storeId = 1).addPickedPhotos(uris(2))

        val added = state.addPickedPhotos(uris(3))

        assertEquals(uris(3), added.photos.map { it.key })
        assertEquals(7, added.remainingPhotoCount)
    }

    @Test
    fun `TH1422_TC6_사진을_지우면_그사진만_빠진다`() {
        val state = ReviewWriteState(storeId = 1, photos = listOf(existingPhoto)).addPickedPhotos(uris(2))

        val removed = state.removePhoto(existingPhoto.key).removePhoto(uris(2)[0])

        assertEquals(listOf(uris(2)[1]), removed.photos.map { it.key })
    }

    @Test
    fun `TH1422_TC11_내용은_300자까지만_들어간다`() {
        val longText = "가".repeat(350)

        val state = ReviewWriteState(storeId = 1).withContents(longText)

        assertEquals(ReviewWriteState.MAX_CONTENTS_LENGTH, state.contents.length)
    }
}
