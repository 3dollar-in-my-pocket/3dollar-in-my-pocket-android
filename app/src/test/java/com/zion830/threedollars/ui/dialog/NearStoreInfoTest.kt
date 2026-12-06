package com.zion830.threedollars.ui.dialog

import com.threedollar.domain.home.data.store.ContentModel
import com.threedollar.domain.home.data.store.StoreModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NearStoreInfoTest {

    @Test
    fun `TH1684_TC7_근처가게에_상세를_열_가게id와_타입이_담긴다`() {
        val content = ContentModel(storeModel = StoreModel(storeId = "12804906", storeName = "붕어빵", storeType = "BOSS_STORE"))

        val info = NearStoreInfo.fromContentModel(content)

        assertEquals("12804906", info.storeId)
        assertEquals("BOSS_STORE", info.storeType)
        assertTrue(info.isBossStore)
        assertTrue(info.canOpenDetail)
    }

    @Test
    fun `TH1684_TC7_가게id가_없으면_눌러도_상세를_열지_않는다`() {
        val content = ContentModel(storeModel = StoreModel(storeId = "", storeName = "이름만 있는 가게"))

        val info = NearStoreInfo.fromContentModel(content)

        assertFalse(info.canOpenDetail)
    }
}
