package com.threedollar.network.data.poll.request


import com.google.gson.annotations.SerializedName

data class PollCreateApiRequest(
    @SerializedName("categoryId")
    val categoryId: String,
    @SerializedName("options")
    val options: List<Option?>,
    @SerializedName("startDateTime")
    val startDateTime: String,
    @SerializedName("title")
    val title: String
) {
    data class Option(
        @SerializedName("name")
        val name: String
    )
}