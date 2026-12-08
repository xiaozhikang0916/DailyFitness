# AGENT.md

Guide for AI coding agents working on the **DailyFitness** Android project.

## Project Overview

DailyFitness is a local-first Android app for recording daily fitness workouts and body data.
Users define their own train parts (muscle groups) and actions (exercises), log workout sets and
body metrics (weight, etc.), and view history/statistics. An optional, opt-in **AI Coach**
feature recommends today's plan or the next set using an LLM (DeepSeek by default).

- **Language:** Kotlin 2.4.20
- **UI:** Jetpack Compose (Material 3, Compose BOM `2026.08.00`)
- **Build:** Gradle (Kotlin DSL) + AGP `9.4.0`, JDK 17, `compileSdk = 37`, `minSdk = 29`
- **DI:** Koin 4.2.2 (pure Kotlin DSL, no code generation)
- **Persistence:** Room 2.8.4 + DataStore Preferences
- **Navigation:** Navigation 3 (`androidx.navigation3`) with type-safe `NavKey` routes
- **Async:** Kotlin Coroutines / Flow
- **State machines:** FlowRedux 2.x
- **LLM:** Koog (`ai.koog`) + Ktor client
- **Charts:** Vico
- **License:** GPLv3

Version catalog: `gradle/libs.versions.toml`. Dependency versions **must** be added there, never
hardcoded in module build files.

## Module Structure

Gradle modules are declared in `settings.gradle`:

```
:app            Android host shell: MainActivity/Application, DI, SAF, notification service wiring
:session        Kotlin Multiplatform module: session logic + Android service/notification
:database       Kotlin Multiplatform module (Android + iOS): Room database, DAOs, repository implementations
:repository     Kotlin Multiplatform module (Android + iOS): interfaces + domain models shared across modules
:calendar       KMP/Compose Multiplatform calendar widgets (Compose Resources)
:chart          KMP/Compose Multiplatform line-chart widgets (Vico 3 wrapper)
:settings       Kotlin Multiplatform module (Android + iOS): settings logic + data definitions
:settings-ui    KMP/Compose Multiplatform settings UI + ViewModels (Compose Resources)
:ai-coach       Kotlin Multiplatform module (Android + iOS): AI Coach domain layer
:ai-coach-ui    AI Coach Compose UI + FlowRedux state machine
:composeApp     KMP/Compose Multiplatform app shell (Android + iOS): pages, NavDisplay, theme, widgets, VMs
:logging        KMP logging facade: Android Log / iOS NSLog
iosApp          Xcode app target: SwiftUI + ComposeUIViewController (not a Gradle module)
```

### Dependency direction

```
                    :app
   ┌─────────┬───────────┬────────────┬──────────┬─────────┬──────────┐
   ▼         ▼           ▼            ▼          ▼         ▼          ▼
:session :ai-coach-ui :settings-ui :settings :database :calendar  :chart
   │         │            │            │          │         │
   │         ▼            ▼            │          ▼         │
   │      :ai-coach     :settings      │      :repository ◄─┘
   │         │            │            │          ▲
   └─────────┴────────────┴────────────┴──────────┘
```

Rules of thumb:

- `:repository` has no project dependencies (interfaces + models only) and is depended on by feature/data modules.
- The KMP modules target `android`, `iosArm64` and `iosSimulatorArm64`; `iosX64` is intentionally
  not enabled because `androidx.annotation:1.11.0` has no `iosX64` variant.
- `:database` **implements** the `:repository` interfaces and is also a KMP module; its
  Android/iOS database construction is wired outside the module.
- `:settings` and `:ai-coach` are also KMP modules and must stay free of `javax.inject`,
  DI annotations and Android APIs in `commonMain`; DI definitions are plain Koin `module`
  blocks declared by the owning module, and platform wiring lives in the Android app.
- `:settings-ui` never touches the platform file picker: the app injects an
  `ExportDirectoryProvider` (implemented with the Storage Access Framework in `:app`).
- `:app` is the only module that knows about `MainActivity`, `NavKey`s, and concrete DI graphs.
- Feature modules (`:session`, `:ai-coach`) expose interfaces/facades; `:app` wires entry points only.
- Never introduce an upward dependency (e.g. `:ai-coach` must not depend on `:app` or `:ai-coach-ui`).

## Key Directories

