package com.zion830.threedollars.ui.login.ui

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.firebase.messaging.FirebaseMessaging
import com.threedollar.common.base.BaseActivity
import com.zion830.threedollars.MainActivity
import com.zion830.threedollars.databinding.ActivityLoginBinding
import com.zion830.threedollars.datasource.model.LoginType
import com.zion830.threedollars.ui.login.model.LoginResultModel
import com.zion830.threedollars.ui.login.social.SocialLoginLauncher
import com.zion830.threedollars.ui.login.viewModel.LoginViewModel
import com.zion830.threedollars.utils.LegacySharedPrefUtils
import com.zion830.threedollars.utils.showToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import zion830.com.common.base.onSingleClick
import com.threedollar.common.R as CommonR

@AndroidEntryPoint
class LoginActivity : BaseActivity<ActivityLoginBinding, LoginViewModel>({ ActivityLoginBinding.inflate(it) }) {

    override val viewModel: LoginViewModel by viewModels()
    private val inputNameLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            startMainAndFinish()
        }
    }
    private val socialLoginLauncher = SocialLoginLauncher(
        caller = this,
        lifecycleOwner = this,
        contextProvider = { this },
        onTokenIssued = { loginType, token -> viewModel.tryLogin(loginType, token) },
        onFailed = { showToast(CommonR.string.login_failed) },
    )
    private val signUpLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            startMainAndFinish()
        }
    }

    override fun initView() {
        setDarkSystemBars()
        if (intent.getBooleanExtra(SESSION_EXPIRED, false)) {
            showToast(CommonR.string.session_expired)
        }
        collectFlows()
        binding.btnLoginKakao.onSingleClick {
            viewModel.sendClickKakaoLogin()
            LegacySharedPrefUtils.saveLoginType(LoginType.KAKAO)
            socialLoginLauncher.login(LoginType.KAKAO)
        }
        binding.btnLoginGoogle.onSingleClick {
            viewModel.sendClickGoogleLogin()
            LegacySharedPrefUtils.saveLoginType(LoginType.GOOGLE)
            socialLoginLauncher.login(LoginType.GOOGLE)
        }
    }

    private fun collectFlows() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                launch {
                    viewModel.loginResult.collect {
                        when (it) {
                            is LoginResultModel.Success -> {
                                LegacySharedPrefUtils.saveUserId(it.userId)
                                LegacySharedPrefUtils.saveAccessToken(it.token)
                                FirebaseMessaging.getInstance().token.addOnCompleteListener { firebaseToken ->
                                    if (firebaseToken.isSuccessful) {
                                        viewModel.putPushInformation(pushToken = firebaseToken.result)
                                    }
                                }
                                startMainAndFinish()
                            }

                            is LoginResultModel.Maintanance -> {
                                showToast(CommonR.string.server_500)
                            }

                            is LoginResultModel.Error -> {
                                showToast(CommonR.string.connection_failed)
                            }

                            is LoginResultModel.RequireSignUp -> {
                                signUpLauncher.launch(
                                    SignUpActivityV2.getIntent(
                                        context = this@LoginActivity,
                                        loginType = it.loginType,
                                        token = it.token
                                    )
                                )
                            }
                        }
                    }
                }
                launch {
                    viewModel.isNameUpdated.collect {
                        if (it) {
                            startMainAndFinish()
                        }
                    }
                }
            }
        }
    }

    private fun startMainAndFinish() {
        startActivity(MainActivity.getIntent(this, resumeLink = intent.getStringExtra(PENDING_LINK)))
        finish()
    }

    companion object {
        private const val SESSION_EXPIRED = "sessionExpired"
        private const val PENDING_LINK = "pendingLink"

        fun getIntent(context: Context, pendingLink: String? = null) = Intent(context, LoginActivity::class.java).apply {
            if (!pendingLink.isNullOrBlank()) putExtra(PENDING_LINK, pendingLink)
        }

        fun getSessionExpiredIntent(context: Context, pendingLink: String? = null) =
            getIntent(context, pendingLink).apply {
                putExtra(SESSION_EXPIRED, true)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
    }
}
