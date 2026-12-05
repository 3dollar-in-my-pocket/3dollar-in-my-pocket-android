package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.TestConfig
import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class FileLengthTest {
    private val rule = FileLength(TestConfig("threshold" to 3))

    @Test
    fun `상한을 넘는 파일을 잡는다`() {
        assertEquals(1, rule.lint("val a = 1\nval b = 2\nval c = 3\nval d = 4").size)
    }

    @Test
    fun `상한 이하는 통과한다`() {
        assertEquals(0, rule.lint("val a = 1\nval b = 2\nval c = 3").size)
    }
}
