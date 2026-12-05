package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtFile

/**
 * R8: 파일 줄 수 상한. detekt 기본 `LargeClass` 는 클래스 본문만 세서, 확장 함수·최상위 함수로 같은 파일을 늘리는 우회를 못 막는다.
 * iOS `file_length`(800) 와 같다.
 */
class FileLength(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Maintainability,
        description = "[R8] 파일이 너무 길다.",
        debt = Debt.TWENTY_MINS,
    )

    private val threshold: Int = valueOrDefault("threshold", DEFAULT_THRESHOLD)

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        val lines = file.text.lines().size
        if (lines <= threshold) return
        report(
            CodeSmell(
                issue,
                Entity.atPackageOrFirstDecl(file),
                "[R8] 파일이 ${lines}줄이다 (최대 $threshold). " +
                    "고치기: 책임별로 파일을 나눈다 (예: 화면 Composable / 섹션 Composable / 미리보기 / 매퍼). " +
                    "같은 코드를 확장 함수로 옮겨 줄 수만 줄이는 건 해결이 아니다. 정말 하나의 책임이면 " +
                    "`@file:Suppress(\"FileLength\") // 사유` 처럼 같은 줄이나 바로 윗줄에 사유를 적는다.",
            ),
        )
    }

    private companion object {
        const val DEFAULT_THRESHOLD = 800
    }
}
