package com.threedollar.data.address

import com.threedollar.common.base.BaseResponse
import com.threedollar.data.address.repository.AddressRepositoryImpl
import com.threedollar.data.fake.FakeAddressApi
import com.threedollar.network.data.address.AddressKeywordSearchListResponse
import com.threedollar.network.data.address.AddressKeywordSearchResponse
import com.threedollar.network.data.address.AddressLocationResponse
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class AddressRepositoryImplTest {

    private val addressApi = FakeAddressApi()
    private val repository = AddressRepositoryImpl(addressApi)

    @Test
    fun `TH1686_TC1_좌표로_받은_fullAddress를_그대로_돌려준다`() = runBlocking {
        addressApi.givenAddressFixture("address/AddressByLocation.json")

        val address = repository.getAddressByLocation(latitude = 37.4979, longitude = 127.0276).getOrThrow()

        assertEquals("서울특별시 서초구 서초동 1373", address)
    }

    @Test
    fun `TH1686_TC2_주소가_없는_위치는_data가_빈_객체라_null을_돌려준다`() = runBlocking {
        addressApi.givenAddressFixture("address/AddressByLocationEmpty.json")

        val address = repository.getAddressByLocation(latitude = 37.0, longitude = 125.0).getOrThrow()

        assertNull(address)
    }

    @Test
    fun `TH1686_TC3_서버_오류면_실패로_돌려준다`() = runBlocking {
        addressApi.addressResponse = Response.error(500, "{}".toResponseBody())

        val result = repository.getAddressByLocation(latitude = 37.4979, longitude = 127.0276)

        assertTrue(result.isFailure)
    }

    @Test
    fun `TH1686_TC4_키워드_검색은_다음_커서와_장소를_옮긴다`() = runBlocking {
        addressApi.givenKeywordFixture("address/AddressKeywordSearchFirstPage.json")

        val page = repository.searchByKeyword(query = "강남역", cursor = null).getOrThrow()

        assertEquals(15, page.places.size)
        assertEquals("R0k1RFVNSlY=", page.nextCursor)
        assertEquals(FakeAddressApi.KeywordRequest("강남역", null, 15), addressApi.keywordRequests.single())
    }

    @Test
    fun `TH1686_TC5_도로명이_없으면_부제목은_지번주소로_대체한다`() = runBlocking {
        addressApi.givenKeywordFixture("address/AddressKeywordSearchFirstPage.json")

        val place = repository.searchByKeyword(query = "강남역", cursor = null).getOrThrow()
            .places.first { it.placeName == "강남역사거리" }

        assertNull(place.roadAddress)
        assertEquals("서울 강남구 역삼동", place.displayAddress)
    }

    @Test
    fun `TH1686_TC6_마지막_페이지는_다음_커서가_없다`() = runBlocking {
        addressApi.givenKeywordFixture("address/AddressKeywordSearchLastPage.json")

        val page = repository.searchByKeyword(query = "한라산 백록담", cursor = null).getOrThrow()

        assertEquals(listOf("백록담"), page.places.map { it.placeName })
        assertNull(page.nextCursor)
    }

    @Test
    fun `TH1686_TC7_좌표가_없는_장소는_지도를_옮길_수_없어_목록에서_뺀다`() = runBlocking {
        addressApi.keywordResponse = Response.success(
            BaseResponse(
                ok = true,
                data = AddressKeywordSearchListResponse(
                    contents = listOf(
                        AddressKeywordSearchResponse(placeName = "좌표 없음", roadAddress = "서울 강남구 테헤란로 152"),
                        AddressKeywordSearchResponse(
                            placeName = "강남파이낸스센터",
                            roadAddress = "서울 강남구 테헤란로 152",
                            location = AddressLocationResponse(latitude = 37.5000292886032, longitude = 127.036500819813),
                        ),
                    ),
                ),
            ),
        )

        val page = repository.searchByKeyword(query = "테헤란로 152", cursor = null).getOrThrow()

        assertEquals(listOf("강남파이낸스센터"), page.places.map { it.placeName })
    }
}
