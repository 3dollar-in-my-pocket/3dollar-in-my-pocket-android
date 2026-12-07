package com.threedollar.data.my.mapper

import com.threedollar.domain.my.model.VisitHistoryModel
import com.threedollar.domain.my.model.VisitHistoryItemModel
import com.threedollar.domain.my.model.StoreModel
import com.threedollar.domain.my.model.CategoryModel
import com.threedollar.domain.my.model.AddressModel
import com.threedollar.domain.my.model.CursorModel
import com.threedollar.network.data.visit_history.MyVisitHistoryResponseV2

object VisitHistoryMapper {

    fun toDomainModel(response: MyVisitHistoryResponseV2): VisitHistoryModel {
        return VisitHistoryModel(
            contents = response.contents?.map { visitHistoryV2 ->
                VisitHistoryItemModel(
                    visitHistoryId = visitHistoryV2.visit.visitId ?: "",
                    store = StoreModel(
                        storeId = visitHistoryV2.store.storeId ?: "",
                        storeName = visitHistoryV2.store.storeName ?: "",
                        storeType = visitHistoryV2.store.storeType ?: "",
                        rating = 0.0,
                        reviewsCount = 0,
                        categories = visitHistoryV2.store.categories?.map { category ->
                            CategoryModel(
                                categoryId = category.categoryId ?: "",
                                name = category.name ?: "",
                                imageUrl = category.imageUrl ?: ""
                            )
                        } ?: emptyList(),
                        address = AddressModel(
                            fullAddress = visitHistoryV2.store.address?.fullAddress ?: "",
                            district = ""
                        ),
                        distance = 0,
                        isDeleted = visitHistoryV2.store.isDeleted ?: false
                    ),
                    dateOfVisit = visitHistoryV2.visit.visitDate ?: "",
                    type = visitHistoryV2.visit.type ?: ""
                )
            } ?: emptyList(),
            cursor = response.cursor?.let { cursor ->
                CursorModel(
                    hasMore = cursor.hasMore ?: false,
                    nextCursor = cursor.nextCursor
                )
            }
        )
    }
}