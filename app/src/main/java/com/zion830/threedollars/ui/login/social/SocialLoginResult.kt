package com.zion830.threedollars.ui.login.social

import com.zion830.threedollars.datasource.model.LoginType

internal sealed interface SocialLoginResult {
    data class TokenIssued(val loginType: LoginType, val token: String) : SocialLoginResult

    data object Cancelled : SocialLoginResult

    data object Failed : SocialLoginResult
}
