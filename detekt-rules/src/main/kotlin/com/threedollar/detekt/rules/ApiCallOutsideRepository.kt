package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtImportDirective

/**
 * R4: UI 계층(ViewModel·Activity·Fragment·`ui` 패키지)에서 Retrofit API 인터페이스를 직접 쓰지 않는다.
 * iOS `no_network_manager_outside_network` 와 같다.
 */
class ApiCallOutsideRepository(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Maintainability,
        description = "[R4] 서버 호출은 Repository 에서만 한다.",
        debt = Debt.TWENTY_MINS,
    )

    private val forbiddenImports = valueOrDefault("forbiddenImports", DEFAULT_FORBIDDEN_IMPORTS)
    private val uiClassSuffixes = valueOrDefault("uiClassSuffixes", DEFAULT_UI_CLASS_SUFFIXES)
    private val uiPackageSegments = valueOrDefault("uiPackageSegments", DEFAULT_UI_PACKAGE_SEGMENTS)

    override fun visitImportDirective(importDirective: KtImportDirective) {
        super.visitImportDirective(importDirective)
        val imported = importDirective.importedFqName?.asString() ?: return
        imported.matchesAnyPrefix(forbiddenImports) ?: return
        val file = importDirective.containingKtFile
        val packageSegments = file.packageFqName.asString().split('.')
        val isUiLayer = file.declaresClassEndingWith(uiClassSuffixes) ||
            packageSegments.any { it in uiPackageSegments }
        if (!isUiLayer) return
        report(
            CodeSmell(
                issue,
                Entity.from(importDirective),
                "[R4] UI 계층에서 Retrofit API($imported)를 직접 쓰지 않는다. " +
                    "고치기: :domain 의 Repository 인터페이스에 메서드를 추가하고(없으면 새로 만들고) " +
                    ":data 의 RepositoryImpl 에서 API 를 호출한 뒤, ViewModel 은 Repository 를 @Inject 생성자로 받는다.",
            ),
        )
    }

    private companion object {
        val DEFAULT_FORBIDDEN_IMPORTS = listOf(
            "com.threedollar.network.api.",
            "com.zion830.threedollars.network.NewServiceApi",
        )
        val DEFAULT_UI_CLASS_SUFFIXES = listOf("ViewModel", "Activity", "Fragment")
        val DEFAULT_UI_PACKAGE_SEGMENTS = listOf("ui", "presentation")
    }
}
