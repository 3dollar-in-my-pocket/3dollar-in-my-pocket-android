package com.threedollar.data.my.mapper

import com.threedollar.domain.my.model.UserInfoModel
import com.threedollar.domain.my.model.MedalModel
import com.threedollar.domain.my.model.UserActivityModel
import com.threedollar.domain.my.model.UserInfoUpdateModel
import com.threedollar.domain.my.model.UserSettingsModel
import com.threedollar.network.data.user.UserWithDetailApiResponse
import com.threedollar.network.request.PatchUserInfoRequest

object UserInfoMapper {

    fun toDomainModel(response: UserWithDetailApiResponse): UserInfoModel {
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
            ownedMedalIds = response.ownedMedals.mapNotNull { it.medalId?.toString() },
            activity = UserActivityModel(
                reviewsCount = response.activities.writeReviewCount,
                storesCount = response.activities.createStoreCount,
                pollsCount = 0,
                medalCount = response.ownedMedals.size,
                favoriteStoresCount = response.activities.favoriteStoreCount,
                existsFavoriteFolder = response.activities.favoriteStoreCount > 0,
                totalFeedbacksCounts = response.activities.visitStoreCount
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
