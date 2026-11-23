# Graph Report - android  (2026-11-23)

## Corpus Check
- 98 files · ~27,123 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .xml 14, .keep 8, (none) 7)
- WARNING: 43 of 141 files seen (30%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 938 nodes · 2250 edges · 78 communities (22 shown, 56 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 5 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `750cf9bb`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- TasksScreen.kt
- TimeGrid.kt
- TasksScreen.kt
- StorageModule.kt
- FakeSharedPreferences
- App Instrumented Tests
- AppPreferencesImplTest.kt
- Material 3 Theme
- CalendarViewModel.kt
- Navigation Keys
- CalendarScreen.kt
- Application Class
- App Unit Tests
- Core Unit Tests
- KtorClientFactory.kt
- CalendarViewModelTest.kt
- AuthRepositoryTest
- NetworkModule.kt
- ZapedTheme
- NetworkError
- Composable
- FakeSecureStorage
- MainNavKey.kt
- Dp
- ZapedEventBlock.kt
- storage/ExampleUnitTest.kt
- AuthRepositoryTest.kt
- Elevation.kt
- ZapedFeedback.kt
- AgendaView.kt
- ContinuousTimeGrid.kt
- network/ExampleUnitTest.kt
- AskAiModal
- AuthResponse
- DummySecureStorage
- ZapedCategoryColor
- AuthState
- launch
- inject
- SecureStorage
- NetworkResult
- SignUpViewModel.kt
- FakeAuthRepository
- AuthRepository
- FakeSecureStorage
- WelcomeViewModel.kt
- ApiEndpoints.kt
- ZapedEventState
- AuthRepositoryImpl

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 25 edges
2. `NetworkResult` - 24 edges
3. `SecureStorage` - 22 edges
4. `AuthRepository` - 22 edges
5. `CalendarViewMode` - 21 edges
6. `AuthRepositoryImpl` - 20 edges
7. `CalendarViewModel` - 19 edges
8. `CalendarEvent` - 17 edges
9. `FakeSharedPreferences` - 16 edges
10. `AuthResponse` - 15 edges

## Surprising Connections (you probably didn't know these)
- `FakeAuthRepository` --references--> `AuthState`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/calendar/CalendarViewModelTest.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `FakeAuthRepository` --implements--> `AuthRepository`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/calendar/CalendarViewModelTest.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt
- `SignInViewModel` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/auth/SignInViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `SignInViewModel` --references--> `AuthRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/auth/SignInViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt
- `SignUpViewModel` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/auth/SignUpViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt

## Import Cycles
- None detected.

## Communities (78 total, 56 thin omitted)

### Community 1 - "TimeGrid.kt"
Cohesion: 0.15
Nodes (4): TimeAxis(), TimeGrid(), drawZapedCurrentTimeIndicator(), ZapedCurrentTimeIndicator()

### Community 2 - "TasksScreen.kt"
Cohesion: 0.08
Nodes (18): AddTaskBottomSheet(), placeholderIcon(), TaskGroup, TaskItem, TaskMetadataRow(), TasksScreen(), TasksScreenPreview(), MainScreen() (+10 more)

### Community 3 - "StorageModule.kt"
Cohesion: 0.05
Nodes (7): AuthModule, FakeZapedDatabase, TaskDao, TaskDao, TaskEntity, ZapedDatabase, StorageModule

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
Cohesion: 0.08
Nodes (19): CalendarUiState, CalendarViewModel, initials(), EventLayoutCalculator, CalendarEvent, CalendarViewMode, DAY_1, DAYS_3 (+11 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.46
Nodes (5): ZapedNavKey, Main, SignIn, SignUp, Welcome

### Community 10 - "CalendarScreen.kt"
Cohesion: 0.08
Nodes (11): CalendarContent(), CalendarScreen(), ProfileChip(), AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator() (+3 more)

### Community 23 - "NetworkModule.kt"
Cohesion: 0.17
Nodes (3): AppModule, NetworkConfig, NetworkModule

### Community 24 - "ZapedTheme"
Cohesion: 0.15
Nodes (9): DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell(), Day3NavigationStripPreview(), generateDateItems(), DateNavigationStripTest (+1 more)

### Community 25 - "NetworkError"
Cohesion: 0.12
Nodes (7): NetworkError, HttpError, NetworkUnavailable, SerializationError, Unauthorized, UnknownError, Error

### Community 26 - "Composable"
Cohesion: 0.53
Nodes (4): ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem()

### Community 29 - "Dp"
Cohesion: 0.06
Nodes (17): GoogleSignInHelper, SignInScreen(), SignUpScreen(), WelcomeScreen(), WelcomeScreenPreview(), PlaceholderCta(), SettingsScreen(), SettingsScreenPreview() (+9 more)

### Community 30 - "ZapedEventBlock.kt"
Cohesion: 0.12
Nodes (3): ZapedEventBlock(), ZapedQuickAddContainer(), ZapedUpNextCard()

### Community 41 - "AskAiModal"
Cohesion: 0.16
Nodes (12): AiComposer(), AiOption(), AiStep(), AskAiModal(), CheckCircleIcon(), MicIcon(), ZapedAiChatBubbleBot(), ZapedAiChatBubbleMe() (+4 more)

### Community 48 - "AuthResponse"
Cohesion: 0.45
Nodes (6): AuthResponse, IdToken, SessionResponse, SignupRequest, SocialLoginRequest, UserDto

### Community 52 - "ZapedCategoryColor"
Cohesion: 0.33
Nodes (4): ZapedEventPopover(), ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 57 - "AuthState"
Cohesion: 0.29
Nodes (5): RootViewModel, AuthState, Error, Loading, Unauthenticated

### Community 64 - "NetworkResult"
Cohesion: 0.18
Nodes (5): AuthApiService, KtorAuthApiService, NetworkResult, Success, safeApiCall()

### Community 74 - "ZapedEventState"
Cohesion: 0.33
Nodes (6): ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED, TENTATIVE

### Community 82 - "AuthRepositoryImpl"
Cohesion: 0.17
Nodes (4): Authenticated, UserProfile, AuthRepositoryImpl, LoginRequest

## Knowledge Gaps
- **25 isolated node(s):** `HttpError`, `NetworkUnavailable`, `SerializationError`, `Unauthorized`, `UnknownError` (+20 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 237 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **56 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SecureStorage` connect `SecureStorage` to `AuthRepositoryTest.kt`, `StorageModule.kt`, `FakeSharedPreferences`, `FakeSecureStorage`, `AuthRepositoryImpl`, `KtorClientFactory.kt`, `DummySecureStorage`, `AuthApiServiceTest.kt`, `FakeSecureStorage`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **What connects `HttpError`, `NetworkUnavailable`, `SerializationError` to the rest of the system?**
  _25 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `TasksScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08571428571428572 - nodes in this community are weakly interconnected._
- **Why does `AuthState` connect `AuthState` to `SignUpViewModel.kt`, `FakeAuthRepository`, `AuthRepositoryTest.kt`, `AuthRepository`, `CalendarViewModel.kt`, `WelcomeViewModel.kt`, `AuthRepositoryImpl`, `CalendarViewModelTest.kt`, `launch`, `Dp`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `TimeGrid.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1471861471861472 - nodes in this community are weakly interconnected._
- **Why does `CalendarViewMode` connect `CalendarViewModel.kt` to `TasksScreen.kt`, `AgendaView.kt`, `ContinuousTimeGrid.kt`, `CalendarScreen.kt`, `CalendarViewModelTest.kt`, `ZapedTheme`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Should `TasksScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08377896613190731 - nodes in this community are weakly interconnected._