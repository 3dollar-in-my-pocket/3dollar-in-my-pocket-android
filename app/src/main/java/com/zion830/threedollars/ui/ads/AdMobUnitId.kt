package com.zion830.threedollars.ui.ads

object AdMobUnitId {

    fun resolve(serverUnitId: String?, fallbackUnitId: String, isDebug: Boolean): String {
        if (isDebug) return fallbackUnitId
        return serverUnitId?.takeIf { it.isNotBlank() } ?: fallbackUnitId
    }

    fun retryUnitId(failedUnitId: String?, fallbackUnitId: String): String? =
        fallbackUnitId.takeIf { failedUnitId != it }
}
