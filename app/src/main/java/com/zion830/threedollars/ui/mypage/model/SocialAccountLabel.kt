package com.zion830.threedollars.ui.mypage.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.zion830.threedollars.datasource.model.LoginType
import com.threedollar.common.R as CommonR
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

data class SocialAccountLabel(
    @DrawableRes val iconRes: Int,
    @StringRes val textRes: Int,
) {
    companion object {
        fun of(socialType: String?): SocialAccountLabel? = when (LoginType.of(socialType)) {
            LoginType.KAKAO -> SocialAccountLabel(DesignSystemR.drawable.ic_logo_kakao, CommonR.string.kakao_user)
            LoginType.GOOGLE -> SocialAccountLabel(DesignSystemR.drawable.ic_logo_google, CommonR.string.google_user)
            LoginType.APPLE -> SocialAccountLabel(DesignSystemR.drawable.ic_apple, CommonR.string.apple_user)
            LoginType.NONE -> null
        }
    }
}
