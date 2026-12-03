package com.zion830.threedollars.utils

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.Manifest.permission.POST_NOTIFICATIONS
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Context.LOCATION_SERVICE
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.location.Address
import android.location.Geocoder
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.Toast
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.databinding.DataBindingUtil
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.Navigator
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.FutureTarget
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.kakao.sdk.share.ShareClient
import com.kakao.sdk.template.model.Button
import com.kakao.sdk.template.model.Content
import com.kakao.sdk.template.model.FeedTemplate
import com.kakao.sdk.template.model.Link
import com.naver.maps.geometry.LatLng
import com.zion830.threedollars.GlobalApplication
import com.zion830.threedollars.MainActivity
import com.zion830.threedollars.R
import com.zion830.threedollars.databinding.CustomToastBlackBinding
import com.zion830.threedollars.ui.login.ui.LoginActivity
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.threedollar.common.R as CommonR


fun showToast(@StringRes resId: Int) {
    Toast.makeText(
        GlobalApplication.getContext(),
        GlobalApplication.getContext().getString(resId),
        Toast.LENGTH_SHORT
    ).show()
}

fun showToast(text: String) {
    Toast.makeText(GlobalApplication.getContext(), text, Toast.LENGTH_SHORT).show()
}

fun showCustomBlackToast(text: String) {
    val inflater = LayoutInflater.from(GlobalApplication.getContext())
    val binding: CustomToastBlackBinding =
        DataBindingUtil.inflate(inflater, R.layout.custom_toast_black, null, false)

    binding.toastTextView.text = text
    Toast(GlobalApplication.getContext()).apply {
        setGravity(Gravity.BOTTOM or Gravity.CENTER, 0, 0)
        setMargin(0f, 0.1f)
        duration = Toast.LENGTH_SHORT
        view = binding.root
    }.show()
}

/**
 * 위치 권한 요청 시 함께 요청하는 권한 목록.
 *
 * Android 12 이상에서 사용자가 "대략적인 위치"를 고를 수 있도록 FINE 과 COARSE 를 항상 같이 요청한다.
 */
val LOCATION_PERMISSIONS: Array<String> = arrayOf(ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION)

/**
 * 앱에서 처음 권한을 확인할 때만 위치 권한(Android 13 이상은 알림 권한 포함)을 요청한다.
 */
fun Activity.requestPermissionFirst() {
    if (LegacySharedPrefUtils.isFirstPermissionCheck()) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, LOCATION_PERMISSIONS + POST_NOTIFICATIONS, 0)
        } else {
            ActivityCompat.requestPermissions(this, LOCATION_PERMISSIONS, 0)
        }
    }
}

/**
 * 위치 권한이 없으면 다시 요청하고, 더 이상 물을 수 없는 상태면 앱 설정 화면을 연다.
 */
fun Activity.requestPermissionIfNeeds() {
    when {
        isLocationAvailable() -> return
        ActivityCompat.shouldShowRequestPermissionRationale(this, ACCESS_FINE_LOCATION) -> {
            ActivityCompat.requestPermissions(this, LOCATION_PERMISSIONS, 0)
        }

        else -> {
            if (LegacySharedPrefUtils.isFirstPermissionCheck()) {
                ActivityCompat.requestPermissions(this, LOCATION_PERMISSIONS, 0)
            } else {
                openPermissionSettingPage()
            }
        }
    }
}

/**
 * 위치를 받을 수 있는 권한이 있는지 확인한다.
 *
 * "정확한 위치"(FINE)와 "대략적인 위치"(COARSE) 중 하나만 허용돼도 위치를 받을 수 있으므로 true 다.
 * 정확한 위치가 꼭 필요한 기능은 [isPreciseLocationAvailable]을 쓴다.
 */
fun isLocationAvailable(): Boolean = isPreciseLocationAvailable() || isPermissionGranted(ACCESS_COARSE_LOCATION)

/**
 * "정확한 위치"(FINE) 권한이 있는지 확인한다.
 *
 * 대략적인 위치는 수 km 오차가 있어 방문 인증(100m 이내)처럼 거리를 엄격히 판정하는 기능에는 쓸 수 없다.
 */
fun isPreciseLocationAvailable(): Boolean = isPermissionGranted(ACCESS_FINE_LOCATION)

private fun isPermissionGranted(permission: String): Boolean =
    ContextCompat.checkSelfPermission(GlobalApplication.getContext(), permission) == PackageManager.PERMISSION_GRANTED

/**
 * 기기의 위치 서비스가 켜져 있는지 확인한다.
 *
 * GPS 프로바이더만 확인하면 실내이거나 위치 정확도가 "배터리 절약"으로 설정된 경우
 * 네트워크 측위로는 위치를 받을 수 있는데도 실패로 처리된다.
 */
fun isLocationServiceEnabled(): Boolean {
    val locationManager =
        GlobalApplication.getContext().getSystemService(LOCATION_SERVICE) as LocationManager
    return LocationManagerCompat.isLocationEnabled(locationManager)
}

