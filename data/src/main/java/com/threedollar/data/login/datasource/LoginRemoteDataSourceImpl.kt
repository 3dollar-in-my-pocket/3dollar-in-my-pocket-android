package com.threedollar.data.login.datasource

import com.threedollar.common.base.BaseResponse
import com.threedollar.network.api.ServerApi
import com.threedollar.network.data.user.UserWithDetailApiResponse
import com.threedollar.network.request.MarketingConsentRequest
import com.threedollar.network.request.PushInformationRequest
import com.threedollar.network.util.apiResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class LoginRemoteDataSourceImpl @Inject constructor(private val serverApi: ServerApi) : LoginRemoteDataSource {

    override fun putMarketingConsent(marketingConsent: String): Flow<BaseResponse<String>> = flow {
        emit(apiResult(serverApi.patchMarketingConsent(MarketingConsentRequest(marketingConsent))))
    }

    override fun putPushInformation(pushToken: String): Flow<BaseResponse<String>> = flow {
        emit(apiResult(serverApi.putPushInformation(PushInformationRequest(pushToken))))
    }

    override fun getUserInfo(): Flow<BaseResponse<UserWithDetailApiResponse>> = flow {
        emit(apiResult(serverApi.getUserInfo()))
    }
}