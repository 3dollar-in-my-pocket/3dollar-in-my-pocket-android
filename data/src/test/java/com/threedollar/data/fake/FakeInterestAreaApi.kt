package com.threedollar.data.fake

import com.google.gson.Gson
import com.threedollar.common.base.BaseResponse
import com.threedollar.network.api.InterestAreaApi
import com.threedollar.network.data.interestarea.InterestAreaListResponse
import com.threedollar.network.data.interestarea.InterestAreaResponse
import com.threedollar.network.request.InterestAreaSaveRequest
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class FakeInterestAreaApi : InterestAreaApi {

    private var listResponse: Response<BaseResponse<InterestAreaListResponse>> =
        Response.success(BaseResponse(ok = true, data = InterestAreaListResponse()))
    private var saveResponse: Response<BaseResponse<InterestAreaResponse>> =
        Response.success(BaseResponse(ok = true, data = InterestAreaResponse()))

    val listRequests = mutableListOf<Pair<String?, Int>>()
    val saveRequests = mutableListOf<InterestAreaSaveRequest>()
    val deletedIds = mutableListOf<String>()

    fun givenListFixture(path: String) {
        val data = Gson().fromJson(read(path), InterestAreaListResponse::class.java)
        listResponse = Response.success(BaseResponse(ok = true, data = data))
    }

    fun givenSavedFixture(path: String) {
        val data = Gson().fromJson(read(path), InterestAreaResponse::class.java)
        saveResponse = Response.success(BaseResponse(ok = true, data = data))
    }

    fun givenSaveErrorFixture(code: Int, path: String) {
        saveResponse = Response.error(code, read(path).toResponseBody())
    }

    override suspend fun getInterestAreas(cursor: String?, size: Int): Response<BaseResponse<InterestAreaListResponse>> {
        listRequests += cursor to size
        return listResponse
    }

    override suspend fun saveInterestArea(request: InterestAreaSaveRequest): Response<BaseResponse<InterestAreaResponse>> {
        saveRequests += request
        return saveResponse
    }

    override suspend fun deleteInterestArea(interestAreaId: String): Response<BaseResponse<String>> {
        deletedIds += interestAreaId
        return Response.success(BaseResponse(ok = true, data = "OK"))
    }

    private fun read(path: String) = requireNotNull(javaClass.classLoader?.getResource(path)).readText()
}
