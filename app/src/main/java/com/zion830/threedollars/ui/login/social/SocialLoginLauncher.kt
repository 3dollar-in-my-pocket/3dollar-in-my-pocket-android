package com.zion830.threedollars.ui.login.social

import android.accounts.Account
import android.app.Activity
import android.content.Context
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.zion830.threedollars.datasource.model.LoginType
import kotlinx.coroutines.launch

class SocialLoginLauncher(
    caller: ActivityResultCaller,
    private val lifecycleOwner: LifecycleOwner,
    private val contextProvider: () -> Context,
    private val onTokenIssued: (loginType: LoginType, token: String) -> Unit,
    private val onFailed: () -> Unit,
) {

    private val googleSignInLauncher =
        caller.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (val outcome = GoogleLogin.parseSignInResult(result.data)) {
                is GoogleSignInOutcome.SignedIn -> fetchGoogleToken(outcome.account, canAskConsent = true)
                GoogleSignInOutcome.Cancelled -> Unit
                GoogleSignInOutcome.Failed -> onFailed()
            }
        }

    private val googleConsentLauncher =
        caller.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) return@registerForActivityResult
            val account = GoogleLogin.lastSignedInAccount(contextProvider())
            if (account != null) fetchGoogleToken(account, canAskConsent = false) else onFailed()
        }

    fun login(loginType: LoginType) {
        if (loginType == LoginType.KAKAO) {
            KakaoLogin.login(contextProvider(), ::deliver)
        } else {
            loginWithGoogle()
        }
    }

    private fun loginWithGoogle() {
        val account = GoogleLogin.lastSignedInAccount(contextProvider())
        if (account != null) {
            fetchGoogleToken(account, canAskConsent = true)
        } else {
            googleSignInLauncher.launch(GoogleLogin.signInIntent())
        }
    }

    private fun fetchGoogleToken(account: Account, canAskConsent: Boolean) {
        val appContext = contextProvider().applicationContext
        lifecycleOwner.lifecycleScope.launch {
            when (val outcome = GoogleLogin.fetchAccessToken(appContext, account)) {
                is GoogleTokenOutcome.Issued -> deliver(SocialLoginResult.TokenIssued(LoginType.GOOGLE, outcome.token))
                is GoogleTokenOutcome.NeedsConsent ->
                    if (canAskConsent) googleConsentLauncher.launch(outcome.consentIntent) else onFailed()
                GoogleTokenOutcome.Failed -> onFailed()
            }
        }
    }

    private fun deliver(result: SocialLoginResult) {
        when (result) {
            is SocialLoginResult.TokenIssued -> onTokenIssued(result.loginType, result.token)
            SocialLoginResult.Cancelled -> Unit
            SocialLoginResult.Failed -> onFailed()
        }
    }
}
