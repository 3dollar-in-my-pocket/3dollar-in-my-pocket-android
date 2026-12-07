package com.zion830.threedollars.ui.write.menuextraction

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class MenuBoardImageTest {

    @Test
    fun `TH1543_TC2_AI메뉴판을_등록하지_않았으면_올릴_사진이_없다`() {
        val menuBoardImage = MenuBoardImage()

        menuBoardImage.register(null)

        assertNull(menuBoardImage.consume())
    }

    @Test
    fun `TH1543_TC7_한번_꺼낸_메뉴판_사진은_같은_흐름에서_다시_올리지_않는다`() {
        val menuBoardImage = MenuBoardImage()
        val file = File("upload_1.jpg")
        menuBoardImage.register(file)

        val first = menuBoardImage.consume()
        val second = menuBoardImage.consume()

        assertEquals(file, first)
        assertNull(second)
    }
}
