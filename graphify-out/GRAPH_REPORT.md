# Graph Report - android  (2026-11-26)

## Corpus Check
- 132 files · ~42,533 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: .xml 22, .keep 10, (none) 8)
- WARNING: 54 of 188 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1396 nodes · 3707 edges · 88 communities (36 shown, 52 thin omitted)
- Extraction: 99% EXTRACTED · 1% INFERRED · 0% AMBIGUOUS · INFERRED: 19 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0bb0ec47`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- KtorClientFactory.kt
- AuthRepositoryTest.kt
- AppPreferencesImplTest.kt
- FakeSharedPreferences
- App Instrumented Tests
- TodoDto
- Material 3 Theme
- CalendarEvent
- Navigation Keys
- alignment
- CalendarViewMenu.kt
- App Unit Tests
- Core Unit Tests
- KtorClientFactory.kt
- eventCategoryColor
- ZapedBottomBar.kt
- Elevation.kt
- ZapedEventBlock.kt
- FakeSecureStorage
- ContinuousTimeGrid.kt
- Composable
- MainNavKey.kt
- NetworkResult
- TimeGrid.kt
- AuthRepository
- AskAiModal
- storage/ExampleUnitTest.kt
- MonthCalendarView.kt
- CalendarConnectionApiService.kt
- NetworkModule.kt
- safeApiCall
- safeApiCall
- network/ExampleUnitTest.kt
- DummySecureStorage
- NetworkModule.kt
- FakeSecureStorage
- DateNavigationStrip.kt
- MainActivity.kt
- CalendarScreen.kt
- ZapedEventState
- CalendarContent
- SignUpScreen.kt
- CalendarContent
- CalendarViewMenu
- AgendaView
- test.kt
- CalendarViewModelTest
- DateNavigationStrip
- AppModule.kt
- EventDetailsDialog
- AgendaView.kt
- AddEventBottomSheet
- ContinuousTimeGrid
- ZapedApp.kt
- data/ExampleUnitTest.kt
- ApiEndpoints.kt
- IdToken
- update_ktor.sh
- LoginRequest
- RootViewModel.kt
- Composable
- AuthRepositoryTest
- ZapedEventState
- EmailValidator
- SettingsScreen.kt
- DataModule.kt
- launch
- SignUpViewModel
- Type.kt
- generateDateItems

## God Nodes (most connected - your core abstractions)
1. `NetworkResult` - 94 edges
2. `CalendarEvent` - 39 edges
3. `CalendarViewMode` - 24 edges
4. `CalendarViewModel` - 23 edges
5. `AuthState` - 23 edges
6. `CalendarEventDto` - 23 edges
7. `SecureStorage` - 22 edges
8. `TasksViewModel` - 21 edges
9. `safeApiCall()` - 21 edges
10. `AuthRepository` - 20 edges

## Surprising Connections (you probably didn't know these)
- `MainActivity` --references--> `CalendarConnectionRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/MainActivity.kt → core/data/src/main/java/com/orblabs/zaped/data/repository/CalendarConnectionRepository.kt
- `AskAiModal()` --calls--> `ZapedEventBlock()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiModal.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedEventBlock.kt
- `AskAiModal()` --calls--> `ZapedTaskRow()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiModal.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedTaskRow.kt
- `AskAiViewModel` --references--> `CalendarRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiViewModel.kt → core/data/src/main/java/com/orblabs/zaped/data/repository/CalendarRepository.kt
- `AskAiViewModel` --references--> `TodoRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/askAi/AskAiViewModel.kt → core/data/src/main/java/com/orblabs/zaped/data/repository/TodoRepository.kt

## Import Cycles
- None detected.

## Communities (88 total, 52 thin omitted)

### Community 0 - "KtorClientFactory.kt"
Cohesion: 0.06
Nodes (4): KtorClientFactory, FakeSecureStorage, KtorAuthPluginTest, SecureStorage

### Community 1 - "AuthRepositoryTest.kt"
Cohesion: 0.13
Nodes (3): FakeAppPreferences, FakeZapedDatabase, AppPreferences

