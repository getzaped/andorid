# Graph Report - android  (2026-11-25)

## Corpus Check
- 116 files · ~33,562 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 44 file(s) not represented in the graph (top: .xml 14, .keep 8, (none) 7)
- WARNING: 44 of 161 files seen (27%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1176 nodes · 2920 edges · 88 communities (33 shown, 55 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 16 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e10049bd`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- NetworkModule.kt
- AuthRepositoryImpl.kt
- DummySecureStorage
- AppPreferencesImplTest.kt
- FakeSharedPreferences
- App Instrumented Tests
- AuthState
- Material 3 Theme
- CalendarViewModel.kt
- Navigation Keys
- CalendarViewMenu.kt
- ZapedApplication.kt
- App Unit Tests
- Core Unit Tests
- KtorClientFactory.kt
- eventCategoryColor
- ZapedFeedback.kt
- TodoDto
- ZapedEventBlock.kt
- StorageModule.kt
- AskAiViewModel.kt
- ZapedContextMenu.kt
- MainNavKey.kt
- AgendaView.kt
- AiHabitInput.kt
- AskAiModal.kt
- storage/ExampleUnitTest.kt
- inject
- LoginRequest
- NetworkError
- TasksViewModelTest
- ZapedTaskRow.kt
- network/ExampleUnitTest.kt
- FakeSecureStorage
- MonthCalendarView.kt
- ZapedControls.kt
- SecureStorage
- CalendarEventDto
- SignInViewModel.kt
- TasksScreen.kt
- SignUpViewModel.kt
- test.kt
- ViewModel
- WelcomeScreen.kt
- AuthApiService.kt
- AuthModule.kt
- AuthRepository
- WelcomeViewModel.kt
- SettingsScreen
- SettingsViewModel.kt
- ApiEndpoints.kt
- padding
- CreateCalendarEventRequest
- generateDateItems
- IdToken
- fillmaxwidth
- AppPreferences
- update_ktor.sh
- AuthState
- ZapedApp.kt
- AuthRepositoryTest.kt
- Elevation.kt

## God Nodes (most connected - your core abstractions)
1. `NetworkResult` - 55 edges
2. `AuthState` - 25 edges
3. `CalendarViewMode` - 24 edges
4. `SecureStorage` - 22 edges
5. `AuthRepository` - 22 edges
6. `CalendarEvent` - 22 edges
7. `TodoDto` - 21 edges
8. `TasksViewModel` - 21 edges
9. `CalendarEventDto` - 21 edges
10. `CalendarViewModel` - 21 edges

## Surprising Connections (you probably didn't know these)
- `AskAiModal()` --calls--> `ZapedEventBlock()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiModal.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedEventBlock.kt
- `AskAiModal()` --calls--> `ZapedTaskRow()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiModal.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedTaskRow.kt
- `AskAiViewModel` --references--> `CalendarApiService`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiViewModel.kt → core/network/src/main/java/com/orblabs/zaped/network/api/CalendarApiService.kt
- `AskAiViewModel` --references--> `TodoApiService`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiViewModel.kt → core/network/src/main/java/com/orblabs/zaped/network/api/TodoApiService.kt
- `FakeTodoApiService` --references--> `NetworkResult`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/tasks/TasksViewModelTest.kt → core/network/src/main/java/com/orblabs/zaped/network/model/NetworkResult.kt

## Import Cycles
- None detected.

## Communities (88 total, 55 thin omitted)

### Community 0 - "NetworkModule.kt"
Cohesion: 0.16
Nodes (3): AppModule, NetworkConfig, NetworkModule

### Community 1 - "AuthRepositoryImpl.kt"
Cohesion: 0.21
Nodes (3): Authenticated, UserProfile, AuthRepositoryImpl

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
Cohesion: 0.07
Nodes (21): CalendarUiState, CalendarViewModel, initials(), parseDateTime(), toDomainModel(), EventLayoutCalculator, CalendarEvent, CalendarViewMode (+13 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 10 - "CalendarViewMenu.kt"
Cohesion: 0.05
Nodes (25): calendarOutline(), CalendarViewMenu(), CalendarViewMenuPreview(), CalendarViewMenuRow(), CalendarViewMenuTrigger(), menuIcon(), menuStroke(), triggerLabel() (+17 more)

### Community 21 - "eventCategoryColor"
Cohesion: 0.15
Nodes (7): eventCategoryColor(), forCategory(), parseCalendarColor(), EventColorsTest, ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 22 - "ZapedFeedback.kt"
Cohesion: 0.20
Nodes (3): ZapedEmptyState(), ZapedToast(), ZapedQuickAddContainer()

### Community 23 - "TodoDto"
Cohesion: 0.18
Nodes (5): FakeTodoApiService, KtorTodoApiService, TodoApiService, CreateTodoRequest, TodoDto

### Community 24 - "ZapedEventBlock.kt"
Cohesion: 0.14
Nodes (8): ZapedEventBlock(), ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED, TENTATIVE, ZapedUpNextCard()

### Community 25 - "StorageModule.kt"
Cohesion: 0.05
Nodes (7): FakeZapedDatabase, TaskDao, TaskDao, TaskEntity, ZapedDatabase, StorageModule, AppPreferencesImpl

### Community 26 - "AskAiViewModel.kt"
Cohesion: 0.14
Nodes (9): AskAiUiState, AskAiViewModel, ChatMessage, MessageSender, AI, USER, RenderableUi, EventCard (+1 more)

### Community 27 - "ZapedContextMenu.kt"
Cohesion: 0.27
Nodes (5): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem(), ZapedEventPopover()

### Community 29 - "AgendaView.kt"
Cohesion: 0.17
Nodes (7): AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator(), drawZapedCurrentTimeIndicator(), ZapedCurrentTimeIndicator()

### Community 30 - "AiHabitInput.kt"
Cohesion: 0.20
Nodes (4): AiHabitInput(), AiHabitInputActions(), AiHabitInputText(), AiHabitInputWand()

### Community 32 - "AskAiModal.kt"
Cohesion: 0.16
Nodes (5): AskAiModal(), SuggestionChip(), ZapedAiChatBubbleBot(), ZapedAiChatBubbleMe(), ZapedAiSuggestionCard()

### Community 36 - "LoginRequest"
Cohesion: 0.48
Nodes (8): IdToken, IdTokenUser, IdTokenUserName, LoginRequest, SessionResponse, SignupRequest, SocialLoginRequest, UserDto

### Community 37 - "NetworkError"
Cohesion: 0.12
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 45 - "ZapedControls.kt"
Cohesion: 0.29
Nodes (3): ZapedBadge(), ZapedSegmentedControl(), ZapedStatusDot()

### Community 47 - "CalendarEventDto"
Cohesion: 0.18
Nodes (8): FakeCalendarApiService, FakeCalendarApiService, CalendarApiService, KtorCalendarApiService, CalendarEventDto, NetworkResult, Success, safeApiCall()

### Community 49 - "TasksScreen.kt"
Cohesion: 0.07
Nodes (28): AddTaskBottomSheet(), AddTaskButton(), ChipButton(), EmptyTasksState(), OverdueTag(), placeholderIcon(), PriorityTag(), TaskCheckCircle() (+20 more)

### Community 56 - "ViewModel"
Cohesion: 0.06
Nodes (8): CalendarContent(), CalendarScreen(), ContinuousTimeGrid(), TimeAxis(), GridAgendaTransition(), TimeAxis(), TimeGrid(), MainScreen()

### Community 61 - "WelcomeScreen.kt"
Cohesion: 0.06
Nodes (13): GoogleSignInHelper, GoogleSignInResult, Cancelled, Failure, Success, SignUpScreen(), WelcomeScreen(), WelcomeScreenPreview() (+5 more)

### Community 64 - "AuthApiService.kt"
Cohesion: 0.23
Nodes (3): AuthApiService, KtorAuthApiService, AuthResponse

### Community 70 - "SettingsScreen"
Cohesion: 0.54
Nodes (3): PlaceholderCta(), SettingsScreen(), SettingsScreenPreview()

### Community 76 - "CreateCalendarEventRequest"
Cohesion: 0.58
Nodes (5): AttendeeDto, CalendarEventTimesDto, CreateCalendarEventRequest, DeleteCalendarEventResponse, UpdateCalendarEventRequest

### Community 78 - "IdToken"
Cohesion: 0.67
Nodes (3): IdToken, main(), SocialLoginRequest

### Community 82 - "AuthState"
Cohesion: 0.18
Nodes (5): FakeAuthRepository, AuthState, Error, Loading, Unauthenticated

### Community 86 - "ZapedApp.kt"
Cohesion: 0.26
Nodes (4): SignInScreen(), startDestination(), ZapedApp(), ZapedNavHost()

### Community 89 - "AuthRepositoryTest.kt"
Cohesion: 0.17
Nodes (3): AuthRepositoryTest, FakeAppPreferences, FakeAuthApiService

### Community 98 - "Elevation.kt"
Cohesion: 0.10
Nodes (3): selectUpNextEvent(), UpNextEventTest, zapedShadow()

## Knowledge Gaps
- **35 isolated node(s):** `USER`, `AI`, `HttpError`, `NetworkUnavailable`, `SerializationError` (+30 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 283 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **55 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NetworkResult` connect `CalendarEventDto` to `AuthApiService.kt`, `AuthRepositoryImpl.kt`, `LoginRequest`, `NetworkError`, `CalendarViewModel.kt`, `CalendarViewModelTest.kt`, `KtorAuthPluginTest.kt`, `TodoDto`, `AuthRepositoryTest.kt`, `AskAiViewModel.kt`, `CalendarApiService.kt`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **What connects `USER`, `AI`, `HttpError` to the rest of the system?**
  _35 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AppPreferencesImplTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1341991341991342 - nodes in this community are weakly interconnected._
- **Why does `SecureStorage` connect `SecureStorage` to `AuthRepositoryImpl.kt`, `DummySecureStorage`, `FakeSharedPreferences`, `FakeSecureStorage`, `KtorClientFactory.kt`, `KtorAuthPluginTest.kt`, `AuthRepositoryTest.kt`, `StorageModule.kt`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `FakeSharedPreferences` be split into smaller, more focused modules?**
  _Cohesion score 0.07926829268292683 - nodes in this community are weakly interconnected._
- **Why does `AuthState` connect `AuthState` to `AuthRepositoryImpl.kt`, `inject`, `AuthRepository`, `WelcomeViewModel.kt`, `CalendarViewModel.kt`, `CalendarViewModelTest.kt`, `SignInViewModel.kt`, `SignUpViewModel.kt`, `ZapedApp.kt`, `AuthRepositoryTest.kt`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `App Instrumented Tests` be split into smaller, more focused modules?**
  _Cohesion score 0.12 - nodes in this community are weakly interconnected._