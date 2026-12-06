package com.zion830.threedollars.ui.home.data

internal class HomeFocusBoundsFitGate {

    private var isFitPending = false

    fun armForNextListRequest() {
        isFitPending = true
    }

    fun onMapControlFilterToggled(isTurnedOn: Boolean) {
        isFitPending = isTurnedOn
    }

    fun consumeForListRequest(): Boolean {
        val shouldFit = isFitPending
        isFitPending = false
        return shouldFit
    }
}
