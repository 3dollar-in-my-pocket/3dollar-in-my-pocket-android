package com.zion830.threedollars.ui.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.threedollar.domain.home.data.store.DeleteType
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseBottomSheetDialogFragment
import com.threedollar.common.ext.textPartColor
import com.zion830.threedollars.R
import com.zion830.threedollars.core.designsystem.R as DesignSystemR
import com.zion830.threedollars.databinding.DialogDeleteBinding
import zion830.com.common.base.onSingleClick

class DeleteStoreDialog : BaseBottomSheetDialogFragment<DialogDeleteBinding>() {
    override val screenName: ScreenName = ScreenName.REPORT_STORE

    private lateinit var deleteType: DeleteType
    private var onSubmit: ((DeleteType) -> Unit)? = null

    fun setOnSubmitListener(listener: (DeleteType) -> Unit) {
        onSubmit = listener
    }
    override fun getFragmentBinding(inflater: LayoutInflater, container: ViewGroup?): DialogDeleteBinding =
        DialogDeleteBinding.inflate(inflater, container, false)

    override fun setupRatio(bottomSheetDialog: BottomSheetDialog) {
        val bottomSheet =
            bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) as View
        val behavior = BottomSheetBehavior.from<View>(bottomSheet)
        behavior.maxHeight = 100
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun initView() {
        binding.tvTitle2.textPartColor("3건 이상", requireContext().getColor(DesignSystemR.color.gray80))

        initButton()
    }

    private fun initButton() {
        binding.ibClose.onSingleClick {
            dismiss()
        }
        binding.btnFinish.onSingleClick {
            onSubmit?.invoke(deleteType)
            dismiss()
        }
        binding.rgReason.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.btn_reason1 -> {
                    binding.btnFinish.isEnabled = true
                    deleteType = DeleteType.NOSTORE
                }

                R.id.btn_reason2 -> {
                    binding.btnFinish.isEnabled = true
                    deleteType = DeleteType.WRONGNOPOSITION
                }

                R.id.btn_reason3 -> {
                    binding.btnFinish.isEnabled = true
                    deleteType = DeleteType.OVERLAPSTORE
                }
            }
        }
    }

    companion object {
        fun getInstance() = DeleteStoreDialog()
    }
}
