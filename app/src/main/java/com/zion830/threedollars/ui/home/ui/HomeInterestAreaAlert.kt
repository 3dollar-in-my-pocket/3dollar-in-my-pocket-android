package com.zion830.threedollars.ui.home.ui

import androidx.compose.runtime.Composable
import androidx.fragment.app.Fragment
import com.zion830.threedollars.MainActivity
import com.zion830.threedollars.ui.dialog.LoginRequestDialog
import com.zion830.threedollars.ui.home.data.HomeActionCardEvent
import com.zion830.threedollars.ui.home.viewModel.HomeViewModel
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertIntent
import com.zion830.threedollars.ui.interestarea.model.InterestAreaSaveOutcome
import com.zion830.threedollars.ui.interestarea.ui.InterestAreaAlertRoute
import com.zion830.threedollars.ui.interestarea.ui.interestAreaDeviceState
import com.zion830.threedollars.ui.interestarea.viewModel.InterestAreaAlertViewModel
import com.zion830.threedollars.ui.login.ui.LoginActivity

internal class HomeInterestAreaAlert(
    private val fragment: Fragment,
    private val homeViewModel: HomeViewModel,
    private val alertViewModel: InterestAreaAlertViewModel,
) {
    @Composable
    fun Content() {
        InterestAreaAlertRoute(
            viewModel = alertViewModel,
            onRequestLogin = ::requestLogin,
            onSaveFinished = { outcome ->
                if (outcome is InterestAreaSaveOutcome.Saved) homeViewModel.removeInterestAreaAlertCard()
            },
        )
    }

    fun handle(event: HomeActionCardEvent) {
        when (event) {
            is HomeActionCardEvent.OpenInterestAreaAlert -> {
                alertViewModel.dispatch(fragment.requireContext().interestAreaDeviceState())
                alertViewModel.dispatch(InterestAreaAlertIntent.OpenForRegister(event.location))
            }
            HomeActionCardEvent.OpenStoreCreate -> (fragment.activity as? MainActivity)?.openStoreCreateKeepingTab()
        }
    }

    private fun requestLogin() {
        LoginRequestDialog()
            .setLoginCallBack { isLoggedIn -> onLoginFinished(isLoggedIn) }
            .show(fragment.childFragmentManager, LoginRequestDialog::class.java.name)
    }

    private fun onLoginFinished(isLoggedIn: Boolean) {
        val context = fragment.context ?: return
        if (!isLoggedIn) {
            fragment.startActivity(LoginActivity.getIntent(context))
            return
        }
        alertViewModel.dispatch(context.interestAreaDeviceState())
        homeViewModel.refreshHomeListSectionAfterStoreUpdate()
    }
}
