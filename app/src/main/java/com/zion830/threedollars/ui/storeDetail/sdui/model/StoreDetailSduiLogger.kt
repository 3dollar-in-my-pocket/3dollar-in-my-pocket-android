package com.zion830.threedollars.ui.storeDetail.sdui.model

import com.threedollar.common.analytics.ClickEvent
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.LogObjectId
import com.threedollar.common.analytics.LogObjectType
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.SDLogSender
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.sdui.model.element.SDLogModel
import javax.inject.Inject

interface StoreDetailSduiLogger {
    fun click(log: SDLogModel?)
    fun impression(log: SDLogModel?)
    fun pageView(log: SDLogModel?)
    fun reportStoreClick(reasonType: String)
}

class DefaultStoreDetailSduiLogger @Inject constructor() : StoreDetailSduiLogger {
    override fun click(log: SDLogModel?) = SDLogSender.sendClick(log)
    override fun impression(log: SDLogModel?) = SDLogSender.sendImpression(log)
    override fun pageView(log: SDLogModel?) = SDLogSender.sendPageView(log)
    override fun reportStoreClick(reasonType: String) = LogManager.sendEvent(
        ClickEvent(
            screen = ScreenName.REPORT_STORE,
            objectType = LogObjectType.BUTTON,
            objectId = LogObjectId.REPORT,
            additionalParams = mapOf(ParameterName.VALUE to reasonType),
        )
    )
}
