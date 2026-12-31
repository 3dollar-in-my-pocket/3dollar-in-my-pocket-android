package com.threedollar.domain.interestarea.repository

import com.threedollar.domain.interestarea.model.InterestAreaDraft
import com.threedollar.domain.interestarea.model.InterestAreaModel
import com.threedollar.domain.interestarea.model.InterestAreaPageModel

interface InterestAreaRepository {
    suspend fun getInterestAreas(cursor: String?, size: Int = PAGE_SIZE): Result<InterestAreaPageModel>

    suspend fun saveInterestArea(draft: InterestAreaDraft): Result<InterestAreaModel>

    suspend fun deleteInterestArea(interestAreaId: String): Result<Unit>

    companion object {
        const val PAGE_SIZE = 20
    }
}
