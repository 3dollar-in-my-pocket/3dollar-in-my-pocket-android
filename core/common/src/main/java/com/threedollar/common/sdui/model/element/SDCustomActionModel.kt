package com.threedollar.common.sdui.model.element

enum class SDCustomActionType {
    STORE_PREVIEW_SECTION_SHARE,
    STORE_PREVIEW_SECTION_NAVIGATION,
    STORE_PREVIEW_SECTION_REVIEW_WRITE,
    STORE_EDIT_SECTION_UPDATE,
    STORE_EDIT_SECTION_REPORT,
    STORE_EDIT_SECTION_COPY_ADDRESS,
    STORE_EDIT_SECTION_MAP_ENLARGE,
    STORE_INFO_V2_SECTION_COPY_ACCOUNT_HOLDER,
    STORE_COUPON_SECTION_COUPON_ISSUE,
    STORE_COUPON_SECTION_COUPON_USE,
    STORE_POST_SECTION_ADD_LIKE,
    STORE_POST_SECTION_CANCEL_LIKE,
    STORE_IMAGE_SECTION_ADD_IMAGE,
    STORE_IMAGE_SECTION_IMAGE_ENLARGE,
    STORE_REVIEW_SECTION_REVIEW_WRITE,
    STORE_REVIEW_SECTION_REPORT,
    STORE_REVIEW_SECTION_DELETE,
    STORE_REVIEW_SECTION_ADD_LIKE,
    STORE_REVIEW_SECTION_CANCEL_LIKE,
    HOME_LIST_SECTION_OPEN_INTEREST_AREA_ALERT,
    HOME_LIST_SECTION_OPEN_STORE_CREATE,
}

data class SDCustomActionModel(
    val actionType: SDCustomActionType?,
    val extraParams: Map<String, Any?>?
) {
    fun param(key: String): String? = when (val value = extraParams?.get(key)) {
        null -> null
        is Number -> {
            val double = value.toDouble()
            if (double % 1.0 == 0.0) double.toLong().toString() else double.toString()
        }
        else -> value.toString()
    }

    fun doubleParam(key: String): Double? = when (val value = extraParams?.get(key)) {
        is Number -> value.toDouble()
        is String -> value.toDoubleOrNull()
        else -> null
    }

    companion object Keys {
        const val STORE_ID = "STORE_ID"
        const val STORE_TYPE = "STORE_TYPE"
        const val STORE_NAME = "STORE_NAME"
        const val URL = "URL"
        const val ADDRESS = "ADDRESS"
        const val LATITUDE = "LATITUDE"
        const val LONGITUDE = "LONGITUDE"
        const val IMAGE_ID = "IMAGE_ID"
        const val IMAGE_URL = "IMAGE_URL"
        const val REVIEW_ID = "REVIEW_ID"
        const val POST_ID = "POST_ID"
        const val STICKER_ID = "STICKER_ID"
        const val COUPON_ID = "COUPON_ID"
        const val COUPON_ISSUED_KEY = "COUPON_ISSUED_KEY"

        const val ACCOUNT_NUMBER = "ACCOUNT_NUMBER"
    }
}
