# Graph Report - android  (2026-11-20)

## Corpus Check
- 85 files · ~21,739 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 42 file(s) not represented in the graph (top: .xml 14, .keep 8, (none) 7)
- WARNING: 42 of 127 files seen (33%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 785 nodes · 1883 edges · 45 communities (18 shown, 27 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 5 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `7075d41a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ZapedButtons.kt
- Elevation.kt
- ContinuousTimeGrid.kt
- StorageModule.kt
- FakeSharedPreferences
- App Instrumented Tests
- AppPreferencesImplTest.kt
- Material 3 Theme
- CalendarViewModel.kt
- Navigation Keys
- App DI Module
- Application Class
- App Unit Tests
- Core Unit Tests
- KtorClientFactory.kt
- AuthRepositoryImpl
- MainScreen.kt
- AuthRepositoryTest.kt
- AuthRepository
- AskAiModal
- CalendarViewModelTest.kt
- MainNavKey.kt
- AuthRepository
- GridAndAgendaTransitions.kt
- ZapedApp.kt
- AuthState
- storage/ExampleUnitTest.kt
- ZapedCategoryColor
- NetworkError
- FakeAuthRepository
- Composable
- network/ExampleUnitTest.kt
- MainActivity.kt
- Composable
- AgendaView

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 22 edges
2. `CalendarViewMode` - 21 edges
3. `CalendarViewModel` - 19 edges
4. `SecureStorage` - 18 edges
5. `AuthRepository` - 17 edges
6. `CalendarEvent` - 17 edges
7. `FakeSharedPreferences` - 16 edges
8. `EncryptedStorageImpl` - 15 edges
9. `AuthRepositoryImpl` - 14 edges
10. `AppPreferencesImplTest` - 14 edges

## Surprising Connections (you probably didn't know these)
- `WelcomeViewModel` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/onboarding/WelcomeViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `startDestination()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `ZapedNavHost()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `FakeAuthRepository` --references--> `AuthState`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/calendar/CalendarViewModelTest.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `WelcomeViewModel` --references--> `AuthRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/onboarding/WelcomeViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt

## Import Cycles
- None detected.

## Communities (45 total, 27 thin omitted)

### Community 0 - "ZapedButtons.kt"
Cohesion: 0.12
Nodes (13): AddTaskBottomSheet(), placeholderIcon(), TaskGroup, TaskItem, TaskMetadataRow(), TasksScreen(), TasksScreenPreview(), ZapedButtonGhost() (+5 more)

### Community 3 - "StorageModule.kt"
Cohesion: 0.06
Nodes (7): NetworkModule, TaskDao, TaskEntity, ZapedDatabase, StorageModule, AppPreferences, AppPreferencesImpl

### Community 4 - "FakeSharedPreferences"
Cohesion: 0.08
Nodes (4): EncryptedStorageImpl, EncryptedStorageImplTest, FakeSharedPreferences, FakeEditor

### Community 5 - "App Instrumented Tests"
Cohesion: 0.14
Nodes (4): ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 8 - "CalendarViewModel.kt"
Cohesion: 0.07
Nodes (21): CalendarUiState, CalendarViewModel, initials(), generateDateItems(), EventLayoutCalculator, CalendarEvent, CalendarViewMode, DAY_1 (+13 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.60
Nodes (3): ZapedNavKey, Main, Welcome

### Community 19 - "KtorClientFactory.kt"
Cohesion: 0.05
Nodes (4): KtorClientFactory, FakeSecureStorage, KtorAuthPluginTest, SecureStorage

### Community 21 - "AuthRepositoryImpl"
Cohesion: 0.25
Nodes (3): Authenticated, UserProfile, AuthRepositoryImpl

### Community 22 - "MainScreen.kt"
Cohesion: 0.12
Nodes (13): CalendarContent(), CalendarScreen(), ProfileChip(), MonthCalendarView(), MainScreen(), AskAiCta(), placeholderIcon(), ZapedBottomBar() (+5 more)

### Community 26 - "AskAiModal"
Cohesion: 0.16
Nodes (12): AiComposer(), AiOption(), AiStep(), AskAiModal(), CheckCircleIcon(), MicIcon(), ZapedAiChatBubbleBot(), ZapedAiChatBubbleMe() (+4 more)

### Community 31 - "ZapedApp.kt"
Cohesion: 0.10
Nodes (9): WelcomeScreen(), WelcomeScreenPreview(), PlaceholderCta(), SettingsScreen(), SettingsScreenPreview(), startDestination(), ZapedApp(), ZapedNavHost() (+1 more)

### Community 32 - "AuthState"
Cohesion: 0.29
Nodes (5): RootViewModel, AuthState, Error, Loading, Unauthenticated

### Community 36 - "ZapedCategoryColor"
Cohesion: 0.33
Nodes (4): ZapedEventPopover(), ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 37 - "NetworkError"
Cohesion: 0.25
Nodes (6): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError

### Community 39 - "Composable"
Cohesion: 0.53
Nodes (4): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem()

### Community 41 - "MainActivity.kt"
Cohesion: 0.09
Nodes (10): DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell(), Day3NavigationStripPreview(), ViewModeSelector(), ViewModeSelectorPreview() (+2 more)

### Community 44 - "AgendaView"
Cohesion: 0.07
Nodes (19): AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator(), ContinuousTimeGrid(), TimeAxis(), TimeAxis() (+11 more)

## Knowledge Gaps
- **24 isolated node(s):** `HttpError`, `Unauthorized`, `NetworkUnavailable`, `SerializationError`, `UnknownError` (+19 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 192 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **27 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthState` connect `AuthState` to `FakeAuthRepository`, `CalendarViewModel.kt`, `AuthRepositoryImpl`, `AuthRepositoryTest.kt`, `AuthRepository`, `CalendarViewModelTest.kt`, `AuthRepository`, `ZapedApp.kt`?**
  _High betweenness centrality (0.109) - this node is a cross-community bridge._
- **What connects `HttpError`, `Unauthorized`, `NetworkUnavailable` to the rest of the system?**
  _24 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ZapedButtons.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12307692307692308 - nodes in this community are weakly interconnected._
- **Why does `CalendarViewMode` connect `CalendarViewModel.kt` to `ContinuousTimeGrid.kt`, `MainActivity.kt`, `AgendaView`, `CalendarViewModelTest.kt`, `GridAndAgendaTransitions.kt`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `ContinuousTimeGrid.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.062354892205638474 - nodes in this community are weakly interconnected._
- **Why does `CalendarEvent` connect `CalendarViewModel.kt` to `ContinuousTimeGrid.kt`, `CalendarViewModelTest.kt`, `AgendaView`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `StorageModule.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05706760316066725 - nodes in this community are weakly interconnected._