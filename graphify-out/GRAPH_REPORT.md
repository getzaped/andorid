# Graph Report - android  (2026-11-17)

## Corpus Check
- 39 files · ~7,278 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 30 file(s) not represented in the graph (top: .xml 12, (none) 5, .keep 4)
- WARNING: 30 of 69 files seen (43%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 289 nodes · 470 edges · 43 communities (8 shown, 35 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 1 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ce107041`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- HomeScreen.kt
- Elevation.kt
- MainScreen.kt
- ZapedBottomBar.kt
- App Instrumented Tests
- Auth Repository Tests
- Material 3 Theme
- Auth DI Module
- Navigation Keys
- App DI Module
- Application Class
- App Unit Tests
- Core Unit Tests
- SettingsScreen.kt
- AuthState
- MainNavKey.kt
- SemanticColors.kt
- MainActivity.kt

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 18 edges
2. `AuthRepository` - 14 edges
3. `AuthRepositoryImpl` - 14 edges
4. `ZapedNavHost()` - 9 edges
5. `MainScreen()` - 8 edges
6. `WelcomeViewModel` - 8 edges
7. `AuthRepositoryTest` - 8 edges
8. `ZapedBottomBar()` - 8 edges
9. `SettingsScreen()` - 7 edges
10. `ZapedSection` - 7 edges

## Surprising Connections (you probably didn't know these)
- `MainScreen()` --calls--> `ZapedBottomBar()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/MainScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedBottomBar.kt
- `ZapedNavHost()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `startDestination()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `WelcomeViewModel` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/onboarding/WelcomeViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `WelcomeViewModel` --references--> `AuthRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/onboarding/WelcomeViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt

## Import Cycles
- None detected.

## Communities (43 total, 35 thin omitted)

### Community 0 - "HomeScreen.kt"
Cohesion: 0.09
Nodes (7): CalendarScreen(), CalendarScreenPreview(), WelcomeScreen(), WelcomeScreenPreview(), TasksScreen(), TasksScreenPreview(), tabularFigures()

### Community 2 - "MainScreen.kt"
Cohesion: 0.10
Nodes (5): AskAiModal(), MainScreen(), startDestination(), ZapedApp(), ZapedNavHost()

### Community 4 - "ZapedBottomBar.kt"
Cohesion: 0.10
Nodes (8): AskAiCta(), placeholderIcon(), ZapedBottomBar(), ZapedBottomBarDarkPreview(), ZapedSection, ASK_AI, CALENDAR, TASKS

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 9 - "Navigation Keys"
Cohesion: 0.60
Nodes (3): ZapedNavKey, Main, Welcome

### Community 22 - "SettingsScreen.kt"
Cohesion: 0.38
Nodes (3): PlaceholderCta(), SettingsScreen(), SettingsScreenPreview()

### Community 24 - "AuthState"
Cohesion: 0.08
Nodes (11): WelcomeViewModel, SettingsViewModel, RootViewModel, AuthState, Authenticated, Error, Loading, Unauthenticated (+3 more)

### Community 31 - "SemanticColors.kt"
Cohesion: 0.38
Nodes (3): ZapedCategoryColor, ZapedCategoryColors, ZapedColors

## Knowledge Gaps
- **6 isolated node(s):** `Error`, `Loading`, `Unauthenticated`, `ASK_AI`, `CALENDAR` (+1 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 100 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **35 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthState` connect `AuthState` to `MainScreen.kt`, `Auth Repository Tests`?**
  _High betweenness centrality (0.166) - this node is a cross-community bridge._
- **What connects `Error`, `Loading`, `Unauthenticated` to the rest of the system?**
  _6 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `HomeScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09175377468060394 - nodes in this community are weakly interconnected._
- **Why does `AuthRepository` connect `AuthState` to `Auth DI Module`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._
- **Should `MainScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10098522167487685 - nodes in this community are weakly interconnected._
- **Why does `AuthRepositoryImpl` connect `AuthState` to `Auth DI Module`, `Auth Repository Tests`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Should `ZapedBottomBar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10052910052910052 - nodes in this community are weakly interconnected._