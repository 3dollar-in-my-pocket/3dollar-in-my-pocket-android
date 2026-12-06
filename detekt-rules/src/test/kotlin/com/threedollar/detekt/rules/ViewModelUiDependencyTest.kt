package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class ViewModelUiDependencyTest {
    private val rule = ViewModelUiDependency()

    @Test
    fun `ViewModel 파일의 UI import 를 잡는다`() {
        val code = """
            import android.content.Intent
            import android.widget.Toast
            import androidx.lifecycle.viewModelScope
            class HomeViewModel
        """.trimIndent()
        assertEquals(2, rule.lint(code).size)
    }

    @Test
    fun `ViewModel 이 아닌 파일은 무시한다`() {
        val code = """
            import android.widget.Toast
            class HomeFragment
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }
}
