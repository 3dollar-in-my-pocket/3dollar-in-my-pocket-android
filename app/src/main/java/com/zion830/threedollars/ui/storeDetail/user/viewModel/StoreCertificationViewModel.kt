package com.zion830.threedollars.ui.storeDetail.user.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.naver.maps.geometry.LatLng
import com.threedollar.domain.home.repository.HomeRepository
import com.threedollar.domain.store.repository.StoreRepository
import com.threedollar.common.analytics.ClickEvent
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.LogObjectId
import com.threedollar.common.analytics.LogObjectType
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseViewModel
import com.threedollar.domain.home.data.store.UserStoreModel
import com.zion830.threedollars.storereview.StoreReviewPromptTrigger
import com.zion830.threedollars.storereview.StoreReviewPrompter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoreCertificationViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val storeRepository: StoreRepository,
    private val storeReviewPrompter: StoreReviewPrompter,
) : BaseViewModel() {

    override val screenName: ScreenName = ScreenName.VISIT_STORE

    private val _storeVisitResult = MutableSharedFlow<Boolean>()
    val storeVisitResult: SharedFlow<Boolean> get() = _storeVisitResult

    private val _needUpdate = MutableLiveData<Boolean>()
    val needUpdate: LiveData<Boolean> get() = _needUpdate

    init {
        viewModelScope.launch {
            while (true) {
                _needUpdate.value = true
                delay(2000L)
            }
        }
    }

    private val _certificationStore = MutableSharedFlow<UserStoreModel?>(replay = 1)

    val certificationStore: SharedFlow<UserStoreModel?> get() = _certificationStore

    fun loadCertificationStore(storeId: Int, deviceLocation: LatLng?) {
        viewModelScope.launch {
            storeRepository.getStore(
                storeId = storeId.toString(),
                lat = deviceLocation?.latitude,
                lng = deviceLocation?.longitude,
            ).onSuccess { store ->
                _certificationStore.emit(store)
            }.onFailure { throwable ->
                _serverError.emit(throwable.message)
                _certificationStore.emit(null)
            }
        }
    }

    fun postStoreVisit(storeId: Int, isExist: Boolean) {
        showLoading()
        viewModelScope.launch(coroutineExceptionHandler) {
            homeRepository.postStoreVisit(storeId, if (isExist) "EXISTS" else "NOT_EXISTS").collect {
                StoreReviewPromptTrigger.afterVisitCertified(isSuccess = it.ok, isExist = isExist)?.let(storeReviewPrompter::request)
                _storeVisitResult.emit(it.ok)
                if (!it.ok) _serverError.emit(it.message)
                hideLoading()
            }
        }
    }

    fun sendClickVisitSuccess() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.VISIT_SUCCESS
            )
        )
    }

    fun sendClickVisitFail() {
        LogManager.sendEvent(
            ClickEvent(
                screen = screenName,
                objectType = LogObjectType.BUTTON,
                objectId = LogObjectId.VISIT_FAIL
            )
        )
    }
}
