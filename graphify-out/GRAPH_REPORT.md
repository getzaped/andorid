# Graph Report - android  (2026-11-24)

## Corpus Check
- 113 files · ~30,544 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 44 file(s) not represented in the graph (top: .xml 14, .keep 8, (none) 7)
- WARNING: 44 of 157 files seen (28%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1093 nodes · 2647 edges · 112 communities (34 shown, 78 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 16 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `7f1bb03b`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ZapedAiChat.kt
- CalendarViewMenu.kt
- AppPreferencesImplTest.kt
- FakeSharedPreferences
- App Instrumented Tests
- AuthState
- Material 3 Theme
- CalendarViewModel.kt
- Navigation Keys
- CalendarScreen.kt
- Application Class
- App Unit Tests
- Core Unit Tests
- KtorClientFactory.kt
- eventCategoryColor
- SettingsScreen.kt
- ZapedEventBlock.kt
- CalendarViewModelTest
- StorageModule.kt
- LoginRequest
- MainNavKey.kt
- .calculateLayout
- NetworkModule.kt
- storage/ExampleUnitTest.kt
- FakeSecureStorage
- ContinuousTimeGrid.kt
- NetworkError
- TasksScreen.kt
- ZapedTaskRow.kt
- network/ExampleUnitTest.kt
- FakeSecureStorage
- ZapedApp.kt
- TasksViewModel.kt
- DummySecureStorage
- TasksViewModelTest
- padding
- test.kt
- AskAiModal.kt
- WelcomeScreen.kt
- NetworkResult
- CalendarEvent
- ZapedDatabase
- ApiEndpoints.kt
- SecureStorage
- ZapedControls.kt
- Composable
- IdToken
- TimeGrid.kt
- update_ktor.sh
- AuthRepositoryImpl
- Type.kt
- AuthRepositoryTest
- FakeZapedDatabase
- ViewModeSelector.kt
- AppModule.kt
- AgendaView.kt
- DateNavigationStrip.kt
- TodoDto
- AppPreferencesImpl
- ZapedButtonStroke
- CalendarApiService.kt
- AuthModule.kt
- AppPreferences
- CalendarEventDto

## God Nodes (most connected - your core abstractions)
1. `NetworkResult` - 41 edges
2. `AuthState` - 25 edges
3. `CalendarViewMode` - 24 edges
4. `AuthRepository` - 22 edges
5. `CalendarEvent` - 22 edges
6. `SecureStorage` - 22 edges
7. `CalendarViewModel` - 21 edges
8. `AuthRepositoryImpl` - 20 edges
9. `TodoDto` - 18 edges
10. `CalendarViewModelTest` - 16 edges

## Surprising Connections (you probably didn't know these)
- `CalendarContent()` --calls--> `ZapedTopBar()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedTopBar.kt
- `CalendarViewMenuPreview()` --calls--> `ZapedTheme()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/components/CalendarViewMenu.kt → core/theme/src/main/java/com/orblabs/zaped/theme/Theme.kt
- `FakeTodoApiService` --implements--> `TodoApiService`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/tasks/TasksViewModelTest.kt → core/network/src/main/java/com/orblabs/zaped/network/api/TodoApiService.kt
- `FakeTodoApiService` --references--> `TodoDto`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/tasks/TasksViewModelTest.kt → core/network/src/main/java/com/orblabs/zaped/network/model/tasks/TodoDtos.kt
- `TasksViewModel` --references--> `TodoApiService`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/tasks/TasksViewModel.kt → core/network/src/main/java/com/orblabs/zaped/network/api/TodoApiService.kt

## Import Cycles
- None detected.

## Communities (112 total, 78 thin omitted)

### Community 0 - "ZapedAiChat.kt"
Cohesion: 0.16
Nodes (4): ZapedAiChatBubbleBot(), ZapedAiChatBubbleMe(), ZapedAiSuggestionCard(), ZapedQuickAddContainer()

### Community 2 - "CalendarViewMenu.kt"
Cohesion: 0.05
Nodes (18): calendarOutline(), CalendarViewMenu(), CalendarViewMenuPreview(), CalendarViewMenuRow(), CalendarViewMenuTrigger(), menuIcon(), menuStroke(), triggerLabel() (+10 more)

### Community 4 - "FakeSharedPreferences"
Cohesion: 0.08
Nodes (4): EncryptedStorageImpl, EncryptedStorageImplTest, FakeSharedPreferences, FakeEditor

### Community 5 - "App Instrumented Tests"
Cohesion: 0.12
Nodes (4): ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest

### Community 6 - "AuthState"
Cohesion: 0.06
Nodes (12): SignInViewModel, SignUpViewModel, WelcomeViewModel, SettingsViewModel, RootViewModel, FakeAuthRepository, AuthState, Authenticated (+4 more)

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 8 - "CalendarViewModel.kt"
Cohesion: 0.11
Nodes (10): CalendarViewModel, initials(), parseDateTime(), toDomainModel(), CalendarViewMode, DAY_1, DAYS_3, SCHEDULED (+2 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 10 - "CalendarScreen.kt"
Cohesion: 0.09
Nodes (4): CalendarContent(), CalendarScreen(), GridAgendaTransition(), MonthCalendarView()

### Community 21 - "eventCategoryColor"
Cohesion: 0.14
Nodes (7): eventCategoryColor(), forCategory(), parseCalendarColor(), EventColorsTest, ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 22 - "SettingsScreen.kt"
Cohesion: 0.67
Nodes (3): PlaceholderCta(), SettingsScreen(), SettingsScreenPreview()

### Community 23 - "ZapedEventBlock.kt"
Cohesion: 0.13
Nodes (4): ZapedEventPopover(), ZapedEmptyState(), ZapedToast(), ZapedUpNextCard()

### Community 24 - "CalendarViewModelTest"
Cohesion: 0.19
Nodes (3): selectUpNextEvent(), CalendarViewModelTest, UpNextEventTest

### Community 26 - "LoginRequest"
Cohesion: 0.31
Nodes (8): IdToken, IdTokenUser, IdTokenUserName, LoginRequest, SessionResponse, SocialLoginRequest, UserDto, AuthApiServiceTest

### Community 36 - "ContinuousTimeGrid.kt"
Cohesion: 0.11
Nodes (4): ContinuousTimeGrid(), TimeAxis(), drawZapedCurrentTimeIndicator(), ZapedCurrentTimeIndicator()

### Community 37 - "NetworkError"
Cohesion: 0.12
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 38 - "TasksScreen.kt"
Cohesion: 0.13
Nodes (6): TaskGroup, TaskItem, TaskMetadataRow(), TasksContent(), TasksScreen(), TasksScreenPreview()

### Community 42 - "ZapedApp.kt"
Cohesion: 0.24
Nodes (3): startDestination(), ZapedApp(), ZapedNavHost()

### Community 60 - "AskAiModal.kt"
Cohesion: 0.22
Nodes (7): AiComposer(), AiOption(), AiStep(), AskAiModal(), CheckCircleIcon(), MicIcon(), MainScreen()

### Community 61 - "WelcomeScreen.kt"
Cohesion: 0.24
Nodes (7): GoogleSignInHelper, GoogleSignInResult, Cancelled, Failure, Success, WelcomeScreen(), WelcomeScreenPreview()

### Community 64 - "NetworkResult"
Cohesion: 0.16
Nodes (7): FakeTodoApiService, AuthApiService, KtorAuthApiService, AuthResponse, NetworkResult, Success, safeApiCall()

### Community 70 - "CalendarEvent"
Cohesion: 0.21
Nodes (10): CalendarUiState, EventLayoutCalculator, CalendarEvent, EventCategory, FOCUS, HEALTH, MEETING, PERSONAL (+2 more)

### Community 71 - "ZapedDatabase"
Cohesion: 0.19
Nodes (3): TaskDao, TaskEntity, ZapedDatabase

### Community 75 - "ZapedControls.kt"
Cohesion: 0.44
Nodes (3): ZapedBadge(), ZapedSegmentedControl(), ZapedStatusDot()

### Community 77 - "Composable"
Cohesion: 0.54
Nodes (4): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem()

### Community 78 - "IdToken"
Cohesion: 0.67
Nodes (3): IdToken, main(), SocialLoginRequest

### Community 79 - "TimeGrid.kt"
Cohesion: 0.17
Nodes (9): TimeAxis(), TimeGrid(), ZapedEventBlock(), ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED (+1 more)

### Community 89 - "AuthRepositoryTest"
Cohesion: 0.16
Nodes (4): AuthRepositoryTest, FakeAppPreferences, FakeAuthApiService, SignupRequest

### Community 99 - "ViewModeSelector.kt"
Cohesion: 0.19
Nodes (3): ViewModeSelector(), ViewModeSelectorPreview(), ZapedTopBar()

### Community 101 - "AgendaView.kt"
Cohesion: 0.50
Nodes (5): AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator()

### Community 102 - "DateNavigationStrip.kt"
Cohesion: 0.12
Nodes (9): DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell(), Day3NavigationStripPreview(), generateDateItems(), DateNavigationStripTest (+1 more)

### Community 103 - "TodoDto"
Cohesion: 0.23
Nodes (4): KtorTodoApiService, TodoApiService, CreateTodoRequest, TodoDto

### Community 106 - "ZapedButtonStroke"
Cohesion: 0.18
Nodes (7): SignInScreen(), SignUpScreen(), AddTaskBottomSheet(), ZapedButtonGhost(), ZapedButtonLighter(), ZapedButtonPrimary(), ZapedButtonStroke()

### Community 110 - "CalendarEventDto"
Cohesion: 0.57
Nodes (3): FakeCalendarApiService, AttendeeDto, CalendarEventDto

## Knowledge Gaps
- **26 isolated node(s):** `HttpError`, `NetworkUnavailable`, `SerializationError`, `Unauthorized`, `UnknownError` (+21 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 269 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **78 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NetworkResult` connect `NetworkResult` to `CalendarViewModelTest.kt`, `NetworkError`, `TodoDto`, `CalendarViewModel.kt`, `CalendarApiService.kt`, `TasksViewModel.kt`, `CalendarEventDto`, `AuthRepositoryImpl`, `KtorAuthPluginTest.kt`, `AuthRepositoryTest`, `LoginRequest`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **What connects `HttpError`, `NetworkUnavailable`, `SerializationError` to the rest of the system?**
  _26 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `CalendarViewMenu.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.054354178842782 - nodes in this community are weakly interconnected._
- **Why does `SecureStorage` connect `SecureStorage` to `FakeSecureStorage`, `FakeSharedPreferences`, `FakeSecureStorage`, `AuthModule.kt`, `DummySecureStorage`, `AuthRepositoryImpl`, `KtorClientFactory.kt`, `KtorAuthPluginTest.kt`, `AuthRepositoryTest`, `StorageModule.kt`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Should `AppPreferencesImplTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `CalendarViewMode` connect `CalendarViewModel.kt` to `CalendarViewModelTest.kt`, `CalendarViewMenu.kt`, `ViewModeSelector.kt`, `ContinuousTimeGrid.kt`, `DateNavigationStrip.kt`, `CalendarEvent`, `CalendarScreen.kt`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `FakeSharedPreferences` be split into smaller, more focused modules?**
  _Cohesion score 0.07926829268292683 - nodes in this community are weakly interconnected._