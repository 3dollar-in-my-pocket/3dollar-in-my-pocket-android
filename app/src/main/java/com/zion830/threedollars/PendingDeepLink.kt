package com.zion830.threedollars

import android.os.SystemClock

object PendingDeepLink {
    const val VALID_MILLIS = 60_000L

    private var link: String? = null
    private var openedAt: Long = 0L

    @Synchronized
    fun record(link: String, now: Long = SystemClock.elapsedRealtime()) {
        this.link = link
        this.openedAt = now
    }

    @Synchronized
    fun takeIfRecent(now: Long = SystemClock.elapsedRealtime()): String? {
        val recent = link
        val elapsed = now - openedAt
        clear()
        return recent?.takeIf { elapsed in 0..VALID_MILLIS }
    }

    @Synchronized
    fun clear() {
        link = null
        openedAt = 0L
    }
}
