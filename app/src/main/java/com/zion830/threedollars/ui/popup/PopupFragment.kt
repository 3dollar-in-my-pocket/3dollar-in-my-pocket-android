package com.zion830.threedollars.ui.popup

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.threedollar.common.base.BaseFragment
import com.threedollar.common.ext.getCurrentDate
import com.threedollar.common.ext.loadImage
import com.threedollar.common.utils.SharedPrefUtils
import com.zion830.threedollars.databinding.FragmentPopupBinding
import com.zion830.threedollars.openAppLink
import dagger.hilt.android.AndroidEntryPoint
import zion830.com.common.base.onSingleClick
import javax.inject.Inject

@AndroidEntryPoint
class PopupFragment : BaseFragment<FragmentPopupBinding, PopupViewModel>() {

    @Inject
    lateinit var sharedPrefUtils: SharedPrefUtils

    override val viewModel: PopupViewModel by activityViewModels()

    override fun initView() {
        binding.run {
            viewModel.popups.value.firstOrNull()?.let {
                ivPopup.loadImage(it.image.url)
            }

            tvClose.onSingleClick {
                viewModel.sendClickClose()
                findNavController().navigateUp()
            }
            tvTodayNotPopup.onSingleClick {
                viewModel.sendClickDoNotShowToday()
                sharedPrefUtils.setTodayNotPopupDate(getCurrentDate())
                findNavController().navigateUp()
            }
            ivPopup.onSingleClick {
                val popup = viewModel.popups.value.firstOrNull() ?: return@onSingleClick
                viewModel.sendClickAdvertisement(popup.advertisementId.toString())
                requireContext().openAppLink(popup.link.type, popup.link.url)
                findNavController().navigateUp()
            }
        }
    }

    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): FragmentPopupBinding =
        FragmentPopupBinding.inflate(inflater, container, false)
}
