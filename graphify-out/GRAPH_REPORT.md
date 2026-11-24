# Graph Report - android  (2026-11-25)

## Corpus Check
- 116 files · ~33,805 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 44 file(s) not represented in the graph (top: .xml 14, .keep 8, (none) 7)
- WARNING: 44 of 161 files seen (27%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1183 nodes · 2926 edges · 85 communities (32 shown, 53 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 16 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `33ba7295`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- NetworkModule.kt
- Elevation.kt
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
- NetworkResult
- AskAiModal.kt
- storage/ExampleUnitTest.kt
- inject
- .calculateLayout
- NetworkError
- TasksViewModelTest
- ZapedTaskRow.kt
- network/ExampleUnitTest.kt
- FakeSecureStorage
- CalendarEvent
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
- TasksViewModel.kt
- AuthModule.kt
- AuthRepository
- WelcomeViewModel.kt
- SettingsScreen
- SettingsViewModel.kt
- ApiEndpoints.kt
- padding
- IdToken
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
7. `TasksViewModel` - 21 edges
8. `CalendarEventDto` - 21 edges
9. `TodoDto` - 21 edges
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
- `TasksContent()` --calls--> `ZapedTopBar()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/tasks/TasksScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedTopBar.kt

## Import Cycles
- None detected.

## Communities (85 total, 53 thin omitted)

### Community 0 - "NetworkModule.kt"
Cohesion: 0.16
Nodes (3): AppModule, NetworkConfig, NetworkModule

### Community 2 - "DummySecureStorage"
Cohesion: 0.21
Nodes (3): KtorClientFactory, AuthApiServiceTest, DummySecureStorage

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
Cohesion: 0.14
Nodes (6): CalendarViewModel, initials(), parseDateTime(), toDomainModel(), DateHeader, dateHeader()

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 10 - "CalendarViewMenu.kt"
Cohesion: 0.05
Nodes (31): calendarOutline(), CalendarViewMenu(), CalendarViewMenuPreview(), CalendarViewMenuRow(), CalendarViewMenuTrigger(), menuIcon(), menuStroke(), triggerLabel() (+23 more)

### Community 21 - "eventCategoryColor"
Cohesion: 0.15
Nodes (7): eventCategoryColor(), forCategory(), parseCalendarColor(), EventColorsTest, ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 22 - "ZapedFeedback.kt"
Cohesion: 0.21
Nodes (3): ZapedEmptyState(), ZapedToast(), ZapedQuickAddContainer()

### Community 23 - "TodoDto"
Cohesion: 0.25
Nodes (4): FakeTodoApiService, TodoApiService, CreateTodoRequest, TodoDto

### Community 24 - "ZapedEventBlock.kt"
Cohesion: 0.14
Nodes (8): ZapedEventBlock(), ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED, TENTATIVE, ZapedUpNextCard()

### Community 25 - "StorageModule.kt"
Cohesion: 0.06
Nodes (6): TaskDao, TaskDao, TaskEntity, ZapedDatabase, StorageModule, AppPreferencesImpl

### Community 26 - "AskAiViewModel.kt"
Cohesion: 0.12
Nodes (9): AskAiUiState, AskAiViewModel, ChatMessage, MessageSender, AI, USER, RenderableUi, EventCard (+1 more)

### Community 27 - "ZapedContextMenu.kt"
Cohesion: 0.27
Nodes (5): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem(), ZapedEventPopover()

### Community 29 - "AgendaView.kt"
Cohesion: 0.18
Nodes (6): AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator(), ZapedCurrentTimeIndicator()

### Community 30 - "AiHabitInput.kt"
Cohesion: 0.20
Nodes (4): AiHabitInput(), AiHabitInputActions(), AiHabitInputText(), AiHabitInputWand()

### Community 31 - "NetworkResult"
Cohesion: 0.15
Nodes (5): KtorCalendarApiService, KtorTodoApiService, NetworkResult, Success, safeApiCall()

### Community 32 - "AskAiModal.kt"
Cohesion: 0.18
Nodes (5): AskAiModal(), SuggestionChip(), ZapedAiChatBubbleBot(), ZapedAiChatBubbleMe(), ZapedAiSuggestionCard()

### Community 37 - "NetworkError"
Cohesion: 0.12
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 42 - "CalendarEvent"
Cohesion: 0.23
Nodes (9): CalendarUiState, CalendarEvent, EventCategory, FOCUS, HEALTH, MEETING, PERSONAL, WORK (+1 more)

### Community 45 - "ZapedControls.kt"
Cohesion: 0.33
Nodes (3): ZapedBadge(), ZapedSegmentedControl(), ZapedStatusDot()

### Community 47 - "CalendarEventDto"
Cohesion: 0.22
Nodes (9): FakeCalendarApiService, FakeCalendarApiService, CalendarApiService, AttendeeDto, CalendarEventDto, CalendarEventTimesDto, CreateCalendarEventRequest, DeleteCalendarEventResponse (+1 more)

### Community 49 - "TasksScreen.kt"
Cohesion: 0.08
Nodes (25): AddTaskBottomSheet(), AddTaskButton(), ChipButton(), EmptyTasksState(), OverdueTag(), placeholderIcon(), PriorityTag(), TaskCheckCircle() (+17 more)

### Community 56 - "ViewModel"
Cohesion: 0.06
Nodes (9): CalendarContent(), CalendarScreen(), ContinuousTimeGrid(), TimeAxis(), GridAgendaTransition(), TimeAxis(), TimeGrid(), MainScreen() (+1 more)

### Community 61 - "WelcomeScreen.kt"
Cohesion: 0.06
Nodes (14): GoogleSignInHelper, GoogleSignInResult, Cancelled, Failure, Success, SignInScreen(), SignUpScreen(), WelcomeScreen() (+6 more)

### Community 62 - "TasksViewModel.kt"
Cohesion: 0.12
Nodes (3): TasksUiState, TasksViewModel, TaskEntry

### Community 70 - "SettingsScreen"
Cohesion: 0.54
Nodes (3): PlaceholderCta(), SettingsScreen(), SettingsScreenPreview()

### Community 78 - "IdToken"
Cohesion: 0.67
Nodes (3): IdToken, main(), SocialLoginRequest

### Community 82 - "AuthState"
Cohesion: 0.17
Nodes (6): FakeAuthRepository, AuthState, Authenticated, Error, Loading, Unauthenticated

### Community 86 - "ZapedApp.kt"
Cohesion: 0.18
Nodes (3): startDestination(), ZapedApp(), ZapedNavHost()

### Community 89 - "AuthRepositoryTest.kt"
Cohesion: 0.06
Nodes (19): UserProfile, AuthRepositoryImpl, AuthRepositoryTest, FakeAppPreferences, FakeAuthApiService, FakeSecureStorage, FakeZapedDatabase, AuthApiService (+11 more)

## Knowledge Gaps
- **35 isolated node(s):** `USER`, `AI`, `OVERDUE`, `TODAY`, `TOMORROW` (+30 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 287 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **53 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NetworkResult` connect `NetworkResult` to `NetworkError`, `TasksViewModelTest`, `CalendarViewModel.kt`, `CalendarEventDto`, `KtorAuthPluginTest.kt`, `TodoDto`, `AuthRepositoryTest.kt`, `AskAiViewModel.kt`, `TasksViewModel.kt`?**
  _High betweenness centrality (0.113) - this node is a cross-community bridge._
- **What connects `USER`, `AI`, `OVERDUE` to the rest of the system?**
  _35 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AppPreferencesImplTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `SecureStorage` connect `SecureStorage` to `DummySecureStorage`, `FakeSharedPreferences`, `FakeSecureStorage`, `KtorClientFactory.kt`, `KtorAuthPluginTest.kt`, `AuthRepositoryTest.kt`, `StorageModule.kt`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **Should `FakeSharedPreferences` be split into smaller, more focused modules?**
  _Cohesion score 0.07926829268292683 - nodes in this community are weakly interconnected._
- **Why does `CalendarViewMode` connect `CalendarViewMenu.kt` to `ViewModel`, `CalendarViewModel.kt`, `CalendarEvent`, `TasksViewModelTest`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `App Instrumented Tests` be split into smaller, more focused modules?**
  _Cohesion score 0.12 - nodes in this community are weakly interconnected._