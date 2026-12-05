package com.zion830.threedollars.core.ui.sdui.section.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import base.compose.ColorWhite
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetTabModel
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetTabsModel
import com.threedollar.common.sdui.model.section.home.SDHomeBottomSheetViewType
import com.zion830.threedollars.core.ui.sdui.component.SDHomeBottomSheetTabs

/**
 * 홈 시트 탭과 선택된 탭의 목록 자리. 세 탭 목록은 같은 모듈 렌더러로 그려야 해서 호출부가 슬롯으로 넘긴다.
 * 선택·통신 상태·핸들은 호출부가 소유한다.
 */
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
        }
        when (selectedTab?.viewType) {
            SDHomeBottomSheetViewType.NEWS -> newsContent()
            SDHomeBottomSheetViewType.CURATION -> curationContent()
            else -> nearbyContent()
        }
    }
}
