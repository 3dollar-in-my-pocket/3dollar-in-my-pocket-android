package com.threedollar.common.sdui.model.element

data class SDButtonModel(
    val text: SDTextModel? = null,
    val image: SDImageModel? = null,
    val imageAlignment: SDImageAlignment? = null,
    val link: SDLink? = null,
    val customAction: SDCustomActionModel? = null,
    val clickLog: SDLogModel? = null,
    val style: SDSurfaceStyleModel? = null
)

data class SDActionBarModel(
    val button: SDButtonModel?,
    val clickLog: SDLogModel? = null
)

data class SDToggleActionModel(
    val selected: SDButtonModel?,
    val unselected: SDButtonModel?,
    val isSelected: Boolean?
) {
    val current: SDButtonModel?
        get() = if (isSelected == true) selected else unselected
}

data class SDRatingChipModel(
    val images: List<SDImageModel>?,
    val style: SDSurfaceStyleModel? = null
)
