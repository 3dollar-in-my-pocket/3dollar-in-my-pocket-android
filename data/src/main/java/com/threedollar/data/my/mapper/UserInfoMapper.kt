package com.threedollar.data.my.mapper

import com.threedollar.domain.my.model.UserInfoModel
import com.threedollar.domain.my.model.MedalModel
import com.threedollar.domain.my.model.UserActivityModel
import com.threedollar.domain.my.model.UserInfoUpdateModel
import com.threedollar.domain.my.model.UserSettingsModel
import com.threedollar.network.data.user.Activities
import com.threedollar.network.data.user.UserWithDetailApiResponse
import com.threedollar.network.request.PatchUserInfoRequest

object UserInfoMapper {

    fun toDomainModel(response: UserWithDetailApiResponse): UserInfoModel {
        val activities = response.activities ?: Activities()
        return UserInfoModel(
            userId = response.userId.toString(),
            name = response.name,
            socialType = response.socialType,
            medal = response.representativeMedal.takeIf { it.medalId != null && it.medalId != 0 }?.let { medal ->
                MedalModel(
                    medalId = medal.medalId.toString(),
                    name = medal.name ?: "",
                    iconUrl = medal.iconUrl ?: "",
                    introduction = medal.introduction ?: ""
                )
            },
            ownedMedalIds = response.ownedMedals.mapNotNull { medal -> medal.medalId?.takeIf { it != 0 }?.toString() },
            activity = UserActivityModel(
                reviewsCount = activities.writeReviewCount,
                storesCount = activities.createStoreCount,
                pollsCount = 0,
                medalCount = response.ownedMedals.size,
                favoriteStoresCount = activities.favoriteStoreCount,
                existsFavoriteFolder = activities.favoriteStoreCount > 0,
                totalFeedbacksCounts = activities.visitStoreCount
            ),
            settings = UserSettingsModel(
                enableActivitiesPush = response.settings.enableActivitiesPush,
                marketingConsent = response.settings.marketingConsent
            )
        )
    }

    fun toNetworkRequest(domainModel: UserInfoUpdateModel): PatchUserInfoRequest {
        return PatchUserInfoRequest(
            name = domainModel.name,
            representativeMedalId = domainModel.representativeMedalId
        )
    }
}
