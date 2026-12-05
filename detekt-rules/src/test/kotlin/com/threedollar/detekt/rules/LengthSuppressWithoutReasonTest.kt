package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class LengthSuppressWithoutReasonTest {
    private val rule = LengthSuppressWithoutReason()

    @Test
    fun `사유 없는 길이 예외를 잡는다`() {
        val code = """
            @Suppress("LongMethod")
            fun a() = Unit

            @Suppress("UNCHECKED_CAST", "detekt:LargeClass")
            class B
        """.trimIndent()
        assertEquals(2, rule.lint(code).size)
    }

    @Test
    fun `같은 줄이나 윗줄 사유는 통과한다`() {
        val code = """
            @Suppress("LongMethod") // 지도 오버레이 배치만 담당
            fun a() = Unit

            // 셀 레이아웃만 담당
            @Suppress("LargeClass")
            class B

            @Suppress("UNCHECKED_CAST")
            fun c() = Unit
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }
}
