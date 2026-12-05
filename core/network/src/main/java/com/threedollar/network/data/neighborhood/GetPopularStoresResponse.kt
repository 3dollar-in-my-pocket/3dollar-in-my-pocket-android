package com.threedollar.network.data.neighborhood


import com.google.gson.annotations.SerializedName

data class GetPopularStoresResponse(
    @SerializedName("contents")
    val contents: List<Content>? = null,
    @SerializedName("cursor")
    val cursor: Cursor? = null
) {
    data class Content(
        @SerializedName("account")
        val account: Account? = null,
        @SerializedName("address")
        val address: Address? = null,
        @SerializedName("categories")
        val categories: List<Category>? = null,
        @SerializedName("createdAt")
        val createdAt: String? = null,
        @SerializedName("isDeleted")
        val isDeleted: Boolean? = null,
        @SerializedName("isOwner")
        val isOwner: Boolean? = null,
        @SerializedName("location")
        val location: Location? = null,
        @SerializedName("storeId")
        val storeId: String? = null,
        @SerializedName("storeName")
        val storeName: String? = null,
        @SerializedName("storeType")
        val storeType: String? = null,
        @SerializedName("updatedAt")
        val updatedAt: String? = null
    ) {
        data class Account(
            @SerializedName("accountId")
            val accountId: String? = null,
            @SerializedName("accountType")
            val accountType: String? = null
        )

        data class Address(
            @SerializedName("fullAddress")
            val fullAddress: String? = null
        )

        data class Category(
            @SerializedName("categoryId")
            val categoryId: String? = null,
            @SerializedName("classification")
            val classification: Classification? = null,
            @SerializedName("description")
            val description: String? = null,
            @SerializedName("imageUrl")
            val imageUrl: String? = null,
            @SerializedName("isNew")
            val isNew: Boolean? = null,
            @SerializedName("name")
            val name: String? = null
        ) {
            data class Classification(
                @SerializedName("description")
                val description: String? = null,
                @SerializedName("type")
                val type: String? = null
            )
        }

        data class Location(
            @SerializedName("latitude")
            val latitude: Double? = null,
            @SerializedName("longitude")
            val longitude: Double? = null
        )
    }

    data class Cursor(
        @SerializedName("hasMore")
        val hasMore: Boolean? = null,
        @SerializedName("nextCursor")
        val nextCursor: String? = null
    )
}