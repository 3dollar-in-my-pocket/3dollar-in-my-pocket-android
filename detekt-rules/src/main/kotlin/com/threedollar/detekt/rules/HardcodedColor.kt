package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtConstantExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtPrefixExpression
import org.jetbrains.kotlin.psi.KtStringTemplateExpression

/**
 * R7: 색을 리터럴로 만들지 않는다. `Color(0xFF...)`, `Color(1f, 0f, 0f)`, `Color.parseColor("#...")`,
 * `Color.rgb(1, 2, 3)` 같은 하드코딩만 잡고, 서버가 준 색을 변수로 넘기는 `parseColor(value)` 는 허용한다.
 * 토큰 정의 위치(core:designsystem)는 `config/detekt/detekt.yml` 의 `excludes` 로 뺀다. iOS `no_uicolor_literal` 과 같다.
 */
class HardcodedColor(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Style,
        description = "[R7] 색은 디자인 시스템 토큰을 쓴다.",
        debt = Debt.FIVE_MINS,
    )

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val callee = expression.calleeExpression?.text ?: return
        val args = expression.valueArguments.mapNotNull { it.getArgumentExpression() }
        if (args.isEmpty()) return
        val hardcoded = when (callee) {
            "Color" -> args.all { it.isNumberLiteral() }
            "parseColor" -> args.first().isPlainStringLiteral()
            "rgb", "argb" -> expression.receiverText() == "Color" && args.all { it.isNumberLiteral() }
            else -> false
        }
        if (!hardcoded) return
        report(
            CodeSmell(
                issue,
                Entity.from(expression),
                "[R7] 색을 하드코딩하지 않는다: ${expression.text}. " +
                    "고치기: core:designsystem 의 색 토큰을 쓴다 (Compose: base.compose 패키지의 색 상수, " +
                    "View/XML: R.color.* / colorResource(R.color.*)). 없는 색이면 core/designsystem 에 토큰부터 추가한다. " +
                    "서버가 내려준 색 문자열을 변수로 넘기는 parseColor(value) 는 허용된다.",
            ),
        )
    }

    private fun KtExpression.isNumberLiteral(): Boolean = when (this) {
        is KtConstantExpression -> true
        is KtPrefixExpression -> baseExpression is KtConstantExpression
        else -> false
    }

    private fun KtExpression.isPlainStringLiteral(): Boolean =
        this is KtStringTemplateExpression && !hasInterpolation()

    private fun KtCallExpression.receiverText(): String? =
        (parent as? KtDotQualifiedExpression)
            ?.takeIf { it.selectorExpression == this }
            ?.receiverExpression
            ?.text
            ?.substringAfterLast('.')
}
