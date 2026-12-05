package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.com.intellij.psi.PsiComment
import org.jetbrains.kotlin.com.intellij.psi.PsiWhiteSpace
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.kdoc.psi.api.KDoc
import org.jetbrains.kotlin.psi.KtFile

class NoComment(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Style,
        description = "[R11] 주석을 쓰지 않는다.",
        debt = Debt.FIVE_MINS,
    )

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        PsiTreeUtil.collectElementsOfType(file, PsiComment::class.java)
            .filterNot { it.isToolDirective() || it.isSuppressReason(file.text) || it.isLicenseHeader() }
            .forEach { comment ->
                report(CodeSmell(issue, Entity.from(comment), MESSAGE))
            }
    }

    private fun PsiComment.isToolDirective(): Boolean = TOOL_DIRECTIVE.containsMatchIn(text)

    private fun PsiComment.isSuppressReason(fileText: String): Boolean {
        if (this is KDoc || !text.startsWith("//")) return false
        val lineStart = fileText.lastIndexOf('\n', textRange.startOffset - 1) + 1
        val codeBeforeComment = fileText.substring(lineStart, textRange.startOffset)
        val isTrailingSuppress = SUPPRESS_ANNOTATION.containsMatchIn(codeBeforeComment)
        val isLineAboveSuppress = codeBeforeComment.isBlank() &&
            SUPPRESS_ANNOTATION.matchesAt(lineAfter(fileText, textRange.endOffset).trimStart(), 0)
        return isTrailingSuppress || isLineAboveSuppress
    }

    private fun lineAfter(fileText: String, offset: Int): String {
        val nextLineStart = fileText.indexOf('\n', offset).takeIf { it >= 0 }?.plus(1) ?: fileText.length
        val nextLineEnd = fileText.indexOf('\n', nextLineStart).takeIf { it >= 0 } ?: fileText.length
        return fileText.substring(nextLineStart, nextLineEnd)
    }

    private fun PsiComment.isLicenseHeader(): Boolean {
        if (this is KDoc || !text.startsWith("/*")) return false
        val isAtFileTop = generateSequence(PsiTreeUtil.prevLeaf(this)) { PsiTreeUtil.prevLeaf(it) }
            .all { it is PsiWhiteSpace || it is PsiComment || it.textLength == 0 }
        return isAtFileTop && LICENSE_WORDS.containsMatchIn(text)
    }

    private companion object {
        const val MESSAGE = "[R11] 주석을 쓰지 않는다. 고치기: 주석 대신 이름·함수 분리·타입으로 코드가 스스로 설명되게 바꾸세요. " +
            "예외: ktlint·포매터 지시(`// ktlint-disable` 등), 길이 규칙 `@Suppress` 의 사유 주석, 파일 맨 위 라이선스 헤더."
        val TOOL_DIRECTIVE = Regex("""ktlint-(disable|enable)|@formatter:(on|off)|noinspection|language=""")
        val SUPPRESS_ANNOTATION = Regex("""@Suppress(Warnings)?\(""")
        val LICENSE_WORDS = Regex("""copyright|license""", RegexOption.IGNORE_CASE)
    }
}
