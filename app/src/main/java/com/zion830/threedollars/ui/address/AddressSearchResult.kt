package com.zion830.threedollars.ui.address

import com.threedollar.domain.address.model.AddressPlaceModel
import com.threedollar.domain.address.model.AddressPlacePageModel

data class AddressSearchResult(
    val query: String,
    val places: List<AddressPlaceModel>,
    val nextCursor: String?,
) {
    val hasNextPage: Boolean
        get() = nextCursor != null

    fun append(page: AddressPlacePageModel): AddressSearchResult = copy(
        places = places + page.places,
        nextCursor = page.nextCursor,
    )

    companion object {
        fun firstPage(query: String, page: AddressPlacePageModel) = AddressSearchResult(
            query = query,
            places = page.places,
            nextCursor = page.nextCursor,
        )

        fun empty(query: String) = AddressSearchResult(query = query, places = emptyList(), nextCursor = null)
    }
}
