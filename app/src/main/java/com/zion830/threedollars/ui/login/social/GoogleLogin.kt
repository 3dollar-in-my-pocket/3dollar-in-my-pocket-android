package com.zion830.threedollars.ui.login.social

import android.accounts.Account
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.GoogleAuthException
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import com.zion830.threedollars.GlobalApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

internal sealed interface GoogleSignInOutcome {
    data class SignedIn(val account: Account) : GoogleSignInOutcome

    data object Cancelled : GoogleSignInOutcome

    data object Failed : GoogleSignInOutcome
}

internal sealed interface GoogleTokenOutcome {
    data class Issued(val token: String) : GoogleTokenOutcome

    data class NeedsConsent(val consentIntent: Intent) : GoogleTokenOutcome

    data object Failed : GoogleTokenOutcome
}

internal fun isGoogleSignInCancelled(statusCode: Int): Boolean = statusCode == GoogleSignInStatusCodes.SIGN_IN_CANCELLED

internal object GoogleLogin {

    private const val LEGACY_ACCESS_TOKEN_SCOPE = "oauth2:https://www.googleapis.com/auth/plus.me"

    private const val TAG = "GoogleLogin"

    fun signInIntent(): Intent = GlobalApplication.googleClient.signInIntent

    fun lastSignedInAccount(context: Context): Account? =
        GoogleSignIn.getLastSignedInAccount(context)?.takeIf { it.idToken != null }?.account

    fun parseSignInResult(data: Intent?): GoogleSignInOutcome {
        if (data == null) return GoogleSignInOutcome.Cancelled
        return try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException::class.java)?.account
            if (account != null) GoogleSignInOutcome.SignedIn(account) else GoogleSignInOutcome.Failed
        } catch (e: ApiException) {
            if (isGoogleSignInCancelled(e.statusCode)) GoogleSignInOutcome.Cancelled else GoogleSignInOutcome.Failed
        }
    }

    suspend fun fetchAccessToken(context: Context, account: Account): GoogleTokenOutcome = withContext(Dispatchers.IO) {
        try {
            GoogleTokenOutcome.Issued(GoogleAuthUtil.getToken(context, account, LEGACY_ACCESS_TOKEN_SCOPE))
        } catch (e: UserRecoverableAuthException) {
            e.intent?.let { GoogleTokenOutcome.NeedsConsent(it) } ?: GoogleTokenOutcome.Failed
        } catch (e: GoogleAuthException) {
            tokenFailed(e)
        } catch (e: IOException) {
            tokenFailed(e)
        } catch (e: IllegalArgumentException) {
            tokenFailed(e)
        } catch (e: IllegalStateException) {
            tokenFailed(e)
        } catch (e: SecurityException) {
            tokenFailed(e)
        }
    }

    private fun tokenFailed(cause: Exception): GoogleTokenOutcome {
        Log.w(TAG, "google access token fetch failed", cause)
        return GoogleTokenOutcome.Failed
    }
}