```
app/src/main/java/site/xiaozk/dailyfitness/
├── MainActivity.kt              # ComponentActivity, forwards intents to NavIntentBus
├── FitnessApplication.kt        # startKoin { appModules(...) + extraModules() }
├── di/                          # Android host Koin graph: Platform / Database / Domain / Logger
├── export/                      # Android SAF export provider
├── nav/                         # Android notification navigation provider
└── page/aicoach/                # AI Coach host page (A2UI is Android-only)

composeApp/src/commonMain/kotlin/site/xiaozk/dailyfitness/
├── AppHost.kt                   # Root Compose: NavDisplay + composition locals (AI tab slot)
├── nav/                         # Navigation3 routes, NavIntentBus, snackbar, session mapper
├── page/                        # Shared screen composables grouped by feature
│   ├── training/                # Home workout, monthly view, day detail, add-set flow
│   ├── body/                    # Body data pages
│   ├── action/                  # Train part/action library pages
│   └── settings/                # Settings tab, AI settings + data export pages
├── widget/                      # Reusable app widgets (scaffold, FAB, dropdown, chips…)
├── theme/                       # Compose theme (Color/Type/Theme; dynamic color expect/actual)
├── di/                          # Shared ViewModel/reducer Koin module
└── utils/                       # Formatting and unit helpers (date format expect/actual)

composeApp/src/androidMain/     # Android-only AppHost bits (session launcher, dynamic color)
composeApp/src/iosMain/         # iOS entry + graph: MainViewController, iosModules,
                                # iosPlatformModule/iosDatabaseModule, export provider
```

Test sources of KMP modules live under `src/androidHostTest/kotlin/...`; iOS runtime tests
under `src/iosTest/kotlin/...`; Android instrumented Room tests under
`database/src/androidDeviceTest/kotlin/...`. The app's `src/debug` holds
`@PreviewParameterProvider`s and the seeded debug database (`app/src/debug/assets/fitness.db`).

## Architecture & Conventions

### Layering

`UI (Composable)` → `ViewModel / StateMachine` → `Repository interface` → `Room DAO / DataStore`.
Composables never touch DAOs directly; ViewModels never reference Android UI types.

### Navigation (Navigation 3)

- All destinations are `@Serializable` `NavKey` subtypes in `composeApp/.../nav/Routes.kt`.
  Arguments are typed properties on the route (no string URLs / JSON encoding).
- `composeApp/.../AppHost.kt` owns the `NavBackStack<NavKey>` and the `NavDisplay` entry provider.
  Start destination is `HomeTraining`; the back stack is flat.
- Pages never receive or mutate the `NavBackStack`; `AppHost` passes explicit navigation/back
  callbacks into each entry. `NavDisplay(onBack = ...)` handles system/predictive back.
- Bottom tabs are modeled by the `HomeTab` enum.
- Dialogs are local UI state, **not** nav destinations.
- The back stack must survive process death: keep routes `@Serializable` and register new
  ones in `NavKeySerializersModule` if the explicit serializers path is needed.
- Cross-module navigation is decoupled via capabilities:
  - `:session` defines `WorkoutSessionNavProvider` (PendingIntents), implemented by `:app`
    (`AppSessionNavProvider`).
  - Android notification actions are mapped to a platform-neutral action string and routed
    through `NavIntentBus`; `SessionNavMapper.kt` maps them to routes.
  - AI Coach is Android-only: `:app` passes `AiCoachHomePage` through the `aiCoachContent` slot
    and iOS hides the tab via `LocalShowAiCoach = false`.

### State management

Two patterns coexist:

1. **Plain MVVM** for simple/read-mostly screens: ViewModel + `Flow`/`StateFlow`
   (e.g. `HomeWorkoutPageViewModel`, `BodyViewModel`). UI state is often a `data class`
   with an `ActionStatus` (`Idle`/`Loading`/`Done`/`Failed`) from `base/BaseIntent.kt`.
2. **FlowRedux 2.x state machines** for stateful flows: implement
   `FlowReduxStateMachineFactory<State, Action>`. The machine instance is **stateless** —
   all durable state travels in the immutable state object (e.g. `AddWorkoutUiState`,
   `AiCoachUiState`). When the machine needs constructor parameters (e.g. an AI suggestion
   prefill), take them as normal constructor parameters and pass them from the caller via
   `koinViewModel(parameters = { parametersOf(...) })` (the old `@AssistedInject` /
   `@AssistedFactory` pair is gone). The older hand-rolled
   `IIntent`/`IntentResult` + reducer pattern (`base/BaseIntent.kt`) is legacy;
   new stateful flows should prefer FlowRedux.

