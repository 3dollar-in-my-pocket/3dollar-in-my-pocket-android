package com.zion830.threedollars.ui.home.viewModel

import android.util.Log
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.naver.maps.geometry.LatLng
import com.threedollar.common.analytics.ClickEvent
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.LogObjectId
import com.threedollar.common.analytics.LogObjectType
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseViewModel
import com.threedollar.domain.address.repository.AddressRepository
import com.threedollar.domain.home.data.place.PlaceModel
import com.threedollar.domain.home.repository.HomeRepository
import com.threedollar.domain.home.request.PlaceRequest
import com.threedollar.domain.home.request.PlaceType
import com.zion830.threedollars.ui.address.AddressSearchResult
import com.zion830.threedollars.ui.address.SearchedPlace
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchAddressViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val addressRepository: AddressRepository,
) : BaseViewModel() {

    private val _searchResult: MutableStateFlow<AddressSearchResult?> = MutableStateFlow(null)
    val searchResult: StateFlow<AddressSearchResult?> get() = _searchResult

    private val _selectedPlace = Channel<SearchedPlace>(Channel.BUFFERED)
    val selectedPlace = _selectedPlace.receiveAsFlow()

    private val _searchAddress = MutableStateFlow("")
    val searchAddress: StateFlow<String> get() = _searchAddress

    private val _recentSearchPagingData = MutableStateFlow<PagingData<PlaceModel>?>(null)
    val recentSearchPagingData: StateFlow<PagingData<PlaceModel>?> get() = _recentSearchPagingData

    private var searchJob: Job? = null

    fun search(keyword: String) {
        searchJob?.cancel()
        val query = keyword.trim().take(MAX_QUERY_LENGTH)
        if (query.isEmpty()) {
            _searchResult.value = null
            return
        }
        searchJob = viewModelScope.launch(coroutineExceptionHandler) {
            _searchResult.value = addressRepository.searchByKeyword(query = query, cursor = null).fold(
                onSuccess = { AddressSearchResult.firstPage(query, it) },
                onFailure = { AddressSearchResult.empty(query) },
            )
        }
    }

    fun loadNextPage() {
        val current = _searchResult.value ?: return
        val cursor = current.nextCursor ?: return
        if (searchJob?.isActive == true) return
        searchJob = viewModelScope.launch(coroutineExceptionHandler) {
            addressRepository.searchByKeyword(query = current.query, cursor = cursor).onSuccess { page ->
                _searchResult.value = current.append(page)
            }
        }
    }

    fun updateSearchAddress(query: String) {
        _searchAddress.value = query
    }

    fun selectPlace(location: LatLng, placeName: String) {
        viewModelScope.launch {
            _selectedPlace.send(SearchedPlace(location = location, placeName = placeName))
        }
    }

    fun clear() {
        searchJob?.cancel()
        _searchResult.value = null
    }

    fun getPlace() {
        viewModelScope.launch {
            homeRepository.getPlace(placeType = PlaceType.RECENT_SEARCH).cachedIn(viewModelScope).collect {
                _recentSearchPagingData.value = it
            }
        }
    }

    fun postPlace(placeRequest: PlaceRequest) {
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.postPlace(placeRequest = placeRequest, placeType = PlaceType.RECENT_SEARCH).collect {
                Log.d("postPlace", it.data.toString())
            }
        }
    }

    fun deletePlace(placeId: String) {
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.deletePlace(placeType = PlaceType.RECENT_SEARCH, placeId = placeId).collect {
                getPlace()
            }
        }
    }

    fun sendClickAddress(value: String) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.SEARCH_ADDRESS,
                objectType = LogObjectType.MENU,
                objectId = LogObjectId.ADDRESS,
                additionalParams = mapOf(
                    ParameterName.VALUE to value
                )
            )
        )
    }

    private companion object {
        const val MAX_QUERY_LENGTH = 80
    }
}
