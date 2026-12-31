package com.zion830.threedollars.ui.interestarea.ui

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import base.compose.ColorWhite
import base.compose.Pink
import base.compose.Red
import com.naver.maps.geometry.LatLng
import com.naver.maps.map.CameraUpdate
import com.naver.maps.map.MapView
import com.naver.maps.map.NaverMap
import com.naver.maps.map.NaverMapOptions
import com.naver.maps.map.overlay.CircleOverlay

private const val CIRCLE_FILL_ALPHA = 0.2f
private val CirclePadding = 13.dp
private val CenterDotSize = 12.dp
private val CenterDotBorder = 2.dp

@Composable
internal fun InterestAreaPreviewMap(
    center: LatLng,
    radiusMeters: Int,
    modifier: Modifier = Modifier,
) {
    val mapView = rememberPreviewMapView()
    val circlePaddingPx = with(LocalDensity.current) { CirclePadding.roundToPx() }
    val circleOutlinePx = with(LocalDensity.current) { 1.dp.roundToPx() }
    var naverMap by remember { mutableStateOf<NaverMap?>(null) }
    val circle = remember { CircleOverlay() }

    LaunchedEffect(mapView) { mapView.getMapAsync { naverMap = it } }
    LaunchedEffect(naverMap, center, radiusMeters) {
        val map = naverMap ?: return@LaunchedEffect
        circle.center = center
        circle.radius = radiusMeters.toDouble()
        circle.color = Pink.copy(alpha = CIRCLE_FILL_ALPHA).toArgb()
        circle.outlineColor = Pink.toArgb()
        circle.outlineWidth = circleOutlinePx
        circle.map = map
        map.moveCamera(CameraUpdate.fitBounds(circle.bounds, circlePaddingPx))
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        AndroidView(factory = { mapView }, modifier = Modifier.matchParentSize())
        Box(
            modifier = Modifier
                .size(CenterDotSize)
                .background(Red, CircleShape)
                .border(CenterDotBorder, ColorWhite, CircleShape),
        )
    }
}

@Composable
private fun rememberPreviewMapView(): MapView {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val mapView = remember {
        MapView(
            context,
            NaverMapOptions()
                .useTextureView(true)
                .allGesturesEnabled(false)
                .zoomControlEnabled(false)
                .scaleBarEnabled(false)
                .compassEnabled(false)
                .logoClickEnabled(false),
        ).apply { onCreate(Bundle()) }
    }
    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapView.onPause()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) mapView.onStop()
            mapView.onDestroy()
        }
    }
    return mapView
}
