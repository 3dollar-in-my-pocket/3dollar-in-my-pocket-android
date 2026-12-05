package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression

/**
 * R9: `print`/`println`/`System.out.println` 금지. iOS `no_print` 와 같다.
 */
class NoPrint(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Maintainability,
        description = "[R9] print 대신 로거를 쓴다.",
        debt = Debt.FIVE_MINS,
    )

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val callee = expression.calleeExpression?.text ?: return
        if (callee !in PRINT_FUNCTIONS) return
        val qualified = expression.parent as? KtDotQualifiedExpression
        val receiver = qualified?.takeIf { it.selectorExpression == expression }?.receiverExpression?.text
        if (receiver != null && receiver !in SYSTEM_STREAMS) return
        report(
            CodeSmell(
                issue,
                Entity.from(expression),
                "[R9] ${expression.text.substringBefore('(')} 를 쓰지 않는다 (logcat 에 태그 없이 섞이고 릴리즈 빌드에도 남는다). " +
                    "고치기: 디버그 로그는 if (BuildConfig.DEBUG) 안에서 Log.d(TAG, ...), 사용자 행동 로그는 LogManager, " +
                    "예외 추적은 FirebaseCrashlytics 로 남긴다.",
            ),
        )
    }

    private companion object {
        val PRINT_FUNCTIONS = setOf("print", "println")
        val SYSTEM_STREAMS = setOf("System.out", "System.err")
    }
}
