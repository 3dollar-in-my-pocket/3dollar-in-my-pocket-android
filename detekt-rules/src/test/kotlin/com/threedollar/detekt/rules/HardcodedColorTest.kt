package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class HardcodedColorTest {
    private val rule = HardcodedColor()

    @Test
    fun `색 리터럴을 잡는다`() {
        val code = """
            val a = Color(0xFFFF5C43)
            val b = Color(1f, 0f, 0f)
            val c = android.graphics.Color.parseColor("#FF5C43")
            val d = Color.rgb(255, 92, 67)
        """.trimIndent()
        assertEquals(4, rule.lint(code).size)
    }

    @Test
    fun `서버 색 변수와 토큰은 허용한다`() {
        val code = """
            fun f(hex: String, token: Color) {
                val a = Color(android.graphics.Color.parseColor(hex))
                val b = Color.parseColor("#${'$'}hex")
                val c = token.copy(alpha = 0.5f)
                val d = colorResource(R.color.gray100)
            }
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }
}
