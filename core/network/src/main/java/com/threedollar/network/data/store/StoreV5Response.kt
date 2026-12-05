package com.threedollar.network.data.store

import com.google.gson.annotations.SerializedName

data class StoreV5Response(
    @SerializedName("storeId")
    val storeId: String? = null,
    @SerializedName("storeType")
    val storeType: String? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("location")
    val location: Location? = null,
    @SerializedName("categories")
    val categories: List<Category>? = null,
)
