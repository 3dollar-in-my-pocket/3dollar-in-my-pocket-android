package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class NoCommentTest {
    private val rule = NoComment()

    @Test
    fun `줄 주석·블록 주석·KDoc 을 잡는다`() {
        val code = """
            /** 가게 */
            class Store {
                // 이름
                val name = "a" // 끝 주석
                /* 블록 */
                val id = 1
            }
        """.trimIndent()

        assertEquals(4, rule.lint(code).size)
    }

    @Test
    fun `문자열 속 주석 기호는 잡지 않는다`() {
        val code = """
            val url = "https://threedollars.co.kr/a"
            val block = "/* not comment */"
            val raw = ${"\"\"\""}
                // still string
            ${"\"\"\""}
        """.trimIndent()

        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `ktlint·포매터 지시 주석은 허용한다`() {
        val code = """
            // ktlint-disable no-wildcard-imports
            import a.*
            // @formatter:off
            val x = 1
        """.trimIndent()

        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `길이 규칙 Suppress 의 사유 주석은 허용한다`() {
        val code = """
            @Suppress("LongMethod") // 지도 오버레이 배치만 담당
            fun a() {}

            // 화면 하나의 상태 전이만 담당
            @Suppress("LargeClass")
            class B
        """.trimIndent()

        assertEquals(0, rule.lint(code).size)
    }

    @Test
    fun `Suppress 와 떨어진 주석은 잡는다`() {
        val code = """
            // 설명

            @Suppress("LargeClass")
            class B
        """.trimIndent()

        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `파일 맨 위 라이선스 헤더는 허용하고 중간의 라이선스 문구는 잡는다`() {
        val code = """
            /*
             * Copyright (c) 2026 3dollars
             */
            package a

            /* license 설명 */
            val x = 1
        """.trimIndent()

        assertEquals(1, rule.lint(code).size)
    }
}
