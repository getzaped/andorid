# Graph Report - android  (2026-11-17)

## Corpus Check
- 33 files · ~5,210 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 27 file(s) not represented in the graph (top: .xml 12, (none) 5, .keep 4)
- WARNING: 27 of 60 files seen (45%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 225 nodes · 381 edges · 22 communities (6 shown, 16 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a9ab85d0`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- HomeScreen.kt
- MainActivity.kt
- App Navigation Host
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

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 18 edges
2. `AuthRepository` - 14 edges
3. `AuthRepositoryImpl` - 14 edges
4. `HomeScreen()` - 9 edges
5. `ZapedSection` - 8 edges
6. `ZapedBottomBar()` - 8 edges
7. `WelcomeViewModel` - 8 edges
8. `AuthRepositoryTest` - 8 edges
9. `ZapedNavHost()` - 8 edges
10. `HomeViewModel` - 6 edges

## Surprising Connections (you probably didn't know these)
- `HomeScreen()` --calls--> `ZapedBottomBar()`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/home/HomeScreen.kt → core/theme/src/main/java/com/orblabs/zaped/components/ZapedBottomBar.kt
- `startDestination()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `ZapedNavHost()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `HomeViewModel` --references--> `AuthRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/home/HomeViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt
- `WelcomeViewModel` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/onboarding/WelcomeViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt

## Import Cycles
- None detected.

## Communities (22 total, 16 thin omitted)

### Community 0 - "HomeScreen.kt"
Cohesion: 0.10
Nodes (6): AskAiModal(), HomeScreen(), HomeScreenPreview(), WelcomeScreen(), WelcomeScreenPreview(), TasksModal()

### Community 3 - "App Navigation Host"
Cohesion: 0.18
Nodes (3): startDestination(), ZapedApp(), ZapedNavHost()

### Community 4 - "ZapedBottomBar.kt"
Cohesion: 0.08
Nodes (8): placeholderIcon(), ZapedBottomBar(), ZapedBottomBarDarkPreview(), ZapedBottomBarItem(), ZapedSection, ASK_AI, CALENDAR, TASKS

### Community 7 - "Material 3 Theme"
Cohesion: 0.50
Nodes (3): Codebase Navigation & Search Rules, graphify, Zaped (Android)

### Community 9 - "Navigation Keys"
Cohesion: 0.60
Nodes (3): ZapedNavKey, Home, Welcome

### Community 24 - "AuthState"
Cohesion: 0.08
Nodes (11): HomeViewModel, WelcomeViewModel, RootViewModel, AuthState, Authenticated, Error, Loading, Unauthenticated (+3 more)

## Knowledge Gaps
- **6 isolated node(s):** `CALENDAR`, `TASKS`, `ASK_AI`, `Error`, `Loading` (+1 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 70 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthState` connect `AuthState` to `App Navigation Host`, `Auth Repository Tests`?**
  _High betweenness centrality (0.220) - this node is a cross-community bridge._
- **What connects `CALENDAR`, `TASKS`, `ASK_AI` to the rest of the system?**
  _6 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `HomeScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.09513742071881606 - nodes in this community are weakly interconnected._
- **Why does `AuthRepository` connect `AuthState` to `Auth DI Module`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Should `ZapedBottomBar.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0773109243697479 - nodes in this community are weakly interconnected._
- **Why does `AuthRepositoryImpl` connect `AuthState` to `Auth DI Module`, `Auth Repository Tests`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._
- **Should `AuthState` be split into smaller, more focused modules?**
  _Cohesion score 0.08246225319396051 - nodes in this community are weakly interconnected._