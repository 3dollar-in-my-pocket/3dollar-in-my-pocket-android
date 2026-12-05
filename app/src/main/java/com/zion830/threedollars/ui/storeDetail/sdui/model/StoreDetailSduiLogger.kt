package com.zion830.threedollars.ui.storeDetail.sdui.model

import com.threedollar.common.analytics.SDLogSender
import com.threedollar.common.sdui.model.element.SDLogModel
import javax.inject.Inject

interface StoreDetailSduiLogger {
    fun click(log: SDLogModel?)
    fun impression(log: SDLogModel?)
    fun pageView(log: SDLogModel?)
}

class DefaultStoreDetailSduiLogger @Inject constructor() : StoreDetailSduiLogger {
    override fun click(log: SDLogModel?) = SDLogSender.sendClick(log)
    override fun impression(log: SDLogModel?) = SDLogSender.sendImpression(log)
    override fun pageView(log: SDLogModel?) = SDLogSender.sendPageView(log)
}
