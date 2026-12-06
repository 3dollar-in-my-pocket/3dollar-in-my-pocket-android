package com.zion830.threedollars.ui.write.ui.compose

import com.threedollar.domain.home.data.store.UserStoreMenuModel

internal class MenuRowKeys(
    private val categoryId: String,
    private val nextId: () -> Long,
) {
    private var keys: List<String> = emptyList()
    private var syncedMenus: List<UserStoreMenuModel> = emptyList()
    private var pendingEdit: PendingKeyEdit? = null

    fun sync(menus: List<UserStoreMenuModel>): List<String> {
        if (menus === syncedMenus && keys.size == menus.size) return keys
        val edit = pendingEdit
        pendingEdit = null
        if (edit != null && edit.expectedMenus == menus) keys = edit.editedKeys
        keys = if (keys.size < menus.size) {
            keys + List(menus.size - keys.size) { "$MENU_ROW_KEY_PREFIX-$categoryId-${nextId()}" }
        } else {
            keys.take(menus.size)
        }
        syncedMenus = menus
        return keys
    }

    fun changesOrder(fromIndex: Int, toIndex: Int): Boolean =
        fromIndex in syncedMenus.indices && toIndex in syncedMenus.indices &&
            syncedMenus.moved(fromIndex, toIndex) != syncedMenus

    fun expectMove(fromIndex: Int, toIndex: Int) {
        pendingEdit = PendingKeyEdit(
            expectedMenus = syncedMenus.moved(fromIndex, toIndex),
            editedKeys = keys.moved(fromIndex, toIndex),
        )
    }

    fun expectRemove(index: Int) {
        pendingEdit = PendingKeyEdit(
            expectedMenus = syncedMenus.filterIndexed { i, _ -> i != index },
            editedKeys = keys.filterIndexed { i, _ -> i != index },
        )
    }

    fun indexOf(key: Any?): Int = keys.indexOf(key)

    operator fun contains(key: Any?): Boolean = key in keys

    private fun <T> List<T>.moved(fromIndex: Int, toIndex: Int): List<T> =
        toMutableList().apply { add(toIndex, removeAt(fromIndex)) }

    private class PendingKeyEdit(
        val expectedMenus: List<UserStoreMenuModel>,
        val editedKeys: List<String>,
    )

    companion object {
        const val MENU_ROW_KEY_PREFIX = "menu-row"
    }
}
