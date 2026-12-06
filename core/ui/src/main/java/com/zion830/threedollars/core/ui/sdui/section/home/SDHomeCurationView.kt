package com.zion830.threedollars.core.ui.sdui.section.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import base.compose.ColorWhite
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetTabModel
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetTabsModel
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetViewType
import com.zion830.threedollars.core.ui.sdui.component.SDHomeBottomSheetTabs

@Composable
fun SDHomeCurationView(
    tabs: SDHomeBottomSheetTabsModel,
    selectedTabId: String?,
    onTabClick: (SDHomeBottomSheetTabModel) -> Unit,
    modifier: Modifier = Modifier,
    nearbyContent: @Composable () -> Unit = {},
    curationContent: @Composable () -> Unit = {},
    newsContent: @Composable () -> Unit = {},
    dotTabIds: Set<String> = emptySet(),
) {
    val supportedTabs = tabs.tabs.filter { it.viewType in SDHomeBottomSheetViewType.supported }
    val selectedTab = supportedTabs.firstOrNull { it.tabId == selectedTabId }
    Column(modifier = modifier.background(ColorWhite)) {
        if (supportedTabs.isNotEmpty()) {
            SDHomeBottomSheetTabs(
                model = SDHomeBottomSheetTabsModel(supportedTabs),
                selectedTabId = selectedTab?.tabId,
                onTabClick = onTabClick,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
                dotTabIds = dotTabIds,
            )
        } else {
            Spacer(modifier = Modifier.height(NO_TABS_LIST_TOP_INSET))
        }
        when (selectedTab?.viewType) {
            SDHomeBottomSheetViewType.NEWS -> newsContent()
            SDHomeBottomSheetViewType.CURATION -> curationContent()
            else -> nearbyContent()
        }
    }
}

private val NO_TABS_LIST_TOP_INSET = 12.dp
