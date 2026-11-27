# Graph Report - android  (2026-11-27)

## Corpus Check
- 135 files · ~53,061 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 59 file(s) not represented in the graph (top: .xml 27, .keep 10, (none) 8)
- WARNING: 59 of 197 files seen (30%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1594 nodes · 4357 edges · 111 communities (46 shown, 65 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 29 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ae30209d`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SecureStorage
- AskAiViewModel
- AppPreferencesImplTest.kt
- FakeSharedPreferences
- App Instrumented Tests
- CalendarEvent
- Material 3 Theme
- AgendaView
- Navigation Keys
- ZapedTaskMetaTag
- NetworkResult
- App Unit Tests
- Core Unit Tests
- .executeTool
- eventCategoryColor
- ZapedBottomBar.kt
- Elevation.kt
- ZapedEventBlock.kt
- StorageModule.kt
- AskAiViewModel.kt
- TasksViewModel.kt
- MainNavKey.kt
- safeApiCall
- CalendarEvent
- AuthRepository
- Composable
- storage/ExampleUnitTest.kt
- TodoRepository
- TasksScreen.kt
- SignUpScreen.kt
- safeApiCall
- network/ExampleUnitTest.kt
- DummySecureStorage
- SecureStorage
- TasksScreen.kt
- ContinuousTimeGrid.kt
- MainActivity.kt
- ChatMarkdown.kt
- MainScreen
- SignInScreen
- SignUpScreen.kt
- CalendarScreen.kt
- CalendarRepositoryImpl
- CalendarViewModel.kt
- test.kt
- CalendarViewModelTest
- SettingsViewModel.kt
- GoogleSignInHelper.kt
- SettingsScreen.kt
- EventDetailsDialog
- .calculateLayout
- ContinuousTimeGrid
- GoogleSignInHelper.kt
- size
- CalendarAccessRole
- SettingsScreen.kt
- TasksViewModelTest.kt
- FakeSecureStorage
- data/ExampleUnitTest.kt
- ApiEndpoints.kt
- selectUpNextEvent
- ZapedApplication.kt
- IdToken
- DateNavigationStrip
- update_ktor.sh
- AuthModule.kt
- Kind
- RootViewModel.kt
- ZapedTheme
- AiHabitInput
- AuthRepositoryTest.kt
- SignUpScreen
- EmailValidator
- buildScheduleRows
- Composable
- Composable
- ViewModeSelector
- CalendarConnectionRepository.kt
- DataModule.kt
- launch
- SignUpViewModel
- runblocking
- generateDateItems
- AuthErrorFormatter.kt

## God Nodes (most connected - your core abstractions)
1. `NetworkResult` - 106 edges
2. `CalendarEvent` - 51 edges
3. `CalendarViewModel` - 42 edges
4. `AskAiViewModel` - 38 edges
5. `CalendarViewMode` - 30 edges
6. `TasksViewModel` - 26 edges
7. `CalendarEventDto` - 25 edges
8. `safeApiCall()` - 24 edges
9. `TodoDto` - 23 edges
10. `SecureStorage` - 22 edges

## Surprising Connections (you probably didn't know these)
- `newDraftEvent()` --calls--> `CalendarEvent`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarScreen.kt → core/data/src/main/java/com/orblabs/zaped/data/model/CalendarEvent.kt
- `agendaDays()` --references--> `CalendarEvent`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarScreen.kt → core/data/src/main/java/com/orblabs/zaped/data/model/CalendarEvent.kt
- `CalendarUiState` --references--> `CalendarEvent`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarViewModel.kt → core/data/src/main/java/com/orblabs/zaped/data/model/CalendarEvent.kt
- `CalendarViewModel` --references--> `ConnectedCalendar`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarViewModel.kt → core/data/src/main/java/com/orblabs/zaped/data/model/CalendarConnection.kt
- `CalendarViewModel` --references--> `CalendarEvent`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarViewModel.kt → core/data/src/main/java/com/orblabs/zaped/data/model/CalendarEvent.kt

## Import Cycles
- None detected.

## Communities (111 total, 65 thin omitted)

### Community 4 - "FakeSharedPreferences"
Cohesion: 0.07
Nodes (4): EncryptedStorageImpl, EncryptedStorageImplTest, FakeSharedPreferences, FakeEditor

### Community 5 - "App Instrumented Tests"
Cohesion: 0.10
Nodes (5): ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest

### Community 6 - "CalendarEvent"
Cohesion: 0.30
Nodes (5): KtorTodoApiService, CreateTodoRequest, TodoDto, ToggleTodoRequest, safeApiCall()

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 8 - "AgendaView"
Cohesion: 0.23
Nodes (11): AgendaView(), AgendaViewEmptyPreview(), DateLabel(), DayRow(), EndRow(), MonthDivider(), NowLine(), ScheduleEventCard() (+3 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 11 - "NetworkResult"
Cohesion: 0.19
Nodes (5): FakeCalendarApiService, FakeCalendarApiService, FakeTodoApiService, NetworkResult, Success

### Community 21 - "eventCategoryColor"
Cohesion: 0.11
Nodes (14): eventCategoryColor(), forCategory(), parseCalendarColor(), EventColorsTest, EventCategory, FOCUS, HEALTH, MEETING (+6 more)

### Community 22 - "ZapedBottomBar.kt"
Cohesion: 0.12
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 24 - "ZapedEventBlock.kt"
Cohesion: 0.13
Nodes (4): ZapedEmptyState(), ZapedToast(), ZapedQuickAddContainer(), ZapedUpNextCard()

### Community 25 - "StorageModule.kt"
Cohesion: 0.06
Nodes (6): TaskDao, TaskDao, TaskEntity, ZapedDatabase, StorageModule, AppPreferencesImpl

### Community 26 - "AskAiViewModel.kt"
Cohesion: 0.09
Nodes (3): MessageSender, AI, USER

### Community 27 - "TasksViewModel.kt"
Cohesion: 0.06
Nodes (39): AddTaskButton(), EmptyTasksState(), placeholderIcon(), priorityColor(), SelectChip(), SheetSection(), SwipeableTaskRow(), TaskCheckCircle() (+31 more)

### Community 29 - "safeApiCall"
Cohesion: 0.20
Nodes (9): CalendarApiService, KtorCalendarApiService, AttendeeDto, CalendarEventDto, CalendarEventTimesDto, CreateCalendarEventRequest, DeleteCalendarEventResponse, RespondCalendarEventRequest (+1 more)

### Community 30 - "CalendarEvent"
Cohesion: 0.18
Nodes (5): EventLayoutCalculator, PositionedCalendarEvent, Attendee, CalendarEvent, CalendarRepository

### Community 31 - "AuthRepository"
Cohesion: 0.15
Nodes (8): AuthFormState, runAuth(), AuthState, Authenticated, Error, Loading, Unauthenticated, AuthRepository

### Community 32 - "Composable"
Cohesion: 0.23
Nodes (13): ActionCard(), AiMark(), AiReply(), AskAiModal(), ChatHeader(), ChatMessages(), SuggestionChip(), TypingIndicator() (+5 more)

### Community 35 - "TodoRepository"
Cohesion: 0.15
Nodes (5): Task, TodoRepository, TodoRepositoryImpl, TodoApiService, UpdateTodoRequest

### Community 36 - "TasksScreen.kt"
Cohesion: 0.26
Nodes (8): CalendarConnectionApiService, KtorCalendarConnectionApiService, CalendarConnectCompleteRequest, CalendarConnectionDto, CalendarConnectOutcomeDto, CalendarConnectRequest, CalendarConnectResponse, ConnectedCalendarDto

### Community 38 - "safeApiCall"
Cohesion: 0.19
Nodes (10): AuthApiService, KtorAuthApiService, AuthResponse, IdToken, IdTokenUser, IdTokenUserName, LoginRequest, SessionResponse (+2 more)

### Community 41 - "DummySecureStorage"
Cohesion: 0.14
Nodes (3): KtorClientFactory, AuthApiServiceTest, DummySecureStorage

### Community 42 - "SecureStorage"
Cohesion: 0.17
Nodes (3): UserProfile, AuthRepositoryImpl, AppPreferences

### Community 44 - "TasksScreen.kt"
Cohesion: 0.05
Nodes (4): calendarOutline(), menuStroke(), RsvpStatus, PriorityOption

### Community 45 - "ContinuousTimeGrid.kt"
Cohesion: 0.06
Nodes (5): TimeAxis(), TimeGrid(), drawZapedCurrentTimeIndicator(), ZapedCurrentTimeIndicator(), ZapedEventBlock()

### Community 47 - "ChatMarkdown.kt"
Cohesion: 0.17
Nodes (3): appendInline(), chatMarkdown(), tabularFigures()

### Community 48 - "MainScreen"
Cohesion: 0.16
Nodes (9): MainScreen(), AskAiCta(), placeholderIcon(), ZapedBottomBar(), ZapedBottomBarDarkPreview(), ZapedSection, ASK_AI, CALENDAR (+1 more)

### Community 49 - "SignInScreen"
Cohesion: 0.27
Nodes (7): SignInScreen(), SignInScreenPreview(), ZapedButtonGhost(), ZapedButtonGoogle(), ZapedButtonLighter(), ZapedButtonPrimary(), ZapedButtonStroke()

### Community 51 - "CalendarScreen.kt"
Cohesion: 0.06
Nodes (19): agendaDays(), CalendarContent(), CalendarScreen(), newDraftEvent(), AddEventBottomSheet(), CalendarDot(), durationLabel(), DurationPill() (+11 more)

### Community 53 - "CalendarViewModel.kt"
Cohesion: 0.10
Nodes (13): CalendarChoice, CalendarUiState, CalendarViewModel, MiscState, initials(), Selection, CalendarViewMode, DAY_1 (+5 more)

### Community 59 - "SettingsViewModel.kt"
Cohesion: 0.15
Nodes (9): IntegrationsState, Failed, Loaded, Loading, SettingsEffect, OpenUrl, ShowMessage, SettingsUiState (+1 more)

### Community 61 - "SettingsScreen.kt"
Cohesion: 0.24
Nodes (13): Badge(), calendarCountLabel(), ConnectionCard(), IntegrationButton(), SectionContainer(), SectionTitle(), SegmentedControl(), SettingsAppearanceSection() (+5 more)

### Community 62 - "EventDetailsDialog"
Cohesion: 0.27
Nodes (7): AttendeeRow(), DeleteConfirmDialog(), DetailRow(), EventDetailsDialog(), RsvpButton(), SheetAction(), whenLabel()

### Community 65 - "ContinuousTimeGrid"
Cohesion: 0.09
Nodes (17): CompactEventBlock(), ContinuousTimeGrid(), DayHeader(), hourHeightFor(), nearestMode(), pagesPerFling(), TimeAxis(), visibleDaysFor() (+9 more)

### Community 66 - "GoogleSignInHelper.kt"
Cohesion: 0.15
Nodes (5): GoogleSignInHelper, GoogleSignInResult, Cancelled, Failure, Success

### Community 68 - "CalendarAccessRole"
Cohesion: 0.40
Nodes (5): CalendarAccessRole, FREE_BUSY, OWNER, READER, WRITER

### Community 69 - "SettingsScreen.kt"
Cohesion: 0.13
Nodes (5): WelcomeScreen(), WelcomeScreenPreview(), startDestination(), ZapedApp(), ZapedNavHost()

### Community 78 - "IdToken"
Cohesion: 0.67
Nodes (3): IdToken, main(), SocialLoginRequest

### Community 79 - "DateNavigationStrip"
Cohesion: 0.44
Nodes (6): DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell(), Day3NavigationStripPreview()

### Community 84 - "Kind"
Cohesion: 0.25
Nodes (8): Kind, EVENT_ADDED, EVENT_DELETED, EVENT_UPDATED, TASK_ADDED, TASK_COMPLETED, TASK_DELETED, TASK_REOPENED

### Community 88 - "AiHabitInput"
Cohesion: 0.60
Nodes (4): AiHabitInput(), AiHabitInputActions(), AiHabitInputText(), AiHabitInputWand()

### Community 89 - "AuthRepositoryTest.kt"
Cohesion: 0.13
Nodes (5): AuthRepositoryTest, FakeAppPreferences, FakeAuthApiService, FakeZapedDatabase, UserDto

### Community 90 - "SignUpScreen"
Cohesion: 0.53
Nodes (3): SignUpScreen(), SignUpScreenPreview(), SignUpScreenPreviewDark()

### Community 93 - "buildScheduleRows"
Cohesion: 0.53
Nodes (5): buildScheduleRows(), ScheduleRow, Day, End, Month

### Community 94 - "Composable"
Cohesion: 0.53
Nodes (4): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem()

### Community 95 - "Composable"
Cohesion: 0.53
Nodes (3): ZapedBadge(), ZapedSegmentedControl(), ZapedStatusDot()

### Community 97 - "CalendarConnectionRepository.kt"
Cohesion: 0.12
Nodes (12): CalendarConnection, CalendarConnectionStatus, ACTIVE, ERROR, CalendarConnectOutcome, Connected, Denied, Failed (+4 more)

## Knowledge Gaps
- **56 isolated node(s):** `HttpError`, `NetworkUnavailable`, `SerializationError`, `Unauthorized`, `UnknownError` (+51 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 351 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **65 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NetworkResult` connect `NetworkResult` to `CalendarConnectionRepository.kt`, `TodoRepository`, `TasksScreen.kt`, `safeApiCall`, `CalendarApiService.kt`, `CalendarEvent`, `SettingsViewModel.kt`, `SecureStorage`, `CalendarViewModelTest.kt`, `DummySecureStorage`, `CalendarRepositoryImpl`, `CalendarViewModel.kt`, `ZapedBottomBar.kt`, `AuthRepositoryTest.kt`, `AskAiViewModel.kt`, `TasksViewModel.kt`, `safeApiCall`, `CalendarEvent`?**
  _High betweenness centrality (0.163) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `CalendarEvent` (e.g. with `.allDayEventsDoNotSplitTimedEventsIntoColumns()` and `.setEventsCalculatesLayoutPositionsForOverlappingEvents()`) actually correct?**
  _`CalendarEvent` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `HttpError`, `NetworkUnavailable`, `SerializationError` to the rest of the system?**
  _56 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `SecureStorage` be split into smaller, more focused modules?**
  _Cohesion score 0.13333333333333333 - nodes in this community are weakly interconnected._
- **Why does `CalendarEvent` connect `CalendarEvent` to `WelcomeScreen.kt`, `AgendaView`, `CalendarViewModelTest.kt`, `TasksScreen.kt`, `ContinuousTimeGrid.kt`, `selectUpNextEvent`, `CalendarScreen.kt`, `CalendarRepositoryImpl`, `.toMessage`, `CalendarViewModel.kt`, `eventCategoryColor`, `CalendarViewModelTest`, `buildScheduleRows`, `EventDetailsDialog`, `.calculateLayout`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `AskAiViewModel` be split into smaller, more focused modules?**
  _Cohesion score 0.14210526315789473 - nodes in this community are weakly interconnected._
- **Why does `SecureStorage` connect `SecureStorage` to `KtorClientFactory.kt`, `FakeSharedPreferences`, `FakeSecureStorage`, `DummySecureStorage`, `SecureStorage`, `AuthRepositoryTest.kt`, `StorageModule.kt`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._