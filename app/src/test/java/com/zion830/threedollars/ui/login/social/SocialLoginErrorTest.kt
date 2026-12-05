package com.zion830.threedollars.ui.login.social

import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.CommonStatusCodes
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.zion830.threedollars.datasource.model.LoginType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SocialLoginErrorTest {

    @Test
    fun `TH1699_TC1_카카오톡에서_취소하면_웹로그인으로_넘기지_않고_조용히_끝낸다`() {
        val next = nextStepAfterKakaoTalkFailure(ClientError(ClientErrorCause.Cancelled))

        assertEquals(KakaoTalkFailureNext.STOP_SILENTLY, next)
    }

    @Test
    fun `TH1699_TC1_카카오톡_미로그인등_취소가아닌_실패면_카카오계정_웹로그인으로_넘긴다`() {
        val notSupported = nextStepAfterKakaoTalkFailure(ClientError(ClientErrorCause.NotSupported))
        val unknown = nextStepAfterKakaoTalkFailure(IllegalStateException("kakao talk login failed"))
        val noError = nextStepAfterKakaoTalkFailure(null)

        assertEquals(KakaoTalkFailureNext.FALLBACK_TO_KAKAO_ACCOUNT, notSupported)
        assertEquals(KakaoTalkFailureNext.FALLBACK_TO_KAKAO_ACCOUNT, unknown)
        assertEquals(KakaoTalkFailureNext.FALLBACK_TO_KAKAO_ACCOUNT, noError)
    }

    @Test
    fun `TH1699_TC1_카카오계정_웹로그인은_취소면_조용히_끝내고_그외_실패만_에러로_본다`() {
        val cancelled = resultAfterKakaoAccountFailure(ClientError(ClientErrorCause.Cancelled))
        val failed = resultAfterKakaoAccountFailure(IllegalStateException("network"))

        assertEquals(SocialLoginResult.Cancelled, cancelled)
        assertEquals(SocialLoginResult.Failed, failed)
    }

    @Test
    fun `TH1699_TC3_구글_계정선택_취소만_조용히_끝내고_네트워크오류는_실패로_본다`() {
        assertTrue(isGoogleSignInCancelled(GoogleSignInStatusCodes.SIGN_IN_CANCELLED))
        assertFalse(isGoogleSignInCancelled(CommonStatusCodes.NETWORK_ERROR))
        assertFalse(isGoogleSignInCancelled(GoogleSignInStatusCodes.SIGN_IN_FAILED))
    }

    @Test
    fun `TH1699_TC2_탈퇴시_서버_socialType을_우선하고_없을때만_저장된_로그인타입을_쓴다`() {
        assertEquals(LoginType.KAKAO, SocialSessionCleaner.resolveLoginType("KAKAO", savedLoginType = "GOOGLE"))
        assertEquals(LoginType.GOOGLE, SocialSessionCleaner.resolveLoginType(null, savedLoginType = "GOOGLE"))
        assertEquals(LoginType.GOOGLE, SocialSessionCleaner.resolveLoginType("", savedLoginType = "GOOGLE"))
    }
}
