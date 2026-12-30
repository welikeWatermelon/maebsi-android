# 안드로이드 앱 컨벤션

직접 만든 규칙이 아니라 Google의 공식 안내와 널리 쓰이는 도구의 기본값을 따른다.
기본값과 다르게 정한 것은 이유를 함께 적는다.

## 1. 폴더

[앱 아키텍처 안내](https://developer.android.com/topic/architecture)의 UI 층과 데이터 층을 그대로 쓴다.

| 폴더            | 넣는 것                                                              |
| --------------- | -------------------------------------------------------------------- |
| `data/`         | Repository. 서버 호출(`network/`)과 폰에 저장하는 설정               |
| `model/`        | 서버 응답과 같은 모양의 타입, 날짜와 달 계산, 화면에 쓰는 글         |
| `ui/화면이름/`  | 화면마다 폴더 하나. Screen, ViewModel, 그 화면에서만 쓰는 조각       |
| `ui/component/` | 두 화면 이상에서 쓰는 조각                                           |
| `ui/theme/`     | 색, 글자, 간격, 움직임. 화면 모양을 바꿀 때 여기부터 본다            |

- 가져다 쓰는 방향은 한쪽이다: `ui → data → model`
- 화면끼리 서로 가져다 쓰지 않는다. 화면을 오가는 일은 `ui/MaebsiApp`이 한다.
- Retrofit은 `data/`에서만 쓴다. 화면은 Repository만 안다.

## 2. 이름

[Kotlin 코딩 컨벤션](https://kotlinlang.org/docs/coding-conventions.html)과 [Compose API 지침](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/compose/docs/compose-api-guidelines.md)을 따른다.

- 화면을 그리는 함수는 대문자로 시작한다. 예: `DayScreen`
- 화면은 `DayScreen`, 화면 상태는 `DayUiState`, 상태를 다루는 곳은 `DayViewModel`, 데이터는 `RecommendationRepository`처럼 역할을 붙인다.
- 불리언은 `is`, `has`, `can`으로 시작한다. 누르면 할 일은 `onClose`처럼 `on`을 붙인다.

## 3. 화면

- **화면 함수는 보여주기만 한다.** 상태를 받아서 그리고, 누른 것을 위로 알린다. 서버 호출과 판단은 ViewModel이 한다.
- **ViewModel은 상태 하나(`StateFlow<...UiState>`)만 내보낸다.** 하루의 상태는 `sealed interface DayState`라서 불러오는 중이면서 오류인 상태가 생길 수 없다.
- 불러오는 중, 준비 중, 오류, 사진 없음을 모두 처리한다.
- 색, 글자, 움직임 시간을 화면 파일에 숫자로 적지 않는다. `ui/theme`의 이름을 쓴다. 그 자리에서만 쓰는 여백은 예외다.
- 화면 문구는 `strings.xml`에 둔다.
- 매 프레임 바뀌는 값은 `graphicsLayer { }` 안에서만 읽는다. 밖에서 읽으면 화면 전체를 매번 다시 만든다.
- 사진과 아이콘 버튼에는 설명을 넣는다. 폰에서 애니메이션을 끄면 옷이 떠다니지 않는다.
- 화면 방향을 고정하지 않는다. 가로로 돌려도 모든 버튼을 누를 수 있어야 한다.

## 4. 코드

- `val`과 `data class`를 먼저 쓴다. `!!`를 쓰지 않는다.
- 비동기는 코루틴과 Flow만 쓴다. ViewModel에서는 `viewModelScope`를 쓴다.
- 인터페이스는 테스트에서 바꿔 끼울 때처럼 구현이 둘 이상일 때만 만든다.
- 라이브러리 버전은 `gradle/libs.versions.toml` 한 곳에 적는다.
- 주석은 **왜** 그렇게 했는지만 적는다.

## 5. 테스트

- 함수 이름에 결과를 문장으로 쓴다. 예: ``fun `받아 둔 날은 다시 받지 않는다`()``
- ViewModel, 서버 응답 읽기, 글 만들기를 테스트한다.
- `ScreenTest`는 앱을 직접 눌러 보고 사진을 남긴다. 보통 폰, 작은 폰, 가로 화면을 본다. Robolectric을 써서 에뮬레이터 없이 돌아간다.

## 6. Git

- `main`은 항상 동작한다. `feat/...`, `fix/...` 브랜치에서 작업하고 PR로 합친다.
- 커밋은 [Conventional Commits](https://www.conventionalcommits.org/ko/v1.0.0/) 형식이다. 설명은 한국어로 쓴다. 예: `feat(day): 사진을 밀어 날짜를 바꾼다`

## 7. 자동으로 검사하는 것

| 규칙                               | 도구                        | 언제            |
| ---------------------------------- | --------------------------- | --------------- |
| 띄어쓰기, 줄바꿈, 이름             | ktlint 기본값               | CI              |
| 안드로이드에서 흔한 실수           | Android Lint, 경고를 오류로 | CI              |
| 모든 컴파일 경고                   | Kotlin, 경고를 오류로       | 빌드            |
| 동작과 화면                        | 테스트                      | CI              |
| 커밋 메시지                        | `.githooks/commit-msg`      | 커밋            |

CI는 GitHub에 올린 뒤부터 돈다. 문서로만 지키는 것: 폴더끼리 가져다 쓰는 방향, 접근성, 상태를 모두 처리했는지.

## 8. 쓰는 라이브러리와 이유

| 라이브러리                          | 이유                                                          |
| ----------------------------------- | ------------------------------------------------------------- |
| Jetpack Compose, Material 3         | Google이 권하는 화면 도구                                     |
| Lifecycle ViewModel, DataStore      | Google이 권하는 상태와 설정 저장 방법                         |
| Retrofit, kotlinx.serialization     | 서버 호출과 JSON 읽기에 널리 쓰인다                           |
| Coil                                | Kotlin으로 만든 이미지 라이브러리. 저장해 두기까지 해 준다    |
| Robolectric, Roborazzi (테스트)     | 에뮬레이터 없이 화면을 눌러 보고 사진을 찍는다                |

## 9. 기본값과 다르게 정한 것

- **Hilt 같은 의존성 주입 도구를 쓰지 않는다.** 나눠 쓰는 것이 둘뿐이라 `AppContainer`로 충분하다. 공식 안내의 [수동 주입](https://developer.android.com/training/dependency-injection/manual) 방식이다. 다섯 개를 넘으면 다시 정한다.
- **Navigation 라이브러리를 쓰지 않는다.** 화면이 둘이고 주고받는 값이 없다. 화면이 늘면 넣는다.
- **서버 응답 타입을 화면에서도 그대로 쓴다.** 두 모양이 같아서 옮겨 적는 코드만 늘어난다. 달라지면 나눈다.
