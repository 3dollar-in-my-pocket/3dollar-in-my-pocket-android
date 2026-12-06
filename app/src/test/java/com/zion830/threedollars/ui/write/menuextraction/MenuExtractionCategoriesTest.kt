package com.zion830.threedollars.ui.write.menuextraction

import com.threedollar.domain.home.data.store.CategoryModel
import com.threedollar.domain.home.data.store.SelectCategoryModel
import com.threedollar.domain.home.data.store.UserStoreMenuModel
import com.threedollar.domain.store.model.ExtractedStoreMenuModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MenuExtractionCategoriesTest {

    private val cafe = CategoryModel(categoryId = "CAFE", name = "카페/디저트")
    private val etc = CategoryModel(categoryId = "ETC", name = "기타")

    private fun menu(name: String, category: CategoryModel, price: Int? = null, count: Int? = null) =
        ExtractedStoreMenuModel(name = name, count = count, price = price, category = category)

    @Test
    fun `TH1333_TC7_인식된_메뉴를_처음_나온_순서대로_카테고리별로_묶는다`() {
        val menus = listOf(
            menu("아메리카노", cafe, price = 4000),
            menu("쿠키", etc, price = 3000),
            menu("라떼", cafe, price = 4500),
        )

        val categories = menus.toSelectCategories()

        assertEquals(listOf("CAFE", "ETC"), categories.map { it.menuType.categoryId })
        assertEquals(listOf("아메리카노", "라떼"), categories.first().menuDetail?.map { it.name })
    }

    @Test
    fun `TH1333_TC8_카테고리_탭의_메뉴에_이름_수량_가격을_미리_채운다`() {
        val menus = listOf(menu("붕어빵", cafe, price = 2000, count = 5))

        val filled = menus.toSelectCategories().single().menuDetail!!.single()

        assertEquals("붕어빵", filled.name)
        assertEquals("2000", filled.price)
        assertEquals(5, filled.count)
        assertEquals("CAFE", filled.category.categoryId)
    }

    @Test
    fun `TH1333_TC9_수량_가격이_없으면_빈값으로_둔다`() {
        val menus = listOf(menu("붕어빵", cafe))

        val filled = menus.toSelectCategories().single().menuDetail!!.single()

        assertEquals("", filled.price)
        assertNull(filled.count)
    }

    @Test
    fun `TH1333_TC10_메뉴를_삭제하면_사라지고_메뉴추가하면_빈_항목이_붙는다`() {
        val categories = listOf(menu("아메리카노", cafe), menu("라떼", cafe)).toSelectCategories()

        val removed = categories.removeMenu(categoryId = "CAFE", menuIndex = 0)
        val added = removed.addEmptyMenu(categoryId = "CAFE")

        assertEquals(listOf("라떼"), removed.single().menuDetail?.map { it.name })
        assertEquals(listOf("라떼", ""), added.single().menuDetail?.map { it.name })
    }

    @Test
    fun `TH1333_TC11_가격이_0이면_최소가격_오류를_낸다`() {
        val categories = listOf(menu("아메리카노", cafe, price = 4000)).toSelectCategories()
            .updateMenu(categoryId = "CAFE", menuIndex = 0, name = "아메리카노", price = "0", count = null)

        val error = categories.findMenuInputError()

        assertEquals(MenuInputError.MIN_PRICE, error)
    }

    @Test
    fun `TH1333_TC11_수량이_0이면_최소수량_오류를_내고_빈값은_통과한다`() {
        val zeroCount = listOf(menu("아메리카노", cafe, count = 0)).toSelectCategories()
        val empty = listOf(menu("아메리카노", cafe)).toSelectCategories()

        val zeroCountError = zeroCount.findMenuInputError()
        val emptyError = empty.findMenuInputError()

        assertEquals(MenuInputError.MIN_COUNT, zeroCountError)
        assertNull(emptyError)
    }

    @Test
    fun `TH1333_TC12_인식결과_카테고리는_최대_10개까지만_남긴다`() {
        val categories = (1..12).map { index ->
            SelectCategoryModel(
                menuType = CategoryModel(categoryId = "C$index"),
                menuDetail = listOf(UserStoreMenuModel(name = "메뉴$index")),
            )
        }

        val limited = categories.limitToMaxCategories()

        assertEquals(MAX_MENU_CATEGORY_COUNT, limited.size)
        assertEquals("C10", limited.last().menuType.categoryId)
    }

    private fun selected(category: CategoryModel, vararg menus: UserStoreMenuModel) =
        SelectCategoryModel(menuType = category, menuDetail = menus.map { it.copy(category = category) })

    @Test
    fun `TH1333_TC19_등록하면_기존메뉴는_유지되고_인식메뉴가_추가된다`() {
        val existing = listOf(selected(etc, UserStoreMenuModel(name = "기존 메뉴", price = "1000")))
        val extracted = listOf(menu("아메리카노", cafe, price = 4000), menu("쿠키", etc, price = 3000)).toSelectCategories()

        val merged = existing.mergeExtracted(extracted)

        assertEquals(listOf("ETC", "CAFE"), merged.map { it.menuType.categoryId })
        assertEquals(listOf("기존 메뉴", "쿠키"), merged.first().menuDetail?.map { it.name })
        assertEquals("1000", merged.first().menuDetail?.first()?.price)
        assertEquals("CAFE", merged.firstExtractedCategoryId(extracted))
    }

    @Test
    fun `TH1333_TC20_이름_수량_가격이_모두_같으면_하나만_남는다`() {
        val existing = listOf(selected(cafe, UserStoreMenuModel(name = "아메 리카노", price = "4000", count = 1)))
        val extracted = listOf(menu("아메리카노", cafe, price = 4000, count = 1)).toSelectCategories()

        val menus = existing.mergeExtracted(extracted).single().menuDetail.orEmpty()

        assertEquals(listOf("아메 리카노"), menus.map { it.name })
    }

    @Test
    fun `TH1333_TC20_이름이_같아도_수량이나_가격이_다르면_별도_메뉴로_추가된다`() {
        val existing = listOf(selected(cafe, UserStoreMenuModel(name = "아메리카노", price = "3500", count = 2)))
        val extracted = listOf(menu("아메리카노", cafe, price = 4000, count = 2), menu("아메리카노", cafe)).toSelectCategories()

        val menus = existing.mergeExtracted(extracted).single().menuDetail.orEmpty()

        assertEquals(listOf("3500", "4000", ""), menus.map { it.price })
        assertEquals(listOf(2, 2, null), menus.map { it.count })
    }

    @Test
    fun `TH1333_TC21_빈_메뉴_입력칸은_인식메뉴가_들어오면_정리된다`() {
        val existing = listOf(selected(cafe, UserStoreMenuModel()))
        val extracted = listOf(menu("아메리카노", cafe, price = 4000)).toSelectCategories()

        val menus = existing.mergeExtracted(extracted).single().menuDetail.orEmpty()

        assertEquals(listOf("아메리카노"), menus.map { it.name })
    }

    @Test
    fun `TH1333_TC22_기존_카테고리와_합쳐도_카테고리는_최대_10개다`() {
        val existing = (0 until 9).map { selected(CategoryModel(categoryId = "EXISTING_$it")) }
        val extracted = listOf(menu("아메리카노", cafe), menu("쿠키", etc)).toSelectCategories()

        val merged = existing.mergeExtracted(extracted)

        assertEquals(MAX_MENU_CATEGORY_COUNT, merged.size)
        assertEquals(existing.map { it.menuType.categoryId }, merged.take(9).map { it.menuType.categoryId })
        assertEquals("CAFE", merged.last().menuType.categoryId)
        assertEquals("CAFE", merged.firstExtractedCategoryId(extracted))
    }

    @Test
    fun `TH1333_TC23_카테고리_화면에서_고른_카테고리와_합쳐진다`() {
        val selectedOnly = listOf(selected(CategoryModel(categoryId = "SELECTED"), UserStoreMenuModel()))
        val extracted = listOf(menu("아메리카노", cafe), menu("쿠키", etc)).toSelectCategories()

        val merged = selectedOnly.mergeExtracted(extracted)

        assertEquals(listOf("SELECTED", "CAFE", "ETC"), merged.map { it.menuType.categoryId })
        assertEquals(listOf("아메리카노"), merged[1].menuDetail?.map { it.name })
    }

    @Test
    fun `TH1333_TC29_같은_메뉴판의_묶음별_가격_메뉴는_모두_남는다`() {
        val existing = listOf(selected(etc, UserStoreMenuModel()))
        val extracted = listOf(
            menu("찹쌀꽈배기", etc, price = 2500, count = 3),
            menu("찹쌀꽈배기", etc, price = 10000, count = 13),
        ).toSelectCategories()

        val menus = existing.mergeExtracted(extracted).single().menuDetail.orEmpty()

        assertEquals(listOf("찹쌀꽈배기", "찹쌀꽈배기"), menus.map { it.name })
        assertEquals(listOf(3, 13), menus.map { it.count })
        assertEquals(listOf("2500", "10000"), menus.map { it.price })
    }

    @Test
    fun `수량과_가격이_모두_0이면_수량_오류를_먼저_알린다`() {
        val categories = listOf(menu("아메리카노", cafe, price = 0, count = 0)).toSelectCategories()

        val error = categories.findMenuInputError()

        assertEquals(MenuInputError.MIN_COUNT, error)
    }

    @Test
    fun `TH1684_TC9_같은_카테고리_안에서_메뉴를_옮기면_입력값이_메뉴를_따라간다`() {
        val categories = listOf(
            SelectCategoryModel(
                menuType = cafe,
                menuDetail = listOf(
                    UserStoreMenuModel(category = cafe, name = "아메리카노", price = "4000", count = 1),
                    UserStoreMenuModel(category = cafe, name = "라떼", price = "4500", count = 2),
                    UserStoreMenuModel(category = cafe, name = "쿠키", price = "3000", count = 3),
                ),
            ),
            SelectCategoryModel(menuType = etc, menuDetail = listOf(UserStoreMenuModel(category = etc, name = "떡"))),
        )

        val movedDown = categories.moveMenu("CAFE", fromIndex = 0, toIndex = 2)
        val movedUp = categories.moveMenu("CAFE", fromIndex = 2, toIndex = 0)

        assertEquals(listOf("라떼", "쿠키", "아메리카노"), movedDown.first().menuDetail?.map { it.name })
        assertEquals(UserStoreMenuModel(category = cafe, name = "아메리카노", price = "4000", count = 1), movedDown.first().menuDetail?.last())
        assertEquals(listOf("쿠키", "아메리카노", "라떼"), movedUp.first().menuDetail?.map { it.name })
        assertEquals(categories[1], movedDown[1])
    }

    @Test
    fun `TH1684_TC9_다른_카테고리나_범위를_벗어난_위치로는_옮기지_않는다`() {
        val categories = listOf(
            SelectCategoryModel(
                menuType = cafe,
                menuDetail = listOf(
                    UserStoreMenuModel(category = cafe, name = "아메리카노"),
                    UserStoreMenuModel(category = cafe, name = "라떼"),
                ),
            ),
        )

        assertEquals(categories, categories.moveMenu("ETC", fromIndex = 0, toIndex = 1))
        assertEquals(categories, categories.moveMenu("CAFE", fromIndex = 0, toIndex = 2))
        assertEquals(categories, categories.moveMenu("CAFE", fromIndex = -1, toIndex = 0))
    }
}
