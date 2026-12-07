package com.zion830.threedollars.ui.map.ui.locationad

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import kotlin.math.ceil

class LocationAdIcon(val bitmap: Bitmap, val layout: LocationAdLayout)

object LocationAdIconRenderer {

    fun render(
        advertisement: Bitmap,
        advertisementDisplaySizePx: SizePx,
        shouldTrimAdvertisement: Boolean,
        dot: Bitmap,
        dotDisplaySizePx: SizePx,
    ): LocationAdIcon {
        val advertisementPixels = advertisement.toSoftwareBitmap()
        val dotPixels = dot.toSoftwareBitmap()
        val advertisementPlacement = trimmedPlacement(
            sourceWidth = advertisementPixels.width,
            sourceHeight = advertisementPixels.height,
            opaqueBounds = if (shouldTrimAdvertisement) advertisementPixels.opaqueBounds() else null,
            displaySize = advertisementDisplaySizePx,
        )
        val dotPlacement = trimmedPlacement(
            sourceWidth = dotPixels.width,
            sourceHeight = dotPixels.height,
            opaqueBounds = dotPixels.opaqueBounds(),
            displaySize = dotDisplaySizePx,
        )
        val layout = composeLocationAdLayout(advertisement = advertisementPlacement, dot = dotPlacement)
        val bitmap = Bitmap.createBitmap(
            ceil(layout.canvasSize.width).toInt().coerceAtLeast(1),
            ceil(layout.canvasSize.height).toInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        Canvas(bitmap).apply {
            drawBitmap(advertisementPixels, advertisementPlacement.crop.toRect(), layout.advertisementRect.toRectF(), paint)
            drawBitmap(dotPixels, dotPlacement.crop.toRect(), layout.dotRect.toRectF(), paint)
        }
        return LocationAdIcon(bitmap = bitmap, layout = layout)
    }

    private fun Bitmap.toSoftwareBitmap(): Bitmap =
        if (config == Bitmap.Config.HARDWARE) copy(Bitmap.Config.ARGB_8888, false) else this

    private fun Bitmap.opaqueBounds(): PixelBounds? {
        val pixels = IntArray(width * height)
        getPixels(pixels, 0, width, 0, 0, width, height)
        return findOpaqueBounds(width, height) { x, y -> pixels[y * width + x] ushr ALPHA_SHIFT }
    }

    private fun PixelBounds.toRect() = Rect(left, top, right, bottom)

    private fun RectPx.toRectF() = RectF(left, top, right, bottom)

    private const val ALPHA_SHIFT = 24
}
