package com.threedollar.common.listener

import androidx.fragment.app.FragmentActivity

interface MyFragmentStarter {
    fun addMyFragments(activity: FragmentActivity, myFragments: MyFragments)
}

sealed class MyFragments {
    object MyPageSetting : MyFragments()
    object MyStore : MyFragments()
    object MyReview : MyFragments()
    object MyMedal : MyFragments()
    object MyVisitHistory : MyFragments()
}
