package com.zion830.threedollars.ui.login.social

import android.content.Context
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient
import com.zion830.threedollars.datasource.model.LoginType

internal enum class KakaoTalkFailureNext { STOP_SILENTLY, FALLBACK_TO_KAKAO_ACCOUNT }

internal fun Throwable.isKakaoLoginCancelled(): Boolean = this is ClientError && reason == ClientErrorCause.Cancelled

internal fun nextStepAfterKakaoTalkFailure(error: Throwable?): KakaoTalkFailureNext =
    if (error?.isKakaoLoginCancelled() == true) KakaoTalkFailureNext.STOP_SILENTLY else KakaoTalkFailureNext.FALLBACK_TO_KAKAO_ACCOUNT

internal fun resultAfterKakaoAccountFailure(error: Throwable?): SocialLoginResult =
    if (error?.isKakaoLoginCancelled() == true) SocialLoginResult.Cancelled else SocialLoginResult.Failed

internal object KakaoLogin {

    fun login(context: Context, onResult: (SocialLoginResult) -> Unit) {
        val client = UserApiClient.instance
        if (!client.isKakaoTalkLoginAvailable(context)) {
            loginWithKakaoAccount(context, onResult)
            return
        }
        client.loginWithKakaoTalk(context) { token, error ->
            if (token != null) {
                verifyKakaoUser(token, onResult)
                return@loginWithKakaoTalk
            }
            when (nextStepAfterKakaoTalkFailure(error)) {
                KakaoTalkFailureNext.STOP_SILENTLY -> onResult(SocialLoginResult.Cancelled)
                KakaoTalkFailureNext.FALLBACK_TO_KAKAO_ACCOUNT -> loginWithKakaoAccount(context, onResult)
            }
        }
    }

    private fun loginWithKakaoAccount(context: Context, onResult: (SocialLoginResult) -> Unit) {
        UserApiClient.instance.loginWithKakaoAccount(context) { token, error ->
            if (token != null) verifyKakaoUser(token, onResult) else onResult(resultAfterKakaoAccountFailure(error))
        }
    }

    private fun verifyKakaoUser(token: OAuthToken, onResult: (SocialLoginResult) -> Unit) {
        UserApiClient.instance.me { user, _ ->
            val result = if (user != null) {
                SocialLoginResult.TokenIssued(LoginType.KAKAO, token.accessToken)
            } else {
                SocialLoginResult.Failed
            }
            onResult(result)
        }
    }
}
