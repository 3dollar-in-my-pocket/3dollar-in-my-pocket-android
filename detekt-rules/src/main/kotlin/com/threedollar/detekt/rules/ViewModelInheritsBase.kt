package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtClass

/**
 * R5: `*ViewModel` 클래스는 androidx `ViewModel`/`AndroidViewModel` 을 직접 상속하지 않고 프로젝트 베이스를 상속한다.
 * iOS `viewmodel_inherits_base` 와 같다.
 */
class ViewModelInheritsBase(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Maintainability,
        description = "[R5] ViewModel 은 프로젝트 베이스 ViewModel 을 상속한다.",
        debt = Debt.TEN_MINS,
    )

    private val baseClasses = valueOrDefault("baseClasses", DEFAULT_BASE_CLASSES)
    private val forbiddenSuperTypes = valueOrDefault("forbiddenSuperTypes", DEFAULT_FORBIDDEN_SUPER_TYPES)

    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        val name = klass.name ?: return
        if (!name.endsWith(VIEW_MODEL_SUFFIX) || name in baseClasses) return
        val directSuper = klass.superTypeListEntries
            .mapNotNull { it.typeReference?.text?.substringBefore('<')?.substringAfterLast('.') }
            .firstOrNull { it in forbiddenSuperTypes }
            ?: return
        report(
            CodeSmell(
                issue,
                Entity.atName(klass),
                "[R5] $name 이 $directSuper 를 직접 상속한다. " +
                    "고치기: ${baseClasses.joinToString(" 또는 ")} 를 상속한다 " +
                    "(새 Compose 화면은 UdfViewModel<Intent, State, Effect>, 기존 XML 화면은 BaseViewModel). " +
                    "베이스가 예외 처리·로딩·크래시 리포트를 공통으로 맡는다.",
            ),
        )
    }

    private companion object {
        const val VIEW_MODEL_SUFFIX = "ViewModel"
        val DEFAULT_BASE_CLASSES = listOf("BaseViewModel", "UdfViewModel")
        val DEFAULT_FORBIDDEN_SUPER_TYPES = listOf("ViewModel", "AndroidViewModel")
    }
}
