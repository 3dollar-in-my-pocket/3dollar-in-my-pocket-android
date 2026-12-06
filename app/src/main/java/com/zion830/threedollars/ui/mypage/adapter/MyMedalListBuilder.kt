package com.zion830.threedollars.ui.mypage.adapter

import com.threedollar.domain.my.model.UserInfoModel
import com.zion830.threedollars.datasource.model.v2.response.my.Medal

fun buildMyMedals(allMedals: List<Medal>, userInfo: UserInfoModel): List<MyMedal> {
    val ownedMedalIds = userInfo.ownedMedalIds.toSet()
    val representativeMedalId = userInfo.medal?.medalId
    return allMedals.map { medal ->
        val medalId = medal.medalId?.toString()
        MyMedal(
            medal = medal,
            isSelected = medalId != null && medalId == representativeMedalId,
            isExist = medalId in ownedMedalIds,
        )
    }
}
