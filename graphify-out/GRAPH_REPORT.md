# Graph Report - android  (2026-11-26)

## Corpus Check
- 129 files · ~39,514 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 50 file(s) not represented in the graph (top: .xml 17, .keep 10, (none) 8)
- WARNING: 50 of 180 files seen (28%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1314 nodes · 3399 edges · 108 communities (33 shown, 75 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 16 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `377a2669`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- NetworkModule.kt
- AuthRepositoryTest.kt
- ZapedHeaderLogo.kt
- AppPreferencesImplTest.kt
- FakeSharedPreferences
- App Instrumented Tests
- TasksViewModelTest
- Material 3 Theme
- CalendarEvent
- Navigation Keys
- ZapedTaskRow.kt
- CalendarViewMenu.kt
- App Unit Tests
- Core Unit Tests
- KtorClientFactory.kt
- eventCategoryColor
- NetworkError
- Elevation.kt
- ZapedEventBlock.kt
- StorageModule.kt
- AskAiViewModel.kt
- Composable
- MainNavKey.kt
- CreateCalendarEventRequest
- ContinuousTimeGrid.kt
- DateNavigationStrip
- MainScreen.kt
- storage/ExampleUnitTest.kt
- TodoRepository
- NetworkResult
- KtorAuthApiService
- TodoDto
- network/ExampleUnitTest.kt
- DummySecureStorage
- AuthRepositoryImpl.kt
- ZapedTheme
- SecureStorage
- CalendarScreen.kt
- AuthState
- TasksScreen.kt
- GoogleSignInHelper.kt
- test.kt
- CalendarViewModelTest
- TimeGrid.kt
- FakeSecureStorage
- ZapedApp.kt
- data/ExampleUnitTest.kt
- ApiEndpoints.kt
- CalendarViewModelTest.kt
- localdatetime
- IdToken
- update_ktor.sh
- LoginRequest
- inject
- Composable
- AuthRepositoryTest
- ZapedEventState
- asserttrue
- MainActivity.kt
- ZapedTextField.kt
- WelcomeScreen
- SettingsScreen.kt
- inject
- ZapedButtons.kt
- DataModule.kt
- SignInViewModel.kt
- SignUpViewModel.kt
- AuthRepository
- AgendaView.kt
- generateDateItems
- SignUpScreen.kt

## God Nodes (most connected - your core abstractions)
1. `NetworkResult` - 79 edges
2. `CalendarEvent` - 35 edges
3. `CalendarViewModel` - 23 edges
4. `CalendarEventDto` - 23 edges
5. `AuthState` - 23 edges
6. `SecureStorage` - 22 edges
7. `TasksViewModel` - 21 edges
8. `AuthRepository` - 20 edges
9. `AuthRepositoryImpl` - 20 edges
10. `TodoDto` - 19 edges

## Surprising Connections (you probably didn't know these)
- `AskAiModal()` --calls--> `ZapedEventBlock()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiModal.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedEventBlock.kt
- `AskAiModal()` --calls--> `ZapedTaskRow()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiModal.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedTaskRow.kt
- `AskAiViewModel` --references--> `CalendarRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiViewModel.kt → core/data/src/main/java/com/orblabs/zaped/data/repository/CalendarRepository.kt
- `AskAiViewModel` --references--> `TodoRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiViewModel.kt → core/data/src/main/java/com/orblabs/zaped/data/repository/TodoRepository.kt
- `SignInScreen()` --calls--> `ZapedHeaderLogo()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/auth/SignInScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedHeaderLogo.kt

## Import Cycles
- None detected.

## Communities (108 total, 75 thin omitted)

### Community 0 - "NetworkModule.kt"
Cohesion: 0.15
Nodes (3): AppModule, NetworkConfig, NetworkModule

### Community 4 - "FakeSharedPreferences"
Cohesion: 0.08
Nodes (4): EncryptedStorageImpl, EncryptedStorageImplTest, FakeSharedPreferences, FakeEditor

### Community 5 - "App Instrumented Tests"
Cohesion: 0.10
Nodes (5): ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 8 - "CalendarEvent"
Cohesion: 0.06
Nodes (22): CalendarUiState, CalendarViewModel, initials(), EventLayoutCalculator, CalendarViewMode, DAY_1, DAYS_3, SCHEDULED (+14 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 21 - "eventCategoryColor"
Cohesion: 0.12
Nodes (8): eventCategoryColor(), forCategory(), parseCalendarColor(), EventColorsTest, ZapedEventPopover(), ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 22 - "NetworkError"
Cohesion: 0.12
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 24 - "ZapedEventBlock.kt"
Cohesion: 0.12
Nodes (5): ZapedEventBlock(), ZapedEmptyState(), ZapedToast(), ZapedQuickAddContainer(), ZapedUpNextCard()

### Community 25 - "StorageModule.kt"
Cohesion: 0.06
Nodes (7): FakeZapedDatabase, TaskDao, TaskDao, TaskEntity, ZapedDatabase, StorageModule, AppPreferencesImpl

### Community 26 - "AskAiViewModel.kt"
Cohesion: 0.08
Nodes (10): AskAiUiState, AskAiViewModel, ChatMessage, MessageSender, AI, USER, RenderableUi, EventCard (+2 more)

### Community 27 - "Composable"
Cohesion: 0.53
Nodes (4): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem()

### Community 29 - "CreateCalendarEventRequest"
Cohesion: 0.25
Nodes (7): FakeCalendarApiService, AttendeeDto, CalendarEventDto, CalendarEventTimesDto, CreateCalendarEventRequest, DeleteCalendarEventResponse, UpdateCalendarEventRequest

### Community 31 - "DateNavigationStrip"
Cohesion: 0.44
Nodes (6): DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell(), Day3NavigationStripPreview()

### Community 32 - "MainScreen.kt"
Cohesion: 0.09
Nodes (18): AiHabitInput(), AiHabitInputActions(), AiHabitInputText(), AiHabitInputWand(), AskAiModal(), SuggestionChip(), MainScreen(), ZapedAiChatBubbleBot() (+10 more)

### Community 35 - "TodoRepository"
Cohesion: 0.23
Nodes (3): Task, TodoRepository, TodoRepositoryImpl

### Community 36 - "NetworkResult"
Cohesion: 0.19
Nodes (6): FakeCalendarApiService, KtorCalendarApiService, KtorTodoApiService, NetworkResult, Success, safeApiCall()

### Community 38 - "KtorAuthApiService"
Cohesion: 0.20
Nodes (4): AuthApiService, KtorAuthApiService, AuthResponse, SignupRequest

### Community 39 - "TodoDto"
Cohesion: 0.26
Nodes (4): FakeTodoApiService, TodoApiService, CreateTodoRequest, TodoDto

### Community 47 - "CalendarScreen.kt"
Cohesion: 0.05
Nodes (19): CalendarContent(), CalendarScreen(), AddEventBottomSheet(), EventChip(), CalendarViewMenu(), CalendarViewMenuPreview(), CalendarViewMenuRow(), CalendarViewMenuTrigger() (+11 more)

### Community 48 - "AuthState"
Cohesion: 0.17
Nodes (6): FakeAuthRepository, AuthState, Authenticated, Error, Loading, Unauthenticated

### Community 49 - "TasksScreen.kt"
Cohesion: 0.07
Nodes (28): AddTaskBottomSheet(), AddTaskButton(), ChipButton(), EmptyTasksState(), OverdueTag(), placeholderIcon(), PriorityTag(), TaskCheckCircle() (+20 more)

### Community 50 - "GoogleSignInHelper.kt"
Cohesion: 0.15
Nodes (5): GoogleSignInHelper, GoogleSignInResult, Cancelled, Failure, Success

### Community 62 - "TimeGrid.kt"
Cohesion: 0.21
Nodes (4): TimeAxis(), TimeGrid(), drawZapedCurrentTimeIndicator(), ZapedCurrentTimeIndicator()

### Community 69 - "ZapedApp.kt"
Cohesion: 0.22
Nodes (3): startDestination(), ZapedApp(), ZapedNavHost()

### Community 77 - "localdatetime"
Cohesion: 0.21
Nodes (7): AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator(), selectUpNextEvent(), UpNextEventTest

### Community 78 - "IdToken"
Cohesion: 0.67
Nodes (3): IdToken, main(), SocialLoginRequest

### Community 82 - "LoginRequest"
Cohesion: 0.53
Nodes (7): IdToken, IdTokenUser, IdTokenUserName, LoginRequest, SessionResponse, SocialLoginRequest, UserDto

### Community 88 - "Composable"
Cohesion: 0.53
Nodes (3): ZapedBadge(), ZapedSegmentedControl(), ZapedStatusDot()

### Community 90 - "ZapedEventState"
Cohesion: 0.33
Nodes (6): ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED, TENTATIVE

### Community 96 - "SettingsScreen.kt"
Cohesion: 0.53
Nodes (3): PlaceholderCta(), SettingsScreen(), SettingsScreenPreview()

### Community 98 - "ZapedButtons.kt"
Cohesion: 0.27
Nodes (7): SignInScreen(), SignInScreenPreview(), ZapedButtonGhost(), ZapedButtonGoogle(), ZapedButtonLighter(), ZapedButtonPrimary(), ZapedButtonStroke()

### Community 108 - "SignUpScreen.kt"
Cohesion: 0.21
Nodes (3): SignUpScreen(), SignUpScreenPreview(), SignUpScreenPreviewDark()

## Knowledge Gaps
- **35 isolated node(s):** `USER`, `AI`, `SCHEDULED`, `DAY_1`, `DAYS_3` (+30 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 296 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **75 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NetworkResult` connect `NetworkResult` to `AuthRepositoryTest.kt`, `TodoRepository`, `KtorAuthApiService`, `TodoDto`, `CalendarEvent`, `AuthRepositoryImpl.kt`, `CalendarViewModelTest.kt`, `safeApiCall`, `TasksScreen.kt`, `KtorAuthPluginTest.kt`, `NetworkError`, `AuthRepositoryTest`, `AskAiViewModel.kt`, `CreateCalendarEventRequest`?**
  _High betweenness centrality (0.132) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `CalendarEvent` (e.g. with `.allDayEventsDoNotSplitTimedEventsIntoColumns()` and `.setEventsCalculatesLayoutPositionsForOverlappingEvents()`) actually correct?**
  _`CalendarEvent` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `USER`, `AI`, `SCHEDULED` to the rest of the system?**
  _35 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AppPreferencesImplTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1341991341991342 - nodes in this community are weakly interconnected._
- **Why does `AuthState` connect `AuthState` to `AuthRepositoryTest.kt`, `SignInViewModel.kt`, `ZapedApp.kt`, `SignUpViewModel.kt`, `AuthRepository`, `CalendarEvent`, `AuthRepositoryImpl.kt`, `CalendarViewModelTest.kt`, `inject`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `FakeSharedPreferences` be split into smaller, more focused modules?**
  _Cohesion score 0.07926829268292683 - nodes in this community are weakly interconnected._
- **Why does `CalendarEvent` connect `CalendarEvent` to `AgendaView.kt`, `localdatetime`, `CalendarScreen.kt`, `CreateCalendarEventRequest`, `TimeGrid.kt`, `CalendarViewModelTest`, `AddEventBottomSheet.kt`, `ContinuousTimeGrid.kt`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._