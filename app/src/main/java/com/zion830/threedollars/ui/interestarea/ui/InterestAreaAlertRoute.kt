package com.zion830.threedollars.ui.interestarea.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.threedollar.network.result.ApiException
import com.zion830.threedollars.GlobalApplication
import com.zion830.threedollars.core.ui.component.compose.components.FlowWithLifecycleEffect
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertEffect
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertIntent
import com.zion830.threedollars.ui.interestarea.model.InterestAreaSaveOutcome
import com.zion830.threedollars.ui.interestarea.viewModel.InterestAreaAlertViewModel
import com.zion830.threedollars.utils.LegacySharedPrefUtils
import com.zion830.threedollars.utils.goToPermissionSetting
import com.zion830.threedollars.utils.showToast
import com.threedollar.common.R as CommonR

@Composable
internal fun InterestAreaAlertRoute(
    viewModel: InterestAreaAlertViewModel,
    onRequestLogin: () -> Unit,
    onSaveFinished: (InterestAreaSaveOutcome) -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleResumeEffect(viewModel) {
        viewModel.dispatch(context.interestAreaDeviceState())
        onPauseOrDispose { }
    }
    FlowWithLifecycleEffect(viewModel.effect) { effect ->
        when (effect) {
            is InterestAreaAlertEffect.ShowError -> context.showInterestAreaError(effect.error)
            InterestAreaAlertEffect.RequestLogin -> onRequestLogin()
            InterestAreaAlertEffect.OpenNotificationSetting -> context.openNotificationSetting()
            is InterestAreaAlertEffect.Finished -> {
                onSaveFinished(effect.outcome)
                context.showSaveResult(effect.outcome)
            }
        }
    }
    InterestAreaAlertSheet(state = state, onIntent = viewModel::dispatch)
}

internal fun Context.interestAreaDeviceState(): InterestAreaAlertIntent.OnDeviceStateChanged =
    InterestAreaAlertIntent.OnDeviceStateChanged(
        isLoggedIn = GlobalApplication.isLoggedIn && !LegacySharedPrefUtils.getAccessToken().isNullOrBlank(),
        isNotificationEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled(),
    )

internal fun Context.showInterestAreaError(error: Throwable) {
    val message = (error as? ApiException)?.message
    if (message.isNullOrBlank()) showToast(CommonR.string.store_detail_error_default) else showToast(message)
}

private fun Context.showSaveResult(outcome: InterestAreaSaveOutcome) {
    val error = when (outcome) {
        is InterestAreaSaveOutcome.Saved -> outcome.removalError
        is InterestAreaSaveOutcome.Failed -> outcome.error
    }
    if (error == null) showToast(CommonR.string.interest_area_alert_saved) else showInterestAreaError(error)
}

private fun Context.openNotificationSetting() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
        goToPermissionSetting()
        return
    }
    try {
        startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
    } catch (_: ActivityNotFoundException) {
        goToPermissionSetting()
    }
}
