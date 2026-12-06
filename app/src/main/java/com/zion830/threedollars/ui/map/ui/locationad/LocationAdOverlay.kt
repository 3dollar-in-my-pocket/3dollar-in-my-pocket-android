package com.zion830.threedollars.ui.map.ui.locationad

import android.content.Context
import android.graphics.PointF
import com.naver.maps.map.NaverMap
import com.naver.maps.map.overlay.LocationOverlay
import com.naver.maps.map.overlay.Marker
import com.naver.maps.map.overlay.OverlayImage
import com.zion830.threedollars.utils.urlToBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LocationAdOverlay {

    suspend fun createIcon(context: Context, imageUrl: String, serverWidthDp: Int, serverHeightDp: Int): LocationAdIcon =
        withContext(Dispatchers.IO) {
            val iconSpec = advertisementIconSpec(serverWidthDp = serverWidthDp, serverHeightDp = serverHeightDp)
            val density = context.resources.displayMetrics.density
            val dot = LocationOverlay.DEFAULT_ICON
            LocationAdIconRenderer.render(
                advertisement = imageUrl.urlToBitmap().get(),
                advertisementDisplaySizePx = SizePx(
                    width = iconSpec.displaySizeDp.width * density,
                    height = iconSpec.displaySizeDp.height * density,
                ),
                shouldTrimAdvertisement = iconSpec.shouldTrim,
                dot = requireNotNull(dot.getBitmap(context)),
                dotDisplaySizePx = SizePx(
                    width = dot.getIntrinsicWidth(context).toFloat(),
                    height = dot.getIntrinsicHeight(context).toFloat(),
                ),
            )
        }

    fun apply(
        map: NaverMap,
        icon: LocationAdIcon,
        lastTouchPoint: () -> PointF?,
        onAdvertisementTapped: () -> Unit,
    ) {
        map.locationOverlay.apply {
            this.icon = OverlayImage.fromBitmap(icon.bitmap)
            iconWidth = icon.bitmap.width
            iconHeight = icon.bitmap.height
            anchor = PointF(AnchorFraction.CENTER.x, AnchorFraction.CENTER.y)
            setOnClickListener {
                val touchPoint = lastTouchPoint()
                if (touchPoint == null || map.isVisibleAdvertisementTouched(icon.layout, touchPoint)) {
                    onAdvertisementTapped()
                    true
                } else {
                    map.performClickOnMarkerBelow(touchPoint)
                }
            }
        }
    }

    private fun NaverMap.isVisibleAdvertisementTouched(layout: LocationAdLayout, touchPoint: PointF): Boolean {
        val dotOnScreen = projection.toScreenLocation(locationOverlay.position)
        return layout.isVisibleAreaHit(
            offsetFromDotX = touchPoint.x - dotOnScreen.x,
            offsetFromDotY = touchPoint.y - dotOnScreen.y,
            iconRotationDegrees = locationOverlay.bearing - cameraPosition.bearing.toFloat(),
            tolerancePx = uiSettings.pickTolerance.toFloat(),
        )
    }

    private fun NaverMap.performClickOnMarkerBelow(touchPoint: PointF): Boolean {
        val markerBelow = pickAll(touchPoint, uiSettings.pickTolerance).firstOrNull { it is Marker } as? Marker
        return markerBelow?.performClick() ?: false
    }
}
