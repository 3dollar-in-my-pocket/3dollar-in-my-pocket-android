package com.zion830.threedollars.ui.address

import com.threedollar.domain.address.model.AddressPlaceModel
import com.threedollar.domain.address.model.AddressPlacePageModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AddressSearchResultTest {

    @Test
    fun `TH1686_TC10_다음_페이지를_받으면_목록_뒤에_붙이고_커서를_바꾼다`() {
        val first = AddressSearchResult.firstPage("강남역", AddressPlacePageModel(listOf(place("강남역 2호선")), nextCursor = "R0k1RFVNSlY="))

        val appended = first.append(AddressPlacePageModel(listOf(place("강남역 신분당선")), nextCursor = null))

        assertEquals(listOf("강남역 2호선", "강남역 신분당선"), appended.places.map { it.placeName })
        assertEquals("강남역", appended.query)
        assertTrue(first.hasNextPage)
        assertFalse(appended.hasNextPage)
    }

    private fun place(name: String) = AddressPlaceModel(
        placeName = name,
        roadAddress = "서울 강남구 강남대로 396",
        jibunAddress = "서울 강남구 역삼동 858",
        latitude = 37.4979,
        longitude = 127.0276,
    )
}
