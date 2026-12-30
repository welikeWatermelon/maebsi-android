# android-app

서울 날씨에 맞는 옷차림을 보여주는 "맵시"의 안드로이드 앱. Kotlin, Jetpack Compose, Android 8.0(API 26) 이상.
화면과 동작은 iOS 앱(`maebsi-app`)과 같고, 같은 서버(`maebsi-server`)를 쓴다.

메인(옷을 밀어 날짜 넘기기), 캘린더(옷, 해, 달), 아침 알림 시각 고르기까지 있다. 알림은 시각만 저장하고 실제로 보내지는 않는다. 위젯은 아직 없다.

## 실행

1. [Android Studio](https://developer.android.com/studio)에서 이 폴더를 연다. 필요한 SDK는 Android Studio가 받아 준다.
2. 서버를 켠다. 진짜 서버는 `maebsi-server`의 README를 본다. 화면만 볼 때는 이 폴더의 터미널에서 가짜 서버를 켠다.

   ```sh
   python scripts/fake-server.py
   ```

3. 에뮬레이터를 켜거나 폰을 USB로 연결한 뒤, 폰의 `localhost:3000`을 내 컴퓨터로 이어 준다. 폰을 다시 연결할 때마다 한 번씩 한다.

   ```sh
   adb reverse tcp:3000 tcp:3000
   ```

   `adb`를 못 찾으면 SDK 폴더의 `platform-tools`에 있다. Windows 기본 위치는 `%LOCALAPPDATA%\Android\Sdk\platform-tools`다.

4. Android Studio에서 ▶ Run을 누른다.

처음 한 번, 커밋 메시지 검사를 켠다: `git config core.hooksPath .githooks`

## 검사

Android Studio 아래쪽의 Terminal에서 친다. Windows에서는 `./gradlew` 대신 `.\gradlew`로 친다.

| 명령                                                         | 하는 일                              |
| ------------------------------------------------------------ | ------------------------------------ |
| `./gradlew ktlintFormat`                                     | 모양 맞추기                          |
| `./gradlew ktlintCheck lintDebug`                            | 린트                                 |
| `./gradlew testDebugUnitTest`                                | 테스트. 에뮬레이터가 없어도 된다     |
| `./gradlew testDebugUnitTest -Proborazzi.test.record=true`   | 테스트하면서 화면 사진 남기기        |

사진은 `app/build/outputs/roborazzi`에 저장된다.

## 구조

```
app/src/main/java/com/welikewatermelon/maebsi/
├── MainActivity, MaebsiApplication, AppContainer   앱 시작, 나눠 쓰는 것 만들기
├── data/         서버 호출과 폰에 저장하는 설정
├── model/        서버 응답 타입, 날짜와 달 계산, 화면에 쓰는 글
└── ui/
    ├── MaebsiApp     화면 오가기
    ├── day/          메인
    ├── calendar/     캘린더
    ├── alarm/        아침 알림 창
    ├── component/    여러 화면이 쓰는 조각
    └── theme/        색, 글자, 간격, 움직임
```

| 바꿀 것                         | 볼 곳                                                        | iOS에서는                          |
| ------------------------------- | ------------------------------------------------------------ | ---------------------------------- |
| 색, 글자, 간격, 움직이는 빠르기 | `ui/theme/`                                                  | `Design/Theme.swift`               |
| 메인 화면의 배치                | `ui/day/DayScreen.kt`                                        | `Features/Day/DayView.swift`       |
| 옷 넘기기                       | `ui/day/OutfitStage.kt`                                      | `Features/Day/OutfitStage.swift`   |
| 불러오기, 오류 처리             | `ui/day/DayViewModel.kt`                                     | `Features/Day/DayViewModel.swift`  |
| 캘린더 칸                       | `ui/calendar/DayCell.kt`                                     | `Features/Calendar/DayCell.swift`  |
| 알림 창                         | `ui/alarm/AlarmSheet.kt`                                     | `Features/Alarm/AlarmSheet.swift`  |
| 화면 문구                       | `res/values/strings.xml`                                     | 각 화면 파일                       |
| 서버 응답이 바뀌었을 때         | `model/Recommendation.kt`, `model/DayRecord.kt`              | `Models/`                          |
| 서버 주소                       | `app/build.gradle.kts`의 `API_BASE_URL`                      | `Config/*.xcconfig`                |

앱 아이콘은 임시로 그린 옷걸이다. 글꼴은 [Pretendard](https://github.com/orioncactus/pretendard)(SIL Open Font License 1.1, `docs/Pretendard-LICENSE.txt`)이다.

규칙은 [docs/conventions.md](docs/conventions.md)에 있다.