fun getCurrentLocationName(location: LatLng?): String? {
    val notFindMsg = GlobalApplication.getContext().getString(CommonR.string.location_no_address)
    if (location == null) {
        return notFindMsg
    }

    val geoCoder = Geocoder(GlobalApplication.getContext(), Locale.KOREA)
    return try {
        val addresses: List<Address> =
            geoCoder.getFromLocation(location.latitude, location.longitude, 1) as List<Address>
        if (addresses.isEmpty()) {
            notFindMsg
        } else {
            with(addresses[0]) {
                (0..maxAddressLineIndex).map {
                    getAddressLine(it)
                }
            }.joinToString().substringAfter(" ")
        }
    } catch (e: Exception) {
        Log.e("getCurrentLocationName", e.message ?: "")
        notFindMsg
    }
}

private fun Activity.openPermissionSettingPage() {
    val intent = Intent()
    intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
    intent.data = Uri.fromParts("package", packageName, null)
    startActivity(intent)
}

fun Context.getInstalledInfo() =
    """
        -------------------------------------------------------
        ${getString(CommonR.string.app_name_3dollar)}
        ${getString(CommonR.string.android_version)}: ${Build.VERSION.SDK_INT}
        ------------------------------------------------------- 
    """.trimIndent()

fun Context.shareUrl(url: String) {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, url)
        type = "text/plain"
    }
    startActivity(Intent.createChooser(sendIntent, url))
}

fun Context.shareWithKakao(
    shareFormat: ShareFormat,
    title: String?,
    description: String?,
    imageUrl: String?,
    storeId: String?,
    type: String?
) {
    if (storeId.isNullOrBlank() || type.isNullOrBlank()) {
        showToast(getString(CommonR.string.exist_location_error))
        return
    }

    val feed = FeedTemplate(
        content = Content(
            title = title ?: "",
            description = description,
            imageUrl = imageUrl ?: "",
            link = Link(getString(CommonR.string.download_url), getString(CommonR.string.download_url)),
        ),
        buttons = listOf(
            Button(
                title = getString(CommonR.string.find_location),
                link = Link(
                    webUrl = shareFormat.shareUrl,
                    mobileWebUrl = shareFormat.shareUrl,
                    androidExecutionParams = mapOf("storeId" to storeId, "storeType" to type),
                    iosExecutionParams = mapOf("storeId" to storeId, "storeType" to type),
                ),
            )
        )
    )

    ShareClient.instance.shareDefault(this, feed) { linkResult, error ->
        if (error != null) {
            showToast(error.localizedMessage ?: getString(CommonR.string.exist_location_error))
        } else if (linkResult != null) {
            startActivity(linkResult.intent)
        } else {
            showToast(getString(CommonR.string.exist_location_error))
        }
    }
}

fun Context.goToPermissionSetting() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", applicationContext.packageName, null)
        }
    )
}

fun String.getErrorMessage(): String {
    return try {
        JSONObject(this).getString("message")
    } catch (e: Exception) {
        ""
    }
}

fun String.urlToBitmap(): FutureTarget<Bitmap> =
    Glide.with(GlobalApplication.getContext()).asBitmap().load(this).diskCacheStrategy(DiskCacheStrategy.NONE)
        .skipMemoryCache(true)
        .listener(object : RequestListener<Bitmap> {
            override fun onLoadFailed(e: GlideException?, model: Any?, target: Target<Bitmap>?, isFirstResource: Boolean) = false

            override fun onResourceReady(
                resource: Bitmap,
                model: Any?,
                target: Target<Bitmap>?,
                dataSource: DataSource?,
                isFirstResource: Boolean
            ): Boolean {
                return false
            }
        }).submit()

fun Activity.navigateToMainActivityOnCloseIfNeeded() {
    val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val isBackMainActivity = manager.appTasks.isEmpty() || manager.let {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            it.appTasks.forEach { task ->
                if (task.taskInfo.baseActivity?.className?.contains("MainActivity") == true) return@let false
            }
            return@let true
        } else {
            it.getRunningTasks(10).forEach { task ->
                if (task.topActivity?.className?.contains("MainActivity") == true) return@let false
            }
            return@let true
        }
    }
    if (isBackMainActivity && GlobalApplication.isLoggedIn) startActivity(MainActivity.getIntent(this))
    else if (!GlobalApplication.isLoggedIn) startActivity(Intent(this, LoginActivity::class.java))
}

fun NavController.navigateSafe(
    @IdRes resId: Int,
    args: Bundle? = null,
    navOptions: NavOptions? = null,
    navExtras: Navigator.Extras? = null,
) {
    val action = currentDestination?.getAction(resId) ?: graph.getAction(resId)
    // 현재 fragment의 id와 이동할 fragment의 id가 다르면 화면이동 실행 (같다는 건, 이미 이동이 된 후이기 때문)
    if (action != null && currentDestination?.id != action.destinationId) {
        navigate(resId, args, navOptions, navExtras)
    }
}

fun getMarketingDate(): String {
    val current = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("yy.MM.dd")
    return current.format(formatter)
}
