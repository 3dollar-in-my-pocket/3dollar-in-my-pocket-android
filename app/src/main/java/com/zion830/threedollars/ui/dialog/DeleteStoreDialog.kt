package com.zion830.threedollars.ui.dialog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.threedollar.common.analytics.ScreenName
import com.threedollar.common.base.BaseBottomSheetDialogFragment
import com.threedollar.domain.home.data.store.ReasonModel
import com.zion830.threedollars.R
import com.zion830.threedollars.databinding.DialogDeleteBinding
import zion830.com.common.base.onSingleClick

class DeleteStoreDialog : BaseBottomSheetDialogFragment<DialogDeleteBinding>() {
    override val screenName: ScreenName = ScreenName.REPORT_STORE

    private var reasons: List<ReasonModel> = emptyList()
    private var selectedReason: ReasonModel? = null
    private var onSubmit: ((ReasonModel) -> Unit)? = null

    fun setReportReasons(reasons: List<ReasonModel>) {
        this.reasons = reasons
    }

    fun setOnSubmitListener(listener: (ReasonModel) -> Unit) {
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
        if (reasons.isEmpty() || onSubmit == null) {
            dismissAllowingStateLoss()
            return
        }
        initReasons()
        initButton()
    }

    private fun initReasons() {
        reasons.forEach { reason ->
            val button = layoutInflater.inflate(R.layout.item_delete_store_reason, binding.rgReason, false) as RadioButton
            button.id = View.generateViewId()
            button.text = reason.description
            button.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) selectReason(reason)
            }
            binding.rgReason.addView(button)
        }
    }

    private fun selectReason(reason: ReasonModel) {
        selectedReason = reason
        binding.btnFinish.isEnabled = true
    }

    private fun initButton() {
        binding.ibClose.onSingleClick {
            dismiss()
        }
        binding.btnFinish.onSingleClick {
            val reason = selectedReason ?: return@onSingleClick
            onSubmit?.invoke(reason)
            dismiss()
        }
    }

    companion object {
        fun getInstance() = DeleteStoreDialog()
    }
}
