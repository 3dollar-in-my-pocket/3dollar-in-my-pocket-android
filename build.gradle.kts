// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kapt) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.kotlinx.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.detekt)
}

/**
 * detekt 는 루트 태스크 하나로 모든 모듈의 소스를 검사한다. 안드로이드 variant 설정이 필요 없어 빠르고,
 * baseline 이 `config/detekt/baseline.xml` 한 파일에 모인다. 규칙과 이유는 `config/detekt/detekt.yml`.
 */
detekt {
    buildUponDefaultConfig = true
    parallel = true
    config.setFrom(files("config/detekt/detekt.yml"))
    baseline = file("config/detekt/baseline.xml")
    source.setFrom(
        subprojects.map { it.projectDir.resolve("src") }.filter { it.exists() },
    )
}

dependencies {
    detektPlugins(project(":detekt-rules"))
}

tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
    jvmTarget = "17"
    exclude("**/build/**")
    reports {
        html.required.set(true)
        sarif.required.set(false)
        xml.required.set(false)
        txt.required.set(false)
        md.required.set(false)
    }
}

tasks.withType<io.gitlab.arturbosch.detekt.DetektCreateBaselineTask>().configureEach {
    jvmTarget = "17"
    exclude("**/build/**")
}

/**
 * ktlint 는 모듈마다 붙인다. 모듈별 baseline 은 `config/ktlint/baseline-<모듈>.xml`.
 * 고치기: `./gradlew ktlintFormat` (자동 수정), 검사: `./gradlew ktlintCheck`.
 */
val ktlintVersion = libs.versions.ktlint.cli.get()

subprojects {
    if (!buildFile.exists()) return@subprojects
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
        version.set(ktlintVersion)
        android.set(true)
        verbose.set(true)
        baseline.set(rootProject.file("config/ktlint/baseline-${path.removePrefix(":").replace(':', '-')}.xml"))
        filter {
            exclude { it.file.path.contains("/build/") }
        }
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
