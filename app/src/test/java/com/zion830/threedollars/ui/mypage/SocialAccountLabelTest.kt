package com.zion830.threedollars.ui.mypage

import com.zion830.threedollars.ui.mypage.model.SocialAccountLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import com.threedollar.common.R as CommonR
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

class SocialAccountLabelTest {

    @Test
    fun `TH1699_TC4_APPLE_회원은_애플_계정_회원으로_표시한다`() {
        val label = SocialAccountLabel.of("APPLE")

        assertEquals(SocialAccountLabel(DesignSystemR.drawable.ic_apple, CommonR.string.apple_user), label)
    }

    @Test
    fun `TH1699_TC4_KAKAO와_GOOGLE은_각자의_회원으로_표시한다`() {
        val kakao = SocialAccountLabel.of("KAKAO")
        val google = SocialAccountLabel.of("GOOGLE")

        assertEquals(SocialAccountLabel(DesignSystemR.drawable.ic_logo_kakao, CommonR.string.kakao_user), kakao)
        assertEquals(SocialAccountLabel(DesignSystemR.drawable.ic_logo_google, CommonR.string.google_user), google)
    }

    @Test
    fun `TH1699_TC4_모르는_socialType이면_구글로_단정하지_않고_표시하지_않는다`() {
        assertNull(SocialAccountLabel.of("NAVER"))
        assertNull(SocialAccountLabel.of(null))
    }
}
