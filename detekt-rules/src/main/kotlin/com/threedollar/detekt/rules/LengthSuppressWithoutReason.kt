package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtAnnotationEntry
import org.jetbrains.kotlin.psi.KtStringTemplateExpression

/**
 * R8: 길이 규칙(`LargeClass`·`LongMethod`·`FileLength`)을 `@Suppress` 로 끌 때는 같은 줄 끝이나 바로 윗줄에 `//` 사유를 적는다.
 * iOS `length_disable_reason` 과 같다.
 */
class LengthSuppressWithoutReason(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Maintainability,
        description = "[R8] 길이 규칙 예외에는 사유가 필요하다.",
        debt = Debt.FIVE_MINS,
    )

    private val lengthRules = valueOrDefault("lengthRules", DEFAULT_LENGTH_RULES)

    override fun visitAnnotationEntry(annotationEntry: KtAnnotationEntry) {
        super.visitAnnotationEntry(annotationEntry)
        if (annotationEntry.shortName?.asString() !in SUPPRESS_ANNOTATIONS) return
        val suppressed = annotationEntry.valueArguments
            .mapNotNull { (it.getArgumentExpression() as? KtStringTemplateExpression)?.entries?.joinToString("") { e -> e.text } }
            .map { it.substringAfterLast(':') }
            .filter { it in lengthRules }
        if (suppressed.isEmpty() || annotationEntry.hasReasonComment()) return
        report(
            CodeSmell(
                issue,
                Entity.from(annotationEntry),
                "[R8] 길이 규칙 예외(@Suppress(\"${suppressed.joinToString("\", \"")}\"))에 사유가 없다. " +
                    "고치기: 같은 줄 끝이나 바로 윗줄에 왜 하나의 책임인지 `//` 주석으로 적는다. " +
                    "예) @Suppress(\"LongMethod\") // 지도 오버레이 배치만 담당. 사유를 못 쓰겠으면 함수·클래스·파일을 나눈다.",
            ),
        )
    }

    private fun KtAnnotationEntry.hasReasonComment(): Boolean {
        val text = containingKtFile.text
        val start = textRange.startOffset
        val end = textRange.endOffset
        val lineStart = text.lastIndexOf('\n', start - 1) + 1
        val lineEnd = text.indexOf('\n', end).let { if (it == -1) text.length else it }
        val trailing = text.substring(end, lineEnd)
        if (trailing.substringAfter("//", missingDelimiterValue = "").isNotBlank()) return true
        if (lineStart == 0) return false
        val previousLineStart = text.lastIndexOf('\n', lineStart - 2) + 1
        val previousLine = text.substring(previousLineStart, lineStart - 1).trim()
        return previousLine.startsWith("//") && previousLine.removePrefix("//").isNotBlank()
    }

    private companion object {
        val SUPPRESS_ANNOTATIONS = setOf("Suppress", "SuppressWarnings")
        val DEFAULT_LENGTH_RULES = listOf("LargeClass", "LongMethod", "FileLength")
    }
}
