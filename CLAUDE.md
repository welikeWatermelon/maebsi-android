# android-app

- 코드를 쓰기 전에 `docs/conventions.md`를 읽고 따른다.
- 끝내기 전에 `./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug`를 통과시킨다.
- 린트 규칙을 끄거나 `@Suppress`, `tools:ignore`를 쓰지 않는다. 규칙이 맞지 않으면 먼저 물어본다.
- 화면 모양과 동작은 iOS 앱(`maebsi-app`)과 같게 유지한다. 한쪽을 바꾸면 다른 쪽도 바꿀지 물어본다.
- 비밀 값과 서명 키는 커밋하지 않는다. 앱 안에 넣은 값은 누구나 꺼내 볼 수 있다.
- `main`에 바로 커밋하지 않는다. 브랜치를 만들고 PR로 합친다.
