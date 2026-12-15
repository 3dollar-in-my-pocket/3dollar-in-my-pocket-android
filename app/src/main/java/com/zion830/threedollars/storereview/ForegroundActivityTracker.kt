package com.zion830.threedollars.storereview

import android.app.Activity
import android.app.Application
import android.os.Bundle
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ForegroundActivityTracker @Inject constructor() : Application.ActivityLifecycleCallbacks {

    private var resumedActivityRef: WeakReference<Activity>? = null

    val resumedActivity: Activity?
        get() = resumedActivityRef?.get()?.takeUnless { it.isFinishing || it.isDestroyed }

    override fun onActivityResumed(activity: Activity) {
        resumedActivityRef = WeakReference(activity)
    }

    override fun onActivityPaused(activity: Activity) {
        if (resumedActivityRef?.get() === activity) resumedActivityRef = null
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityStarted(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit
}
