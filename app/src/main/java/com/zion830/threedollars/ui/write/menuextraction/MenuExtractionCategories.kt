package com.zion830.threedollars.ui.write.menuextraction

import com.threedollar.domain.home.data.store.SelectCategoryModel
import com.threedollar.domain.home.data.store.UserStoreMenuModel
import com.threedollar.domain.store.model.ExtractedStoreMenuModel

const val MAX_MENU_CATEGORY_COUNT = 10

enum class MenuInputError { MIN_PRICE, MIN_COUNT }

fun List<ExtractedStoreMenuModel>.toSelectCategories(): List<SelectCategoryModel> =
    groupBy { it.category.categoryId }
        .map { (_, menus) ->
            val category = menus.first().category
            SelectCategoryModel(
                menuType = category,
                menuDetail = menus.map { menu ->
                    UserStoreMenuModel(
                        category = category,
                        name = menu.name,
                        price = menu.price?.toString().orEmpty(),
                        count = menu.count,
                    )
                },
            )
        }

fun List<SelectCategoryModel>.limitToMaxCategories(): List<SelectCategoryModel> = take(MAX_MENU_CATEGORY_COUNT)

fun List<SelectCategoryModel>.mergeExtracted(extracted: List<SelectCategoryModel>): List<SelectCategoryModel> {
    val merged = toMutableList()
    extracted.forEach { category ->
        val categoryId = category.menuType.categoryId
        if (merged.size < MAX_MENU_CATEGORY_COUNT && merged.none { it.menuType.categoryId == categoryId }) {
            merged.add(category.copy(menuDetail = emptyList()))
        }
    }
    extracted.forEach { category ->
        val index = merged.indexOfFirst { it.menuType.categoryId == category.menuType.categoryId }
        if (index < 0) return@forEach
        val target = merged[index]
        val menus = target.menuDetail.orEmpty().filterNot { it.isBlankInput() }.toMutableList()
        category.menuDetail.orEmpty().forEach { menu -> menus.addIfNotDuplicate(menu.copy(category = target.menuType)) }
        merged[index] = target.copy(menuDetail = menus)
    }
    return merged
}

fun List<SelectCategoryModel>.firstExtractedCategoryId(extracted: List<SelectCategoryModel>): String? =
    extracted.firstOrNull { category -> any { it.menuType.categoryId == category.menuType.categoryId } }?.menuType?.categoryId
        ?: firstOrNull()?.menuType?.categoryId

fun List<SelectCategoryModel>.filledMenuCount(): Int = sumOf { category ->
    category.menuDetail.orEmpty().count { !it.isBlankInput() }
}

private fun MutableList<UserStoreMenuModel>.addIfNotDuplicate(menu: UserStoreMenuModel) {
    if (none { it.isSameMenu(menu) }) add(menu)
}

private fun UserStoreMenuModel.isSameMenu(other: UserStoreMenuModel): Boolean =
    name.normalizedMenuName() == other.name.normalizedMenuName() &&
        count == other.count &&
        price.orEmpty().trim() == other.price.orEmpty().trim()

private fun String?.normalizedMenuName(): String = orEmpty().lowercase().filterNot { it.isWhitespace() }

private fun UserStoreMenuModel.isBlankInput(): Boolean =
    name.isNullOrBlank() && count == null && price.isNullOrBlank()

fun List<SelectCategoryModel>.findMenuInputError(): MenuInputError? {
    val menus = flatMap { it.menuDetail.orEmpty() }
    if (menus.any { menu -> menu.count?.let { it <= 0 } == true }) return MenuInputError.MIN_COUNT
    if (menus.any { menu -> menu.price?.toLongOrNull()?.let { it <= 0 } == true }) return MenuInputError.MIN_PRICE
    return null
}

fun List<SelectCategoryModel>.addEmptyMenu(categoryId: String): List<SelectCategoryModel> = map { category ->
    if (category.menuType.categoryId != categoryId) return@map category
    category.copy(menuDetail = category.menuDetail.orEmpty() + UserStoreMenuModel(category = category.menuType))
}

fun List<SelectCategoryModel>.removeMenu(categoryId: String, menuIndex: Int): List<SelectCategoryModel> = map { category ->
    if (category.menuType.categoryId != categoryId) return@map category
    category.copy(menuDetail = category.menuDetail.orEmpty().filterIndexed { index, _ -> index != menuIndex })
}

fun List<SelectCategoryModel>.moveMenu(categoryId: String, fromIndex: Int, toIndex: Int): List<SelectCategoryModel> = map { category ->
    val menus = category.menuDetail.orEmpty()
    val isMovable = category.menuType.categoryId == categoryId && fromIndex in menus.indices && toIndex in menus.indices
    if (!isMovable || fromIndex == toIndex) return@map category
    category.copy(menuDetail = menus.toMutableList().apply { add(toIndex, removeAt(fromIndex)) })
}

fun List<SelectCategoryModel>.updateMenu(
    categoryId: String,
    menuIndex: Int,
    name: String,
    price: String,
    count: Int?,
): List<SelectCategoryModel> = map { category ->
    if (category.menuType.categoryId != categoryId) return@map category
    category.copy(
        menuDetail = category.menuDetail.orEmpty().mapIndexed { index, menu ->
            if (index == menuIndex) menu.copy(name = name, price = price, count = count) else menu
        },
    )
}
