# Flix departures

Bus departures of Berlin central bus station for the next two hours, from the Flix timetable
API: line code, direction and time in the station's time zone. Shared Kotlin Multiplatform logic,
native UI: Jetpack Compose on Android, SwiftUI on iOS.

## Requirements

- JDK 17
- Android Studio, an emulator or device with API 26+
- Xcode 26, an iOS 17+ simulator
- SwiftLint (`brew install swiftlint`)

## API key

Set `flix.apiKey=<your key>` in `local.properties` or the `FLIX_API_KEY` environment variable.
The key is never committed and is redacted in logs. Without it the app builds but shows
"Timetable unavailable".

## Run

- Android: `./gradlew :androidApp:installDebug`
- iOS: open `iosApp/iosApp.xcodeproj`, choose the `iosApp` scheme and a simulator, and run.

Debug builds can show a fixed scenario instead of live data:

```bash
adb shell am start -n com.flix/.MainActivity --es timetableScenario Empty
```

On iOS, pass the launch argument `-timetableScenario <name>`. Scenarios: `Content`,
`MissingFields`, `Empty`, `NoConnection`, `Server`, `UnexpectedData`, `NoConnectionThenContent`,
`Loading`, `ContentThenRefreshFails`, `PartialThenContent`.

## Tests

```bash
./gradlew check
```

```bash
./gradlew :androidApp:connectedDebugAndroidTest
```

```bash
swiftlint --strict
```

```bash
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination "id=$(./scripts/pick-simulator.sh)"
```

`check` runs the shared unit tests on the JVM and, on a Mac, the iOS simulator, plus detekt and
ktlint, and verifies that release builds contain no test fakes. Tests need no API key. CI runs
the same on every pull request and push to `main`. CI also runs the Android UI tests on an
emulator.

## Architecture

```
model          domain: stations, departures, timetable, time window
boundary       ports: TimetableSource, StationConfig
interactors    use-case contracts: GetTimetableUseCase
application    use-case implementations
data           Ktor client, DTOs, mapping, build config
presentation   shared TimetableViewModel, UI state, intents
common         dispatchers and Kermit logging
shared         Koin graph and the iOS framework (SKIE)
testing        scenario fakes for UI tests; debug builds only
androidApp     Compose screen
iosApp         SwiftUI views, XCUITest
```

- The domain depends on nothing: no Android, Ktor, serialization or DI.
- `boundary` declares ports, `data` implements them.
- ViewModels use use-case contracts, never repositories or DTOs.
- Business rules live in `model`, orchestration in `application`, state in the ViewModel.
- The native UI only renders shared state and sends intents.
- Each layer maps explicitly: DTO, domain object, UI state.
- Time comes from an injected `kotlin.time.Clock`.

## Behaviour

- English only; dark theme on Android and iOS.
- A missing line code, direction or time shows "—"; departures without a time go last.
- A late bus shows its estimated time in red, the scheduled time struck through and a "Late"
  label; the list is sorted by that time.
- A missing station time zone falls back to `Europe/Berlin`.
- A repeated ride id keeps the first ride.
- A passed departure stays until the next refresh.
- Pull to refresh and Retry in every error; no automatic refresh, no cache.
- A failed refresh keeps the list and shows a message with Retry and Dismiss.

## Known limitations

- The API key is embedded in the app binaries, as the specification requires a constant key.
- A wrong device clock gives a wrong time window.
- On the night the clocks go back, a bus late into the repeated hour can show the same time
  twice: a red estimated 02:30 over a struck scheduled 02:30, one hour apart.