### Community 4 - "FakeSharedPreferences"
Cohesion: 0.08
Nodes (4): EncryptedStorageImpl, EncryptedStorageImplTest, FakeSharedPreferences, FakeEditor

### Community 5 - "App Instrumented Tests"
Cohesion: 0.10
Nodes (5): ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest, ExampleInstrumentedTest

### Community 6 - "TodoDto"
Cohesion: 0.14
Nodes (5): TasksViewModelTest, FakeTodoApiService, TodoApiService, CreateTodoRequest, TodoDto

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 8 - "CalendarEvent"
Cohesion: 0.06
Nodes (24): CalendarUiState, CalendarViewModel, initials(), EventLayoutCalculator, CalendarViewMode, DAY_1, DAYS_3, SCHEDULED (+16 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 10 - "alignment"
Cohesion: 0.17
Nodes (3): ZapedHeaderLogo(), ZapedTaskMetaTag(), ZapedTaskRow()

### Community 21 - "eventCategoryColor"
Cohesion: 0.12
Nodes (8): eventCategoryColor(), forCategory(), parseCalendarColor(), EventColorsTest, ZapedEventPopover(), ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 22 - "ZapedBottomBar.kt"
Cohesion: 0.22
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 24 - "ZapedEventBlock.kt"
Cohesion: 0.16
Nodes (4): ZapedEmptyState(), ZapedToast(), ZapedQuickAddContainer(), ZapedUpNextCard()

### Community 25 - "FakeSecureStorage"
Cohesion: 0.08
Nodes (5): TaskDao, TaskDao, TaskEntity, ZapedDatabase, StorageModule

### Community 26 - "ContinuousTimeGrid.kt"
Cohesion: 0.05
Nodes (15): AskAiUiState, AskAiViewModel, ChatMessage, MessageSender, AI, USER, RenderableUi, EventCard (+7 more)

### Community 27 - "Composable"
Cohesion: 0.53
Nodes (4): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem()

### Community 29 - "NetworkResult"
Cohesion: 0.15
Nodes (9): FakeCalendarApiService, CalendarApiService, KtorCalendarApiService, AttendeeDto, CalendarEventDto, CalendarEventTimesDto, CreateCalendarEventRequest, DeleteCalendarEventResponse (+1 more)

### Community 30 - "TimeGrid.kt"
Cohesion: 0.20
Nodes (3): TimeAxis(), TimeGrid(), ZapedEventBlock()

### Community 32 - "AskAiModal"
Cohesion: 0.09
Nodes (18): AiHabitInput(), AiHabitInputActions(), AiHabitInputText(), AiHabitInputWand(), AskAiModal(), SuggestionChip(), MainScreen(), ZapedAiChatBubbleBot() (+10 more)

### Community 35 - "MonthCalendarView.kt"
Cohesion: 0.16
Nodes (6): FakeCalendarApiService, Task, TodoRepository, TodoRepositoryImpl, NetworkResult, Success

### Community 36 - "CalendarConnectionApiService.kt"
Cohesion: 0.27
Nodes (8): CalendarConnectionApiService, KtorCalendarConnectionApiService, CalendarConnectCompleteRequest, CalendarConnectionDto, CalendarConnectOutcomeDto, CalendarConnectRequest, CalendarConnectResponse, ConnectedCalendarDto

### Community 38 - "safeApiCall"
Cohesion: 0.20
Nodes (3): AuthApiService, KtorAuthApiService, AuthResponse

### Community 42 - "NetworkModule.kt"
Cohesion: 0.18
Nodes (3): Authenticated, UserProfile, AuthRepositoryImpl

### Community 48 - "ZapedEventState"
Cohesion: 0.18
Nodes (5): FakeAuthRepository, AuthState, Error, Loading, Unauthenticated

### Community 49 - "CalendarContent"
Cohesion: 0.07
Nodes (28): AddTaskBottomSheet(), AddTaskButton(), ChipButton(), EmptyTasksState(), OverdueTag(), placeholderIcon(), PriorityTag(), TaskCheckCircle() (+20 more)

### Community 50 - "SignUpScreen.kt"
Cohesion: 0.09
Nodes (12): SignInScreen(), SignInScreenPreview(), SignUpScreen(), SignUpScreenPreview(), SignUpScreenPreviewDark(), ZapedButtonGhost(), ZapedButtonGoogle(), ZapedButtonLighter() (+4 more)

### Community 51 - "CalendarContent"
Cohesion: 0.24
Nodes (4): CalendarContent(), CalendarScreen(), MonthCalendarView(), ZapedTopBar()

### Community 52 - "CalendarViewMenu"
Cohesion: 0.31
Nodes (6): CalendarViewMenu(), CalendarViewMenuPreview(), CalendarViewMenuRow(), CalendarViewMenuTrigger(), menuIcon(), triggerLabel()

### Community 53 - "AgendaView"
Cohesion: 0.33
Nodes (5): AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator()

### Community 59 - "DateNavigationStrip"
Cohesion: 0.44
Nodes (6): DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell(), Day3NavigationStripPreview()

### Community 61 - "EventDetailsDialog"
Cohesion: 0.43
Nodes (4): AttendeeRow(), EventDetailsDialog(), rememberColor(), RsvpButton()

### Community 69 - "ZapedApp.kt"
Cohesion: 0.14
Nodes (5): WelcomeScreen(), WelcomeScreenPreview(), startDestination(), ZapedApp(), ZapedNavHost()

### Community 78 - "IdToken"
Cohesion: 0.67
Nodes (3): IdToken, main(), SocialLoginRequest

### Community 82 - "LoginRequest"
Cohesion: 0.48
Nodes (8): IdToken, IdTokenUser, IdTokenUserName, LoginRequest, SessionResponse, SignupRequest, SocialLoginRequest, UserDto

### Community 88 - "Composable"
Cohesion: 0.53
Nodes (3): ZapedBadge(), ZapedSegmentedControl(), ZapedStatusDot()

### Community 90 - "ZapedEventState"
Cohesion: 0.33
Nodes (6): ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED, TENTATIVE

### Community 97 - "SettingsScreen.kt"
Cohesion: 0.05
Nodes (39): Badge(), calendarCountLabel(), ConnectionCard(), IntegrationButton(), SectionContainer(), SectionTitle(), SegmentedControl(), SettingsAppearanceSection() (+31 more)

## Knowledge Gaps
- **46 isolated node(s):** `USER`, `AI`, `Cancelled`, `SCHEDULED`, `DAY_1` (+41 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 304 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **52 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NetworkResult` connect `MonthCalendarView.kt` to `KtorClientFactory.kt`, `SettingsScreen.kt`, `AuthRepositoryTest.kt`, `CalendarConnectionApiService.kt`, `TodoDto`, `safeApiCall`, `CalendarEvent`, `safeApiCall`, `NetworkModule.kt`, `CalendarViewModelTest.kt`, `CalendarContent`, `LoginRequest`, `ZapedBottomBar.kt`, `AuthRepositoryTest`, `ContinuousTimeGrid.kt`, `NetworkResult`, `SafeApiCall.kt`?**
  _High betweenness centrality (0.172) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `CalendarEvent` (e.g. with `.allDayEventsDoNotSplitTimedEventsIntoColumns()` and `.setEventsCalculatesLayoutPositionsForOverlappingEvents()`) actually correct?**
  _`CalendarEvent` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `USER`, `AI`, `Cancelled` to the rest of the system?**
  _46 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `KtorClientFactory.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05656565656565657 - nodes in this community are weakly interconnected._
- **Why does `CalendarEvent` connect `CalendarEvent` to `AddEventBottomSheet`, `ContinuousTimeGrid.kt`, `CalendarViewMenu.kt`, `CalendarScreen.kt`, `CalendarContent`, `EventDetailsDialog`, `AgendaView`, `eventCategoryColor`, `TimeGrid.kt`, `CalendarViewModelTest`, `NetworkResult`, `AgendaView.kt`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `AuthRepositoryTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.13450292397660818 - nodes in this community are weakly interconnected._
- **Why does `SecureStorage` connect `KtorClientFactory.kt` to `AuthRepositoryTest.kt`, `FakeSharedPreferences`, `DummySecureStorage`, `NetworkModule.kt`, `FakeSecureStorage`, `FakeSecureStorage`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._