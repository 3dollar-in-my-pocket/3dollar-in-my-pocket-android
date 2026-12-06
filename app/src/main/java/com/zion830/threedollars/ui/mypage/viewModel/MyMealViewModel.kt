package com.zion830.threedollars.ui.mypage.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.threedollar.domain.my.model.MedalModel
import com.threedollar.domain.my.model.UserInfoUpdateModel
import com.threedollar.domain.my.repository.MyRepository
import com.threedollar.common.analytics.ClickEvent
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.LogObjectId
import com.threedollar.common.analytics.LogObjectType
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseViewModel
import com.zion830.threedollars.datasource.UserDataSource
import com.zion830.threedollars.datasource.model.v2.response.my.Medal
import com.zion830.threedollars.ui.mypage.adapter.MyMedal
import com.zion830.threedollars.ui.mypage.adapter.buildMyMedals
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.threedollar.common.R as CommonR

@HiltViewModel
class MyMealViewModel @Inject constructor(private val userDataSource: UserDataSource, private val myRepository: MyRepository) : BaseViewModel() {

    override val screenName: ScreenName = ScreenName.MY_MEDAL

    private val _selectedMedal: MutableLiveData<MedalModel?> = MutableLiveData()
    val selectedMedal: LiveData<MedalModel?> = _selectedMedal

    private val _myMedals: MutableLiveData<List<MyMedal>> = MutableLiveData()
    val myMedals: LiveData<List<MyMedal>> = _myMedals

    private val _allMedals: MutableLiveData<List<Medal>> = MutableLiveData()
    val allMedals: LiveData<List<Medal>> = _allMedals

    init {
        requestMyMedals()
    }

    private suspend fun loadAllMedals(): List<Medal> {
        _allMedals.value?.takeIf { it.isNotEmpty() }?.let { return it }
        val response = userDataSource.getMedals()
        val medals = if (response.isSuccessful) response.body()?.data.orEmpty() else emptyList()
        _allMedals.postValue(medals)
        return medals
    }

    fun requestMyMedals() {
        viewModelScope.launch(Dispatchers.IO + coroutineExceptionHandler) {
            val allMedals = loadAllMedals()
            myRepository.getUserInfo(includeActivities = false).collect { response ->
                val userInfo = response.data
                if (response.ok && userInfo != null) {
                    _selectedMedal.postValue(userInfo.medal)
                    _myMedals.postValue(buildMyMedals(allMedals, userInfo))
                } else {
                    _msgTextId.postValue(CommonR.string.connection_failed)
                }
            }
        }
    }

    fun updateMedal(medalId: Int) {
        viewModelScope.launch(Dispatchers.IO + coroutineExceptionHandler) {
            myRepository.patchUserInfo(UserInfoUpdateModel(representativeMedalId = medalId)).collect {
                if (it.ok) {
                    requestMyMedals()
                } else {
                    _msgTextId.postValue(CommonR.string.error_change_medal)
                    _msgTextId.postValue(-1)
                }
            }
        }
    }

    fun sendClickMedal(medalId: Int) {
        LogManager.sendEvent(
            ClickEvent(
                screen = ScreenName.MY_MEDAL,
                objectType = LogObjectType.MEDAL,
                objectId = LogObjectId.MEDAL,
                additionalParams = mapOf(
                    ParameterName.MEDAL_ID to medalId.toString()
                )
            )
        )
    }
}
