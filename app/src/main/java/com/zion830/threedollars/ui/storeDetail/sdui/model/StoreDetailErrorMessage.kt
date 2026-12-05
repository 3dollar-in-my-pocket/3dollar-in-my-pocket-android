package com.zion830.threedollars.ui.storeDetail.sdui.model

import com.threedollar.domain.store.model.StoreNotExistsException
import com.threedollar.network.result.ApiException

object StoreDetailErrorMessage {
    fun from(throwable: Throwable?): String? = when (throwable) {
        is ApiException -> throwable.message
        is StoreNotExistsException -> throwable.message
        else -> null
    }?.takeIf { it.isNotBlank() }
}