State machines have focused unit tests (see `*StateMachineTest.kt`).

### Dependency injection (Koin)

- Single container started in `FitnessApplication.onCreate()`:
  `startKoin { logger(KoinLogcatLogger(...)); modules(appModules(app) + extraModules()) }`.
  `appModules()` is the one auditable list of modules; debug builds append
  `debugDatabaseModule` through `DebugFitnessApplication` (selected by
  `app/src/debug/AndroidManifest.xml`, so release never references debug code).
- **Module-owned definitions**: each module declares its own graph next to the code it wires
  (`database/di/DatabaseRepositoriesModule.kt`, `settings/di/SettingsModule.kt`,
  `ai-coach/config/AiCoachConfigModule.kt`, `session/di/SessionModule.kt` +
  `SessionAndroidModule.kt` / `SessionIosModule.kt`,
  `settings-ui/di/SettingsUiKoinModule.kt`, `ai-coach-ui/di/AiCoachUiModule.kt`,
  `composeApp/di/ViewModelModule.kt`).
  `:app` owns the Android host graphs:
  - `PlatformModule` — every `Context`-dependent capability (app Context, AI Coach `DataStore`
    behind `named(AI_COACH_DATA_STORE)`, Koog HTTP client, coach locale, `NavIntentBus`,
    export-directory provider, session nav provider).
  - `DatabaseModule` — only the Android `RoomDatabase.Builder` / `AppDataBase` construction;
    the DAO and repository bindings are the shared `databaseRepositoriesModule`. The debug seed
    is picked up via `getOrNull(named(DEBUG_DATABASE_BUILDER))`.
  - `DomainModule` — the Android-only domain objects (LLM session factory, plan executor,
    engine). Engine needs `A2uiCapabilityProvider`, so it cannot be shared with iOS.
- **iOS graph**: `composeApp/iosMain/di/IosKoinModules.kt` (`iosModules()`) mirrors
  `appModules()` and is started from `MainViewController()`. Differences: `iosPlatformModule`
  (Application Support DataStore, `NavIntentBus`, `IosExportDirectoryProvider`) +
  `iosDatabaseModule` instead of the Android platform modules, `sessionIosModule` instead of
  `sessionAndroidModule`, and **no** `domainModule` / `aiCoachUiModule` (no AI Coach on iOS).
  Add new module graphs to both lists.
- `:app` also exposes `platformModuleOf { }` as a test seam and `IosKoinGraphTest` starts the
  real iOS graph on the simulator, instantiating DB/repos/session/export/VM.
- Choose `single` for stateful/capability objects, `factory` for stateless ones
  (`AddWorkoutStateMachine`, reducers, `WorkoutSessionNotification`), and `viewModel { }` for
  ViewModels (cached by the `ViewModelStore`, exactly like Hilt did).
- Parameters: `viewModel { params -> X(get(), params.get(0)) }` and
  `koinViewModel(parameters = { parametersOf(arg) })`. Read parameters **by index**, never by
  type — `partId`/`actionId` are both `Int`. Inside a definition, plain `get()` does not
  propagate parameters; use `get { parametersOf(...) }`.
- `koinViewModel()` comes from `koin-compose-viewmodel`, which transitively pulls
  `koin-android` (appcompat / fragment-ktx / activity-ktx on the app compile classpath). This
  is a **conscious trade-off**: Hilt used to bring `androidx.fragment` too, so the net
  dependency change is ~0. Do not "clean it up" without switching `:app` to
  `koin-core-viewmodel` plus a local `koinViewModel` adapter.
- `MainActivity` / `WorkoutSessionService` use `KoinComponent` + `by inject()`.
- Do **not** add DI annotations (`javax.inject`, Hilt, or Koin annotations) to `:repository`,
  `:database`, `:settings`, `:ai-coach`: their `commonMain` must compile for iOS. Koin
  definitions there are plain `module { single { ... } }` blocks, identical for every target.
- Koin resolves at runtime, not compile time: a missing binding fails on first resolution.
  Keep the affected screen in the smoke checklist when touching the graph.

