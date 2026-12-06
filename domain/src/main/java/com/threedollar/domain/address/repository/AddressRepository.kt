package com.threedollar.domain.address.repository

import com.threedollar.domain.address.model.AddressPlacePageModel

interface AddressRepository {
    suspend fun getAddressByLocation(latitude: Double, longitude: Double): Result<String?>

    suspend fun searchByKeyword(
        query: String,
        cursor: String?,
        size: Int = DEFAULT_SEARCH_PAGE_SIZE,
    ): Result<AddressPlacePageModel>

    companion object {
        const val DEFAULT_SEARCH_PAGE_SIZE = 15
    }
}
