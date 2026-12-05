package com.zion830.threedollars.ui.login.social

import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.CommonStatusCodes
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SocialLoginErrorTest {

    @Test
    fun `TH1699_TC1_카카오_사용자취소면_취소로_판정해_웹로그인으로_넘기지_않는다`() {
        val cancelled = ClientError(ClientErrorCause.Cancelled)

        assertTrue(cancelled.isKakaoLoginCancelled())
    }

    @Test
    fun `TH1699_TC1_카카오톡_미로그인등_취소가아닌_실패면_계정로그인으로_넘긴다`() {
        val notSupported = ClientError(ClientErrorCause.NotSupported)
        val unknown = IllegalStateException("kakao talk login failed")

        assertFalse(notSupported.isKakaoLoginCancelled())
        assertFalse(unknown.isKakaoLoginCancelled())
    }

    @Test
    fun `TH1699_TC3_구글_계정선택_취소만_조용히_끝내고_네트워크오류는_실패로_본다`() {
        assertTrue(isGoogleSignInCancelled(GoogleSignInStatusCodes.SIGN_IN_CANCELLED))
        assertFalse(isGoogleSignInCancelled(CommonStatusCodes.NETWORK_ERROR))
        assertFalse(isGoogleSignInCancelled(GoogleSignInStatusCodes.SIGN_IN_FAILED))
    }
}
