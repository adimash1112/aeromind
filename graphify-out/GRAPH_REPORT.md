# Graph Report - pidatyi app  (2026-12-09)

## Corpus Check
- 63 files · ~27,412 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 38 file(s) not represented in the graph (top: .xml 29, (none) 4, .properties 2)
- WARNING: 38 of 116 files seen (33%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 838 nodes · 2105 edges · 38 communities (19 shown, 19 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 122 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9d83b20f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AirRepository.kt
- SecretStore
- AirCheckWorker.kt
- Caption
- DomainTest
- AppViewModel
- Widgets.kt
- Components.kt
- MapScreen.kt
- MainActivity.kt
- Locator.kt
- DeepSeek.kt
- Charts.kt
- AeroMindVideo.tsx
- AirRepository
- .onCreate
- Theme.kt
- package.json
- AppViewModel.kt
- Widgets
- compilerOptions
- AeroMind · Алматы
- ChatTurn
- WidgetBody
- Scheduler.kt
- Cache
- LargeWidget
- Remotion video
- data/README.md
- demo/README.md
- docs/README.md
- models/README.md

## God Nodes (most connected - your core abstractions)
1. `AirRepository` - 32 edges
2. `DomainTest` - 29 edges
3. `AppViewModel` - 28 edges
4. `GeoPoint` - 27 edges
5. `AirSnapshot` - 27 edges
6. `Caption()` - 23 edges
7. `HomeScreen()` - 22 edges
8. `AqiCategory` - 21 edges
9. `AdviceAction` - 20 edges
10. `StationReading` - 20 edges

## Surprising Connections (you probably didn't know these)
- `buildMapContext()` --calls--> `pm25ToAqi()`  [INFERRED]
  app/src/main/java/kz/aeromind/domain/Advice.kt → app/src/main/java/kz/aeromind/domain/Aqi.kt
- `buildMapContext()` --calls--> `micrograms()`  [INFERRED]
  app/src/main/java/kz/aeromind/domain/Advice.kt → app/src/main/java/kz/aeromind/domain/Format.kt
- `SettingsScreen()` --calls--> `Appear()`  [INFERRED]
  app/src/main/java/kz/aeromind/ui/SettingsScreen.kt → app/src/main/java/kz/aeromind/ui/Components.kt
- `SettingsScreen()` --calls--> `Panel()`  [INFERRED]
  app/src/main/java/kz/aeromind/ui/SettingsScreen.kt → app/src/main/java/kz/aeromind/ui/Components.kt
- `SettingsScreen()` --calls--> `Heading()`  [INFERRED]
  app/src/main/java/kz/aeromind/ui/SettingsScreen.kt → app/src/main/java/kz/aeromind/ui/Components.kt

## Import Cycles
- None detected.

## Communities (38 total, 19 thin omitted)

### Community 0 - "AirRepository.kt"
Cohesion: 0.06
Nodes (41): AgBucket, AgCurrent, AgHistory, AgLink, AgLocation, AgLocations, AgMeta, AgPoint (+33 more)

### Community 3 - "Caption"
Cohesion: 0.08
Nodes (52): buildContext(), pm25ToAqi(), clock(), distance(), micrograms(), number(), AirSnapshot, adviceSignature() (+44 more)

### Community 4 - "DomainTest"
Cohesion: 0.08
Nodes (26): AdviceAction, AS_USUAL, AVOID, INDOORS, LATER, REDUCE, RESPIRATOR, SENSITIVE_REDUCE (+18 more)

### Community 5 - "AppViewModel"
Cohesion: 0.09
Nodes (8): MainActivity, AppViewModel, LocationPrompt, ASK_PERMISSION, CHOOSE_DISTRICT, NONE, OUTSIDE, UNAVAILABLE

### Community 9 - "MapScreen.kt"
Cohesion: 0.05
Nodes (5): activity(), addLayers(), hex(), meFeatures(), selectedFeatures()

### Community 11 - "Locator.kt"
Cohesion: 0.05
Nodes (23): Fix, Locator, Alert, AlertSource, LOCAL, MODEL, AlertState, evaluateAlert() (+15 more)

### Community 12 - "DeepSeek.kt"
Cohesion: 0.10
Nodes (5): DsChoice, DsMessage, DsResponse, execute(), HttpStatusException

### Community 13 - "Charts.kt"
Cohesion: 0.09
Nodes (3): almaty(), logo(), OnboardingScreen()

### Community 14 - "AeroMindVideo.tsx"
Cohesion: 0.11
Nodes (42): AeroMindVideo(), DEMO_FRAMES, FPS, SCENES, TOTAL, TOTAL_WITH_DEMO, DAYS_OVER, DAYS_TOTAL (+34 more)

### Community 15 - "AirRepository"
Cohesion: 0.24
Nodes (6): AirRepository, LocateResult, Ok, OutsideAlmaty, Unavailable, Place

### Community 16 - ".onCreate"
Cohesion: 0.29
Nodes (4): AeroApp, OpenMeteoProvider, AirModelProvider, Storage

### Community 22 - "package.json"
Cohesion: 0.06
Nodes (38): allowScripts, esbuild, dependencies, react@19.3.1, react-dom@19.3.1, remotion@4.0.549, @remotion/cli@4.0.549, @remotion/media@4.0.549 (+30 more)

### Community 25 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, esModuleInterop, forceConsistentCasingInFileNames, jsx, lib, module, moduleResolution, noEmit (+5 more)

### Community 26 - "AeroMind · Алматы"
Cohesion: 0.13
Nodes (14): AeroMind · Алматы, Демо, Деректер, ЖИ-әдіс және модельдер, Команда, Лицензия, Мәселе, Нәтижелер (+6 more)

### Community 27 - "ChatTurn"
Cohesion: 0.26
Nodes (5): AdviceUnavailable, DeepSeekProvider, ChatTurn, LlmProvider, Answer

### Community 28 - "WidgetBody"
Cohesion: 0.52
Nodes (10): AdviceBlock(), c(), ForecastChart(), Icon(), OutlookLine(), PollutantGrid(), RecheckButton(), StationLine() (+2 more)

### Community 30 - "Cache"
Cohesion: 0.44
Nodes (4): Cache, Settings, StoredAdvice, Advice

### Community 32 - "LargeWidget"
Cohesion: 0.36
Nodes (4): LargeWidget, LargeWidgetReceiver, SmallWidget, SmallWidgetReceiver

### Community 33 - "Remotion video"
Cohesion: 0.29
Nodes (6): Commands, Docs, Help, Issues, License, Remotion video

## Knowledge Gaps
- **37 isolated node(s):** `OutsideAlmaty`, `Unavailable`, `AS_USUAL`, `WATCH`, `SENSITIVE_REDUCE` (+32 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 275 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **19 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GeoPoint` connect `AirRepository.kt` to `Caption`, `DomainTest`, `MapScreen.kt`, `Locator.kt`, `AirRepository`, `AirRepository.kt`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `DomainTest` (e.g. with `GeoPoint` and `Place`) actually correct?**
  _`DomainTest` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OutsideAlmaty`, `Unavailable`, `AS_USUAL` to the rest of the system?**
  _37 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AirRepository.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06491398896462187 - nodes in this community are weakly interconnected._
- **Why does `AqiCategory` connect `Locator.kt` to `AirRepository.kt`, `Caption`, `DomainTest`, `Widgets.kt`, `HomeScreen.kt`, `Components.kt`, `MapScreen.kt`, `Charts.kt`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._
- **Should `SecretStore` be split into smaller, more focused modules?**
  _Cohesion score 0.13725490196078433 - nodes in this community are weakly interconnected._
- **Why does `AdviceAction` connect `DomainTest` to `Caption`, `Widgets.kt`, `Components.kt`, `AppViewModel.kt`, `ChatTurn`, `Cache`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._