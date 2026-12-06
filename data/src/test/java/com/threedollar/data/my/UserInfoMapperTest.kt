package com.threedollar.data.my

import com.google.gson.Gson
import com.threedollar.data.my.mapper.UserInfoMapper
import com.threedollar.domain.my.model.UserActivityModel
import com.threedollar.network.data.user.Medal
import com.threedollar.network.data.user.UserWithDetailApiResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class UserInfoMapperTest {

    private fun userDetail(name: String): UserWithDetailApiResponse = Gson().fromJson(
        requireNotNull(javaClass.classLoader?.getResource("user/$name")).readText(),
        UserWithDetailApiResponse::class.java,
    )

    @Test
    fun `TH1671_TC1_활동정보없이조회하면_마케팅동의값을_settings에서읽는다`() {
        val response = userDetail("UserDetailWithoutActivities.json")

        val model = UserInfoMapper.toDomainModel(response)

        assertEquals("UNVERIFIED", model.settings.marketingConsent)
        assertEquals(true, model.settings.enableActivitiesPush)
    }

    @Test
    fun `TH1671_TC2_활동정보없이조회해도_크래시없이_활동수치는기본값이다`() {
        val response = userDetail("UserDetailWithoutActivities.json")

        val model = UserInfoMapper.toDomainModel(response)

        assertEquals(UserActivityModel(medalCount = 1), model.activity)
    }

    @Test
    fun `TH1671_TC3_대표칭호와_보유칭호id를_매핑한다`() {
        val response = userDetail("UserDetailWithoutActivities.json")

        val model = UserInfoMapper.toDomainModel(response)

        assertEquals("1", model.medal?.medalId)
        assertEquals("따끈따끈한 뉴비", model.medal?.name)
        assertEquals(listOf("1"), model.ownedMedalIds)
    }

    @Test
    fun `TH1671_TC3_medalId가없거나0인보유칭호는_보유목록에서뺀다`() {
        val response = UserWithDetailApiResponse(
            ownedMedals = listOf(Medal(medalId = 3), Medal(medalId = null), Medal(medalId = 0)),
        )

        val model = UserInfoMapper.toDomainModel(response)

        assertEquals(listOf("3"), model.ownedMedalIds)
    }

    @Test
    fun `TH1671_TC2_activities가null로와도_크래시없이_활동수치는기본값이다`() {
        val response = UserWithDetailApiResponse(activities = null)

        val model = UserInfoMapper.toDomainModel(response)

        assertEquals(UserActivityModel(), model.activity)
    }
}
