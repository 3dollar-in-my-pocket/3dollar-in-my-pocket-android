package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtFile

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
