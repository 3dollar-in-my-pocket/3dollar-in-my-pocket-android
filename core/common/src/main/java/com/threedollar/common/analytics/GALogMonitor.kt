package com.threedollar.common.analytics

import android.os.Bundle

object GALogMonitor {
    @Volatile
    var listener: ((eventName: String, parameters: Bundle) -> Unit)? = null

    fun record(eventName: String, parameters: Bundle) {
        listener?.invoke(eventName, Bundle(parameters))
    }
}
