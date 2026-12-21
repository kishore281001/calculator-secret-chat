# Calculator Secret Chat

This project uses one application/package identity:

- App name: Calculator Secret Chat
- Package: `com.calculatorsecretchat`
- Application ID: `com.calculatorsecretchat`

The earlier `com.mechatron...`, `com.nexletronics...`, and `com.example...` entries were duplicate starter files. They have been removed so Android launches the correct calculator activity.

## Open in Android Studio

Open the `CalculatorSecretChat` folder in Android Studio. Do not open the ZIP file directly.

## Build from the Android Studio Terminal

```powershell
.\gradlew.bat clean
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

The current build contains the working calculator screen. Supabase, account login, secret-code unlock, messaging, attachments, and notifications will be added in the next development phases.
