# PR 프로세스 (한 장 요약)

AI가 코드를 많이 쓰는 환경에서 사람 리뷰어는 **diff 전체가 아니라 의도(TC) · 모듈 경계 · 검증 증거**만 본다.
나머지(스타일, 구조 규칙, 회귀)는 스크립트·테스트·AI가 맡는다. 이 문서는 전체 흐름과 도구 매핑, 그리고 PR 위험도별 요구 수준을 정한다.

iOS 레포(`3dollars-in-my-pocket-ios`)와 **같은 형태·같은 용어**를 쓴다. 테크스펙(노션)·지라 필드·TC 번호는 두 플랫폼이 공유한다.

## 흐름과 도구

| 단계 | 하는 일 | 도구 | 산출물이 가는 곳 |
|---|---|---|---|
| 1. 의도 정의 | 지라 티켓에서 테크스펙 생성, 요약·요구사항·TC 작성 | 지라 Actions "테크스펙 생성" → 노션 | 지라 `테크스펙` 필드 (단일 진실 소스) |
| 2. 코드 작성 | 모듈 경계·리소스 규칙 안에서 구현 | `AGENTS.md`, `docs/context/module-dependencies-current.md`, `docs/context/resource-rules-current.md`, `scripts/check-module-deps.sh`, detekt(`config/detekt/`, `detekt-rules/`)·ktlint(`.editorconfig`) | 로컬 + `lint.yml` |
| 3. 테스트 | TC를 세 계층(유닛/자동화/수동)에 배정 → 승인 → 유닛만 코드 | `/3dollars:test-cases`, `docs/process/testing.md` | `*/src/test/**`, 메서드명 `` `TH1234_TC1_…` `` |
| 4. 동작 증거 | 유닛 결과·TC 커버리지 표 / 자동화 TC 스크린샷·영상 | `test.yml` + `scripts/test-summary.sh`·`scripts/test-failure-comment.py`, `3dollars:simulator-test`(에뮬레이터) | Job Summary·실패/다시 통과 PR 코멘트(자동), 본문 "증거" |
| 5. 스코프 드리프트 | 요구사항 ↔ diff 대조, 스펙 밖 변경 목록 | `/3dollars:drift` | 본문 "스펙 밖 변경" |
| 6. 자동화·수동 범위 | 유닛으로 안 덮이는 TC를 자동화(에이전트·에뮬레이터)와 수동(사람·실기기)으로 가르고 UI 변경 공통 체크 추가 | `docs/process/e2e-and-manual-tests.md` (pr-body가 자동 삽입) | 본문 "TC" 체크리스트 |
| 7. 검증 장치 변경 | 스크립트·CI·규칙 문서를 건드린 PR 표시 | `.github/labeler.yml` + `labeler.yml`, `docs/process/verification-change.md` | 라벨 + 파일 목록 코멘트 |
| 8. 설명 못 하는 부분 | 비자명한 결정 3개를 작성자에게 질문 | `/3dollars:ask-author` | 본문 "설명이 필요한 결정" |
| 9. 반복 지적 → 규칙 | 리뷰 코멘트 집계, 3회↑ 승격 제안 | `/3dollars:review-digest` | 규칙 문서·스크립트 변경 PR |
| PR 생성 | 위 결과를 템플릿에 채워 생성/갱신 | `/3dollars:pr-body` (`.github/PULL_REQUEST_TEMPLATE.md`) | GitHub PR |
| 리뷰 | 의도·경계·증거 기준 리뷰 | `/3dollars:pr-code-review` + 사람 | PR 코멘트 |

작성자 기준 순서: **테크스펙 → 구현 → `/3dollars:test-cases` → `./gradlew testDebugUnitTest` + `scripts/check-module-deps.sh` → (UI면) `simulator-test` → `/3dollars:pr-body`** (pr-body가 drift·ask-author·체크리스트를 안에서 호출).

## 위험도: 경량 / 풀코스

PR 본문 첫 줄 `위험도:`에 적는다. `/3dollars:pr-body`가 아래 기준으로 판정하고, 작성자가 바꿀 수 있다(바꾸면 사유 한 줄).

| | 경량 | 풀코스 |
|---|---|---|
| **조건** | 아래 전부: 문서/테스트/CI만 바뀜 **또는** `:app` 안 단일 화면 패키지의 UI·로직 변경, `:core:*`·`:domain`·`:data`·`:common` 미변경, `gradle/libs.versions.toml`·`common.gradle`·`AndroidManifest.xml` 미변경, 로그인·결제·딥링크·푸시·권한 흐름 미변경 | 하나라도: `module-boundary`·`build-config` 라벨, `:core:*`·`:domain`·`:data`·`:common` 변경, 새 API·Repository, 로그인·결제·딥링크·푸시·권한·광고 흐름, Manifest/권한 변경, 3개 이상 모듈 동시 변경 |
| **자동 검증** | `lint.yml`, `test.yml` | 동일 |
| **본문 필수** | 의도 링크, 변경 불릿, 자동화·수동 TC 체크(해당 시) | + `drift` 요구사항 표 **전체**(스펙 밖 변경만이 아니라), `ask-author` Q/A, UI 변경이면 `simulator-test` Before/After 증거 |
| **사람 리뷰** | 본문만 보고 승인 가능. 스펙 밖 변경이 "없음"이면 diff를 열 필요 없음 | 라벨이 가리키는 파일(검증 장치·Gradle·모듈 경계)을 **먼저** 읽고, 그다음 drift 표의 "부분/없음" 항목 |
| **머지 조건** | CI 초록 + 자동화·수동 TC 전부 체크(자동화는 증거 링크 포함) | + 리뷰 승인 1명 |

