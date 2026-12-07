package com.zion830.threedollars.ui.home.data

import com.threedollar.common.serverdriven.model.HomeMapControl
import com.threedollar.common.serverdriven.model.HomeMapControlButton
import com.threedollar.common.serverdriven.model.HomeMapControlFilterOption
import com.threedollar.common.serverdriven.model.HomeScreenSection
import com.threedollar.common.serverdriven.model.SDClickLogValue
import com.threedollar.common.serverdriven.model.SDCustomActionModel

sealed interface HomeMapControlItem {

    data class ServerDriven(
        val control: HomeMapControl,
        val button: HomeMapControlButton,
    ) : HomeMapControlItem

    data object FallbackCurrentLocation : HomeMapControlItem
}

internal object HomeMapControlResolver {

    private const val MOVE_TO_CURRENT_LOCATION_ACTION = "HOME_MAP_CONTROL_SECTION_MOVE_TO_CURRENT_LOCATION"
    private const val ZOOM_LEVEL_PARAM_KEY = "MAP_ZOOM_LEVEL"

    fun controls(sections: List<HomeScreenSection>): List<HomeMapControl> =
        sections.filterIsInstance<HomeScreenSection.HomeMapControlSectionModel>()
            .firstOrNull()
            ?.controls
            .orEmpty()

    fun items(
        controls: List<HomeMapControl>,
        filterValues: Map<String, Boolean>,
    ): List<HomeMapControlItem> {
        val items = controls.mapNotNull { control ->
            when (control) {
                is HomeMapControl.Action -> HomeMapControlItem.ServerDriven(control, control.button)
                is HomeMapControl.Filter -> displayedOption(control, filterValues)
                    ?.let { HomeMapControlItem.ServerDriven(control, it.button) }
            }
        }
        return items.ifEmpty { listOf(HomeMapControlItem.FallbackCurrentLocation) }
    }

    fun displayedOption(
        filter: HomeMapControl.Filter,
        filterValues: Map<String, Boolean>,
    ): HomeMapControlFilterOption? {
        val current = filterValues[filter.paramKey] ?: false
        return filter.options.firstOrNull { it.paramValue != current } ?: filter.options.firstOrNull()
    }

    fun toggle(
        filter: HomeMapControl.Filter,
        filterValues: Map<String, Boolean>,
    ): Map<String, Boolean> {
        val option = displayedOption(filter, filterValues) ?: return filterValues
        return filterValues + (filter.paramKey to option.paramValue)
    }

    fun queryParams(
        controls: List<HomeMapControl>,
        filterValues: Map<String, Boolean>,
    ): Map<String, String> = controls
        .filterIsInstance<HomeMapControl.Filter>()
        .associate { it.paramKey to (filterValues[it.paramKey] ?: false).toString() }

    fun isMoveToCurrentLocation(action: SDCustomActionModel?): Boolean =
        action?.actionType == MOVE_TO_CURRENT_LOCATION_ACTION

    fun zoomLevel(action: SDCustomActionModel?): Double? =
        when (val value = action?.extraParams?.get(ZOOM_LEVEL_PARAM_KEY)) {
            is SDClickLogValue.DoubleValue -> value.value
            is SDClickLogValue.IntValue -> value.value.toDouble()
            is SDClickLogValue.LongValue -> value.value.toDouble()
            is SDClickLogValue.StringValue -> value.value.toDoubleOrNull()
            else -> null
        }
}
