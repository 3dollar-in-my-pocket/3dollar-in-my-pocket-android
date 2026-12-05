package com.zion830.threedollars.ui.login.social

import com.kakao.sdk.user.UserApiClient
import com.zion830.threedollars.GlobalApplication
import com.zion830.threedollars.datasource.model.LoginType

object SocialSessionCleaner {

    fun signOutAll() {
        signOutGoogle()
        signOutKakao()
    }

    fun disconnect(loginType: LoginType) {
        when (loginType) {
            LoginType.KAKAO -> {
                UserApiClient.instance.unlink { }
                signOutGoogle()
            }
            LoginType.GOOGLE -> {
                GlobalApplication.googleClient.revokeAccess()
                signOutKakao()
            }
            LoginType.APPLE, LoginType.NONE -> signOutAll()
        }
    }

    private fun signOutGoogle() {
        GlobalApplication.googleClient.signOut()
    }

    private fun signOutKakao() {
        UserApiClient.instance.logout { }
    }
}
