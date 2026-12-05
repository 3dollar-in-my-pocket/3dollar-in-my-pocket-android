package com.threedollar.detekt

import com.threedollar.detekt.rules.ApiCallOutsideRepository
import com.threedollar.detekt.rules.FileLength
import com.threedollar.detekt.rules.HardcodedColor
import com.threedollar.detekt.rules.LengthSuppressWithoutReason
import com.threedollar.detekt.rules.NoPrint
import com.threedollar.detekt.rules.ViewModelInheritsBase
import com.threedollar.detekt.rules.ViewModelUiDependency
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

/**
 * 가슴속 3천원 아키텍처 규칙(R4~R9) 모음. iOS `.swiftlint.yml` custom_rules 와 번호를 맞춘다.
 *
 * 새 규칙 추가: `rules/` 에 [io.gitlab.arturbosch.detekt.api.Rule] 을 만들고 아래 목록과
 * `config/detekt/detekt.yml` 의 `threedollars:` 블록에 등록한 뒤 테스트를 붙인다. 자세한 절차는 `detekt-rules/README.md`.
 */
class ThreeDollarsRuleSetProvider : RuleSetProvider {
    override val ruleSetId: String = RULE_SET_ID

    override fun instance(config: Config): RuleSet = RuleSet(
        ruleSetId,
        listOf(
            ApiCallOutsideRepository(config),
            ViewModelUiDependency(config),
            ViewModelInheritsBase(config),
            HardcodedColor(config),
            FileLength(config),
            LengthSuppressWithoutReason(config),
            NoPrint(config),
        ),
    )

    companion object {
        const val RULE_SET_ID = "threedollars"
    }
}
