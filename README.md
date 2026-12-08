# Calc

A clean Android calculator app built with Kotlin and XML layouts.

## Design Reference

![Calculator UI](./extras/reference.png)

## Features

- Basic arithmetic: addition (`+`), subtraction (`-`), multiplication (`*`), and division (`÷`)
- Chained operations and decimal support (`.`)
- Utility actions: all clear (`AC`), backspace (`⌫`), percentage (`%`), and sign toggle (`±`)
- Edge-to-edge UI with styled system bars and dark theme palette

## Tech Stack

- **Language:** Kotlin (JVM 11)
- **UI:** Android XML (`ConstraintLayout`, `GridLayout`, Material 3 `MaterialButton`)
- **Min SDK:** 24 | **Target / Compile SDK:** 36

## Project Structure

- `app/src/main/java/com/example/calc/MainActivity.kt` — Activity setup, window insets, and calculator logic
- `app/src/main/res/layout/activity_main.xml` — Main UI layout (top bar, display, keypad)
- `app/src/main/res/values/colors.xml` — App color palette
- `app/src/main/res/values/strings.xml` — Button labels and app strings
- `app/src/main/res/values/themes.xml` — Material 3 theme and button styles

## Getting Started

1. Open the project in **Android Studio**.
2. Let Gradle sync complete.
3. Run the `app` configuration on an emulator or physical Android device (API 24+).

Or build from the command line:

```bash
./gradlew assembleDebug
```
