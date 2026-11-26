# Graph Report - android  (2026-11-26)

## Corpus Check
- 128 files · ~40,458 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 50 file(s) not represented in the graph (top: .xml 18, .keep 10, (none) 8)
- WARNING: 50 of 179 files seen (28%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1330 nodes · 3446 edges · 97 communities (30 shown, 67 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 16 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `81eb8912`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- KtorClientFactory.kt
- AuthRepositoryTest.kt
- WelcomeScreen.kt
- AppPreferencesImplTest.kt
- FakeSharedPreferences
- App Instrumented Tests
- TasksViewModelTest
- Material 3 Theme
- CalendarEvent
- Navigation Keys
- ZapedTaskRow.kt
- AddEventBottomSheet.kt
- App Unit Tests
- Core Unit Tests
- AppPreferencesImpl
- eventCategoryColor
- NetworkError
- Elevation.kt
- ZapedEventBlock.kt
- StorageModule.kt
- AskAiViewModel.kt
- Composable
- MainNavKey.kt
- CalendarEventDto
- ContinuousTimeGrid.kt
- AuthRepository
- MainScreen.kt
- storage/ExampleUnitTest.kt
- TodoRepository
- NetworkResult
- SignUpScreen.kt
- safeApiCall
- TodoDto
- network/ExampleUnitTest.kt
- DummySecureStorage
- AuthRepositoryImpl.kt
- FakeSecureStorage
- SecureStorage
- CalendarScreen.kt
- AuthState
- TasksScreen.kt
- ZapedTheme
- test.kt
- CalendarViewModelTest
- AgendaView.kt
- SettingsScreen.kt
- data/ExampleUnitTest.kt
- ApiEndpoints.kt
- selectUpNextEvent
- IdToken
- update_ktor.sh
- AuthResponse
- inject
- Composable
- AuthRepositoryTest
- ZapedEventState
- asserttrue
- SettingsViewModel.kt
- DataModule.kt
- SignInViewModel.kt
- SignUpViewModel.kt
- AuthModule.kt
- AgendaView.kt
- generateDateItems

## God Nodes (most connected - your core abstractions)
1. `NetworkResult` - 79 edges
2. `CalendarEvent` - 35 edges
3. `AuthState` - 24 edges
4. `CalendarEventDto` - 23 edges
5. `CalendarViewModel` - 23 edges
6. `SecureStorage` - 22 edges
7. `TasksViewModel` - 21 edges
8. `AuthRepository` - 20 edges
9. `AuthRepositoryImpl` - 20 edges
10. `TodoDto` - 19 edges

## Surprising Connections (you probably didn't know these)
- `CalendarContent()` --calls--> `CalendarEvent`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarScreen.kt → core/data/src/main/java/com/orblabs/zaped/data/model/CalendarEvent.kt
- `CalendarViewMenuPreview()` --calls--> `ZapedTheme()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/components/CalendarViewMenu.kt → core/theme/src/main/java/com/orblabs/zaped/theme/Theme.kt
- `SettingsViewModel` --references--> `AuthRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/settings/SettingsViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt
- `SettingsViewModel` --references--> `AppPreferences`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/settings/SettingsViewModel.kt → core/storage/src/main/java/com/orblabs/zaped/storage/preferences/AppPreferences.kt
- `TasksContent()` --calls--> `ZapedTopBar()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/tasks/TasksScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedTopBar.kt

## Import Cycles
- None detected.

## Communities (97 total, 67 thin omitted)

### Community 0 - "KtorClientFactory.kt"
Cohesion: 0.06
Nodes (6): AppModule, KtorClientFactory, NetworkConfig, NetworkModule, FakeSecureStorage, KtorAuthPluginTest

### Community 1 - "AuthRepositoryTest.kt"
Cohesion: 0.13
Nodes (3): FakeAppPreferences, FakeZapedDatabase, AppPreferences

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
Cohesion: 0.07
Nodes (21): CalendarUiState, CalendarViewModel, initials(), EventLayoutCalculator, CalendarViewMode, DAY_1, DAYS_3, SCHEDULED (+13 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 21 - "eventCategoryColor"
Cohesion: 0.14
Nodes (8): eventCategoryColor(), forCategory(), parseCalendarColor(), EventColorsTest, ZapedEventPopover(), ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 22 - "NetworkError"
Cohesion: 0.12
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 24 - "ZapedEventBlock.kt"
Cohesion: 0.16
Nodes (4): ZapedEmptyState(), ZapedToast(), ZapedQuickAddContainer(), ZapedUpNextCard()

### Community 25 - "StorageModule.kt"
Cohesion: 0.08
Nodes (5): TaskDao, TaskDao, TaskEntity, ZapedDatabase, StorageModule

### Community 26 - "AskAiViewModel.kt"
Cohesion: 0.08
Nodes (10): AskAiUiState, AskAiViewModel, ChatMessage, MessageSender, AI, USER, RenderableUi, EventCard (+2 more)

### Community 27 - "Composable"
Cohesion: 0.53
Nodes (4): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem()

### Community 29 - "CalendarEventDto"
Cohesion: 0.17
Nodes (9): FakeCalendarApiService, CalendarApiService, KtorCalendarApiService, AttendeeDto, CalendarEventDto, CalendarEventTimesDto, CreateCalendarEventRequest, DeleteCalendarEventResponse (+1 more)

### Community 30 - "ContinuousTimeGrid.kt"
Cohesion: 0.10
Nodes (3): TimeAxis(), TimeGrid(), ZapedEventBlock()

### Community 32 - "MainScreen.kt"
Cohesion: 0.09
Nodes (18): AiHabitInput(), AiHabitInputActions(), AiHabitInputText(), AiHabitInputWand(), AskAiModal(), SuggestionChip(), MainScreen(), ZapedAiChatBubbleBot() (+10 more)

### Community 35 - "TodoRepository"
Cohesion: 0.22
Nodes (3): Task, TodoRepository, TodoRepositoryImpl

### Community 36 - "NetworkResult"
Cohesion: 0.18
Nodes (5): FakeCalendarApiService, FakeTodoApiService, CalendarRepository, NetworkResult, Success

### Community 39 - "TodoDto"
Cohesion: 0.26
Nodes (4): KtorTodoApiService, TodoApiService, CreateTodoRequest, TodoDto

### Community 41 - "DummySecureStorage"
Cohesion: 0.19
Nodes (4): IdToken, SocialLoginRequest, AuthApiServiceTest, DummySecureStorage

### Community 42 - "AuthRepositoryImpl.kt"
Cohesion: 0.18
Nodes (3): Authenticated, UserProfile, AuthRepositoryImpl

### Community 47 - "CalendarScreen.kt"
Cohesion: 0.05
Nodes (22): CalendarContent(), CalendarScreen(), AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator(), CalendarViewMenu() (+14 more)

### Community 48 - "AuthState"
Cohesion: 0.18
Nodes (5): FakeAuthRepository, AuthState, Error, Loading, Unauthenticated

### Community 49 - "TasksScreen.kt"
Cohesion: 0.06
Nodes (28): AddTaskBottomSheet(), AddTaskButton(), ChipButton(), EmptyTasksState(), OverdueTag(), placeholderIcon(), PriorityTag(), TaskCheckCircle() (+20 more)

### Community 50 - "ZapedTheme"
Cohesion: 0.05
Nodes (26): GoogleSignInHelper, GoogleSignInResult, Cancelled, Failure, Success, SignInScreen(), SignInScreenPreview(), SignUpScreen() (+18 more)

### Community 69 - "SettingsScreen.kt"
Cohesion: 0.08
Nodes (18): WelcomeScreen(), WelcomeScreenPreview(), Badge(), IntegrationButton(), IntegrationConnectRow(), SectionContainer(), SectionTitle(), SegmentedControl() (+10 more)

### Community 78 - "IdToken"
Cohesion: 0.67
Nodes (3): IdToken, main(), SocialLoginRequest

### Community 82 - "AuthResponse"
Cohesion: 0.29
Nodes (8): AuthApiService, AuthResponse, IdTokenUser, IdTokenUserName, LoginRequest, SessionResponse, SignupRequest, UserDto

### Community 88 - "Composable"
Cohesion: 0.53
Nodes (3): ZapedBadge(), ZapedSegmentedControl(), ZapedStatusDot()

### Community 90 - "ZapedEventState"
Cohesion: 0.33
Nodes (6): ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED, TENTATIVE

## Knowledge Gaps
- **35 isolated node(s):** `OVERDUE`, `TODAY`, `TOMORROW`, `LATER`, `ALL` (+30 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 299 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **67 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NetworkResult` connect `NetworkResult` to `AuthRepositoryTest.kt`, `TodoRepository`, `safeApiCall`, `TodoDto`, `CalendarEvent`, `AuthRepositoryImpl.kt`, `CalendarViewModelTest.kt`, `TasksScreen.kt`, `AuthResponse`, `KtorAuthPluginTest.kt`, `NetworkError`, `AuthRepositoryTest`, `AskAiViewModel.kt`, `CalendarEventDto`?**
  _High betweenness centrality (0.115) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `CalendarEvent` (e.g. with `.allDayEventsDoNotSplitTimedEventsIntoColumns()` and `.setEventsCalculatesLayoutPositionsForOverlappingEvents()`) actually correct?**
  _`CalendarEvent` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OVERDUE`, `TODAY`, `TOMORROW` to the rest of the system?**
  _35 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KtorClientFactory.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05868118572292801 - nodes in this community are weakly interconnected._
- **Why does `SecureStorage` connect `SecureStorage` to `KtorClientFactory.kt`, `AuthRepositoryTest.kt`, `FakeSharedPreferences`, `DummySecureStorage`, `AuthRepositoryImpl.kt`, `FakeSecureStorage`, `KtorAuthPluginTest.kt`, `StorageModule.kt`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Should `AuthRepositoryTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.13450292397660818 - nodes in this community are weakly interconnected._
- **Why does `CalendarEvent` connect `CalendarEvent` to `NetworkResult`, `AddEventBottomSheet.kt`, `selectUpNextEvent`, `CalendarScreen.kt`, `ZapedTheme`, `AgendaView.kt`, `CalendarViewModelTest`, `ContinuousTimeGrid.kt`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._