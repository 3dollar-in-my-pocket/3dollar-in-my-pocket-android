package com.zion830.threedollars.ui.storeDetail.user.ui

import android.app.Activity
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.threedollar.domain.home.data.store.UserStoreModel
import com.zion830.threedollars.ui.storeDetail.user.model.StoreCertificationProgress
import com.naver.maps.geometry.LatLng
import com.threedollar.common.base.BaseFragment
import com.threedollar.common.ext.addNewFragment
import com.threedollar.common.ext.loadImage
import com.threedollar.common.ext.textPartTypeface
import com.zion830.threedollars.R
import com.zion830.threedollars.databinding.LayoutCertificationBinding
import com.zion830.threedollars.ui.map.ui.StoreCertificationNaverMapFragment
import com.zion830.threedollars.ui.storeDetail.user.ui.StoreCertificationAvailableFragment.Companion.MIN_DISTANCE
import com.zion830.threedollars.ui.storeDetail.user.viewModel.StoreCertificationViewModel
import com.zion830.threedollars.utils.NaverMapUtils
import com.zion830.threedollars.utils.SizeUtils
import com.zion830.threedollars.utils.isPreciseLocationAvailable
import dagger.hilt.android.AndroidEntryPoint
import zion830.com.common.base.onSingleClick
import zion830.com.common.ext.isNotNullOrEmpty
import kotlin.math.min
import com.threedollar.common.R as CommonR

@AndroidEntryPoint
class StoreCertificationFragment : BaseFragment<LayoutCertificationBinding, StoreCertificationViewModel>() {

    override val viewModel: StoreCertificationViewModel by viewModels()

    private lateinit var naverMapFragment: StoreCertificationNaverMapFragment

    private var progress: Int = 0

    private var minX: Float = 0f
    private var maxWidth: Int = 0

    private val userStoreModel: UserStoreModel? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getSerializable(USER_STORE_MODEL, UserStoreModel::class.java)
        } else {
            arguments?.getSerializable(USER_STORE_MODEL) as? UserStoreModel
        }
    }
    private val finishActivityOnClose: Boolean by lazy {
        arguments?.getBoolean(FINISH_ACTIVITY_ON_CLOSE, false) ?: false
    }

    override fun initView() {
        minX = binding.progressIndicator.x
        maxWidth = binding.viewProgressBackground.measuredWidth - SizeUtils.dpToPx(8f)
        binding.progressIndicator.layoutParams.width = 0

        initMap()
        initTextView()
        initImageView()
        initButton()

        viewModel.needUpdate.observe(viewLifecycleOwner) {
            naverMapFragment.updateMyLatestLocation { location ->
                bindDistance(location.takeIf { isPreciseLocationAvailable() })
                val temp = progress
                binding.ivProgress.x = min(minX, binding.ivProgress.x + (maxWidth * ((temp - progress) / 100.0)).toInt())
            }
        }
    }

    private fun initMap() {
        val storeLatLng = LatLng(
            userStoreModel?.location?.latitude ?: 0.0,
            userStoreModel?.location?.longitude ?: 0.0
        )
        naverMapFragment = StoreCertificationNaverMapFragment.newInstance(latLng = storeLatLng)
        activity?.supportFragmentManager?.beginTransaction()?.replace(R.id.map_container, naverMapFragment)?.commit()
    }

    private fun initButton() {
        binding.ibClose.onSingleClick {
            closeCertificationFlow()
        }
    }

    private fun bindDistance(it: LatLng?): Float {
        val storeLatLng = LatLng(
            userStoreModel?.location?.latitude ?: 0.0,
            userStoreModel?.location?.longitude ?: 0.0
        )

        val distance = NaverMapUtils.calculateDistance(it, storeLatLng)

        if (distance <= MIN_DISTANCE) {
            startCertification()
        }
        binding.tvDistance.text = getString(CommonR.string.certification_distance, distance.toInt())
        progress = StoreCertificationProgress.percent(distance)
        binding.progressIndicator.progress = progress
        return distance
    }

    private fun startCertification() {
        requireActivity().supportFragmentManager.popBackStack()
        requireActivity().supportFragmentManager.addNewFragment(
            R.id.container,
            StoreCertificationAvailableFragment.getInstance(userStoreModel, finishActivityOnClose),
            StoreCertificationAvailableFragment::class.java.name,
            false
        )
    }

    private fun closeCertificationFlow() {
        if (finishActivityOnClose) {
            requireActivity().setResult(Activity.RESULT_CANCELED)
            requireActivity().finish()
        } else {
            requireActivity().supportFragmentManager.popBackStack()
        }
    }

    private fun initTextView() {
        binding.tvTitle.textPartTypeface("가게 근처", Typeface.BOLD)
        binding.storeNameTextView.text = userStoreModel?.name
        binding.storeCategoryTextView.text = userStoreModel?.categories?.joinToString(" ") { "#${it.name}" }
    }

    private fun initImageView() {
        if (userStoreModel?.categories.isNotNullOrEmpty()) {
            binding.ivCategory.loadImage(userStoreModel?.categories?.first()?.imageUrl)
            binding.ivEnd.loadImage(userStoreModel?.categories?.first()?.imageUrl)
        }
    }

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): LayoutCertificationBinding =
        LayoutCertificationBinding.inflate(inflater, container, false)

    companion object {
        private const val USER_STORE_MODEL = "userStoreModel"
        private const val FINISH_ACTIVITY_ON_CLOSE = "finishActivityOnClose"

        fun getInstance(
            userStoreModel: UserStoreModel?,
            finishActivityOnClose: Boolean = false,
        ) = StoreCertificationFragment().apply {
            val bundle = Bundle().apply {
                putBoolean(FINISH_ACTIVITY_ON_CLOSE, finishActivityOnClose)
                userStoreModel?.let {
                    putSerializable(USER_STORE_MODEL, userStoreModel)
                }
            }
            arguments = bundle
        }
    }
}
