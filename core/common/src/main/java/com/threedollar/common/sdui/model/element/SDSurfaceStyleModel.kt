package com.threedollar.common.sdui.model.element

data class SDSurfaceStyleModel(
    val backgroundColor: String? = null,
    val border: Border? = null
) {
    data class Border(
        val color: String?,
        val width: Float?
    )
}
