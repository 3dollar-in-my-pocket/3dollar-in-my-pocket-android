package com.zion830.threedollars.ui.home.data

internal class HomeFocusBoundsFitGate {

    private var isFitPending = false

    fun onMapControlFilterToggled(isTurnedOn: Boolean) {
        isFitPending = isTurnedOn
    }

    fun cancel() {
        isFitPending = false
    }

    fun consumeForListRefresh(): Boolean {
        val shouldFit = isFitPending
        isFitPending = false
        return shouldFit
    }
}
