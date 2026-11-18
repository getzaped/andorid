# Graph Report - android  (2026-11-17)

## Corpus Check
- 41 files · ~7,856 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 30 file(s) not represented in the graph (top: .xml 12, (none) 5, .keep 4)
- WARNING: 30 of 71 files seen (42%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 309 nodes · 539 edges · 43 communities (9 shown, 34 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 1 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `82cf5033`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- HomeScreen.kt
- Elevation.kt
- MainScreen.kt
- ZapedBottomBar.kt
- App Instrumented Tests
- AuthRepositoryImpl
- Material 3 Theme
- Navigation Keys
- App DI Module
- Application Class
- App Unit Tests
- Core Unit Tests
- AuthState
- MainNavKey.kt
- SemanticColors.kt
- CalendarScreen.kt

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 19 edges
2. `AuthRepository` - 15 edges
3. `AuthRepositoryImpl` - 14 edges
4. `CalendarContent()` - 9 edges
5. `ZapedNavHost()` - 9 edges
6. `ZapedTheme()` - 9 edges
7. `WelcomeViewModel` - 8 edges
8. `CalendarViewModel` - 8 edges
9. `AuthRepositoryTest` - 8 edges
10. `MainScreen()` - 8 edges

## Surprising Connections (you probably didn't know these)
- `startDestination()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `ZapedNavHost()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `MainScreen()` --calls--> `ZapedBottomBar()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/MainScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedBottomBar.kt
- `CalendarScreenPreview()` --calls--> `ZapedTheme()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarScreen.kt → core/theme/src/main/java/com/orblabs/zaped/theme/Theme.kt
- `CalendarScreenDarkPreview()` --calls--> `ZapedTheme()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/calendar/CalendarScreen.kt → core/theme/src/main/java/com/orblabs/zaped/theme/Theme.kt

## Import Cycles
- None detected.

## Communities (43 total, 34 thin omitted)

### Community 0 - "HomeScreen.kt"
Cohesion: 0.08
Nodes (8): WelcomeScreen(), WelcomeScreenPreview(), PlaceholderCta(), SettingsScreen(), SettingsScreenPreview(), TasksScreen(), TasksScreenPreview(), tabularFigures()

### Community 2 - "MainScreen.kt"
Cohesion: 0.10
Nodes (5): AskAiModal(), MainScreen(), startDestination(), ZapedApp(), ZapedNavHost()

### Community 4 - "ZapedBottomBar.kt"
Cohesion: 0.12
Nodes (8): AskAiCta(), placeholderIcon(), ZapedBottomBar(), ZapedBottomBarDarkPreview(), ZapedSection, ASK_AI, CALENDAR, TASKS

### Community 6 - "AuthRepositoryImpl"
Cohesion: 0.10
Nodes (5): AuthModule, Authenticated, UserProfile, AuthRepositoryImpl, AuthRepositoryTest

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 9 - "Navigation Keys"
Cohesion: 0.60
Nodes (3): ZapedNavKey, Main, Welcome

### Community 24 - "AuthState"
Cohesion: 0.10
Nodes (11): CalendarUiState, CalendarViewModel, initials(), WelcomeViewModel, SettingsViewModel, RootViewModel, AuthState, Error (+3 more)

### Community 31 - "SemanticColors.kt"
Cohesion: 0.38
Nodes (3): ZapedCategoryColor, ZapedCategoryColors, ZapedColors

### Community 41 - "CalendarScreen.kt"
Cohesion: 0.09
Nodes (10): CalendarContent(), CalendarScreen(), CalendarScreenDarkPreview(), CalendarScreenPreview(), DateHeaderTitle(), ProfileChip(), DateHeader, dateHeader() (+2 more)

## Knowledge Gaps
- **6 isolated node(s):** `Error`, `Loading`, `Unauthenticated`, `ASK_AI`, `CALENDAR` (+1 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 103 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **34 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthState` connect `AuthState` to `MainScreen.kt`, `AuthRepositoryImpl`?**
  _High betweenness centrality (0.140) - this node is a cross-community bridge._
- **What connects `Error`, `Loading`, `Unauthenticated` to the rest of the system?**
  _6 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `HomeScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08456659619450317 - nodes in this community are weakly interconnected._
- **Why does `AuthRepository` connect `AuthState` to `AuthRepositoryImpl`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `MainScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10098522167487685 - nodes in this community are weakly interconnected._
- **Why does `AuthRepositoryImpl` connect `AuthRepositoryImpl` to `AuthState`?**
  _High betweenness centrality (0.040) - this node is a cross-community bridge._
- **Should `ZapedBottomBar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11666666666666667 - nodes in this community are weakly interconnected._