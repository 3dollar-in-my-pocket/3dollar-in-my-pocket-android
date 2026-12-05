package com.threedollar.data.my.mapper

import com.threedollar.domain.my.model.FavoriteStoresModel
import com.threedollar.domain.my.model.FavoriteStoreModel
import com.threedollar.domain.my.model.CategoryModel
import com.threedollar.domain.my.model.AddressModel
import com.threedollar.domain.my.model.CursorModel
import com.threedollar.network.data.favorite.MyFavoriteFolderResponse

object FavoriteStoresMapper {

    fun toDomainModel(response: MyFavoriteFolderResponse): FavoriteStoresModel {
        return FavoriteStoresModel(
            contents = response.favorites.map { favorite ->
                FavoriteStoreModel(
                    storeId = favorite.storeId,
                    storeName = favorite.storeName,
                    storeType = favorite.storeType,
                    categories = favorite.categories.map { category ->
                        CategoryModel(
                            categoryId = category.categoryId,
                            name = category.name,
                            imageUrl = category.imageUrl
                        )
                    },
                    rating = 0.0,
                    reviewsCount = 0,
                    isDeleted = favorite.isDeleted,
                    address = AddressModel(
                        fullAddress = "",
                        district = ""
                    ),
                    distance = 0
                )
            },
            cursor = CursorModel(
                hasMore = response.cursor.hasMore,
                nextCursor = response.cursor.nextCursor
            )
        )
    }
}