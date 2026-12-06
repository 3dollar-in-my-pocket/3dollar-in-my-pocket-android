package com.zion830.threedollars.ui.map.ui.locationad

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

data class PixelBounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top

    companion object {
        fun full(width: Int, height: Int) = PixelBounds(left = 0, top = 0, right = width, bottom = height)
    }
}

data class SizePx(val width: Float, val height: Float) {
    val isValid: Boolean get() = width > 0f && height > 0f
}

data class RectPx(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top

    fun contains(x: Float, y: Float, tolerance: Float = 0f): Boolean =
        x >= left - tolerance && x <= right + tolerance && y >= top - tolerance && y <= bottom + tolerance

    fun offset(dx: Float, dy: Float) = RectPx(left + dx, top + dy, right + dx, bottom + dy)
}

data class AnchorFraction(val x: Float, val y: Float) {
    companion object {
        val CENTER = AnchorFraction(0.5f, 0.5f)
    }
}

data class TrimmedPlacement(
    val crop: PixelBounds,
    val displaySize: SizePx,
    val anchor: AnchorFraction,
)

data class LocationAdLayout(
    val canvasSize: SizePx,
    val advertisementRect: RectPx,
    val dotRect: RectPx,
) {
    fun isVisibleAreaHit(offsetFromDotX: Float, offsetFromDotY: Float, iconRotationDegrees: Float, tolerancePx: Float): Boolean {
        val radians = Math.toRadians(-iconRotationDegrees.toDouble())
        val unrotatedX = (offsetFromDotX * cos(radians) - offsetFromDotY * sin(radians)).toFloat()
        val unrotatedY = (offsetFromDotX * sin(radians) + offsetFromDotY * cos(radians)).toFloat()
        val canvasX = unrotatedX + canvasSize.width / 2f
        val canvasY = unrotatedY + canvasSize.height / 2f
        return advertisementRect.contains(canvasX, canvasY, tolerancePx) || dotRect.contains(canvasX, canvasY, tolerancePx)
    }
}

fun findOpaqueBounds(width: Int, height: Int, alphaAt: (x: Int, y: Int) -> Int): PixelBounds? {
    var left = width
    var top = height
    var right = -1
    var bottom = -1
    for (y in 0 until height) {
        for (x in 0 until width) {
            if (alphaAt(x, y) > 0) {
                left = minOf(left, x)
                top = minOf(top, y)
                right = maxOf(right, x)
                bottom = maxOf(bottom, y)
            }
        }
    }
    if (right < 0) return null
    return PixelBounds(left = left, top = top, right = right + 1, bottom = bottom + 1)
}

fun trimmedPlacement(sourceWidth: Int, sourceHeight: Int, opaqueBounds: PixelBounds?, displaySize: SizePx): TrimmedPlacement {
    val full = PixelBounds.full(sourceWidth, sourceHeight)
    if (opaqueBounds == null || sourceWidth <= 0 || sourceHeight <= 0) {
        return TrimmedPlacement(crop = full, displaySize = displaySize, anchor = AnchorFraction.CENTER)
    }
    val trimmedSize = SizePx(
        width = displaySize.width * opaqueBounds.width / sourceWidth,
        height = displaySize.height * opaqueBounds.height / sourceHeight,
    )
    val anchor = AnchorFraction(
        x = (sourceWidth / 2f - opaqueBounds.left) / opaqueBounds.width,
        y = (sourceHeight / 2f - opaqueBounds.top) / opaqueBounds.height,
    )
    return TrimmedPlacement(crop = opaqueBounds, displaySize = trimmedSize, anchor = anchor)
}

fun composeLocationAdLayout(advertisement: TrimmedPlacement, dot: TrimmedPlacement): LocationAdLayout {
    val advertisementAroundDot = advertisement.rectAroundAnchor()
    val dotAroundDot = dot.rectAroundAnchor()
    val halfWidth = max(advertisementAroundDot.maxAbsX(), dotAroundDot.maxAbsX())
    val halfHeight = max(advertisementAroundDot.maxAbsY(), dotAroundDot.maxAbsY())
    return LocationAdLayout(
        canvasSize = SizePx(width = halfWidth * 2f, height = halfHeight * 2f),
        advertisementRect = advertisementAroundDot.offset(halfWidth, halfHeight),
        dotRect = dotAroundDot.offset(halfWidth, halfHeight),
    )
}

private fun TrimmedPlacement.rectAroundAnchor(): RectPx {
    val left = -anchor.x * displaySize.width
    val top = -anchor.y * displaySize.height
    return RectPx(left = left, top = top, right = left + displaySize.width, bottom = top + displaySize.height)
}

private fun RectPx.maxAbsX(): Float = max(abs(left), abs(right))

private fun RectPx.maxAbsY(): Float = max(abs(top), abs(bottom))

data class AdvertisementIconSpec(val displaySizeDp: SizePx, val shouldTrim: Boolean)

val FALLBACK_ADVERTISEMENT_SIZE_DP = SizePx(width = 44f, height = 48f)

fun advertisementIconSpec(serverWidthDp: Int, serverHeightDp: Int): AdvertisementIconSpec {
    val serverSize = SizePx(width = serverWidthDp.toFloat(), height = serverHeightDp.toFloat())
    if (!serverSize.isValid) return AdvertisementIconSpec(displaySizeDp = FALLBACK_ADVERTISEMENT_SIZE_DP, shouldTrim = false)
    return AdvertisementIconSpec(displaySizeDp = serverSize, shouldTrim = true)
}
