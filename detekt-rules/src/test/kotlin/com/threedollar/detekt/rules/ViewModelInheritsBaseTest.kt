package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class ViewModelInheritsBaseTest {
    private val rule = ViewModelInheritsBase()

    @Test
    fun `androidx ViewModel 직접 상속을 잡는다`() {
        val code = """
            class HomeViewModel : androidx.lifecycle.ViewModel()
            class SplashViewModel(app: Application) : AndroidViewModel(app)
        """.trimIndent()
        assertEquals(2, rule.lint(code).size)
    }

    @Test
    fun `베이스 상속과 베이스 정의는 허용한다`() {
        val code = """
            open class BaseViewModel : ViewModel()
            abstract class UdfViewModel<I, S, E> : ViewModel()
            class HomeViewModel : BaseViewModel()
            class FeedViewModel : UdfViewModel<Intent, State, Effect>()
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }
}
