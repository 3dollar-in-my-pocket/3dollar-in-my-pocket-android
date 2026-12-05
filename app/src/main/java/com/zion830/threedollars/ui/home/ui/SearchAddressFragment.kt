package com.zion830.threedollars.ui.home.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.PagingData
import androidx.recyclerview.widget.RecyclerView
import base.compose.AppSearchField
import com.google.android.gms.ads.AdRequest
import com.naver.maps.geometry.LatLng
import com.threedollar.common.analytics.LogManager
import com.threedollar.common.analytics.ParameterName
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseFragment
import com.threedollar.common.R as CommonR
import com.threedollar.common.listener.OnItemClickListener
import com.threedollar.common.utils.Constants
import com.threedollar.domain.address.model.AddressPlaceModel
import com.threedollar.domain.home.data.place.PlaceModel
import com.threedollar.domain.home.request.PlaceRequest
import com.zion830.threedollars.databinding.FragmentSearchByAddressBinding
import com.zion830.threedollars.ui.home.adapter.RecentSearchAdapter
import com.zion830.threedollars.ui.home.adapter.SearchAddressRecyclerAdapter
import com.zion830.threedollars.ui.home.viewModel.HomeViewModel
import com.zion830.threedollars.ui.home.viewModel.SearchAddressViewModel
import com.zion830.threedollars.utils.showToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import zion830.com.common.base.onSingleClick

@AndroidEntryPoint
class SearchAddressFragment : BaseFragment<FragmentSearchByAddressBinding, HomeViewModel>() {

    override val viewModel: HomeViewModel by activityViewModels()

    private val searchViewModel: SearchAddressViewModel by activityViewModels()

    private lateinit var searchAddressRecyclerAdapter: SearchAddressRecyclerAdapter

    private lateinit var recentSearchAdapter: RecentSearchAdapter

    override fun initView() {
        initSearchField()
        searchViewModel.getPlace()

        initAdapter()
        initButton()
        initFlow()
        initAdmob()
    }

    private fun initSearchField() {
        binding.searchFieldComposeView.apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                var keyword by rememberSaveable { mutableStateOf("") }
                AppSearchField(
                    value = keyword,
                    onValueChange = {
                        keyword = it
                        onSearchKeywordChanged(it)
                    },
                    placeholder = stringResource(CommonR.string.search_by_address_hint),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                )
                LaunchedEffect(Unit) {
                    if (keyword.isNotEmpty()) onSearchKeywordChanged(keyword)
                }
            }
        }
    }

    private fun onSearchKeywordChanged(keyword: String) {
        if (keyword.isEmpty()) {
            binding.recentSearchLinearLayout.isVisible = true
            binding.searchResultLinearLayout.isVisible = false
        } else {
            binding.recentSearchLinearLayout.isVisible = false
            binding.searchResultLinearLayout.isVisible = true
            searchViewModel.updateSearchAddress(keyword)
        }
    }

    override fun sendPageView(screen: ScreenName, extraParameters: Map<ParameterName, Any>) {
        LogManager.sendPageView(ScreenName.SEARCH_ADDRESS, this::class.java.simpleName)
    }

    private fun initAdapter() {
        searchAddressRecyclerAdapter = SearchAddressRecyclerAdapter(object : OnItemClickListener<AddressPlaceModel> {
            override fun onClick(item: AddressPlaceModel) {
                searchViewModel.sendClickAddress("SEARCH")

                val location = LatLng(item.latitude, item.longitude)
                searchViewModel.postPlace(
                    placeRequest = PlaceRequest(
                        location = PlaceRequest.Location(latitude = location.latitude, longitude = location.longitude),
                        placeName = item.placeName,
                        addressName = item.jibunAddress.orEmpty(),
                        roadAddressName = item.roadAddress.orEmpty()
                    )
                )
                searchViewModel.selectPlace(location, item.placeName)
                activity?.supportFragmentManager?.popBackStack()
                searchViewModel.clear()
            }
        })
        binding.rvSearchResult.adapter = searchAddressRecyclerAdapter
        binding.rvSearchResult.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 0 && !recyclerView.canScrollVertically(1)) searchViewModel.loadNextPage()
            }
        })

        recentSearchAdapter = RecentSearchAdapter(searchClickListener = object : OnItemClickListener<PlaceModel> {
            override fun onClick(item: PlaceModel) {
                searchViewModel.sendClickAddress("RECENT")

                val location = LatLng(item.location.latitude, item.location.longitude)
                searchViewModel.postPlace(
                    placeRequest = PlaceRequest(
                        location = PlaceRequest.Location(latitude = location.latitude, longitude = location.longitude),
                        placeName = item.placeName,
                        addressName = item.addressName,
                        roadAddressName = item.roadAddressName
                    )
                )
                searchViewModel.selectPlace(location, item.placeName)
                activity?.supportFragmentManager?.popBackStack()
                searchViewModel.clear()
            }
        },
            deleteClickListener = object : OnItemClickListener<PlaceModel> {
                override fun onClick(item: PlaceModel) {
                    searchViewModel.deletePlace(item.placeId)
                }
            }
        )

        binding.recentSearchRecyclerView.adapter = recentSearchAdapter
    }

    private fun initButton() {
        binding.btnBack.onSingleClick {
            requireActivity().onBackPressed()
        }
    }

    @OptIn(FlowPreview::class)
    private fun initFlow() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.CREATED) {
                launch {
                    viewModel.serverError.collect {
                        it?.let {
                            showToast(it)
                        }
                    }
                }
                launch {
                    searchViewModel.searchResult.collect {
                        searchAddressRecyclerAdapter.submitList(it?.places.orEmpty())
                        binding.tvEmpty.isVisible = it?.places.isNullOrEmpty()
                    }
                }
                launch {
                    searchViewModel.searchAddress.debounce(1000L).collect {
                        searchViewModel.search(it)
                    }
                }
                launch {
                    searchViewModel.recentSearchPagingData.collectLatest {
                        it?.let { pagingData ->
                            recentSearchAdapter.submitData(PagingData.empty())
                            recentSearchAdapter.submitData(pagingData)
                            binding.recentSearchRecyclerView.postDelayed({
                                binding.recentSearchRecyclerView.smoothScrollToPosition(0)
                            }, 500)
                        }
                    }
                }
            }
        }
    }

    private fun initAdmob() {
        val adRequest = AdRequest.Builder().build()
        binding.admob.loadAd(adRequest)
    }

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): FragmentSearchByAddressBinding =
        FragmentSearchByAddressBinding.inflate(inflater, container, false)

    companion object {
        fun newInstance() = SearchAddressFragment()
    }
}