### Persistence

- **Room** in `:database` (`AppDataBase`, version 2, auto-migration 1→2). It is a KMP module:
  the database is linked to the generated `AppDatabaseConstructor` (`@ConstructedBy`), and the
  iOS target uses `androidx.sqlite:sqlite-bundled`. Entities are `DB*` and map to `:repository`
  models. Schemas are exported to `database/schemas/` — commit them.
- Add a schema/migration whenever entities change; never bump the version without one.
- **DataStore** holds lightweight prefs: workout session state
  (`session/commonMain/.../SessionStore.kt`; Android Context delegate / iOS Application Support
  path are platform-provided) and the AI Coach config/API key
  (`ai-coach/config/DataStoreAiCoachConfigStore.kt`).
- The AI Coach API key is deliberately excluded from cloud backup and device transfer
  (`app/src/main/res/xml/data_extraction_rules.xml` + `backup_rules.xml`). Preserve this.
- **One instance per file**: on Android the `preferencesDataStore` delegate already gives a
  process-wide store; on iOS `createSessionDataStore` / `createAiCoachConfigDataStore` are
  exposed through `defaultSessionDataStore()` / `defaultAiCoachConfigDataStore()` lazy
  singletons, and `IosDatabaseModule` keeps a lazy `AppDataBase`. DataStore throws
  `IllegalStateException` when two live stores share a file (it happens as soon as the Koin
  graph is started twice, e.g. in tests) - never create them per `module { }` call.

### Workout session

`:session` is a KMP module: `commonMain` owns `WorkoutSessionController`,
`WorkoutSessionStateMachine`, `SessionStore` and the DataStore-backed implementation;
`androidMain` owns `WorkoutSessionService` (foreground service, `specialUse` type), the ongoing
notification and the PendingIntent navigation capability; `iosMain` provides the Application
Support DataStore path. `:app` only starts/finishes the session and provides notification
navigation. Set counts are derived from repositories; only `active`/`startedAt` are persisted.

### AI Coach

- `:ai-coach` — domain only, no Compose. `IAiCoach.recommendToday` is stateless: the caller
  passes in-memory `CoachMessage` history and receives new turns in the result.
  - Case A: no workout today → full plan (`TodayPlan`).
  - Case B: workout exists today → next-set advice (`NextAdvice`).
  - `PlanExecutor` abstracts the LLM; `AiCoachEngine` is unit-tested with a fake executor (no network).
- `:ai-coach-ui` — Compose UI + `AiCoachStateMachine` (FlowRedux). Assistant content is a
  **UI-agnostic descriptor** (`CoachMessageContent`); localization happens in UI via string
  resources. Do not hardcode display strings in the domain/engine.
- Privacy invariant: **no network call unless the user actively triggers a recommendation.**
  Only training summaries (names/sets/weight/reps/duration) are sent; never notes or body data.
- Real-LLM tests are opt-in: `./gradlew :ai-coach:testAndroidHostTest -Pdeepseek.apiKey=sk-...`
  (or `DEEPSEEK_API_KEY`). Default domain tests use fakes and run offline.

### iOS app shell

- `:composeApp` hosts the shared Compose UI for Android and iOS and exposes
  `MainViewController()` for Swift. The Android app consumes its Android target.
- `MainViewController()` starts the iOS Koin graph (`iosModules()`) once, then mounts the same
  `AppHost` as Android with `showAiCoach = false`.
- `iosApp` is a minimal SwiftUI wrapper around `ComposeUIViewController`.
- `IosExportDirectoryProvider` writes the JSON export to `Documents/exports/` (no folder
  picker on iOS). A share sheet can be added later without touching `:settings-ui`.
- iOS UI flows are covered by `composeApp/src/iosTest/.../ui/AppFlowSmokeTest.kt`: a Compose
  UI test that mounts the real `AppHost` (real Koin graph + Room + resources) and walks
  home / month report / body / train parts / settings / data export. Strings are resolved via
  the resource catalogs, so the tests are language independent. Add a case there when a new
  iOS-reachable screen is introduced.
- `iosApp/iosApp/Info.plist` must keep
  `CADisableMinimumFrameDurationOnPhone = true`; Compose Multiplatform fails at startup otherwise.
