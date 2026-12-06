package com.zion830.threedollars.ui.storeDetail.contributor.ui

import android.content.Context
import com.threedollar.common.serverdriven.model.SDLinkModel
import com.zion830.threedollars.openAppLink
import javax.inject.Inject

class StoreContributorActionHandler @Inject constructor() {
    private var context: Context? = null

    fun attach(context: Context) {
        this.context = context
    }

    fun detach() {
        context = null
    }

    fun onAction(action: SDLinkModel) {
        val currentContext = context ?: return
        currentContext.openAppLink(action.type, action.link)
    }
}
