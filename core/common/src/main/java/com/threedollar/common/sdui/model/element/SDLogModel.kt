package com.threedollar.common.sdui.model.element

data class SDLogModel(
    val eventType: String? = null,
    val screenName: String? = null,
    val objectType: String? = null,
    val objectId: String? = null,
    val extraParameters: Map<String, Any?>? = null
)
