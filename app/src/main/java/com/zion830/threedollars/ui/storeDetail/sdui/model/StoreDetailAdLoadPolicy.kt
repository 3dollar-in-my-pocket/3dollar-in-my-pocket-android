package com.zion830.threedollars.ui.storeDetail.sdui.model

import android.view.View

object StoreDetailAdLoadPolicy {

    fun initial(isDisplayed: Boolean): Boolean = isDisplayed

    fun next(canLoad: Boolean, isDisplayed: Boolean): Boolean = canLoad || isDisplayed

    fun bannerVisibility(isDisplayed: Boolean): Int = if (isDisplayed) View.VISIBLE else View.INVISIBLE
}
