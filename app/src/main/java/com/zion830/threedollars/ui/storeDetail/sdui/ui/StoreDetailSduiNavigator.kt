package com.zion830.threedollars.ui.storeDetail.sdui.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AlertDialog
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.threedollar.common.ext.addNewFragment
import com.threedollar.domain.home.data.store.ImageModel
import com.zion830.threedollars.AppLinkDestination
import com.zion830.threedollars.openAppLink
import com.zion830.threedollars.ui.dialog.DeleteStoreDialog
import com.zion830.threedollars.ui.dialog.DirectionBottomDialog
import com.zion830.threedollars.ui.dialog.ReportReviewDialog
import com.zion830.threedollars.ui.dialog.ReviewPhotoDialog
import com.zion830.threedollars.ui.storeDetail.StorePhotoUploadLimit
import com.zion830.threedollars.ui.storeDetail.post.ui.StorePostListActivity
import com.zion830.threedollars.ui.dialog.StorePhotoDialog
import com.zion830.threedollars.ui.edit.ui.EditStoreFragment
import com.zion830.threedollars.ui.map.ui.FullScreenMapActivity
import com.zion830.threedollars.ui.review.ReviewWriteBottomSheet
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailDestination
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailSduiUiEffect
import com.zion830.threedollars.ui.storeDetail.sdui.model.StoreDetailSduiUiIntent
import com.zion830.threedollars.ui.storeDetail.user.ui.StoreCertificationActivity
import com.zion830.threedollars.ui.storeDetail.user.ui.StoreReviewDetailActivity
import com.zion830.threedollars.ui.storeDetail.user.viewModel.StoreDetailViewModel
import com.zion830.threedollars.utils.FileUtils
import com.zion830.threedollars.utils.showToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.threedollar.common.R as CommonR

