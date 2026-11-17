# Graph Report - android  (2026-11-17)

## Corpus Check
- 30 files · ~3,719 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 27 file(s) not represented in the graph (top: .xml 12, (none) 5, .keep 4)
- WARNING: 27 of 57 files seen (47%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 180 nodes · 279 edges · 21 communities (5 shown, 16 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0fb7f921`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Home & Welcome Screens
- Root Auth State & Models
- ViewModels & Auth Repository
- App Navigation Host
- MainActivity Entry Point
- App Instrumented Tests
- Auth Repository Tests
- Material 3 Theme
- Auth DI Module
- Navigation Keys
- App DI Module
- Application Class
- App Unit Tests
- Core Unit Tests

## God Nodes (most connected - your core abstractions)
1. `AuthState` - 18 edges
2. `AuthRepositoryImpl` - 14 edges
3. `AuthRepository` - 14 edges
4. `WelcomeViewModel` - 8 edges
5. `AuthRepositoryTest` - 8 edges
6. `ZapedNavHost()` - 8 edges
7. `HomeViewModel` - 6 edges
8. `HomeScreen()` - 6 edges
9. `WelcomeScreen()` - 6 edges
10. `ZapedApp()` - 6 edges

## Surprising Connections (you probably didn't know these)
- `WelcomeViewModel` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/onboarding/WelcomeViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `startDestination()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `ZapedNavHost()` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/ZapedApp.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `RootViewModel` --references--> `AuthState`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/navigation/RootViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/model/AuthState.kt
- `HomeViewModel` --references--> `AuthRepository`  [EXTRACTED]
  app/src/main/java/com/orblabs/zaped/feature/home/HomeViewModel.kt → core/auth/src/main/java/com/orblabs/zaped/auth/repository/AuthRepository.kt

## Import Cycles
- None detected.

## Communities (21 total, 16 thin omitted)

### Community 0 - "Home & Welcome Screens"
Cohesion: 0.12
Nodes (4): HomeScreen(), HomeScreenPreview(), WelcomeScreen(), WelcomeScreenPreview()

### Community 1 - "Root Auth State & Models"
Cohesion: 0.14
Nodes (8): RootViewModel, AuthState, Authenticated, Error, Loading, Unauthenticated, UserProfile, AuthRepositoryImpl

### Community 2 - "ViewModels & Auth Repository"
Cohesion: 0.16
Nodes (3): HomeViewModel, WelcomeViewModel, AuthRepository

### Community 3 - "App Navigation Host"
Cohesion: 0.20
Nodes (3): startDestination(), ZapedApp(), ZapedNavHost()

### Community 9 - "Navigation Keys"
Cohesion: 0.60
Nodes (3): ZapedNavKey, Home, Welcome

## Knowledge Gaps
- **3 isolated node(s):** `Error`, `Loading`, `Unauthenticated`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 50 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **16 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthState` connect `Root Auth State & Models` to `ViewModels & Auth Repository`, `App Navigation Host`, `Auth Repository Tests`?**
  _High betweenness centrality (0.232) - this node is a cross-community bridge._
- **What connects `Error`, `Loading`, `Unauthenticated` to the rest of the system?**
  _3 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Home & Welcome Screens` be split into smaller, more focused modules?**
  _Cohesion score 0.11576354679802955 - nodes in this community are weakly interconnected._
- **Why does `ZapedApp()` connect `App Navigation Host` to `MainActivity Entry Point`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `Root Auth State & Models` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._
- **Why does `AuthRepositoryImpl` connect `Root Auth State & Models` to `Auth DI Module`, `ViewModels & Auth Repository`, `Auth Repository Tests`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `MainActivity Entry Point` be split into smaller, more focused modules?**
  _Cohesion score 0.09666666666666666 - nodes in this community are weakly interconnected._