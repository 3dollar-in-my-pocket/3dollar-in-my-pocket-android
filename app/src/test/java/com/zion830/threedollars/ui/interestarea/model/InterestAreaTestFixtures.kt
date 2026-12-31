package com.zion830.threedollars.ui.interestarea.model

import com.threedollar.domain.interestarea.model.InterestAreaDraft
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.threedollar.domain.interestarea.model.InterestAreaPageModel
import com.threedollar.domain.interestarea.model.StoreInterestTarget
import com.threedollar.domain.interestarea.repository.InterestAreaRepository

internal fun interestArea(
    id: String,
    address: String = "서울특별시 서초구 서초동",
    name: String? = null,
    radiusMeters: Int = 1_000,
    categoryIds: List<String> = emptyList(),
) = InterestAreaModel(
    interestAreaId = id,
    name = name,
    address = address,
    latitude = 37.4979,
    longitude = 127.0276,
    radiusMeters = radiusMeters,
    storeTarget = StoreInterestTarget(categoryIds),
)

internal class FakeInterestAreaRepository(
    saveResults: List<Result<InterestAreaModel>> = emptyList(),
    private val pages: Map<String?, Result<InterestAreaPageModel>> = emptyMap(),
) : InterestAreaRepository {

    private val pendingSaveResults = saveResults.toMutableList()
    var deleteResult: Result<Unit> = Result.success(Unit)
    val calls = mutableListOf<String>()
    val savedDrafts = mutableListOf<InterestAreaDraft>()

    override suspend fun getInterestAreas(cursor: String?, size: Int): Result<InterestAreaPageModel> =
        pages.getValue(cursor)

    override suspend fun saveInterestArea(draft: InterestAreaDraft): Result<InterestAreaModel> {
        calls += "save"
        savedDrafts += draft
        return pendingSaveResults.removeAt(0)
    }

    override suspend fun deleteInterestArea(interestAreaId: String): Result<Unit> {
        calls += "delete:$interestAreaId"
        return deleteResult
    }
}
