# Graph Report - android  (2026-11-19)

## Corpus Check
- 41 files · ~7,856 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 30 file(s) not represented in the graph (top: .xml 12, (none) 5, .keep 4)
- WARNING: 30 of 71 files seen (42%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 295 nodes · 539 edges · 22 communities (8 shown, 14 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 1 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e549002d`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ZapedEventState
- Elevation.kt
- ZapedEventBlock.kt
- CalendarScreen.kt
- App Instrumented Tests
- AuthRepositoryTest.kt
- Material 3 Theme
- Navigation Keys
- App DI Module
- Application Class
- App Unit Tests
- Core Unit Tests
- ZapedApp.kt
- MainNavKey.kt
- AgendaView.kt
- DateNavigationStrip.kt

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 19 edges
2. `AuthRepository` - 15 edges
3. `AuthRepositoryImpl` - 14 edges
4. `CalendarContent()` - 9 edges
5. `ZapedNavHost()` - 9 edges
6. `ZapedTheme()` - 9 edges
7. `CalendarViewModel` - 8 edges
8. `WelcomeViewModel` - 8 edges
9. `MainScreen()` - 8 edges
10. `AuthRepositoryTest` - 8 edges

## Surprising Connections (you probably didn't know these)
- `MainScreen()` --calls--> `ZapedBottomBar()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/MainScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedBottomBar.kt
- `ZapedNavHost()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `startDestination()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `CalendarScreenPreview()` --calls--> `ZapedTheme()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarScreen.kt → core/theme/src/main/java/com/orblabs/zaped/theme/Theme.kt
- `CalendarScreenDarkPreview()` --calls--> `ZapedTheme()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarScreen.kt → core/theme/src/main/java/com/orblabs/zaped/theme/Theme.kt

## Import Cycles
- None detected.

## Communities (22 total, 14 thin omitted)

### Community 0 - "ZapedEventState"
Cohesion: 0.06
Nodes (9): WelcomeScreen(), WelcomeScreenPreview(), PlaceholderCta(), SettingsScreen(), SettingsScreenPreview(), TasksScreen(), TasksScreenPreview(), MainActivity (+1 more)

### Community 2 - "ZapedEventBlock.kt"
Cohesion: 0.10
Nodes (5): AskAiModal(), MainScreen(), startDestination(), ZapedApp(), ZapedNavHost()

### Community 4 - "CalendarScreen.kt"
Cohesion: 0.10
Nodes (8): AskAiCta(), placeholderIcon(), ZapedBottomBar(), ZapedBottomBarDarkPreview(), ZapedSection, ASK_AI, CALENDAR, TASKS

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 9 - "Navigation Keys"
Cohesion: 0.60
Nodes (3): ZapedNavKey, Main, Welcome

### Community 24 - "ZapedApp.kt"
Cohesion: 0.07
Nodes (12): WelcomeViewModel, SettingsViewModel, RootViewModel, AuthModule, AuthState, Authenticated, Error, Loading (+4 more)

### Community 31 - "AgendaView.kt"
Cohesion: 0.38
Nodes (3): ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 41 - "DateNavigationStrip.kt"
Cohesion: 0.11
Nodes (12): CalendarContent(), CalendarScreen(), CalendarScreenDarkPreview(), CalendarScreenPreview(), DateHeaderTitle(), ProfileChip(), CalendarUiState, CalendarViewModel (+4 more)

## Knowledge Gaps
- **6 isolated node(s):** `Loading`, `Unauthenticated`, `Error`, `CALENDAR`, `TASKS` (+1 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 84 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **14 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthState` connect `ZapedApp.kt` to `DateNavigationStrip.kt`, `ZapedEventBlock.kt`, `AuthRepositoryTest.kt`?**
  _High betweenness centrality (0.169) - this node is a cross-community bridge._
- **What connects `Loading`, `Unauthenticated`, `Error` to the rest of the system?**
  _6 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `ZapedEventState` be split into smaller, more focused modules?**
  _Cohesion score 0.06253652834599649 - nodes in this community are weakly interconnected._
- **Why does `AuthRepository` connect `ZapedApp.kt` to `DateNavigationStrip.kt`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Should `ZapedEventBlock.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09655172413793103 - nodes in this community are weakly interconnected._
- **Why does `AuthRepositoryImpl` connect `ZapedApp.kt` to `AuthRepositoryTest.kt`?**
  _High betweenness centrality (0.045) - this node is a cross-community bridge._
- **Should `CalendarScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10052910052910052 - nodes in this community are weakly interconnected._