- The Xcode build phase runs
  `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`; do not commit
  `iosApp/build/` or `composeApp/build/` (already covered by `build/` in `.gitignore`).

### Logging

- Use `site.xiaozk.dailyfitness.logging.Log` (`d`/`i`/`w`/`e`).
- Never import `android.util.Log` outside `:logging/androidMain`; it breaks iOS compilation.
- The iOS actual logs through `NSLog`; keep the facade in `commonMain` free of platform APIs.
- Add `implementation(project(":logging"))` to any module that needs to log.

### Compose Resources in KMP modules

- `:composeApp`, `:calendar` and `:settings-ui` keep user-facing strings/weekday labels in
  `src/commonMain/composeResources/`. The Android app only keeps `app_name` in its own
  `res/values/strings.xml` for the manifest.
- Set `androidResources { enable = true }` in the KMP Android target. Without it the
  Compose resources asset task has no output directory and an Android app fails at runtime with
  `MissingResourceException` even though compilation succeeds.
- The generated `Res` class is configured with an explicit `packageOfResClass`; import the
  generated accessor properties as well as `Res` (wildcard import is fine for many strings).

### UI conventions

- One Composable per file where practical, grouped under `page/<feature>/`.
- Each screen hosts its own `Scaffold` (top bar / bottom bar / FAB); `AppHost` only hosts
  `NavDisplay`.
- App-wide UI state is passed via composition locals: `LocalAppSnackbarHostState` and
  `LocalShowAiCoach` (`nav/AppLocals.kt`). The navigation back stack is **not** a composition
  local; navigation and back actions are explicit callbacks from `AppHost`.
- Reusable widgets live in `composeApp/.../widget/`; reusable visual components in the KMP
  `:calendar` / `:chart` modules.
- All user-facing strings go to `composeResources/values/strings.xml` **and**
  `values-zh-rCN/strings.xml` (the app ships English + Simplified Chinese). Keep both in sync.
- Use Material 3 theming from `composeApp/.../theme/`; do not introduce a second theme.
- Preview sample data belongs in `src/debug` `PreviewParameterProvider`s.

## Build & Test Commands

```bash
# Build all modules (debug)
./gradlew assembleDebug

# Build every variant (release requires signing env vars, see CI below)
./gradlew assemble

# Build/link the iOS Compose framework (macOS only)
./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64

# Build the iOS app shell (macOS + Xcode; build/ is git-ignored)
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp \
  -configuration Debug -sdk iphonesimulator \
  -derivedDataPath iosApp/build CODE_SIGNING_ALLOWED=NO build

# Run all Android unit tests (aggregate task across modules)
./gradlew test

# KMP modules use Android host tests
./gradlew :database:testAndroidHostTest :session:testAndroidHostTest :settings:testAndroidHostTest :settings-ui:testAndroidHostTest :composeApp:testAndroidHostTest :ai-coach:testAndroidHostTest

# iOS runtime smoke tests (macOS only)
./gradlew :database:iosSimulatorArm64Test        # Room KMP on iOS
./gradlew :session:iosSimulatorArm64Test         # session DataStore on iOS
./gradlew :composeApp:iosSimulatorArm64Test      # iOS Koin graph + AppHost UI flows

# The composeApp test task runs two suites on the simulator:
#  - IosKoinGraphTest: resolves DB/repos/session/export/VM from the real graph
#  - AppFlowSmokeTest: Compose UI test driving AppHost (home/month/body/train/settings/export)
# CI has no Simulator.app, so these UI tests are the way to cover iOS flows.

# Single module tests
./gradlew :app:testDebugUnitTest
./gradlew :session:testAndroidHostTest

# AI Coach real-LLM tests (opt-in, network + API key required)
./gradlew :ai-coach:testAndroidHostTest -Pdeepseek.apiKey=sk-...
```

- Always run `./gradlew test :database:testAndroidHostTest :session:testAndroidHostTest :settings:testAndroidHostTest :ai-coach:testAndroidHostTest`
  (and `./gradlew assembleDebug` if build files/DI changed) before finishing a task.
