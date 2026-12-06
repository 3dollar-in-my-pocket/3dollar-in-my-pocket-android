package com.zion830.threedollars.ui.mypage

import com.threedollar.domain.my.model.MedalModel
import com.threedollar.domain.my.model.UserInfoModel
import com.zion830.threedollars.datasource.model.v2.response.my.Medal
import com.zion830.threedollars.ui.mypage.adapter.buildMyMedals
import org.junit.Assert.assertEquals
import org.junit.Test

class MyMedalListBuilderTest {

    private val allMedals = listOf(Medal(medalId = 1), Medal(medalId = 2), Medal(medalId = 3))

    private fun userInfo(representativeMedalId: String?, ownedMedalIds: List<String>) = UserInfoModel(
        medal = representativeMedalId?.let { MedalModel(medalId = it, name = "", iconUrl = "", introduction = "") },
        ownedMedalIds = ownedMedalIds,
    )

    @Test
    fun `TH1671_TC4_대표칭호만_선택표시하고_보유칭호만_보유표시한다`() {
        val myMedals = buildMyMedals(allMedals, userInfo(representativeMedalId = "2", ownedMedalIds = listOf("1", "2")))

        assertEquals(listOf(false, true, false), myMedals.map { it.isSelected })
        assertEquals(listOf(true, true, false), myMedals.map { it.isExist })
    }

    @Test
    fun `TH1671_TC4_대표칭호가없으면_아무것도선택표시하지않는다`() {
        val myMedals = buildMyMedals(allMedals, userInfo(representativeMedalId = null, ownedMedalIds = emptyList()))

        assertEquals(listOf(false, false, false), myMedals.map { it.isSelected })
        assertEquals(listOf(false, false, false), myMedals.map { it.isExist })
    }

    @Test
    fun `TH1671_TC4_전체칭호순서를_그대로유지한다`() {
        val myMedals = buildMyMedals(allMedals, userInfo(representativeMedalId = "3", ownedMedalIds = listOf("3")))

        assertEquals(listOf(1, 2, 3), myMedals.map { it.medal.medalId })
    }
}
