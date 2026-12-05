package com.threedollar.network.data.poll.response


import com.google.gson.annotations.SerializedName

data class PollPolicyApiResponse(
    @SerializedName("createPolicy")
    var createPolicy: CreatePolicy? = null
) {
    data class CreatePolicy(
        @SerializedName("currentCount")
        var currentCount: Int? = null,
        @SerializedName("limitCount")
        var limitCount: Int? = null,
        @SerializedName("pollRetentionDays")
        var pollRetentionDays: Int? = null
    )
}