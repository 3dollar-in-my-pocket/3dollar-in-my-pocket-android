package com.zion830.threedollars.ui.popup

class SplashPopupGate {

    private var hasShown = false

    fun consume(hasPopups: Boolean, isHiddenToday: Boolean): Boolean {
        if (hasShown || !hasPopups || isHiddenToday) return false
        hasShown = true
        return true
    }
}
