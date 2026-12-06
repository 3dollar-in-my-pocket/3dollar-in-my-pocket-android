package com.zion830.threedollars.core.ui.component

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.Window
import android.widget.TextView
import com.zion830.threedollars.core.ui.R

class LoadingDialog private constructor(private val context: Context) {
    
    private var dialog: Dialog? = null
    
    fun show(message: String = "로딩 중...") {
        if (dialog?.isShowing == true) return
        
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_loading_progress, null)
        val tvMessage = view.findViewById<TextView>(R.id.tvMessage)
        tvMessage.text = message
        
        dialog = Dialog(context).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(view)
            setCancelable(false)
            setCanceledOnTouchOutside(false)
            
            window?.apply {
                setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                setDimAmount(0.3f)
            }
        }
        
        try {
            dialog?.show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    fun dismiss() {
        try {
            dialog?.dismiss()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            dialog = null
        }
    }
    
    val isShowing: Boolean
        get() = dialog?.isShowing == true
    
    companion object {
        @Volatile
        private var INSTANCE: LoadingDialog? = null
        
        fun getInstance(context: Context): LoadingDialog {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LoadingDialog(context).also { INSTANCE = it }
            }
        }
        
        fun show(context: Context) {
            getInstance(context).show()
        }
        
        fun dismiss(context: Context) {
            getInstance(context).dismiss()
        }
    }
}