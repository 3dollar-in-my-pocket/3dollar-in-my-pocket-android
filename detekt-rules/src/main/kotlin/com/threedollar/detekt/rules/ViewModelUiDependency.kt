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
 * R5: ViewModel 파일은 화면(View·Activity·Fragment·Compose UI·Intent)을 import 하지 않는다.
 * iOS `viewmodel_no_uikit_import` + `viewmodel_no_uiapplication` 과 같다.
 */
class ViewModelUiDependency(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Maintainability,
        description = "[R5] ViewModel 은 UI 를 모른다.",
        debt = Debt.TWENTY_MINS,
    )

    private val forbiddenImports = valueOrDefault("forbiddenImports", DEFAULT_FORBIDDEN_IMPORTS)

    override fun visitImportDirective(importDirective: KtImportDirective) {
        super.visitImportDirective(importDirective)
        val imported = importDirective.importedFqName?.asString() ?: return
        imported.matchesAnyPrefix(forbiddenImports) ?: return
        if (!importDirective.containingKtFile.declaresClassEndingWith(listOf(VIEW_MODEL_SUFFIX))) return
        report(
            CodeSmell(
                issue,
                Entity.from(importDirective),
                "[R5] ViewModel 은 화면을 모른다: $imported 를 import 하지 않는다. " +
                    "고치기: 화면 전환·토스트·URL 열기·다이얼로그는 Effect(UdfViewModel) 나 SharedFlow 이벤트로 내보내고 " +
                    "Activity/Fragment/Composable 에서 처리한다. Compose 입력 타입(TextFieldValue 등)은 String 같은 순수 상태로 들고 UI 에서 변환한다.",
            ),
        )
    }

    private companion object {
        const val VIEW_MODEL_SUFFIX = "ViewModel"
        val DEFAULT_FORBIDDEN_IMPORTS = listOf(
            "android.view.",
            "android.widget.",
            "android.app.Activity",
            "android.app.Dialog",
            "android.content.Intent",
            "androidx.activity.",
            "androidx.appcompat.",
            "androidx.fragment.",
            "androidx.navigation.",
            "androidx.compose.ui.",
            "androidx.compose.foundation.",
            "androidx.compose.material",
        )
    }
}
