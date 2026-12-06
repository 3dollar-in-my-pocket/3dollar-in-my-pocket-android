package com.zion830.threedollars.ui.login.social

import com.kakao.sdk.user.UserApiClient
import com.zion830.threedollars.GlobalApplication
import com.zion830.threedollars.datasource.model.LoginType
import com.zion830.threedollars.utils.LegacySharedPrefUtils

object SocialSessionCleaner {

    fun clearAfterLogout() {
        signOutGoogle()
        signOutKakao()
        LegacySharedPrefUtils.clearUserInfo()
    }

    fun clearAfterAccountDeleted(serverSocialType: String?) {
        disconnect(resolveLoginType(serverSocialType))
        LegacySharedPrefUtils.clearUserInfo()
    }

    internal fun resolveLoginType(serverSocialType: String?, savedLoginType: String? = LegacySharedPrefUtils.getLoginType()): LoginType =
        LoginType.of(serverSocialType).takeIf { it != LoginType.NONE } ?: LoginType.of(savedLoginType)

    private fun disconnect(loginType: LoginType) {
        when (loginType) {
            LoginType.KAKAO -> {
                UserApiClient.instance.unlink { }
                signOutGoogle()
            }
            LoginType.GOOGLE -> {
                GlobalApplication.googleClient.revokeAccess()
                signOutKakao()
            }
            LoginType.APPLE, LoginType.NONE -> {
                signOutGoogle()
                signOutKakao()
            }
        }
    }

    private fun signOutGoogle() {
        GlobalApplication.googleClient.signOut()
    }

    private fun signOutKakao() {
        UserApiClient.instance.logout { }
    }
}
