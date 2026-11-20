# Graph Report - android  (2026-11-19)

## Corpus Check
- 64 files · ~17,213 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 34 file(s) not represented in the graph (top: .xml 12, (none) 5, .orig 4)
- WARNING: 34 of 98 files seen (35%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 544 nodes · 1391 edges · 37 communities (13 shown, 24 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 1 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `da1eab47`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SettingsScreen.kt
- Elevation.kt
- ZapedEventBlock.kt
- AuthState
- CalendarScreen.kt
- App Instrumented Tests
- CalendarViewModelTest
- Material 3 Theme
- CalendarViewModel.kt
- Navigation Keys
- App DI Module
- Application Class
- App Unit Tests
- Core Unit Tests
- AuthRepositoryTest
- ZapedBottomBar.kt
- AuthModule.kt
- AuthRepository
- RootViewModel.kt
- FakeAuthRepository
- MainNavKey.kt
- ZapedApp.kt
- DateNavigationStrip.kt
- AgendaView.kt
- ContinuousTimeGrid.kt

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 22 edges
2. `CalendarViewMode` - 21 edges
3. `CalendarViewModel` - 19 edges
4. `CalendarEvent` - 17 edges
5. `AuthRepository` - 17 edges
6. `AgendaView()` - 14 edges
7. `AuthRepositoryImpl` - 14 edges
8. `CalendarViewModelTest` - 13 edges
9. `CalendarContent()` - 12 edges
10. `ZapedTheme()` - 12 edges

## Surprising Connections (you probably didn't know these)
- `AgendaView()` --calls--> `ZapedEventBlock()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/components/AgendaView.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedEventBlock.kt
- `NowIndicator()` --calls--> `ZapedCurrentTimeIndicator()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/components/AgendaView.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedCurrentTimeIndicator.kt
- `ViewModeSelectorPreview()` --calls--> `ZapedTheme()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/components/ViewModeSelector.kt → core/theme/src/main/java/com/orblabs/zaped/theme/Theme.kt
- `MainScreen()` --calls--> `ZapedBottomBar()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/MainScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedBottomBar.kt
- `FakeAuthRepository` --references--> `AuthState`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/calendar/CalendarViewModelTest.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt

## Import Cycles
- None detected.

## Communities (37 total, 24 thin omitted)

### Community 0 - "SettingsScreen.kt"
Cohesion: 0.19
Nodes (7): PlaceholderCta(), SettingsScreen(), SettingsScreenPreview(), ZapedButtonGhost(), ZapedButtonLighter(), ZapedButtonPrimary(), ZapedButtonStroke()

### Community 2 - "ZapedEventBlock.kt"
Cohesion: 0.08
Nodes (16): ZapedAiChatBubbleBot(), ZapedAiChatBubbleMe(), ZapedAiSuggestionCard(), ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem(), ZapedBadge() (+8 more)

### Community 3 - "AuthState"
Cohesion: 0.19
Nodes (7): AuthState, Authenticated, Error, Loading, Unauthenticated, UserProfile, AuthRepositoryImpl

### Community 4 - "CalendarScreen.kt"
Cohesion: 0.07
Nodes (14): AskAiModal(), CalendarContent(), CalendarScreen(), DateHeaderTitle(), ProfileChip(), GridAgendaTransition(), MonthCalendarView(), ViewModeSelector() (+6 more)

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 8 - "CalendarViewModel.kt"
Cohesion: 0.08
Nodes (15): CalendarUiState, CalendarViewModel, initials(), EventLayoutCalculator, CalendarEvent, EventCategory, FOCUS, HEALTH (+7 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.60
Nodes (3): ZapedNavKey, Main, Welcome

### Community 22 - "ZapedBottomBar.kt"
Cohesion: 0.14
Nodes (8): AskAiCta(), placeholderIcon(), ZapedBottomBar(), ZapedBottomBarDarkPreview(), ZapedSection, ASK_AI, CALENDAR, TASKS

### Community 24 - "AuthRepository"
Cohesion: 0.16
Nodes (3): WelcomeViewModel, SettingsViewModel, AuthRepository

### Community 31 - "ZapedApp.kt"
Cohesion: 0.10
Nodes (6): WelcomeScreen(), WelcomeScreenPreview(), MainActivity, startDestination(), ZapedApp(), ZapedNavHost()

### Community 41 - "DateNavigationStrip.kt"
Cohesion: 0.13
Nodes (9): DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell(), Day3NavigationStripPreview(), generateDateItems(), DateNavigationStripTest (+1 more)

### Community 43 - "AgendaView.kt"
Cohesion: 0.09
Nodes (9): AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator(), TasksScreen(), TasksScreenPreview(), ZapedUpNextCard() (+1 more)

### Community 44 - "ContinuousTimeGrid.kt"
Cohesion: 0.06
Nodes (16): ContinuousTimeGrid(), TimeAxis(), TimeAxis(), TimeGrid(), drawZapedCurrentTimeIndicator(), ZapedCurrentTimeIndicator(), ZapedEventBlock(), ZapedEventState (+8 more)

## Knowledge Gaps
- **19 isolated node(s):** `WORK`, `FOCUS`, `MEETING`, `HEALTH`, `PERSONAL` (+14 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 119 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **24 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthState` connect `AuthState` to `CalendarViewModel.kt`, `CalendarViewModelTest.kt`, `AuthRepository`, `RootViewModel.kt`, `FakeAuthRepository`, `ZapedApp.kt`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **What connects `WORK`, `FOCUS`, `MEETING` to the rest of the system?**
  _19 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ZapedEventBlock.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08198648251542756 - nodes in this community are weakly interconnected._
- **Why does `CalendarViewMode` connect `CalendarScreen.kt` to `ZapedEventBlock.kt`, `CalendarViewModel.kt`, `DateNavigationStrip.kt`, `ContinuousTimeGrid.kt`, `CalendarViewModelTest.kt`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **Should `CalendarScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0730804810360777 - nodes in this community are weakly interconnected._
- **Why does `CalendarEvent` connect `CalendarViewModel.kt` to `CalendarViewModelTest.kt`, `AgendaView.kt`, `ContinuousTimeGrid.kt`, `CalendarViewModelTest`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Should `CalendarViewModel.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08244680851063829 - nodes in this community are weakly interconnected._