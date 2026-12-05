package com.zion830.threedollars.ui.map.ui

import android.view.ViewGroup
import androidx.core.view.isVisible
import com.naver.maps.geometry.LatLng
import com.naver.maps.map.NaverMap
import com.naver.maps.map.UiSettings
import com.zion830.threedollars.utils.SizeUtils
import com.zion830.threedollars.core.designsystem.R as DesignSystemR

class FullScreenNaverMapFragment : NaverMapFragment() {
    override fun onMapReady(map: NaverMap) {
        super.onMapReady(map)
        binding.btnFindLocation.isVisible = true
        map.uiSettings.hideLogo()
        val params = binding.btnFindLocation.layoutParams as ViewGroup.MarginLayoutParams
        params.setMargins(0, 0, 0, SizeUtils.dpToPx(32f))
        binding.btnFindLocation.layoutParams = params
    }

    private fun UiSettings.hideLogo() {
        setLogoMargin(0, SizeUtils.dpToPx(300f), SizeUtils.dpToPx(300f), 0)
    }

    fun initMap(latLng: LatLng, isClosed: Boolean) {
        moveCamera(latLng)
        addMarker(if (isClosed) DesignSystemR.drawable.ic_mappin_focused_off else DesignSystemR.drawable.ic_mappin_focused_on, latLng)
    }
}