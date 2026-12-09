# Graph Report - pidatyi app  (2026-12-09)

## Corpus Check
- 59 files · ~24,301 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 38 file(s) not represented in the graph (top: .xml 29, (none) 4, .properties 2)
- WARNING: 38 of 102 files seen (37%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 775 nodes · 1918 edges · 39 communities (20 shown, 19 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 110 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b0d73a4a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AirRepository.kt
- SecretStore
- DomainTest
- Caption
- Advice.kt
- AppViewModel
- Context
- MapScreen.kt
- Locator.kt
- DeepSeek.kt
- AeroMindVideo.tsx
- OpenMeteo.kt
- Theme.kt
- package.json
- AppViewModel.kt
- AirRepository.kt
- compilerOptions
- AeroMind · Алматы
- .Main
- .onCreate
- AdviceAction
- AirRepository
- ChatTurn
- AdviceUi
- Remotion video
- OnboardingScreen
- data/README.md
- demo/README.md
- docs/README.md
- models/README.md

## God Nodes (most connected - your core abstractions)
1. `AirRepository` - 31 edges
2. `AppViewModel` - 28 edges
3. `GeoPoint` - 27 edges
4. `AirSnapshot` - 27 edges
5. `DomainTest` - 26 edges
6. `Caption()` - 22 edges
7. `HomeScreen()` - 22 edges
8. `AqiCategory` - 21 edges
9. `StationReading` - 20 edges
10. `useProgress()` - 20 edges

## Surprising Connections (you probably didn't know these)
- `DomainTest` --calls--> `GeoPoint`  [INFERRED]
  app/src/test/java/kz/aeromind/DomainTest.kt → app/src/main/java/kz/aeromind/domain/Models.kt
- `DomainTest` --calls--> `Place`  [INFERRED]
  app/src/test/java/kz/aeromind/DomainTest.kt → app/src/main/java/kz/aeromind/domain/Models.kt
- `DomainTest` --calls--> `StationMeta`  [INFERRED]
  app/src/test/java/kz/aeromind/DomainTest.kt → app/src/main/java/kz/aeromind/domain/Models.kt
- `OnboardingScreen()` --calls--> `Caption()`  [INFERRED]
  app/src/main/java/kz/aeromind/ui/Onboarding.kt → app/src/main/java/kz/aeromind/ui/Components.kt
- `OnboardingScreen()` --calls--> `Ic()`  [INFERRED]
  app/src/main/java/kz/aeromind/ui/Onboarding.kt → app/src/main/java/kz/aeromind/ui/Components.kt

## Import Cycles
- None detected.

## Communities (39 total, 19 thin omitted)

### Community 0 - "AirRepository.kt"
Cohesion: 0.07
Nodes (35): LocateResult, Ok, OutsideAlmaty, Unavailable, AgBucket, AgCurrent, AgHistory, AgLink (+27 more)

### Community 2 - "DomainTest"
Cohesion: 0.08
Nodes (21): allowedActions(), Alert, AlertSource, LOCAL, MODEL, AlertState, evaluateAlert(), evaluateAlerts() (+13 more)

### Community 3 - "Caption"
Cohesion: 0.08
Nodes (46): buildContext(), pm25ToAqi(), clock(), distance(), micrograms(), number(), AirSnapshot, adviceSignature() (+38 more)

### Community 4 - "Advice.kt"
Cohesion: 0.18
Nodes (12): AdviceContext, advicePrompt(), Answer, chatPrompt(), checkText(), Fact, InvalidAdvice, parseActions() (+4 more)

### Community 6 - "Context"
Cohesion: 0.07
Nodes (12): BaseReceiver, c(), LargeWidget, LargeWidgetReceiver, MiniChart(), SmallWidget, SmallWidgetReceiver, WidgetBody() (+4 more)

### Community 9 - "MapScreen.kt"
Cohesion: 0.07
Nodes (3): addLayers(), hex(), meFeatures()

### Community 11 - "Locator.kt"
Cohesion: 0.08
Nodes (7): Fix, Locator, LocationSource, COARSE, DISTRICT, PRECISE, Notifier

### Community 12 - "DeepSeek.kt"
Cohesion: 0.12
Nodes (5): DsChoice, DsMessage, DsResponse, execute(), HttpStatusException

### Community 14 - "AeroMindVideo.tsx"
Cohesion: 0.14
Nodes (33): AeroMindVideo(), FPS, SCENES, TOTAL, DAYS_OVER, DAYS_TOTAL, MONTHS, REPO_URL (+25 more)

### Community 16 - "OpenMeteo.kt"
Cohesion: 0.20
Nodes (12): localTime(), OmCurrent, OmHourly, OmResponse, OmUnits, valid(), Pollutant, NO2 (+4 more)

### Community 22 - "package.json"
Cohesion: 0.06
Nodes (36): allowScripts, esbuild, dependencies, react@19.3.1, react-dom@19.3.1, remotion@4.0.549, @remotion/cli@4.0.549, description (+28 more)

### Community 23 - "AppViewModel.kt"
Cohesion: 0.13
Nodes (6): LocationPrompt, ASK_PERMISSION, CHOOSE_DISTRICT, NONE, OUTSIDE, UNAVAILABLE

### Community 24 - "AirRepository.kt"
Cohesion: 0.27
Nodes (5): AdviceUnavailable, Cache, Settings, StoredAdvice, Advice

### Community 25 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, esModuleInterop, forceConsistentCasingInFileNames, jsx, lib, module, moduleResolution, noEmit (+5 more)

### Community 26 - "AeroMind · Алматы"
Cohesion: 0.14
Nodes (13): AeroMind · Алматы, Демо, Деректер, ЖИ-әдіс және модельдер, Команда, Лицензия, Мәселе, Нәтижелер (+5 more)

### Community 29 - "AdviceAction"
Cohesion: 0.20
Nodes (10): AdviceAction, AS_USUAL, AVOID, INDOORS, LATER, REDUCE, RESPIRATOR, SENSITIVE_REDUCE (+2 more)

### Community 31 - "ChatTurn"
Cohesion: 0.36
Nodes (4): DeepSeekProvider, ChatTurn, LlmProvider, MissingKeyException

### Community 32 - "AdviceUi"
Cohesion: 0.29
Nodes (7): AdviceUi, Error, Idle, Loading, NoData, NoKey, Ready

### Community 33 - "Remotion video"
Cohesion: 0.29
Nodes (6): Commands, Docs, Help, Issues, License, Remotion video

### Community 34 - "OnboardingScreen"
Cohesion: 0.50
Nodes (3): almaty(), logo(), OnboardingScreen()

## Knowledge Gaps
- **37 isolated node(s):** `OutsideAlmaty`, `Unavailable`, `AS_USUAL`, `WATCH`, `SENSITIVE_REDUCE` (+32 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 256 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **19 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GeoPoint` connect `AirRepository.kt` to `DomainTest`, `Caption`, `MapScreen.kt`, `Locator.kt`, `OpenMeteo.kt`, `AirRepository.kt`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `DomainTest` (e.g. with `GeoPoint` and `Place`) actually correct?**
  _`DomainTest` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OutsideAlmaty`, `Unavailable`, `AS_USUAL` to the rest of the system?**
  _37 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AirRepository.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0681081081081081 - nodes in this community are weakly interconnected._
- **Why does `AqiCategory` connect `DomainTest` to `Caption`, `Advice.kt`, `Context`, `HomeScreen.kt`, `MapScreen.kt`, `Locator.kt`, `Components.kt`, `OpenMeteo.kt`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Should `SecretStore` be split into smaller, more focused modules?**
  _Cohesion score 0.13725490196078433 - nodes in this community are weakly interconnected._
- **Why does `AppViewModel` connect `AppViewModel` to `Caption`, `MainActivity.kt`, `.Main`, `AppViewModel.kt`?**
  _High betweenness centrality (0.039) - this node is a cross-community bridge._