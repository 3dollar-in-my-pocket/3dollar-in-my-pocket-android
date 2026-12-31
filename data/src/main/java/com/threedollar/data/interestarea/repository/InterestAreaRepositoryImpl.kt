package com.threedollar.data.interestarea.repository

import com.threedollar.data.interestarea.asModel
import com.threedollar.data.interestarea.asModelOrNull
import com.threedollar.data.interestarea.asRequest
import com.threedollar.domain.interestarea.model.InterestAreaDraft
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.threedollar.domain.interestarea.model.InterestAreaPageModel
import com.threedollar.domain.interestarea.repository.InterestAreaRepository
import com.threedollar.network.api.InterestAreaApi
import com.threedollar.network.result.ResponseBodyNullPointerException
import com.threedollar.network.util.runApi
import javax.inject.Inject

class InterestAreaRepositoryImpl @Inject constructor(
    private val interestAreaApi: InterestAreaApi,
) : InterestAreaRepository {

    override suspend fun getInterestAreas(cursor: String?, size: Int): Result<InterestAreaPageModel> = runApi {
        interestAreaApi.getInterestAreas(cursor = cursor, size = size)
    }.map { it.asModel() }

    override suspend fun saveInterestArea(draft: InterestAreaDraft): Result<InterestAreaModel> = runApi {
        interestAreaApi.saveInterestArea(draft.asRequest())
    }.mapCatching { it.asModelOrNull() ?: throw ResponseBodyNullPointerException() }

    override suspend fun deleteInterestArea(interestAreaId: String): Result<Unit> = runApi {
        interestAreaApi.deleteInterestArea(interestAreaId)
    }.map { }
}
