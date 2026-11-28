<div align="center">

<img src="core/theme/src/main/zaped_logo-playstore.png" alt="zaped" width="96" height="96" />

# zaped for Android

**Plan your days, tasks and calendar in one place, on your phone.**

The native Android client for zaped: a calendar with day, week, month and schedule views, tasks, Google Calendar sync and an AI assistant that can change your plan for you.

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7f52ff?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285f4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-13%2B-34a853?logo=android&logoColor=white)
![Hilt](https://img.shields.io/badge/DI-Hilt-ff6f00)
![Ktor](https://img.shields.io/badge/HTTP-Ktor-087cfa?logo=ktor&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-AI_Logic-ffca28?logo=firebase&logoColor=black)

[Features](#features) · [Architecture](#architecture) · [Getting started](#getting-started) · [Build variants](#build-variants) · [Commands](#commands) · [Contributing](#contributing) · [License](#license)

</div>

---

## Features

| | |
| --- | --- |
| 🗓️ **Calendar** | Day and week time grids, a month view and a schedule list, with a live current-time indicator and an "up next" card. |
| 📝 **Events** | Create, edit and delete events from bottom sheets, and RSVP to invitations. |
| ✅ **Tasks** | A task list synced with the zaped API and cached locally with Room. |
| ✨ **Ask AI** | A Gemini chat through Firebase AI Logic that can read and change your tasks and events with tool calls. |
| 🔄 **Google Calendar** | Connect Google Calendar from Settings; the app returns through the `zaped://integrations/google` deep link. |
| 🔐 **Accounts** | Email + password and Google sign-in with Credential Manager. Sessions are stored encrypted. |

## Architecture

The app is split into a thin `:app` module with the feature screens and five `:core` modules that it depends on.

```mermaid
flowchart TD
    APP[":app<br/>screens · ViewModels · navigation"]

    subgraph core [":core"]
        DATA[":core:data<br/>repositories · domain models"]
        AUTH[":core:auth<br/>auth state · session"]
        NET[":core:network<br/>Ktor client · API services"]
        STORE[":core:storage<br/>Room · DataStore · secure storage"]
        THEME[":core:theme<br/>design system components"]
    end

    API["zaped API<br/>/v1 + bearer token"]
    FB["Firebase<br/>AI Logic · App Check"]
    GID["Google Identity<br/>Credential Manager"]

    APP --> DATA
    APP --> AUTH
    APP --> THEME
    APP --> FB
    APP --> GID
    DATA --> NET
    DATA --> STORE
    AUTH --> NET
    AUTH --> STORE
    NET --> API
```

```mermaid
flowchart LR
    UI["Compose screen"] -- "user action" --> VM["ViewModel<br/>StateFlow"]
    VM --> REPO["Repository"]
    REPO --> NETWORK["Ktor API service"]
    REPO --> ROOM["Room cache"]
    NETWORK --> REPO
    ROOM --> REPO
    REPO --> VM
    VM -- "UI state" --> UI
```

| Layer | Stack |
| --- | --- |
| UI | Jetpack Compose, Material 3, Navigation 3 |
| State | ViewModels, Kotlin Coroutines and Flow |
| DI | Hilt with KSP |
| Network | Ktor client (OkHttp engine), kotlinx.serialization, bearer auth |
| Storage | Room, DataStore Preferences, encrypted secure storage |
| Auth | zaped API sessions, Credential Manager + Google ID |
| AI | Firebase AI Logic (Gemini) protected by App Check |
| Build | Gradle 9.6 (Kotlin DSL), AGP 9.5, version catalog, JDK 25 toolchain |

### Repository layout

```text
andorid/
├── app/                      Application module
│   └── src/main/java/com/orblabs/zaped/
│       ├── feature/
│       │   ├── auth/         Welcome, sign-in, sign-up, Google sign-in
│       │   ├── calendar/     Time grid, month, schedule, event sheets
│       │   ├── tasks/        Task list
│       │   ├── askAi/        Ask AI chat
│       │   └── settings/     Settings and calendar integrations
│       ├── di/               App-level Hilt modules
│       ├── MainActivity.kt
│       └── ZapedApplication.kt
├── core/
│   ├── auth/                 AuthRepository, AuthState, user profile
│   ├── data/                 Calendar, connection and todo repositories
│   ├── network/              Ktor client factory and API services
│   ├── storage/              Room database, preferences, secure storage
│   └── theme/                Colours, typography and shared Compose components
├── gradle/libs.versions.toml Dependency versions
└── env.properties            Local API and OAuth config (git-ignored)
```

## Getting started

```mermaid
flowchart LR
    A["1 · Prerequisites"] --> B["2 · Clone"] --> C["3 · Firebase"] --> D["4 · Google sign-in"] --> E["5 · env.properties"] --> F["6 · Run"]
```

### 1. Prerequisites

| Tool | Version | Notes |
| --- | --- | --- |
| [Android Studio](https://developer.android.com/studio) | latest stable | bundles the Android SDK |
| Android SDK | API 37 | compile and target SDK |
| Device or emulator | Android 13 (API 33)+ | an emulator image with Google Play is needed for Google sign-in |
| JDK | 25 | Gradle downloads it automatically through the Foojay toolchain resolver |

### 2. Clone

```bash
git clone https://github.com/getzaped/andorid.git
cd andorid
```

Open the folder in Android Studio and let Gradle sync.

### 3. Add the Firebase config

The app uses Firebase for Ask AI and App Check, and the build needs `app/google-services.json`.

1. In the zaped Firebase project, add Android apps for `com.orblabs.zaped.staging` and `com.orblabs.zaped` if they aren't there yet.
2. Download `google-services.json` and place it at `app/google-services.json`. It is git-ignored.

> [!NOTE]
> Debug builds use the App Check **debug provider**. On first launch the app prints a debug token to Logcat (filter for `DebugAppCheckProvider`). Add it in Firebase Console → App Check → Apps → **Manage debug tokens**, or Ask AI requests will be rejected.

### 4. Set up Google sign-in

Google sign-in uses Credential Manager, which needs an **Android** OAuth client for your signing key in the same Google Cloud project as the **Web** client ID the app sends.

1. Print your debug key's SHA-1:

   ```bash
   ./gradlew signingReport
   ```

2. In Google Cloud Console → Credentials, create an OAuth client of type **Android** for package `com.orblabs.zaped.staging` with that SHA-1.
3. Use the project's **Web application** client ID as `google.clientId` in the next step. It must be the same client the zaped server is configured with.

### 5. Create `env.properties`

Create `env.properties` in the repo root. It is git-ignored and read at build time into `BuildConfig`.

```properties
staging.baseUrl=https://api.staging.getzaped.com/
production.baseUrl=https://api.zaped.com/
google.clientId=<web client id>.apps.googleusercontent.com
```

| Key | Used by | Default when missing |
| --- | --- | --- |
| `staging.baseUrl` | `staging` flavor | `https://api.staging.getzaped.com/` |
| `production.baseUrl` | `production` flavor | `https://api.zaped.com/` |
| `google.clientId` | both flavors | the shared web client ID |

> [!TIP]
> To run against your own [zaped backend](https://github.com/getzaped/zaped), point `staging.baseUrl` at an HTTPS URL for it, for example a tunnel to `localhost:3000`. The app doesn't allow plain HTTP.

### 6. Run

Pick the **stagingDebug** variant in Android Studio and press Run, or:

```bash
./gradlew :app:installStagingDebug
```

Sign up or sign in, then connect Google Calendar from **Settings**.

## Build variants

The `environment` flavor dimension decides which backend a build talks to.

| Variant | Application ID | Backend |
| --- | --- | --- |
| `stagingDebug` | `com.orblabs.zaped.staging` | `staging.baseUrl` |
| `stagingRelease` | `com.orblabs.zaped.staging` | `staging.baseUrl` |
| `productionDebug` | `com.orblabs.zaped` | `production.baseUrl` |
| `productionRelease` | `com.orblabs.zaped` | `production.baseUrl` |

Staging and production install side by side because their application IDs differ.

## Commands

| Command | What it does |
| --- | --- |
| `./gradlew :app:installStagingDebug` | Build and install the staging debug app |
| `./gradlew :app:assembleProductionRelease` | Build a production release APK |
| `./gradlew testStagingDebugUnitTest` | Run unit tests |
| `./gradlew :app:connectedStagingDebugAndroidTest` | Run instrumented tests on a connected device |
| `./gradlew signingReport` | Print signing certificate fingerprints |
| `./gradlew clean` | Remove build outputs |

## Contributing

1. Branch from `main`.
2. Keep commits to one line in [Conventional Commits](https://www.conventionalcommits.org) style, e.g. `fix: schedule lists only days with events`.
3. Run the unit tests before opening a pull request against `main`.

`AGENTS.md` explains the `graphify` code graph in `graphify-out/`, which AI coding agents use to navigate the codebase.

## Related

- [zaped](https://github.com/getzaped/zaped): the web app, API server and background worker this app talks to.

## License

[MIT](LICENSE) © getzaped
