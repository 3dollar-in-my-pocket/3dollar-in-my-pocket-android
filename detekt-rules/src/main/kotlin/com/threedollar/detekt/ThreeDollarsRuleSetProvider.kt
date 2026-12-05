package com.threedollar.detekt

import com.threedollar.detekt.rules.ApiCallOutsideRepository
import com.threedollar.detekt.rules.FileLength
import com.threedollar.detekt.rules.HardcodedColor
import com.threedollar.detekt.rules.NoComment
import com.threedollar.detekt.rules.NoPrint
import com.threedollar.detekt.rules.SuppressWithoutReason
import com.threedollar.detekt.rules.ViewModelInheritsBase
import com.threedollar.detekt.rules.ViewModelUiDependency
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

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
            SuppressWithoutReason(config),
            NoPrint(config),
            NoComment(config),
        ),
    )

    companion object {
        const val RULE_SET_ID = "threedollars"
    }
}
