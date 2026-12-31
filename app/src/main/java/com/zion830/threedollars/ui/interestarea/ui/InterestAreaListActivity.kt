package com.zion830.threedollars.ui.interestarea.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import base.compose.AppTheme
import com.zion830.threedollars.core.ui.component.compose.components.FlowWithLifecycleEffect
import com.zion830.threedollars.ui.interestarea.model.InterestAreaAlertIntent
import com.zion830.threedollars.ui.interestarea.model.InterestAreaListEffect
import com.zion830.threedollars.ui.interestarea.model.InterestAreaListIntent
import com.zion830.threedollars.ui.interestarea.viewModel.InterestAreaAlertViewModel
import com.zion830.threedollars.ui.interestarea.viewModel.InterestAreaListViewModel
import com.zion830.threedollars.ui.login.ui.LoginActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InterestAreaListActivity : AppCompatActivity() {

    private val viewModel: InterestAreaListViewModel by viewModels()
    private val alertViewModel: InterestAreaAlertViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            AppTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                val alertState by alertViewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    viewModel.dispatch(InterestAreaListIntent.OnInit)
                    alertViewModel.dispatch(InterestAreaAlertIntent.LoadCategories)
                }
                FlowWithLifecycleEffect(viewModel.effect) { effect ->
                    when (effect) {
                        is InterestAreaListEffect.ShowError -> showInterestAreaError(effect.error)
                    }
                }
                InterestAreaListScreen(
                    state = state,
                    categories = alertState.categories,
                    onIntent = viewModel::dispatch,
                    onAreaClick = { alertViewModel.dispatch(InterestAreaAlertIntent.OpenForEdit(it)) },
                    onBack = ::finish,
                )
                InterestAreaAlertRoute(
                    viewModel = alertViewModel,
                    onRequestLogin = { startActivity(LoginActivity.getIntent(this)) },
                    onSaveFinished = { viewModel.dispatch(InterestAreaListIntent.OnSaveFinished(it)) },
                )
            }
        }
    }

    companion object {
        fun getIntent(context: Context): Intent = Intent(context, InterestAreaListActivity::class.java)
    }
}