- **Pre-push / pre-MR gate:** before pushing a branch or opening a merge request, verify that
  the project **builds** and that the **unit tests of every module touched by the change pass**.
  At minimum run `./gradlew assembleDebug` plus the affected modules' tests, e.g.
  `./gradlew :app:testDebugUnitTest :ai-coach-ui:testDebugUnitTest`. When in doubt, run the full
  `./gradlew test :database:testAndroidHostTest :session:testAndroidHostTest :settings:testAndroidHostTest :settings-ui:testAndroidHostTest :ai-coach:testAndroidHostTest`.
  Do not push or open an MR with a failing build or failing tests.
- Release signing is read from env vars: `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`,
  `KEY_ALIAS_PASSWORD`. Never commit `release.keystore` or `local.properties`.

## CI/CD

`.github/workflows/ci.yml`:

- **Pull requests:** `assembleDebug` + `test` (+ `:database:assembleAndroidDeviceTest`), parallel jobs.
- **Push to `main`:** `assemble` (all variants, needs signing secrets) + `test`.
- **Tags `v*`:** `assembleRelease`, generates the release notes from the MRs merged since the
  previous tag, then **publishes** the GitHub Release with the APK + `mapping.txt` (see
  [Release Process](#release-process)).

`.github/workflows/ios.yml` (**manual** `workflow_dispatch`, allowed to fail):

- macOS arm64 runner capacity is scarce - GitHub cancels queued macOS jobs after ~15 minutes
  ("not acquired by Runner of type hosted"), so iOS is deliberately kept out of the PR path and
  the job runs with `continue-on-error: true`.
- Steps: `iosSimulatorArm64Test` for `:database` / `:session` / `:composeApp`,
  `linkDebugFrameworkIosSimulatorArm64`, `xcodebuild -sdk iphonesimulator`.
- Run it by hand before an iOS-affecting release: `gh workflow run "iOS CI"`.

## Release Process

When the user asks to **create or publish a new version**, the tag CI job does the release work —
there is no manual draft/release bookkeeping, and the release is published directly by CI.

1. **Bump the version** in `app/build.gradle.kts`: increment `versionCode` by 1 and set
   `versionName` to the new `X.Y.Z` (it must match the tag). A new release is typically a single
   commit (e.g. `Update version to X.Y.Z`) on `main`; merge it through the normal MR flow.
2. **Create tag** pointing at that commit: `git tag vX.Y.Z`.
3. **Ask the user whether push the tag** with command `git push origin vX.Y.Z`.
   Pushing the tag starts the `release` job in `.github/workflows/ci.yml`.

Guidelines:

- The release notes are generated **by CI**, so do not create the release yourself with
  `gh release create` — it would race with the `release` job.
- The notes list the **titles and links** of the MRs merged between the previous tag and the new
  one; this is the changelog users see.
- Keep signing material out of the repo: `release.keystore` and the `KEY*` env vars come from CI
  secrets / environment only.

## Testing Guidelines

- Prefer JVM unit tests (`src/test`) with fakes over instrumentation tests; the project has
  almost no `androidTest`.
- Test state machines by driving actions and asserting emitted states (see
  `AddWorkoutStateMachineTest`, `AiCoachStateMachineTest`, `WorkoutSessionStateMachineTest`).
- Use `kotlinx-coroutines-test` and keep tests deterministic (inject clocks/ids, avoid real
  time or network).
- Name tests `*Test.kt` and mirror the class under test.

## Code Style

- Kotlin official code style (`kotlin.code.style=official`), 4-space indentation.
- Keep the existing KDoc style: explain *why*, and note invariants (privacy, process death,
  statelessness). Match nearby conventions before adding new patterns.
- Comments/KDoc are English; user-facing strings are localized (EN + zh-rCN).
- Avoid new dependencies without adding them to `gradle/libs.versions.toml`.
- Do not edit generated/build outputs (`build/`, `.gradle/`, `app/release/*.apk`).

## Generated Files & Planning Artifacts

- **Do not commit AI-generated plan/spec documents.** When implementing a requirement, planning
  files produced by the agent (e.g. `plan.md`, `*_plan.md`, `implementation-plan.md`, scratch
  design notes) are working artifacts only. Keep them out of commits, or delete them before
  finishing the task. The repo history reflects this convention (see the earlier
  "Remove ai plan doc" commit).
- The only documentation that belongs in the repo is intentional, reviewed docs such as
  `README.md`, `README_cn.md`, `AGENT.md`, and `docs/`.
- If you created a temporary planning/scratch file during a task, remove it (or add it to
  `.gitignore`) before committing so it never lands in the repository.
