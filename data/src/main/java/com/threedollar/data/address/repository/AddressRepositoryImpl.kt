package com.threedollar.data.address.repository

import com.threedollar.data.address.asAddressOrNull
import com.threedollar.data.address.asModel
import com.threedollar.domain.address.model.AddressPlacePageModel
import com.threedollar.domain.address.repository.AddressRepository
import com.threedollar.network.api.AddressApi
import com.threedollar.network.util.runApi
import javax.inject.Inject

class AddressRepositoryImpl @Inject constructor(
    private val addressApi: AddressApi,
) : AddressRepository {

    override suspend fun getAddressByLocation(latitude: Double, longitude: Double): Result<String?> = runApi {
        addressApi.getAddressByLocation(latitude = latitude, longitude = longitude)
    }.map { it.asAddressOrNull() }

    override suspend fun searchByKeyword(
        query: String,
        cursor: String?,
        size: Int,
    ): Result<AddressPlacePageModel> = runApi {
        addressApi.searchByKeyword(query = query, cursor = cursor, size = size)
    }.map { it.asModel() }
}
