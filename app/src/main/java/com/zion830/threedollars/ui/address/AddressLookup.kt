package com.zion830.threedollars.ui.address

import com.naver.maps.geometry.LatLng
import com.threedollar.domain.address.repository.AddressRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AddressLookup(
    private val addressRepository: AddressRepository,
    private val scope: CoroutineScope,
    private val settleMillis: Long = 0L,
) {
    private val _label = MutableStateFlow<AddressLabel>(AddressLabel.Loading)
    val label: StateFlow<AddressLabel> = _label.asStateFlow()

    private var lookupJob: Job? = null
    private var lookedUpLocation: LatLng? = null

    fun lookup(location: LatLng) {
        if (lookedUpLocation?.isSameSpotAs(location) == true) return
        lookedUpLocation = location
        lookupJob?.cancel()
        _label.value = AddressLabel.Loading
        lookupJob = scope.launch {
            delay(settleMillis)
            _label.value = addressRepository
                .getAddressByLocation(latitude = location.latitude, longitude = location.longitude)
                .toAddressLabel()
        }
    }

    fun show(address: String) {
        lookupJob?.cancel()
        lookedUpLocation = null
        _label.value = AddressLabel.Found(address)
    }

    fun clear() {
        lookupJob?.cancel()
        lookedUpLocation = null
        _label.value = AddressLabel.Loading
    }
}
