package com.zion830.threedollars.ui.address

import com.naver.maps.geometry.LatLng
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchedPlaceTest {

    private val place = SearchedPlace(location = LatLng(37.4979521720737, 127.027638348418), placeName = "강남역사거리")

    @Test
    fun `TH1686_TC13_카메라가_선택한_장소에_머물면_장소명을_유지한다`() {
        assertTrue(place.isAt(LatLng(37.49795217, 127.02763835)))
    }

    @Test
    fun `TH1686_TC13_지도를_옮긴_뒤에는_장소명을_버리고_주소를_다시_조회한다`() {
        assertFalse(place.isAt(LatLng(37.4990, 127.0276)))
    }
}
