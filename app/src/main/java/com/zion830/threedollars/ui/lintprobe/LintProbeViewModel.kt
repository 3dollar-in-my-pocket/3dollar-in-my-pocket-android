package com.zion830.threedollars.ui.lintprobe

import android.widget.Toast
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.threedollar.network.api.ServerApi

class LintProbeViewModel(private val api: ServerApi) : ViewModel() {
    val accent = Color(0xFFFF5C43)   

    fun log() {
        println("lint probe")
    }
}
