package com.threedollar.network.data.poll.request


import com.google.gson.annotations.SerializedName

data class PollReportCreateApiRequest(
    @SerializedName("reason")
    val reason: String,
    @SerializedName("reasonDetail")
    val reasonDetail: String? = null
)