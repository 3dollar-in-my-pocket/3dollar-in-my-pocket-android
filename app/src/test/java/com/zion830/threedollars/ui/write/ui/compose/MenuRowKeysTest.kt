package com.zion830.threedollars.ui.write.ui.compose

import com.threedollar.domain.home.data.store.CategoryModel
import com.threedollar.domain.home.data.store.UserStoreMenuModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuRowKeysTest {

    private val cafe = CategoryModel(categoryId = "CAFE", name = "카페/디저트")
    private var nextId = 0L
    private val rowKeys = MenuRowKeys(categoryId = "CAFE") { nextId++ }

    private fun menu(name: String) = UserStoreMenuModel(category = cafe, name = name)

    @Test
    fun `TH1684_TC9_메뉴를_옮기면_행_키가_메뉴를_따라간다`() {
        val menus = listOf(menu("아메리카노"), menu("라떼"), menu("쿠키"))
        val before = rowKeys.sync(menus)

        rowKeys.expectMove(fromIndex = 0, toIndex = 2)
        val after = rowKeys.sync(listOf(menu("라떼"), menu("쿠키"), menu("아메리카노")))

        assertEquals(listOf(before[1], before[2], before[0]), after)
    }

    @Test
    fun `TH1684_TC9_입력값만_바뀌면_행_키를_그대로_둔다`() {
        val before = rowKeys.sync(listOf(menu("아메리카노"), menu("라떼")))

        val after = rowKeys.sync(listOf(menu("아메리카노 샷추가"), menu("라떼")))

        assertEquals(before, after)
    }

    @Test
    fun `TH1684_TC9_메뉴를_지우면_남은_메뉴의_행_키를_지킨다`() {
        val before = rowKeys.sync(listOf(menu("아메리카노"), menu("라떼"), menu("쿠키")))

        rowKeys.expectRemove(index = 1)
        val after = rowKeys.sync(listOf(menu("아메리카노"), menu("쿠키")))

        assertEquals(listOf(before[0], before[2]), after)
    }

    @Test
    fun `TH1684_TC9_기다린_변경과_다른_목록이_오면_위치_기준으로_맞춘다`() {
        val before = rowKeys.sync(listOf(menu("아메리카노"), menu("라떼")))

        rowKeys.expectMove(fromIndex = 0, toIndex = 1)
        val after = rowKeys.sync(listOf(menu("아메리카노"), menu("라떼"), menu("")))

        assertEquals(before + "menu-row-CAFE-2", after)
    }

    @Test
    fun `TH1684_TC9_내용이_같은_메뉴끼리는_순서가_바뀌지_않는다`() {
        rowKeys.sync(listOf(menu(""), menu(""), menu("쿠키")))

        assertFalse(rowKeys.changesOrder(fromIndex = 0, toIndex = 1))
        assertTrue(rowKeys.changesOrder(fromIndex = 0, toIndex = 2))
        assertFalse(rowKeys.changesOrder(fromIndex = 0, toIndex = 3))
    }
}
