# detekt-rules

가슴속 3천원 아키텍처 규칙을 detekt 커스텀 rule 로 강제한다. 룰셋 ID 는 `threedollars`, 설정은 `config/detekt/detekt.yml`.
iOS `.swiftlint.yml` custom_rules 와 R 번호를 맞춘다(규칙 이유는 iOS 레포 `docs/architecture/RULES.md`).

## 실행

```bash
./gradlew detekt                 # 루트 태스크 하나가 모든 모듈 src 를 본다
./gradlew :detekt-rules:test     # 커스텀 rule 단위 테스트
```

출력은 `파일:줄:열: [R번호] 무엇이 문제인지. 고치기: 어떻게 [규칙ID]` 형식이다. 기존 위반은 `config/detekt/baseline.xml` 에 동결돼 있다.
baseline 은 줄어들기만 해야 한다. 새 위반을 baseline 에 넣어 넘기지 않는다.

## 규칙

| 규칙 | R | iOS 대응 | 막는 것 |
|---|---|---|---|
| `ApiCallOutsideRepository` | R4 | `no_network_manager_outside_network` | UI 계층(ViewModel·Activity·Fragment·`ui` 패키지)에서 Retrofit API import |
| `ViewModelUiDependency` | R5 | `viewmodel_no_uikit_import`, `viewmodel_no_uiapplication` | ViewModel 파일의 View·Activity·Fragment·Compose UI·Intent import |
| `ViewModelInheritsBase` | R5 | `viewmodel_inherits_base` | `*ViewModel` 이 androidx `ViewModel`/`AndroidViewModel` 직접 상속 |
| `HardcodedColor` | R7 | `no_uicolor_literal` | `Color(0xFF…)`, `parseColor("#…")`, `Color.rgb(…)` 리터럴 (core:designsystem 제외) |
| `FileLength` | R8 | `file_length` (800) | 800줄 넘는 파일 |
| `SuppressWithoutReason` | R8 | `length_disable_reason` | 사유 주석 없는 `@Suppress("LargeClass" / "LongMethod" / "FileLength")` |
| `NoPrint` | R9 | `no_print` | `print` / `println` / `System.out.println` |
| `NoComment` | R11 | — | `//`·`/* */`·KDoc 주석 (문자열 속 `//` 는 제외). 예외: `ktlint-disable`·`@formatter:off` 같은 도구 지시, 길이 규칙 `@Suppress` 의 사유 주석, 파일 맨 위 라이선스 헤더. `build/`·`generated/` 는 검사하지 않는다. baseline 없이 켰다 |

기본 규칙 임계값: `LargeClass` 500 (iOS `type_body_length`), `LongMethod` 100 (iOS `function_body_length`). 줄 길이 200 은 ktlint(`.editorconfig`)가 본다.

## 규칙 추가

1. `src/main/kotlin/com/threedollar/detekt/rules/` 에 `Rule` 을 만든다. 메시지는 에이전트가 바로 고칠 수 있게
   `"[R번호] 무엇이 문제인지. 고치기: 어떻게. 예외가 있으면 어떻게 표시하는지"` 로 쓴다.
2. `ThreeDollarsRuleSetProvider` 목록, `src/main/resources/config/config.yml`, 루트 `config/detekt/detekt.yml` 의 `threedollars:` 블록에 등록한다.
3. `src/test/` 에 잡아야 하는 코드·통과해야 하는 코드 테스트를 붙인다 (`io.gitlab.arturbosch.detekt.test.lint`).
4. 로컬에서 새 규칙이 안 걸리면 `./gradlew --stop` 후 다시 돌린다. Gradle 데몬이 detekt 플러그인 클래스로더를 캐시해 예전 jar 를 계속 쓴다.
5. 기존 위반이 있으면 `./gradlew detektBaseline` 으로 baseline 을 다시 만든다. 이때 늘어난 항목이 새 규칙 것뿐인지 diff 로 확인한다.

detekt 1.23 은 Kotlin 2.0 런타임 위에서 돌아서 이 모듈은 `apiVersion`/`languageVersion` 2.0 으로 컴파일한다.
