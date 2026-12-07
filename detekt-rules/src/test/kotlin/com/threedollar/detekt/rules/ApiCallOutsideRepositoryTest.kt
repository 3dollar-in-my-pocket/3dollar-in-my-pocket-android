package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiCallOutsideRepositoryTest {
    private val rule = ApiCallOutsideRepository()

    @Test
    fun `ViewModel 에서 API import 를 잡는다`() {
        val code = """
            package com.zion830.threedollars.ui.mypage
            import com.threedollar.network.api.ServerApi
            class MyStoreViewModel(private val api: ServerApi)
        """.trimIndent()
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `ui 패키지의 Composable 파일도 잡는다`() {
        val code = """
            package com.zion830.threedollars.ui.home
            import com.zion830.threedollars.network.NewServiceApi
            fun screen(api: NewServiceApi) = Unit
        """.trimIndent()
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `데이터 계층은 허용한다`() {
        val code = """
            package com.threedollar.data.home
            import com.threedollar.network.api.ServerApi
            class HomeRepositoryImpl(private val api: ServerApi)
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }
}
