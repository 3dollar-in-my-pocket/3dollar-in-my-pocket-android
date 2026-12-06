package com.zion830.threedollars.initializer

import android.content.Context
import androidx.startup.Initializer

class AppRootInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        return Unit
    }

    override fun dependencies(): List<Class<out Initializer<*>?>?> = listOf(
        ABCenterInitializer::class.java
    )
}
