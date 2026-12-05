package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class NoPrintTest {
    private val rule = NoPrint()

    @Test
    fun `print 계열을 잡는다`() {
        val code = """
            fun f() {
                println("a")
                print("b")
                System.out.println("c")
            }
        """.trimIndent()
        assertEquals(3, rule.lint(code).size)
    }

    @Test
    fun `다른 객체의 print 는 무시한다`() {
        val code = """
            fun f(writer: java.io.PrintWriter) {
                writer.println("a")
                Log.d("TAG", "b")
            }
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }
}