라벨은 표시일 뿐이며 워크플로를 조건 실행하지 않는다. 풀코스 요구사항은 작성자와 리뷰어가 본문으로 확인한다.

## 모듈 경계 검사가 잡는 것 / 못 잡는 것

`scripts/check-module-deps.sh`는 두 규칙으로 검사한다.

1. **랭크** — `:app` 50 → `:data` 40 → `:domain` 30 → `:common` 20 → `:core:network` 15 → `:core:ui` 12 → `:core:common` 11 → `:core:abtest`·`:core:designsystem` 10. 자기보다 낮은 계층만 의존한다. 상위로 거슬러 오르는 의존(`:core:* → :app/:data/:domain`, `:domain → :data`, `:core:ui → :core:network` 등)을 잡는다.
2. **금지쌍** — 선형 랭크로는 "`:data`는 `:core:network`를 써도 되지만 `:domain`은 안 된다"를 표현할 수 없어서 명시적으로 막는다.
   - `:domain → :core:network`
   - `:domain`·`:data`·`:core:network` → `:core:ui`·`:core:designsystem`

두 규칙 모두 예외는 `scripts/module-deps-baseline.txt`에 사유와 함께 동결한다. 현재 동결 0건.

**아직 못 잡는 것**: 모듈 경계 안쪽의 누수. 예를 들어 `:domain`이 Retrofit 라이브러리에 직접 의존하는 것(`HomeRepository`의 `okhttp3.MultipartBody`)은 프로젝트 모듈 간선이 아니라 이 스크립트 범위 밖이다.

## 예외

- **핫픽스**(`bugfix/`, `hotfix/`): 테크스펙 생략 가능. 대신 본문 "의도"에 장애 내용 1줄 + 재현 경로, 풀코스 취급.
- **릴리즈 브랜치**(`release/`): `versionCode`·`versionName`·릴리즈 노트 변경만이면 경량.
- **의존성 업데이트**: `gradle/libs.versions.toml`·`common.gradle` 변경은 **풀코스**이며, `AGENTS.md` "버전 변경이나 의존성 업그레이드는 사용자 승인 없이 하지 않는다"가 그대로 적용된다.

## 개발 배포와 릴리즈 마무리

- **개발 배포**: 확인할 브랜치가 여럿이면 `temp/{티켓키들}-verify`로 합쳐 `firebase-distribution.yml`로 올린다(`/3dollars:deploy-dev-build`). temp 브랜치는 확인용이라 PR을 만들지 않는다.
- **릴리즈**: 기능 PR은 `release/vX.Y.Z`로 머지한다. release 브랜치에서 `play-release.yml`을 실행하면 내부 테스트·프로덕션 업로드와 심사 제출까지 한다(`/3dollars:release-playstore`, 디스코드 `/upload-playstore`). develop은 스토어 출시 후에만 바뀐다. master는 쓰지 않는다. 자세한 건 `docs/process/play-release.md`.
- **스토어 출시 후 마무리**(디스코드 `/finish-playstore`): `Release vX.Y.Z` PR을 develop으로 머지 → 그 머지 커밋에 `vX.Y.Z` 태그 → push → `gh release create vX.Y.Z --verify-tag --generate-notes --notes-start-tag <이전 태그> --latest` → 포함 티켓 Done, 지라 버전 `[유저앱/AOS] vX.Y.Z` 릴리즈 → 다음 `release/vX.Y+1.0` 준비.
- **릴리즈 공개 때 자동으로 도는 것**
  - `discord-release-notify.yml`: 디스코드 출시 알림
  - `cleanup-temp-branches.yml`: `temp/*` 중 작업(병합 커밋 제외)이 전부 이번 릴리즈 태그에 들어간 브랜치를 지운다. 아직 릴리즈에 없는 작업이나 temp 전용 커밋(버전 올림·확인용 로그 등)이 있는 temp는 남으니 손으로 지운다. 미리 보려면 `sh scripts/cleanup-released-temp-branches.sh vX.Y.Z --dry-run`

## 규칙을 바꾸고 싶을 때

이 문서, `AGENTS.md`/`CLAUDE.md`, `docs/context/*`, `scripts/check-module-deps.sh`는 **함께** 바뀐다.
입구는 `/3dollars:review-digest`(반복 지적) 또는 `verification-change` 라벨이 붙는 PR이며, 스크립트·CI 변경은 적용 전에 확인받는다.

## iOS 레포와 다른 점

| 항목 | iOS | AOS |
|---|---|---|
| 스타일 린트 | SwiftLint + 베이스라인 | detekt(아키텍처 규칙 R4~R9·주석 금지 R11 커스텀 rule + 코드 스멜) + ktlint(포맷), 각각 baseline. iOS custom_rules 대응표는 `detekt-rules/README.md` |
| SDUI 배치 | `Modules/Core/SDU` | 모델 `:core:common`, 렌더러 `:core:ui`, Gson 디시리얼라이저 `:core:network` (TH-1355) |
| 모듈 경계 검사 | `scripts/check-module-deps.sh` (Tuist `Project.swift`) | `scripts/check-module-deps.sh` (`build.gradle.kts`의 `project(":…")`) |
| 유닛 테스트 | `xcodebuild test` / XCTest | `./gradlew testDebugUnitTest` / JUnit4 |
| 자동화 TC 실행체 | iOS 시뮬레이터 | Android 에뮬레이터 |
| 아키텍처 규칙 문서 | `docs/architecture/RULES.md` (R1~R10) | `docs/context/architecture-current.md` + `docs/context/module-dependencies-current.md` |
| Dev 빌드 배포 | Xcode Cloud → TestFlight | `firebase-distribution.yml` → Firebase App Distribution |
