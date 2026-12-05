package com.zion830.threedollars.ui.address

import com.naver.maps.geometry.LatLng
import com.threedollar.domain.address.model.AddressPlacePageModel
import com.threedollar.domain.address.repository.AddressRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Test

class AddressLookupTest {

    private val repository = DeferredAddressRepository()
    private val lookup = AddressLookup(repository, CoroutineScope(SupervisorJob() + Dispatchers.Unconfined))

    @Test
    fun `TH1686_TC1_좌표를_조회하면_서버_주소를_라벨로_보여준다`() {
        lookup.lookup(GANGNAM)
        repository.complete(Result.success("서울특별시 서초구 서초동 1373"))

        assertEquals(AddressLabel.Found("서울특별시 서초구 서초동 1373"), lookup.label.value)
    }

    @Test
    fun `TH1686_TC2_주소가_없는_위치는_기본_문구_라벨이다`() {
        lookup.lookup(SEA)
        repository.complete(Result.success(null))

        assertEquals(AddressLabel.NotFound, lookup.label.value)
    }

    @Test
    fun `TH1686_TC3_서버_오류면_기본_문구_라벨이다`() {
        lookup.lookup(GANGNAM)
        repository.complete(Result.failure(IllegalStateException()))

        assertEquals(AddressLabel.NotFound, lookup.label.value)
    }

    @Test
    fun `TH1686_TC8_검색_장소를_고른_뒤_늦게_온_이전_조회는_라벨을_덮지_않는다`() {
        lookup.lookup(GANGNAM)
        val staleRequest = repository.pending

        lookup.show("강남역 2호선")
        staleRequest.complete(Result.success("서울특별시 서초구 서초동 1373"))

        assertEquals(AddressLabel.Found("강남역 2호선"), lookup.label.value)
    }

    @Test
    fun `TH1686_TC9_새_좌표를_조회하면_이전_좌표_응답은_버린다`() {
        lookup.lookup(GANGNAM)
        val staleRequest = repository.pending
        lookup.lookup(SEA)
        val latestRequest = repository.pending

        latestRequest.complete(Result.success(null))
        staleRequest.complete(Result.success("서울특별시 서초구 서초동 1373"))

        assertEquals(AddressLabel.NotFound, lookup.label.value)
    }

    @Test
    fun `TH1686_TC11_조회_응답_전에는_Loading이라_확정할_수_없다`() {
        lookup.lookup(GANGNAM)
        repository.complete(Result.success("서울특별시 서초구 서초동 1373"))

        lookup.lookup(SEA)

        assertEquals(AddressLabel.Loading, lookup.label.value)
    }

    @Test
    fun `TH1686_TC12_1m_안에서_흔들린_좌표는_다시_조회하지_않는다`() {
        lookup.lookup(GANGNAM)
        repository.complete(Result.success("서울특별시 서초구 서초동 1373"))

        lookup.lookup(LatLng(37.4979001, 127.0276002))

        assertEquals(1, repository.requestCount)
        assertEquals(AddressLabel.Found("서울특별시 서초구 서초동 1373"), lookup.label.value)
    }

    private class DeferredAddressRepository : AddressRepository {
        var pending = CompletableDeferred<Result<String?>>()
            private set
        var requestCount = 0
            private set

        fun complete(result: Result<String?>) {
            pending.complete(result)
        }

        override suspend fun getAddressByLocation(latitude: Double, longitude: Double): Result<String?> {
            requestCount++
            pending = CompletableDeferred()
            return pending.await()
        }

        override suspend fun searchByKeyword(query: String, cursor: String?, size: Int): Result<AddressPlacePageModel> =
            error("not used")
    }

    private companion object {
        val GANGNAM = LatLng(37.4979, 127.0276)
        val SEA = LatLng(37.0, 125.0)
    }
}
