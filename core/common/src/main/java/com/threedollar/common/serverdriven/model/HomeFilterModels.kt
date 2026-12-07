package com.threedollar.common.serverdriven.model

import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetTabsModel

enum class HomeScreenSectionType {
    HOME_FILTER,
    HOME_MAP_CONTROL,
    HOME_BOTTOM_SHEET_TAB,
    UNKNOWN;

    companion object {
        fun fromRaw(raw: String?): HomeScreenSectionType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UNKNOWN
    }
}

enum class HomeFilterBarType {
    CATEGORY_BAR,
    RADIO_BAR,
    ACTION_BAR,
    UNKNOWN;

    companion object {
        fun fromRaw(raw: String?): HomeFilterBarType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UNKNOWN
    }
}

enum class HomeMapControlType {
    FILTER,
    ACTION,
    UNKNOWN;

    companion object {
        fun fromRaw(raw: String?): HomeMapControlType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UNKNOWN
    }
}

enum class FilterOpenStatuses {
    OPEN,
    CLOSED,
    UNKNOWN;

    companion object {
        fun fromRaw(raw: String?): FilterOpenStatuses =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UNKNOWN
    }
}

data class HomeFilterScreenModel(
    val sections: List<HomeScreenSection> = emptyList(),
    val configuration: HomeFilterConfiguration? = null,
    val viewLog: SDViewLogModel? = null,
)

data class HomeFilterConfiguration(
    val initialMapZoomLevel: Double? = null,
)

sealed interface HomeScreenSection {
    val type: HomeScreenSectionType

    data class HomeFilterSectionModel(
        override val type: HomeScreenSectionType,
        val bars: List<HomeFilterBar> = emptyList(),
    ) : HomeScreenSection

    data class HomeMapControlSectionModel(
        override val type: HomeScreenSectionType,
        val controls: List<HomeMapControl> = emptyList(),
    ) : HomeScreenSection

    data class HomeBottomSheetTabSectionModel(
        override val type: HomeScreenSectionType,
        val tabs: SDHomeBottomSheetTabsModel,
    ) : HomeScreenSection

    data class Unknown(
        override val type: HomeScreenSectionType,
    ) : HomeScreenSection
}

sealed interface HomeMapControl {
    val type: HomeMapControlType

    data class Filter(
        override val type: HomeMapControlType,
        val paramKey: String,
        val options: List<HomeMapControlFilterOption> = emptyList(),
    ) : HomeMapControl

    data class Action(
        override val type: HomeMapControlType,
        val button: HomeMapControlButton,
    ) : HomeMapControl
}

data class HomeMapControlFilterOption(
    val paramValue: Boolean,
    val button: HomeMapControlButton,
)

data class HomeMapControlButton(
    val image: SDImageModel,
    val style: SDSurfaceStyleModel? = null,
    val customAction: SDCustomActionModel? = null,
    val clickLog: SDClickLogModel? = null,
)

sealed interface HomeFilterBar {
    val type: HomeFilterBarType

    data class CategoryBar(
        override val type: HomeFilterBarType,
        val categoriesFilter: SDChipModel,
        val categoriesFilterClickLog: SDClickLogModel?,
        val currentCategoryFilter: HomeFilterCurrentCategory? = null,
    ) : HomeFilterBar

    data class RadioBar(
        override val type: HomeFilterBarType,
        val paramKey: String,
        val options: List<HomeFilterRadioOption> = emptyList(),
    ) : HomeFilterBar

    data class ActionBar(
        override val type: HomeFilterBarType,
        val button: SDButtonModel,
        val clickLog: SDClickLogModel?,
    ) : HomeFilterBar

    data class Unknown(
        override val type: HomeFilterBarType,
    ) : HomeFilterBar
}

data class HomeFilterCurrentCategory(
    val fontColor: String?,
    val style: SDSurfaceStyleModel?,
    val clickLog: SDClickLogModel?,
    val fontSize: Double? = null,
    val fontWeight: Int? = null,
)

data class HomeFilterRadioOption(
    val chip: SDChipModel,
    val paramValue: String?,
    val clickLog: SDClickLogModel?,
)
