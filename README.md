# Philippine Constitution

Read, search and study the 1987 Constitution of the Philippines on Android, iOS, Web and Desktop.

**[Open the web app](https://deanalvero.github.io/philippine-constitution/)** · [Google Play](https://play.google.com/store/apps/details?id=com.lowbottgames.ph.constitution)

One Kotlin codebase that is built with Kotlin Multiplatform + Compose Multiplatform runs on all four platforms.

## Features

**Read**

- The Preamble and all 18 articles, included in the app
- Light, dark, sepia and black themes, with adjustable text size, line spacing and font (the web app has no font choice)
- Collapsible articles, a fast scroller, and your last position remembered
- A two-pane layout on tablets, foldables and large windows

**Search**

- Search by words, by a "quoted phrase" or by a citation such as `Art. 3 Sec. 1`
- Ranked results with highlighted snippets, article filters and recent searches
- Previous and next buttons to move between matches

**Study**

- Bookmarks, highlights in four colors, and notes
- Copy any text with its citation, or share a section as text or an image where the platform supports it
- A quiz with more than 200 multiple-choice questions, each linked to the section it comes from

The app has no accounts, ads or analytics. Your bookmarks, highlights and notes are saved on your device.

## Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :desktopApp:hotRun --auto`
  - Standard run: `./gradlew :desktopApp:run`
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
  - JS target (slower, supports older browsers): `./gradlew :webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

## Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- Desktop tests: `./gradlew :shared:jvmTest`
- Web tests:
  - Wasm target: `./gradlew :shared:wasmJsTest`
  - JS target: `./gradlew :shared:jsTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`

## Notes

Enjoy!