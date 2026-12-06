package com.zion830.threedollars.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.messaging.FirebaseMessaging
import com.zion830.threedollars.databinding.DialogBottomLoginRequestBinding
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
class LoginRequestDialog : BottomSheetDialogFragment() {
    private lateinit var binding: DialogBottomLoginRequestBinding
    private val viewModel: LoginViewModel by viewModels()
    private var callBack: (Boolean) -> Unit = {}
    private val socialLoginLauncher = SocialLoginLauncher(
        caller = this,
        lifecycleOwner = this,
        contextProvider = { requireContext() },
        onTokenIssued = { loginType, token -> viewModel.tryLogin(loginType, token) },
        onFailed = { showToast(CommonR.string.login_failed) },
    )
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DialogBottomLoginRequestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (view.parent as View).setBackgroundColor(resources.getColor(android.R.color.transparent))
        collectFlows()
        binding.btnLoginKakao.onSingleClick {
            LegacySharedPrefUtils.saveLoginType(LoginType.KAKAO)
            socialLoginLauncher.login(LoginType.KAKAO)
        }
        binding.btnLoginGoogle.onSingleClick {
            LegacySharedPrefUtils.saveLoginType(LoginType.GOOGLE)
            socialLoginLauncher.login(LoginType.GOOGLE)
        }
        binding.closeImage.onSingleClick {
            dismiss()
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
                                callBack.invoke(true)
                                dismiss()
                            }

                            is LoginResultModel.Maintanance -> {
                                showToast(CommonR.string.server_500)
                            }

                            is LoginResultModel.Error -> {
                                showToast(CommonR.string.connection_failed)
                            }

                            is LoginResultModel.RequireSignUp -> {
                                callBack.invoke(false)
                                dismiss()
                            }
                        }
                    }
                }
                launch {
                    viewModel.isNameUpdated.collect {
                        if (it) {
                            callBack.invoke(true)
                            dismiss()
                        }
                    }
                }
            }
        }
    }

    fun setLoginCallBack(callBack: (Boolean) -> Unit): LoginRequestDialog {
        this.callBack = callBack
        return this
    }
}