class StoreDetailSduiNavigator(
    private val activity: FragmentActivity,
    private val fragmentContainerId: Int,
    private val dispatch: (StoreDetailSduiUiIntent) -> Unit,
    private val launchForResult: (Intent) -> Unit,
    private val launchImagePicker: () -> Unit,
    private val onClose: () -> Unit,
) {

    fun handleEffect(effect: StoreDetailSduiUiEffect) {
        when (effect) {
            is StoreDetailSduiUiEffect.ShowToast -> showToast(effect.messageRes, effect.message)
            is StoreDetailSduiUiEffect.ShowErrorAlert -> showErrorAlert(effect.message)
            is StoreDetailSduiUiEffect.Close -> close(effect)
            is StoreDetailSduiUiEffect.Navigate -> navigate(effect.destination)
            is StoreDetailSduiUiEffect.ScrollToSection, is StoreDetailSduiUiEffect.ExpandDetail -> Unit
        }
    }

    fun navigate(destination: StoreDetailDestination) {
        when (destination) {
            is StoreDetailDestination.OpenLink -> openLink(destination)
            is StoreDetailDestination.OpenExternal -> activity.openAppLink(AppLinkDestination.ExternalApp(destination.url))
            is StoreDetailDestination.Share -> share(destination.url)
            is StoreDetailDestination.Directions -> DirectionBottomDialog
                .getInstance(destination.latitude, destination.longitude, destination.storeName)
                .show(activity.supportFragmentManager, DirectionBottomDialog::class.java.name)

            is StoreDetailDestination.CopyAddress -> copy(destination.address, CommonR.string.address_copied)
            is StoreDetailDestination.CopyText -> copy(destination.text, CommonR.string.store_detail_text_copied)
            is StoreDetailDestination.MapEnlarge -> activity.startActivity(
                FullScreenMapActivity.getIntent(activity, destination.latitude, destination.longitude, destination.storeName)
            )

            is StoreDetailDestination.WriteReview -> writeReview(destination)
            is StoreDetailDestination.AddImage -> pickImages()
            is StoreDetailDestination.ShowImages -> ReviewPhotoDialog
                .getInstance(destination.imageUrls.map { ImageModel(imageUrl = it, width = 0, height = 0, ratio = 0) }, destination.startIndex)
                .show(activity.supportFragmentManager, ReviewPhotoDialog::class.java.name)

            is StoreDetailDestination.StorePhotos -> showStorePhotos(destination)

            is StoreDetailDestination.EditStore -> editStore(destination.storeId)
            is StoreDetailDestination.ReportStore -> reportStore(destination)

            is StoreDetailDestination.ReportReview -> reportReview(destination)
            is StoreDetailDestination.ConfirmDeleteReview -> confirm(
                message = activity.getString(CommonR.string.store_detail_review_delete_confirm),
                positive = activity.getString(CommonR.string.delete),
            ) { dispatch(StoreDetailSduiUiIntent.OnReviewDeleteConfirmed(destination.reviewId)) }

            is StoreDetailDestination.ConfirmUseCoupon -> confirm(
                message = activity.getString(CommonR.string.store_detail_coupon_use_confirm),
                positive = activity.getString(CommonR.string.store_detail_coupon_use),
            ) { dispatch(StoreDetailSduiUiIntent.OnCouponUseConfirmed(destination.issuedKey)) }

            is StoreDetailDestination.Visit -> destination.storeId.toIntOrNull()?.let { storeId ->
                launchForResult(StoreCertificationActivity.getIntent(activity, storeId))
            }

            is StoreDetailDestination.ReviewList -> launchForResult(
                StoreReviewDetailActivity.getInstance(activity, destination.storeId.toIntOrNull() ?: 0)
            )

            is StoreDetailDestination.PostList -> activity.startActivity(
                StorePostListActivity.getIntent(activity, destination.storeId)
            )
        }
    }

    private fun openLink(destination: StoreDetailDestination.OpenLink) {
        val link = destination.link.link?.takeIf { it.isNotBlank() } ?: return
        if (link.startsWith(TEL_SCHEME)) {
            activity.startActivitySafely(Intent(Intent.ACTION_DIAL, link.toUri()))
        } else {
            activity.openAppLink(destination.link.type?.name, link)
        }
    }

    private fun share(url: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, url)
        }
        activity.startActivitySafely(Intent.createChooser(intent, null))
    }

    private fun copy(text: String, messageRes: Int) {
        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(text, text))
        showToast(messageRes)
    }

    private var isObservingPhotoDeletion = false

    private fun showStorePhotos(destination: StoreDetailDestination.StorePhotos) {
        val storeId = destination.storeId.toIntOrNull() ?: return
        if (!isObservingPhotoDeletion) {
            isObservingPhotoDeletion = true
            val photoViewModel = ViewModelProvider(activity)[StoreDetailViewModel::class.java]
            activity.lifecycleScope.launch {
                photoViewModel.photoDeleted.collect { isDeleted ->
                    if (isDeleted) dispatch(StoreDetailSduiUiIntent.OnStoreChanged)
                }
            }
        }
        StorePhotoDialog.getInstance(destination.startIndex, storeId)
            .show(activity.supportFragmentManager, StorePhotoDialog::class.java.name)
    }

    private fun writeReview(destination: StoreDetailDestination.WriteReview) {
        val storeId = destination.storeId.toIntOrNull() ?: return
        val fragmentManager = activity.supportFragmentManager
        ReviewWriteBottomSheet.setOnSubmittedListener(fragmentManager, activity) { dispatch(StoreDetailSduiUiIntent.OnStoreChanged) }
        ReviewWriteBottomSheet.showForWrite(fragmentManager, storeId, destination.storeName)
    }

    private fun pickImages() {
        launchImagePicker()
    }

    fun onImagesPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        activity.lifecycleScope.launch {
            val images = withContext(Dispatchers.IO) { FileUtils.toImageParts(StorePhotoUploadLimit.limit(uris)) }
            if (images == null) {
                showToast(CommonR.string.error_file_size)
            } else {
                dispatch(StoreDetailSduiUiIntent.OnImagesSelected(images))
            }
        }
    }

    private fun editStore(storeId: String) {
        val id = storeId.toIntOrNull() ?: return
        val tag = EditStoreFragment::class.java.simpleName
        if (activity.supportFragmentManager.findFragmentByTag(tag) != null) return
        activity.supportFragmentManager.addNewFragment(fragmentContainerId, EditStoreFragment.newInstance(id), tag)
    }

    private fun reportStore(destination: StoreDetailDestination.ReportStore) {
        if (activity.supportFragmentManager.findFragmentByTag(DeleteStoreDialog::class.java.name) != null) return
        DeleteStoreDialog.getInstance().apply {
            setReportReasons(destination.reasons)
            setOnSubmitListener { dispatch(StoreDetailSduiUiIntent.OnStoreReportSubmit(it.type)) }
        }.show(activity.supportFragmentManager, DeleteStoreDialog::class.java.name)
    }

    private fun reportReview(destination: StoreDetailDestination.ReportReview) {
        val storeId = destination.storeId.toIntOrNull() ?: return
        ReportReviewDialog.getInstance(storeId = storeId, reviewId = destination.reviewId).apply {
            setReportReasons(destination.reasons)
            setOnReportClickListener { _, reviewId, request ->
                dispatch(StoreDetailSduiUiIntent.OnReviewReportSubmit(reviewId, request))
            }
        }.show(activity.supportFragmentManager, ReportReviewDialog::class.java.name)
    }

    private fun showToast(messageRes: Int?, message: String?) {
        when {
            messageRes != null -> showToast(messageRes)
            !message.isNullOrBlank() -> showToast(message)
        }
    }

    private fun showErrorAlert(message: String?) {
        if (activity.isFinishing) return
        AlertDialog.Builder(activity)
            .setMessage(message?.takeIf { it.isNotBlank() } ?: activity.getString(CommonR.string.store_detail_error_default))
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun close(effect: StoreDetailSduiUiEffect.Close) {
        val message = effect.message ?: effect.messageRes?.let(activity::getString)
        if (effect.asAlert && !message.isNullOrBlank() && !activity.isFinishing) {
            AlertDialog.Builder(activity)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton(android.R.string.ok) { _, _ -> onClose() }
                .show()
            return
        }
        message?.let { showToast(it) }
        onClose()
    }

    private fun confirm(message: String, positive: String, onConfirm: () -> Unit) {
        AlertDialog.Builder(activity)
            .setMessage(message)
            .setPositiveButton(positive) { _, _ -> onConfirm() }
            .setNegativeButton(CommonR.string.cancel, null)
            .show()
    }

    private fun Context.startActivitySafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            showErrorAlert(null)
        }
    }

    companion object {
        private const val TEL_SCHEME = "tel:"

        fun imagePickerContract() = StorePhotoUploadLimit.pickerContract()
    }
}
