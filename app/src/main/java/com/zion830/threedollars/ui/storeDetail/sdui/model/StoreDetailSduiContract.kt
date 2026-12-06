package com.zion830.threedollars.ui.storeDetail.sdui.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.threedollar.common.sdui.model.element.SDActionEvent
import com.threedollar.common.sdui.model.element.SDLink
import com.threedollar.common.sdui.model.element.SDLogModel
import com.threedollar.common.sdui.model.section.SDSectionModel
import com.threedollar.domain.home.data.store.ReasonModel
import com.threedollar.domain.home.request.ReportReviewModelRequest
import com.zion830.threedollars.ui.storeDetail.user.model.StoreDetailDisplayItem
import okhttp3.MultipartBody

@Immutable
data class StoreDetailSduiUiState(
    val storeId: String = "",
    val isLoading: Boolean = true,
    val sections: List<SDSectionModel> = emptyList(),
    val isFavorite: Boolean = false,
    val storeType: String? = null,
    val storeName: String = "",
    val isUploading: Boolean = false,
) {
    val hasContent: Boolean get() = sections.isNotEmpty()
}

@Immutable
sealed interface StoreDetailSduiUiIntent {
    data class Load(
        val storeId: String,
        val latitude: Double?,
        val longitude: Double?,
        val fragment: String? = null,
        val withPreview: Boolean = false,
        val startsNewSession: Boolean = false,
        val showsDisplayItems: Boolean = false,
    ) : StoreDetailSduiUiIntent

    data object Refresh : StoreDetailSduiUiIntent

    data class OnAction(val event: SDActionEvent) : StoreDetailSduiUiIntent

    data object OnFavoriteClick : StoreDetailSduiUiIntent

    data object OnDisplayed : StoreDetailSduiUiIntent

    data class OnImpression(val key: String, val log: SDLogModel?) : StoreDetailSduiUiIntent

    data class OnAdClick(val log: SDLogModel?) : StoreDetailSduiUiIntent
    data class OnPreviewSectionAction(val event: SDActionEvent) : StoreDetailSduiUiIntent

    data class ScrollToFragment(val fragment: String) : StoreDetailSduiUiIntent

    data class OnReviewDeleteConfirmed(val reviewId: String) : StoreDetailSduiUiIntent

    data class OnCouponUseConfirmed(val issuedKey: String) : StoreDetailSduiUiIntent

    data class OnStoreReportSubmit(val deleteReasonType: String) : StoreDetailSduiUiIntent

    data class OnReviewReportSubmit(val reviewId: Long, val request: ReportReviewModelRequest) : StoreDetailSduiUiIntent


    data class OnImagesSelected(val images: List<MultipartBody.Part>) : StoreDetailSduiUiIntent

    data object OnStoreChanged : StoreDetailSduiUiIntent

    data class OnDisplayItemDisplayed(val item: StoreDetailDisplayItem) : StoreDetailSduiUiIntent

    data class OnVisitInducementClick(val isOpened: Boolean) : StoreDetailSduiUiIntent

    data class OnDisappearanceReasonClick(val reason: ReasonModel) : StoreDetailSduiUiIntent

    data object OnDisappearanceReportClick : StoreDetailSduiUiIntent
}

@Immutable
sealed interface StoreDetailSduiUiEffect {
    data class ShowToast(@StringRes val messageRes: Int? = null, val message: String? = null) : StoreDetailSduiUiEffect

    data class ShowErrorAlert(val message: String?) : StoreDetailSduiUiEffect

    data class Close(val message: String? = null, @StringRes val messageRes: Int? = null, val asAlert: Boolean = false) :
        StoreDetailSduiUiEffect

    data class ScrollToSection(val index: Int) : StoreDetailSduiUiEffect

    data class ExpandDetail(val scrollIndex: Int? = null) : StoreDetailSduiUiEffect

    data class Navigate(val destination: StoreDetailDestination) : StoreDetailSduiUiEffect
}

@Immutable
sealed interface StoreDetailDestination {
    data class OpenLink(val link: SDLink) : StoreDetailDestination
    data class OpenExternal(val url: String) : StoreDetailDestination
    data class Share(val url: String) : StoreDetailDestination
    data class Directions(val latitude: Double, val longitude: Double, val storeName: String) : StoreDetailDestination
    data class CopyAddress(val address: String) : StoreDetailDestination
    data class CopyText(val text: String) : StoreDetailDestination
    data class MapEnlarge(val latitude: Double, val longitude: Double, val storeName: String) : StoreDetailDestination
    data class StorePhotos(val storeId: String, val startIndex: Int) : StoreDetailDestination

    data class WriteReview(val storeId: String, val storeName: String = "") : StoreDetailDestination
    data class AddImage(val storeId: String) : StoreDetailDestination
    data class ShowImages(val imageUrls: List<String>, val startIndex: Int) : StoreDetailDestination
    data class EditStore(val storeId: String) : StoreDetailDestination
    data class ReportStore(val storeId: String, val reasons: List<ReasonModel>) : StoreDetailDestination
    data class ReportReview(val storeId: String, val reviewId: Long, val reasons: List<ReasonModel>) : StoreDetailDestination
    data class ConfirmDeleteReview(val reviewId: String) : StoreDetailDestination
    data class ConfirmUseCoupon(val issuedKey: String) : StoreDetailDestination
    data class Visit(val storeId: String) : StoreDetailDestination
    data class ReviewList(val storeId: String) : StoreDetailDestination
    data class PostList(val storeId: String) : StoreDetailDestination
}
