package com.threedollar.common.sdui.model.element

import com.threedollar.common.sdui.model.component.SDAdCardModel

data class SDActionEvent(
    val link: SDLink? = null,
    val customAction: SDCustomActionModel? = null,
    val clickLog: SDLogModel? = null,
    val externalUrl: String? = null,
)

fun SDAdCardModel.toActionEvent(): SDActionEvent = SDActionEvent(link = link, clickLog = clickLog)

fun SDButtonModel.toActionEvent(fallbackLog: SDLogModel? = null): SDActionEvent =
    SDActionEvent(link = link, customAction = customAction, clickLog = clickLog ?: fallbackLog)

fun SDActionBarModel.toActionEvent(): SDActionEvent? =
    button?.toActionEvent(fallbackLog = clickLog)
