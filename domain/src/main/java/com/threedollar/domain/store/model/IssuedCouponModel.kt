package com.threedollar.domain.store.model

data class IssuedCouponModel(
    val issuedKey: String,
    val name: String,
    val startDateTime: String,
    val endDateTime: String,
    val status: IssuedCouponStatus,
    val storeId: String,
    val storeName: String,
    val storeCategoryName: String,
    val storeCategoryImageUrl: String?,
)

enum class IssuedCouponStatus {
    ISSUED,
    USED,
    EXPIRED;

    companion object {
        fun from(value: String?): IssuedCouponStatus = entries.firstOrNull { it.name == value } ?: EXPIRED
    }
}

data class IssuedCouponPageModel(
    val coupons: List<IssuedCouponModel>,
    val nextCursor: String?,
) {
    val hasMore: Boolean
        get() = nextCursor != null
}
