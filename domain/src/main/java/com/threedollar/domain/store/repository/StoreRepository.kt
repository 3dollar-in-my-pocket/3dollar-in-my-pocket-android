package com.threedollar.domain.store.repository

import com.threedollar.common.sdui.model.screen.SDScreenModel
import com.threedollar.common.sdui.model.screen.SDStoreScreenModel
import com.threedollar.domain.home.data.store.UserStoreModel
import com.threedollar.domain.store.model.ExtractedStoreMenuModel
import com.threedollar.domain.store.model.IssuedCouponPageModel
import com.threedollar.domain.store.model.IssuedCouponStatus
import com.threedollar.domain.store.model.NewsPostPageModel
import com.threedollar.domain.store.model.StoreDisplayItemType
import com.threedollar.domain.store.model.StoreDisplayItemsModel
import okhttp3.MultipartBody

interface StoreRepository {
    suspend fun getScreenStore(
        storeId: Int,
        lat: Double,
        lng: Double
    ): Result<SDScreenModel>

    suspend fun getStoreDisplayItems(
        storeId: Int,
        lat: Double,
        lng: Double,
        itemTypes: List<StoreDisplayItemType>,
    ): Result<StoreDisplayItemsModel>

    suspend fun postStoreDisplayItemImpression(
        storeId: Int,
        itemTypes: List<StoreDisplayItemType>,
    ): Result<String>

    suspend fun getStoreScreenV2(
        storeId: String,
        lat: Double?,
        lng: Double?,
    ): Result<SDStoreScreenModel>

    suspend fun getStore(
        storeId: String,
        lat: Double?,
        lng: Double?,
    ): Result<UserStoreModel>

    suspend fun getStorePreviewScreen(
        storeId: String,
        lat: Double?,
        lng: Double?,
    ): Result<SDStoreScreenModel>

    suspend fun issueStoreCoupon(storeId: String, couponId: String): Result<Unit>

    suspend fun useIssuedCoupon(issuedKey: String): Result<Unit>

    suspend fun getStoreNewsPosts(storeId: String, cursor: String?, size: Int): Result<NewsPostPageModel>

    suspend fun getMyIssuedCoupons(
        statuses: List<IssuedCouponStatus>,
        cursor: String?,
        size: Int,
    ): Result<IssuedCouponPageModel>

    suspend fun putStorePostSticker(storeId: String, postId: String, stickerId: String?): Result<Unit>

    suspend fun putStoreReviewSticker(storeId: String, reviewId: String, stickerId: String?): Result<Unit>

    suspend fun deleteStoreReview(reviewId: String): Result<Unit>

    suspend fun extractStoreMenus(image: MultipartBody.Part): Result<List<ExtractedStoreMenuModel>>
}
