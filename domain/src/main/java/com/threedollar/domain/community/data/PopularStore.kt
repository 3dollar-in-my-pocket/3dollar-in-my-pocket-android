package com.threedollar.domain.community.data

data class PopularStore(
    val account: Account,
    val address: Address,
    val categories: List<Category>,
    val createdAt: String,
    val isDeleted: Boolean,
    val isOwner: Boolean,
    val location: Location,
    val storeId: String,
    val storeName: String,
    val storeType: String,
    val updatedAt: String
) {
    data class Account(
        val accountId: String,
        val accountType: String
    )

    data class Address(
        val fullAddress: String
    )

    data class Category(
        val categoryId: String,
        val classification: Classification,
        val description: String,
        val imageUrl: String,
        val isNew: Boolean,
        val name: String
    ) {
        data class Classification(
            val description: String,
            val type: String
        )
    }

    data class Location(
        val latitude: Double,
        val longitude: Double
    )
}