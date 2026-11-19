# Graph Report - android  (2026-11-19)

## Corpus Check
- 64 files · ~17,213 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 34 file(s) not represented in the graph (top: .xml 12, (none) 5, .orig 4)
- WARNING: 34 of 98 files seen (35%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 552 nodes · 1391 edges · 46 communities (13 shown, 33 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 1 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f7c10b6e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ZapedEventState
- Elevation.kt
- ZapedEventBlock.kt
- CalendarScreen.kt
- App Instrumented Tests
- CalendarViewModelTest.kt
- Material 3 Theme
- CalendarViewModel.kt
- Navigation Keys
- App DI Module
- Application Class
- App Unit Tests
- Core Unit Tests
- ZapedBottomBar.kt
- ZapedApp.kt
- MainNavKey.kt
- AgendaView.kt
- DateNavigationStrip.kt
- SettingsScreen.kt
- ContinuousTimeGrid.kt

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 22 edges
2. `CalendarViewMode` - 21 edges
3. `CalendarViewModel` - 19 edges
4. `AuthRepository` - 17 edges
5. `CalendarEvent` - 17 edges
6. `AuthRepositoryImpl` - 14 edges
7. `CalendarViewModelTest` - 13 edges
8. `AgendaView()` - 13 edges
9. `CalendarContent()` - 12 edges
10. `ZapedTheme()` - 12 edges

## Surprising Connections (you probably didn't know these)
- `ContinuousTimeGrid()` --calls--> `drawZapedCurrentTimeIndicator()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/components/ContinuousTimeGrid.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedCurrentTimeIndicator.kt
- `ContinuousTimeGrid()` --calls--> `ZapedEventBlock()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/components/ContinuousTimeGrid.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedEventBlock.kt
- `FakeAuthRepository` --references--> `AuthState`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/calendar/CalendarViewModelTest.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `FakeAuthRepository` --implements--> `AuthRepository`  [EXTRACTED]
  app/src/test/java/com/orblabs/zaped/feature/calendar/CalendarViewModelTest.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt
- `TimeGrid()` --calls--> `drawZapedCurrentTimeIndicator()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/components/TimeGrid.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedCurrentTimeIndicator.kt

## Import Cycles
- None detected.

## Communities (46 total, 33 thin omitted)

### Community 0 - "ZapedEventState"
Cohesion: 0.33
Nodes (6): ZapedEventState, DEFAULT, DRAFT, PAST, SELECTED, TENTATIVE

### Community 2 - "ZapedEventBlock.kt"
Cohesion: 0.05
Nodes (20): ZapedAiChatBubbleBot(), ZapedAiChatBubbleMe(), ZapedAiSuggestionCard(), ZapedContextMenu(), ZapedMenuDivider(), ZapedMenuGroup(), ZapedMenuItem(), ZapedBadge() (+12 more)

### Community 4 - "CalendarScreen.kt"
Cohesion: 0.13
Nodes (6): CalendarContent(), CalendarScreen(), DateHeaderTitle(), ProfileChip(), GridAgendaTransition(), MonthCalendarView()

### Community 6 - "CalendarViewModelTest.kt"
Cohesion: 0.07
Nodes (5): generateDateItems(), CalendarViewModelTest, FakeAuthRepository, DateNavigationStripTest, AuthRepositoryTest

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 8 - "CalendarViewModel.kt"
Cohesion: 0.08
Nodes (19): CalendarUiState, CalendarViewModel, initials(), EventLayoutCalculator, CalendarEvent, CalendarViewMode, DAY_1, DAYS_3 (+11 more)

### Community 9 - "Navigation Keys"
Cohesion: 0.60
Nodes (3): ZapedNavKey, Main, Welcome

### Community 22 - "ZapedBottomBar.kt"
Cohesion: 0.15
Nodes (8): AskAiCta(), placeholderIcon(), ZapedBottomBar(), ZapedBottomBarDarkPreview(), ZapedSection, ASK_AI, CALENDAR, TASKS

### Community 24 - "ZapedApp.kt"
Cohesion: 0.06
Nodes (15): WelcomeViewModel, SettingsViewModel, RootViewModel, startDestination(), ZapedApp(), ZapedNavHost(), AuthModule, AuthState (+7 more)

### Community 31 - "AgendaView.kt"
Cohesion: 0.10
Nodes (10): AgendaDateHeader(), AgendaEmptyDayState(), AgendaView(), HistoricalEmptyDayIndicator(), NowIndicator(), WelcomeScreen(), WelcomeScreenPreview(), TasksScreen() (+2 more)

### Community 41 - "DateNavigationStrip.kt"
Cohesion: 0.09
Nodes (10): DateNavigationStrip(), DateStripItem, Day1ItemCell(), Day1NavigationStripPreview(), Day3ItemCell(), Day3NavigationStripPreview(), ViewModeSelector(), ViewModeSelectorPreview() (+2 more)

### Community 43 - "SettingsScreen.kt"
Cohesion: 0.18
Nodes (7): PlaceholderCta(), SettingsScreen(), SettingsScreenPreview(), ZapedButtonGhost(), ZapedButtonLighter(), ZapedButtonPrimary(), ZapedButtonStroke()

### Community 44 - "ContinuousTimeGrid.kt"
Cohesion: 0.08
Nodes (9): AskAiModal(), ContinuousTimeGrid(), TimeAxis(), TimeAxis(), TimeGrid(), MainScreen(), ZapedCategoryColor, ZapedCategoryColors (+1 more)

## Knowledge Gaps
- **19 isolated node(s):** `Error`, `Loading`, `Unauthenticated`, `DEFAULT`, `DRAFT` (+14 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 135 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **33 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthState` connect `ZapedApp.kt` to `CalendarViewModel.kt`, `CalendarViewModelTest.kt`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **What connects `Error`, `Loading`, `Unauthenticated` to the rest of the system?**
  _19 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ZapedEventBlock.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05272727272727273 - nodes in this community are weakly interconnected._
- **Why does `CalendarViewMode` connect `CalendarViewModel.kt` to `DateNavigationStrip.kt`, `CalendarScreen.kt`, `ContinuousTimeGrid.kt`, `CalendarViewModelTest.kt`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **Should `CalendarScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12698412698412698 - nodes in this community are weakly interconnected._
- **Why does `CalendarEvent` connect `CalendarViewModel.kt` to `ContinuousTimeGrid.kt`, `CalendarViewModelTest.kt`, `AgendaView.kt`?**
  _High betweenness centrality (0.054) - this node is a cross-community bridge._
- **Should `CalendarViewModelTest.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06717687074829932 - nodes in this community are weakly interconnected._