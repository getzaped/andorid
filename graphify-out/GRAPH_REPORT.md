# Graph Report - android  (2026-11-17)

## Corpus Check
- 35 files · ~5,535 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 27 file(s) not represented in the graph (top: .xml 12, (none) 5, .keep 4)
- WARNING: 27 of 62 files seen (44%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 239 nodes · 394 edges · 34 communities (7 shown, 27 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 1 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `41622bd6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- HomeScreen.kt
- MainScreen.kt
- ZapedApp.kt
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
- AuthState
- MainNavKey.kt

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 18 edges
2. `AuthRepository` - 14 edges
3. `AuthRepositoryImpl` - 14 edges
4. `MainScreen()` - 8 edges
5. `WelcomeViewModel` - 8 edges
6. `AuthRepositoryTest` - 8 edges
7. `ZapedNavHost()` - 8 edges
8. `ZapedBottomBar()` - 8 edges
9. `ZapedSection` - 7 edges
10. `HomeViewModel` - 6 edges

## Surprising Connections (you probably didn't know these)
- `MainScreen()` --calls--> `ZapedBottomBar()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/MainScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedBottomBar.kt
- `startDestination()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `ZapedNavHost()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `ZapedNavHost()` --calls--> `MainScreen()`  [INFERRED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → app/src/main/java/com/orblabs/zaped/navigation/MainScreen.kt
- `HomeViewModel` --references--> `AuthRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/home/HomeViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt

## Import Cycles
- None detected.

## Communities (34 total, 27 thin omitted)

### Community 0 - "HomeScreen.kt"
Cohesion: 0.11
Nodes (6): CalendarScreen(), CalendarScreenPreview(), WelcomeScreen(), WelcomeScreenPreview(), TasksScreen(), TasksScreenPreview()

### Community 2 - "MainScreen.kt"
Cohesion: 0.10
Nodes (4): AskAiModal(), MainActivity, MainScreen(), ZapedTheme()

### Community 3 - "ZapedApp.kt"
Cohesion: 0.20
Nodes (3): startDestination(), ZapedApp(), ZapedNavHost()

### Community 4 - "ZapedBottomBar.kt"
Cohesion: 0.10
Nodes (8): AskAiCta(), placeholderIcon(), ZapedBottomBar(), ZapedBottomBarDarkPreview(), ZapedSection, ASK_AI, CALENDAR, TASKS

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 9 - "Navigation Keys"
Cohesion: 0.60
Nodes (3): ZapedNavKey, Main, Welcome

### Community 24 - "AuthState"
Cohesion: 0.08
Nodes (11): HomeViewModel, WelcomeViewModel, RootViewModel, AuthState, Authenticated, Error, Loading, Unauthenticated (+3 more)

## Knowledge Gaps
- **6 isolated node(s):** `Error`, `Loading`, `Unauthenticated`, `ASK_AI`, `CALENDAR` (+1 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 77 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **27 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthState` connect `AuthState` to `ZapedApp.kt`, `Auth Repository Tests`?**
  _High betweenness centrality (0.183) - this node is a cross-community bridge._
- **What connects `Error`, `Loading`, `Unauthenticated` to the rest of the system?**
  _6 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `HomeScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10526315789473684 - nodes in this community are weakly interconnected._
- **Why does `AuthRepository` connect `AuthState` to `Auth DI Module`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._
- **Should `MainScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09852216748768473 - nodes in this community are weakly interconnected._
- **Why does `AuthRepositoryImpl` connect `AuthState` to `Auth DI Module`, `Auth Repository Tests`?**
  _High betweenness centrality (0.054) - this node is a cross-community bridge._
- **Should `ZapedBottomBar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0960591133004926 - nodes in this community are weakly interconnected._