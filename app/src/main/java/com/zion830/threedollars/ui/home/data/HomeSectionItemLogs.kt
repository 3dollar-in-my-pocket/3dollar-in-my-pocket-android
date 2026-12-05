package com.zion830.threedollars.ui.home.data

import com.threedollar.common.analytics.SDClickLogger
import com.threedollar.common.analytics.SDLogSender
import com.threedollar.common.sdui.model.section.home.SDHomeSectionItemModel

/** 홈 바텀시트 모듈의 노출 로그. 어느 탭에 있든 서버가 준 `impressionLog` 를 그대로 보낸다. */
internal object HomeSectionItemLogs {
    fun sendImpression(item: SDHomeSectionItemModel) {
        when (item) {
            is SDHomeSectionItemModel.BasicCard -> item.card.impressionLog?.let { SDClickLogger.send(it) }
            is SDHomeSectionItemModel.EmptyCard -> item.card.impressionLog?.let { SDClickLogger.send(it) }
            is SDHomeSectionItemModel.AdMob -> SDLogSender.sendImpression(item.card.impressionLog)
            is SDHomeSectionItemModel.AdCard -> SDLogSender.sendImpression(item.card.impressionLog)
            is SDHomeSectionItemModel.Carousel -> SDLogSender.sendImpression(item.impressionLog)
            is SDHomeSectionItemModel.ContentCard -> SDLogSender.sendImpression(item.impressionLog)
        }
    }
}
