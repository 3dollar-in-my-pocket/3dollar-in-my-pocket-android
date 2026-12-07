package com.threedollar.data.screen

import com.google.gson.Gson
import com.google.gson.JsonPrimitive
import com.threedollar.common.serverdriven.model.HomeFilterBar
import com.threedollar.common.serverdriven.model.HomeScreenSection
import com.threedollar.network.data.screen.HomeFilterBarResponse
import com.threedollar.network.data.screen.HomeFilterChipResponse
import com.threedollar.network.data.screen.HomeFilterClickLogResponse
import com.threedollar.network.data.screen.HomeFilterConfigurationResponse
import com.threedollar.network.data.screen.HomeFilterImageResponse
import com.threedollar.network.data.screen.HomeFilterImageStyleResponse
import com.threedollar.network.data.screen.HomeFilterScreenResponse
import com.threedollar.network.data.screen.HomeFilterSectionResponse
import com.threedollar.network.data.screen.HomeFilterTextResponse
import com.threedollar.network.data.screen.HomeFilterViewLogResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeFilterScreenMapperTest {

    private fun homeScreen(name: String): HomeFilterScreenResponse = Gson().fromJson(
        requireNotNull(javaClass.classLoader?.getResource("screen/$name")).readText(),
        HomeFilterScreenResponse::class.java,
    )

    @Test
    fun `TH1401_TC1_실서버홈응답이면_탭순서와기본선택_표시와로그를_보존한다`() {
        val response = homeScreen("HomeFilterScreenWithTabs.json")

        val model = response.asModel()

        val tabSections = model.sections.filterIsInstance<HomeScreenSection.HomeBottomSheetTabSectionModel>()
        assertEquals(1, tabSections.size)
        val tabs = tabSections.single().tabs.tabs
        assertEquals(listOf("CURATION", "DEFAULT"), tabs.map { it.tabId })
        assertEquals(listOf("CURATION", "STORE_LIST"), tabs.map { it.viewType })
        assertEquals(listOf(true, false), tabs.map { it.defaultSelected })
        assertTrue(tabs.first().selected.title?.isHtml == true)
        assertTrue(tabs.first().selected.title?.text.orEmpty().contains("요즘 뜨는 간식"))
        assertEquals("CLICK", tabs.first().clickLog?.eventType)
        assertEquals("CURATION", tabs.first().clickLog?.extraParameters?.get("value"))
        assertTrue(model.sections.any { it is HomeScreenSection.HomeFilterSectionModel })
        assertTrue(model.sections.any { it is HomeScreenSection.HomeMapControlSectionModel })
    }

    @Test
    fun `TH1401_TC8_실데이터에_미지원viewType이추가돼도_지원탭순서를_유지한다`() {
        val response = homeScreen("HomeFilterScreenWithUnknownTab.json")

        val tabSections = response.asModel().sections.filterIsInstance<HomeScreenSection.HomeBottomSheetTabSectionModel>()

        assertEquals(1, tabSections.size)
        val tabs = tabSections.single().tabs.tabs
        assertEquals(listOf("CURATION", "DEFAULT"), tabs.map { it.tabId })
        assertEquals(listOf("CURATION", "STORE_LIST"), tabs.map { it.viewType })
    }

    @Test
    fun `TH1427_TC1_NEWS탭을_포함한_3탭을_서버순서_기본선택_클릭로그대로_옮긴다`() {
        val response = homeScreen("HomeFilterScreenWithNewsTab.json")

        val tabs = response.asModel().sections
            .filterIsInstance<HomeScreenSection.HomeBottomSheetTabSectionModel>().single().tabs.tabs

        assertEquals(listOf("DEFAULT", "CURATION", "NEWS"), tabs.map { it.tabId })
        assertEquals(listOf("STORE_LIST", "CURATION", "NEWS"), tabs.map { it.viewType })
        assertEquals(listOf(true, false, false), tabs.map { it.defaultSelected })
        assertTrue(tabs.last().selected.title?.text.orEmpty().contains("동네 소식"))
        assertEquals("NEWS", tabs.last().clickLog?.extraParameters?.get("value"))
    }

    @Test
    fun `TH1427_TC19_모르는viewType탭은_빼고_NEWS를_포함한_나머지탭은_유지한다`() {
        val response = homeScreen("HomeFilterScreenWithNewsAndUnknownTab.json")

        val tabs = response.asModel().sections
            .filterIsInstance<HomeScreenSection.HomeBottomSheetTabSectionModel>().single().tabs.tabs

        assertEquals(listOf("DEFAULT", "NEWS"), tabs.map { it.tabId })
        assertEquals(listOf("STORE_LIST", "NEWS"), tabs.map { it.viewType })
    }

    @Test
    fun homeFilterMapper_mapsViewLogAdditionalTextAndImageStyle() {
        val response = HomeFilterScreenResponse(
            viewLog = HomeFilterViewLogResponse(screenName = "home"),
            sections = listOf(
                HomeFilterSectionResponse(
                    type = "HOME_FILTER",
                    bars = listOf(
                        HomeFilterBarResponse(
                            type = "CATEGORY_BAR",
                            categoriesFilter = HomeFilterChipResponse(
                                image = HomeFilterImageResponse(
                                    url = "https://example.com/icon.png",
                                    style = HomeFilterImageStyleResponse(width = 18.0, height = 18.0),
                                ),
                                text = HomeFilterTextResponse(
                                    text = "음식 종류",
                                    isHtml = false,
                                    fontColor = "#5A5A5A",
                                ),
                                additionalText = HomeFilterTextResponse(
                                    text = "NEW",
                                    isHtml = false,
                                    fontColor = "#FF858F",
                                ),
                            ),
                        ),
                    ),
                ),
            ),
        )

        val model = response.asModel()
        val section = model.sections.single() as HomeScreenSection.HomeFilterSectionModel
        val categoryBar = section.bars.single() as HomeFilterBar.CategoryBar

        assertEquals("home", model.viewLog?.screenName)
        assertEquals("NEW", categoryBar.categoriesFilter.additionalText?.text)
        assertEquals(18.0, categoryBar.categoriesFilter.image?.style?.width)
        assertEquals(18.0, categoryBar.categoriesFilter.image?.style?.height)
    }

    @Test
    fun homeFilterMapper_preservesLongClickLogNumbers() {
        val longStoreId = 855453324337299456L
        val response = HomeFilterScreenResponse(
            sections = listOf(
                HomeFilterSectionResponse(
                    type = "HOME_FILTER",
                    bars = listOf(
                        HomeFilterBarResponse(
                            type = "CATEGORY_BAR",
                            categoriesFilter = HomeFilterChipResponse(
                                text = HomeFilterTextResponse(text = "음식 종류"),
                            ),
                            categoriesFilterClickLog = HomeFilterClickLogResponse(
                                screenName = "home",
                                objectType = "filter",
                                objectId = "category",
                                extraParameters = mapOf("STORE_ID" to JsonPrimitive(longStoreId)),
                            ),
                        ),
                    ),
                ),
            ),
        )

        val section = response.asModel().sections.single() as HomeScreenSection.HomeFilterSectionModel
        val categoryBar = section.bars.single() as HomeFilterBar.CategoryBar

        assertEquals(longStoreId, categoryBar.categoriesFilterClickLog?.extraParameters?.get("STORE_ID")?.anyValue)
    }

    private fun currentCategoryFilterOf(currentCategoryFilterJson: String) = Gson().fromJson(
        """
        {"sections": [{"type": "HOME_FILTER", "bars": [{
          "type": "CATEGORY_BAR",
          "categoriesFilter": {"text": {"text": "간식 종류"}},
          "currentCategoryFilter": $currentCategoryFilterJson
        }]}]}
        """.trimIndent(),
        HomeFilterScreenResponse::class.java,
    ).asModel().sections
        .filterIsInstance<HomeScreenSection.HomeFilterSectionModel>().single()
        .bars.filterIsInstance<HomeFilterBar.CategoryBar>().single()
        .currentCategoryFilter

    @Test
    fun `TH1668_TC1_선택카테고리필터에_fontSize와fontWeight가오면_그대로옮긴다`() {
        val current = currentCategoryFilterOf(
            """{"fontColor": "#FF8181", "fontSize": 12, "fontWeight": 500, "style": {"backgroundColor": "#FFEFEF"}}""",
        )

        assertEquals("#FF8181", current?.fontColor)
        assertEquals(12.0, current?.fontSize)
        assertEquals(500, current?.fontWeight)
        assertEquals("#FFEFEF", current?.style?.backgroundColor)
    }

    @Test
    fun `TH1668_TC2_선택카테고리필터에_fontSize와fontWeight가없으면_null로둔다`() {
        val current = currentCategoryFilterOf("""{"fontColor": "#FF8181"}""")

        assertEquals("#FF8181", current?.fontColor)
        assertNull(current?.fontSize)
        assertNull(current?.fontWeight)
    }

    @Test
    fun homeFilterMapper_mapsInitialMapZoomLevel() {
        val response = HomeFilterScreenResponse(
            configuration = HomeFilterConfigurationResponse(initialMapZoomLevel = 15.0),
        )

        assertEquals(15.0, response.asModel().configuration?.initialMapZoomLevel)
    }

    @Test
    fun homeFilterMapper_keepsNullConfigurationWhenResponseHasNone() {
        val response = HomeFilterScreenResponse()

        assertNull(response.asModel().configuration)
    }
}
