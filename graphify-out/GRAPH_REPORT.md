# Graph Report - android  (2026-11-24)

## Corpus Check
- 104 files · ~28,513 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .xml 14, .keep 8, (none) 7)
- WARNING: 43 of 147 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 998 nodes · 2465 edges · 94 communities (28 shown, 66 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 6 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ed26117d`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- WelcomeScreen.kt
- Elevation.kt
- ZapedBottomBar.kt
- AppPreferencesImplTest.kt
- FakeSharedPreferences
- App Instrumented Tests
- CalendarViewModelTest
- Material 3 Theme
- CalendarViewModel.kt
- Navigation Keys
- CalendarScreen.kt
- Application Class
- App Unit Tests
- Core Unit Tests
- SecureStorage
- padding
- TimeGrid.kt
- ZapedEventBlock.kt
- SettingsScreen
- StorageModule.kt
- AuthRepositoryImpl.kt
- ZapedDatabase
- MainNavKey.kt
- localzapedcolors
- AuthApiService.kt
- storage/ExampleUnitTest.kt
- AuthRepositoryTest.kt
- ZapedEventState
- NetworkError
- ContinuousTimeGrid.kt
- ZapedTaskRow.kt
- network/ExampleUnitTest.kt
- ZapedCategoryColor
- NetworkModule.kt
- AuthState
- ZapedAiChat.kt
- AgendaView.kt
- AuthModule.kt
- CalendarEvent
- MonthCalendarView.kt
- AskAiModal.kt
- .calculateLayout
- NetworkResult
- ApiEndpoints.kt
- AppModule.kt
- AppPreferencesImpl
- FakeZapedDatabase
- TodoDto
- ZapedCurrentTimeIndicator.kt
- AuthRepositoryImpl
- ZapedContextMenu.kt
- FakeAuthRepository
- ZapedControls.kt
- AppPreferences

## God Nodes (most connected - your core abstractions)
1. `NetworkResult` - 41 edges
2. `AuthState` - 25 edges
3. `SecureStorage` - 22 edges
4. `AuthRepository` - 22 edges
5. `CalendarViewModel` - 21 edges
6. `CalendarViewMode` - 21 edges
7. `AuthRepositoryImpl` - 20 edges
8. `TodoDto` - 18 edges
9. `CalendarEvent` - 18 edges
10. `FakeSharedPreferences` - 16 edges

## Surprising Connections (you probably didn't know these)
- `FakeAuthRepository` --references--> `AuthState`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/calendar/CalendarViewModelTest.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `FakeAuthRepository` --implements--> `AuthRepository`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/calendar/CalendarViewModelTest.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt
- `FakeCalendarApiService` --references--> `NetworkResult`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/calendar/CalendarViewModelTest.kt → core/network/src/main/java/com/orblabs/zaped/network/model/NetworkResult.kt
- `FakeTodoApiService` --references--> `NetworkResult`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/tasks/TasksViewModelTest.kt → core/network/src/main/java/com/orblabs/zaped/network/model/NetworkResult.kt
- `CalendarViewModel` --references--> `CalendarApiService`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarViewModel.kt → core/network/src/main/java/com/orblabs/zaped/network/api/CalendarApiService.kt

## Import Cycles
- None detected.

## Communities (94 total, 66 thin omitted)

### Community 0 - "WelcomeScreen.kt"
Cohesion: 0.05
Nodes (18): GoogleSignInHelper, SignInScreen(), SignUpScreen(), WelcomeScreen(), WelcomeScreenPreview(), AddTaskBottomSheet(), placeholderIcon(), TaskGroup (+10 more)

### Community 2 - "ZapedBottomBar.kt"
Cohesion: 0.13
Nodes (8): AskAiCta(), placeholderIcon(), ZapedBottomBar(), ZapedBottomBarDarkPreview(), ZapedSection, ASK_AI, CALENDAR, TASKS

### Community 4 - "FakeSharedPreferences"
Cohesion: 0.08
Nodes (4): EncryptedStorageImpl, EncryptedStorageImplTest, FakeSharedPreferences, FakeEditor

### Community 5 - "App Instrumented Tests"
Cohesion: 0.12
Nodes (4): ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 8 - "CalendarViewModel.kt"
Cohesion: 0.11
Nodes (7): CalendarViewModel, initials(), parseDateTime(), toDomainModel(), TasksViewModel, DateHeader, dateHeader()

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 10 - "CalendarScreen.kt"
Cohesion: 0.06
Nodes (20): CalendarContent(), CalendarScreen(), ProfileChip(), DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell() (+12 more)

### Community 19 - "SecureStorage"
Cohesion: 0.05
Nodes (6): KtorClientFactory, AuthApiServiceTest, DummySecureStorage, FakeSecureStorage, KtorAuthPluginTest, SecureStorage

### Community 23 - "ZapedEventBlock.kt"
Cohesion: 0.13
Nodes (5): ZapedEventPopover(), ZapedEmptyState(), ZapedToast(), ZapedQuickAddContainer(), ZapedUpNextCard()

### Community 24 - "SettingsScreen"
Cohesion: 0.38
Nodes (3): PlaceholderCta(), SettingsScreen(), SettingsScreenPreview()

### Community 26 - "AuthRepositoryImpl.kt"
Cohesion: 0.26
Nodes (9): IdToken, IdTokenUser, IdTokenUserName, LoginRequest, SessionResponse, SignupRequest, SocialLoginRequest, UserDto (+1 more)

### Community 27 - "ZapedDatabase"
Cohesion: 0.19
Nodes (3): TaskDao, TaskEntity, ZapedDatabase

### Community 31 - "AuthApiService.kt"
Cohesion: 0.21
Nodes (4): FakeCalendarApiService, CalendarApiService, KtorCalendarApiService, CalendarEventDto

### Community 35 - "AuthRepositoryTest.kt"
Cohesion: 0.12
Nodes (4): AuthRepositoryTest, FakeAppPreferences, FakeAuthApiService, FakeSecureStorage

### Community 36 - "ZapedEventState"
Cohesion: 0.22
Nodes (7): ZapedEventBlock(), ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED, TENTATIVE

### Community 37 - "NetworkError"
Cohesion: 0.12
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 41 - "ZapedCategoryColor"
Cohesion: 0.54
Nodes (3): ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 44 - "AuthState"
Cohesion: 0.06
Nodes (13): SignInViewModel, SignUpViewModel, WelcomeViewModel, SettingsViewModel, RootViewModel, startDestination(), ZapedApp(), ZapedNavHost() (+5 more)

### Community 49 - "ZapedAiChat.kt"
Cohesion: 0.39
Nodes (3): ZapedAiChatBubbleBot(), ZapedAiChatBubbleMe(), ZapedAiSuggestionCard()

### Community 56 - "AgendaView.kt"
Cohesion: 0.38
Nodes (5): AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator()

### Community 58 - "CalendarEvent"
Cohesion: 0.21
Nodes (10): CalendarUiState, EventLayoutCalculator, CalendarEvent, EventCategory, FOCUS, HEALTH, MEETING, PERSONAL (+2 more)

### Community 60 - "AskAiModal.kt"
Cohesion: 0.41
Nodes (6): AiComposer(), AiOption(), AiStep(), AskAiModal(), CheckCircleIcon(), MicIcon()

### Community 64 - "NetworkResult"
Cohesion: 0.20
Nodes (7): AuthApiService, KtorAuthApiService, KtorTodoApiService, AuthResponse, NetworkResult, Success, safeApiCall()

### Community 79 - "TodoDto"
Cohesion: 0.31
Nodes (4): FakeTodoApiService, TodoApiService, CreateTodoRequest, TodoDto

### Community 82 - "AuthRepositoryImpl"
Cohesion: 0.33
Nodes (3): Authenticated, UserProfile, AuthRepositoryImpl

### Community 85 - "ZapedContextMenu.kt"
Cohesion: 0.54
Nodes (4): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem()

### Community 87 - "ZapedControls.kt"
Cohesion: 0.54
Nodes (3): ZapedBadge(), ZapedSegmentedControl(), ZapedStatusDot()

## Knowledge Gaps
- **25 isolated node(s):** `Error`, `Loading`, `Unauthenticated`, `HttpError`, `NetworkUnavailable` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 244 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **66 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SecureStorage` connect `SecureStorage` to `AuthRepositoryTest.kt`, `FakeSharedPreferences`, `AuthRepositoryImpl`, `StorageModule.kt`, `AuthRepositoryImpl.kt`, `AuthModule.kt`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **What connects `Error`, `Loading`, `Unauthenticated` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `WelcomeScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05031645569620253 - nodes in this community are weakly interconnected._
- **Why does `NetworkResult` connect `NetworkResult` to `AuthRepositoryTest.kt`, `NetworkError`, `CalendarViewModel.kt`, `TodoDto`, `SecureStorage`, `AuthRepositoryImpl.kt`, `CalendarViewModelTest.kt`, `AuthApiService.kt`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `ZapedBottomBar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.13043478260869565 - nodes in this community are weakly interconnected._
- **Why does `AuthState` connect `AuthState` to `AuthRepositoryTest.kt`, `CalendarViewModel.kt`, `AuthRepositoryImpl`, `FakeAuthRepository`, `AuthRepositoryImpl.kt`, `CalendarViewModelTest.kt`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `AppPreferencesImplTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12648221343873517 - nodes in this community are weakly interconnected._