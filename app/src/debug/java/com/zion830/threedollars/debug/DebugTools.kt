package com.zion830.threedollars.debug

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.threedollar.common.analytics.GALogMonitor

object DebugTools {
    lateinit var preferences: DebugPreferences
        private set
    lateinit var gaLogStore: GALogStore
        private set

    fun install(application: Application) {
        preferences = DebugPreferences(application)
        gaLogStore = GALogStore(isRecordingEnabled = { preferences.isGALogRecordingEnabled })
        GALogMonitor.listener = gaLogStore::record
        application.registerActivityLifecycleCallbacks(OverlayAttacher)
    }

    private object OverlayAttacher : Application.ActivityLifecycleCallbacks {
        override fun onActivityResumed(activity: Activity) {
            if (!activity.javaClass.name.startsWith(APP_PACKAGE) || activity !is ComponentActivity) return
            TapRecordingWindowCallback.install(activity, gaLogStore) { preferences.isGALogRecordingEnabled }
            DebugOverlay.attach(activity)
        }

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
        override fun onActivityStarted(activity: Activity) = Unit
        override fun onActivityPaused(activity: Activity) = Unit
        override fun onActivityStopped(activity: Activity) = Unit
        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
        override fun onActivityDestroyed(activity: Activity) = Unit
    }

    private const val APP_PACKAGE = "com.zion830.threedollars"
}
