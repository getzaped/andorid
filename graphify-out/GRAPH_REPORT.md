# Graph Report - android  (2026-11-26)

## Corpus Check
- 135 files · ~52,836 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: .xml 22, .keep 10, (none) 8)
- WARNING: 54 of 191 files seen (28%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1587 nodes · 4347 edges · 97 communities (42 shown, 55 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 29 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8ac8dfc8`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SecureStorage
- AddEventBottomSheet.kt
- AppPreferencesImplTest.kt
- FakeSharedPreferences
- App Instrumented Tests
- CalendarEvent
- Material 3 Theme
- CalendarEvent
- Navigation Keys
- AiHabitInput.kt
- CalendarViewMenu.kt
- App Unit Tests
- Core Unit Tests
- KtorClientFactory.kt
- eventCategoryColor
- ZapedBottomBar.kt
- Elevation.kt
- ZapedEventBlock.kt
- StorageModule.kt
- AskAiViewModel.kt
- TasksViewModel.kt
- MainNavKey.kt
- safeApiCall
- TimeGrid
- AuthRepository
- AskAiModal
- storage/ExampleUnitTest.kt
- TodoRepository
- TasksScreen.kt
- SignUpScreen.kt
- safeApiCall
- network/ExampleUnitTest.kt
- DummySecureStorage
- SecureStorage
- TasksScreen.kt
- ZapedTheme
- CalendarViewMode
- ZapedEventState
- Composable
- ZapedTheme
- CalendarScreen.kt
- CalendarViewMode
- CalendarViewModel
- test.kt
- CalendarViewModelTest
- SettingsViewModel.kt
- GoogleSignInHelper.kt
- SettingsScreen.kt
- ZapedCurrentTimeIndicator.kt
- .calculateLayout
- KtorClientFactory.kt
- ContinuousTimeGrid
- GoogleSignInHelper.kt
- ZapedButtons.kt
- CalendarConnection
- SettingsScreen.kt
- TasksViewModelTest.kt
- FakeSecureStorage
- data/ExampleUnitTest.kt
- ApiEndpoints.kt
- CalendarViewModel.kt
- TaskGroupKind
- ZapedApplication.kt
- IdToken
- RememberNow.kt
- update_ktor.sh
- AuthModule.kt
- IntegrationsState
- TaskFilter
- RootViewModel.kt
- AuthRepositoryTest.kt
- CalendarViewMode
- EmailValidator
- CalendarConnectionRepository.kt
- DataModule.kt
- launch
- SignUpViewModel
- generateDateItems
- AuthErrorFormatter.kt

## God Nodes (most connected - your core abstractions)
1. `NetworkResult` - 106 edges
2. `CalendarEvent` - 51 edges
3. `CalendarViewModel` - 41 edges
4. `AskAiViewModel` - 38 edges
5. `CalendarViewMode` - 30 edges
6. `TasksViewModel` - 26 edges
7. `CalendarEventDto` - 25 edges
8. `safeApiCall()` - 24 edges
9. `TodoDto` - 23 edges
10. `AuthRepository` - 22 edges

## Surprising Connections (you probably didn't know these)
- `MainActivity` --references--> `CalendarConnectionRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/MainActivity.kt → core/data/src/main/java/com/orblabs/zaped/data/repository/CalendarConnectionRepository.kt
- `AskAiViewModel` --references--> `CalendarRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiViewModel.kt → core/data/src/main/java/com/orblabs/zaped/data/repository/CalendarRepository.kt
- `AskAiViewModel` --references--> `TodoRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiViewModel.kt → core/data/src/main/java/com/orblabs/zaped/data/repository/TodoRepository.kt
- `SignInScreen()` --calls--> `ZapedHeaderLogo()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/auth/SignInScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedHeaderLogo.kt
- `SignInScreenPreview()` --calls--> `ZapedTheme()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/auth/SignInScreen.kt → core/theme/src/main/java/com/orblabs/zaped/theme/Theme.kt

## Import Cycles
- None detected.

## Communities (97 total, 55 thin omitted)

### Community 4 - "FakeSharedPreferences"
Cohesion: 0.08
Nodes (4): EncryptedStorageImpl, EncryptedStorageImplTest, FakeSharedPreferences, FakeEditor

### Community 5 - "App Instrumented Tests"
Cohesion: 0.10
Nodes (5): ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest

### Community 6 - "CalendarEvent"
Cohesion: 0.19
Nodes (7): FakeTodoApiService, KtorTodoApiService, TodoApiService, CreateTodoRequest, TodoDto, ToggleTodoRequest, safeApiCall()

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 8 - "CalendarEvent"
Cohesion: 0.06
Nodes (34): AgendaView(), buildScheduleRows(), DateLabel(), DayRow(), EndRow(), MonthDivider(), NowLine(), ScheduleEventCard() (+26 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 21 - "eventCategoryColor"
Cohesion: 0.09
Nodes (14): AddEventBottomSheet(), CalendarDot(), durationLabel(), DurationPill(), EventChip(), EventTimePickerDialog(), eventCategoryColor(), forCategory() (+6 more)

### Community 22 - "ZapedBottomBar.kt"
Cohesion: 0.12
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 24 - "ZapedEventBlock.kt"
Cohesion: 0.11
Nodes (11): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem(), ZapedBadge(), ZapedSegmentedControl(), ZapedStatusDot(), ZapedEmptyState() (+3 more)

### Community 25 - "StorageModule.kt"
Cohesion: 0.08
Nodes (5): TaskDao, TaskDao, TaskEntity, ZapedDatabase, StorageModule

### Community 26 - "AskAiViewModel.kt"
Cohesion: 0.07
Nodes (15): AiAction, Kind, EVENT_ADDED, EVENT_DELETED, EVENT_UPDATED, TASK_ADDED, TASK_COMPLETED, TASK_DELETED (+7 more)

### Community 27 - "TasksViewModel.kt"
Cohesion: 0.15
Nodes (7): TaskDraft, TaskPriority, TasksMessage, Deleted, Info, TasksUiState, TasksViewModel

### Community 29 - "safeApiCall"
Cohesion: 0.13
Nodes (11): FakeCalendarApiService, FakeCalendarApiService, CalendarApiService, KtorCalendarApiService, AttendeeDto, CalendarEventDto, CalendarEventTimesDto, CreateCalendarEventRequest (+3 more)

### Community 31 - "AuthRepository"
Cohesion: 0.24
Nodes (3): AuthFormState, runAuth(), AuthRepository

### Community 32 - "AskAiModal"
Cohesion: 0.06
Nodes (28): AiHabitInput(), AiHabitInputActions(), AiHabitInputText(), AiHabitInputWand(), ActionCard(), AiMark(), AiReply(), AskAiModal() (+20 more)

### Community 35 - "TodoRepository"
Cohesion: 0.17
Nodes (6): Task, TodoRepository, TodoRepositoryImpl, NetworkResult, Success, UpdateTodoRequest

### Community 36 - "TasksScreen.kt"
Cohesion: 0.27
Nodes (8): CalendarConnectionApiService, KtorCalendarConnectionApiService, CalendarConnectCompleteRequest, CalendarConnectionDto, CalendarConnectOutcomeDto, CalendarConnectRequest, CalendarConnectResponse, ConnectedCalendarDto

### Community 38 - "safeApiCall"
Cohesion: 0.19
Nodes (11): AuthApiService, KtorAuthApiService, AuthResponse, IdToken, IdTokenUser, IdTokenUserName, LoginRequest, SessionResponse (+3 more)

### Community 41 - "DummySecureStorage"
Cohesion: 0.14
Nodes (3): AuthApiServiceTest, DummySecureStorage, main()

### Community 42 - "SecureStorage"
Cohesion: 0.17
Nodes (3): UserProfile, AuthRepositoryImpl, AppPreferences

### Community 46 - "ZapedTheme"
Cohesion: 0.09
Nodes (10): DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell(), Day3NavigationStripPreview(), ViewModeSelector(), ViewModeSelectorPreview() (+2 more)

### Community 47 - "CalendarViewMode"
Cohesion: 0.15
Nodes (7): Selection, GridAgendaTransition(), CalendarViewMode, DAY_1, DAYS_3, DAYS_7, SCHEDULED

### Community 48 - "ZapedEventState"
Cohesion: 0.17
Nodes (6): FakeAuthRepository, AuthState, Authenticated, Error, Loading, Unauthenticated

### Community 49 - "Composable"
Cohesion: 0.23
Nodes (18): AddTaskButton(), EmptyTasksState(), placeholderIcon(), priorityColor(), SelectChip(), SheetSection(), SwipeableTaskRow(), TaskCheckCircle() (+10 more)

### Community 50 - "ZapedTheme"
Cohesion: 0.11
Nodes (11): SignInScreen(), SignInScreenPreview(), SignUpScreen(), SignUpScreenPreview(), SignUpScreenPreviewDark(), ZapedButtonGhost(), ZapedButtonGoogle(), ZapedButtonLighter() (+3 more)

### Community 51 - "CalendarScreen.kt"
Cohesion: 0.11
Nodes (6): agendaDays(), CalendarContent(), CalendarScreen(), newDraftEvent(), MonthCalendarView(), ZapedTopBar()

### Community 52 - "CalendarViewMode"
Cohesion: 0.31
Nodes (6): CalendarViewMenu(), CalendarViewMenuPreview(), CalendarViewMenuRow(), CalendarViewMenuTrigger(), menuIcon(), triggerLabel()

### Community 59 - "SettingsViewModel.kt"
Cohesion: 0.17
Nodes (4): SettingsEffect, OpenUrl, ShowMessage, SettingsViewModel

### Community 61 - "SettingsScreen.kt"
Cohesion: 0.24
Nodes (13): Badge(), calendarCountLabel(), ConnectionCard(), IntegrationButton(), SectionContainer(), SectionTitle(), SegmentedControl(), SettingsAppearanceSection() (+5 more)

### Community 63 - ".calculateLayout"
Cohesion: 0.23
Nodes (3): EventLayoutCalculator, PositionedCalendarEvent, EventLayoutCalculatorTest

### Community 65 - "ContinuousTimeGrid"
Cohesion: 0.20
Nodes (10): CompactEventBlock(), ContinuousTimeGrid(), DayHeader(), hourHeightFor(), nearestMode(), pagesPerFling(), TimeAxis(), visibleDaysFor() (+2 more)

### Community 66 - "GoogleSignInHelper.kt"
Cohesion: 0.15
Nodes (5): GoogleSignInHelper, GoogleSignInResult, Cancelled, Failure, Success

### Community 68 - "CalendarConnection"
Cohesion: 0.17
Nodes (11): SettingsScreenPreview(), CalendarAccessRole, FREE_BUSY, OWNER, READER, WRITER, CalendarConnection, CalendarConnectionStatus (+3 more)

### Community 69 - "SettingsScreen.kt"
Cohesion: 0.12
Nodes (5): WelcomeScreen(), WelcomeScreenPreview(), startDestination(), ZapedApp(), ZapedNavHost()

### Community 74 - "CalendarViewModel.kt"
Cohesion: 0.21
Nodes (5): CalendarChoice, CalendarUiState, initials(), DateHeader, dateHeader()

### Community 76 - "TaskGroupKind"
Cohesion: 0.17
Nodes (9): TaskGroup, TaskGroupKind, COMPLETED, NO_DATE, OVERDUE, TODAY, TOMORROW, UPCOMING (+1 more)

### Community 78 - "IdToken"
Cohesion: 0.67
Nodes (3): IdToken, main(), SocialLoginRequest

### Community 84 - "IntegrationsState"
Cohesion: 0.50
Nodes (4): IntegrationsState, Failed, Loaded, Loading

### Community 85 - "TaskFilter"
Cohesion: 0.50
Nodes (4): TaskFilter, ALL, OVERDUE, TODAY

### Community 89 - "AuthRepositoryTest.kt"
Cohesion: 0.10
Nodes (5): AuthRepositoryTest, FakeAppPreferences, FakeAuthApiService, FakeSecureStorage, FakeZapedDatabase

### Community 90 - "CalendarViewMode"
Cohesion: 0.22
Nodes (7): ZapedEventBlock(), ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED, TENTATIVE

### Community 97 - "CalendarConnectionRepository.kt"
Cohesion: 0.14
Nodes (7): CalendarConnectOutcome, Connected, Denied, Failed, CalendarConnectReturn, CalendarConnectionRepository, CalendarConnectionRepositoryImpl

## Knowledge Gaps
- **56 isolated node(s):** `TASK_ADDED`, `TASK_COMPLETED`, `TASK_REOPENED`, `TASK_DELETED`, `EVENT_ADDED` (+51 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 344 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **55 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NetworkResult` connect `TodoRepository` to `SecureStorage`, `CalendarConnectionRepository.kt`, `CalendarConnection`, `TasksScreen.kt`, `TasksViewModelTest.kt`, `CalendarEvent`, `safeApiCall`, `SettingsViewModel.kt`, `CalendarViewModel.kt`, `CalendarViewModelTest.kt`, `SecureStorage`, `CalendarEvent`, `CalendarApiService.kt`, `ZapedBottomBar.kt`, `AuthRepositoryTest.kt`, `AskAiViewModel.kt`, `TasksViewModel.kt`, `safeApiCall`?**
  _High betweenness centrality (0.137) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `CalendarEvent` (e.g. with `.allDayEventsDoNotSplitTimedEventsIntoColumns()` and `.setEventsCalculatesLayoutPositionsForOverlappingEvents()`) actually correct?**
  _`CalendarEvent` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `TASK_ADDED`, `TASK_COMPLETED`, `TASK_REOPENED` to the rest of the system?**
  _56 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `SecureStorage` be split into smaller, more focused modules?**
  _Cohesion score 0.14619883040935672 - nodes in this community are weakly interconnected._
- **Why does `CalendarEvent` connect `CalendarEvent` to `AddEventBottomSheet.kt`, `WelcomeScreen.kt`, `CalendarViewModel.kt`, `ContinuousTimeGrid.kt`, `CalendarScreen.kt`, `CalendarViewModel`, `eventCategoryColor`, `CalendarViewModelTest`, `.calculateLayout`?**
  _High betweenness centrality (0.054) - this node is a cross-community bridge._
- **Should `AddEventBottomSheet.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10582010582010581 - nodes in this community are weakly interconnected._
- **Why does `CalendarViewModel` connect `CalendarViewModel` to `CalendarConnectionRepository.kt`, `CalendarConnection`, `CalendarEvent`, `CalendarViewModel.kt`, `CalendarViewMode`, `CalendarScreen.kt`, `CalendarViewModelTest`, `.calculateLayout`?**
  _High betweenness centrality (0.046) - this node is a cross-community bridge._