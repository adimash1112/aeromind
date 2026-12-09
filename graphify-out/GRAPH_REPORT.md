# Graph Report - pidatyi app  (2026-12-09)

## Corpus Check
- 63 files · ~28,196 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 38 file(s) not represented in the graph (top: .xml 29, (none) 4, .properties 2)
- WARNING: 38 of 116 files seen (33%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 848 nodes · 2137 edges · 33 communities (21 shown, 12 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 129 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a4ba137a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AirRepository.kt
- AirRepository
- AqiCategory
- Caption
- DomainTest
- AppViewModel
- Widgets.kt
- Components.kt
- MapScreen.kt
- Locator.kt
- DeepSeek.kt
- ChatScreen.kt
- AeroMindVideo.tsx
- Geo.kt
- AdviceAction
- Theme.kt
- package.json
- evaluateAlerts
- Aqi.kt
- compilerOptions
- AeroMind · Алматы
- Advice.kt
- Remotion video
- data/README.md
- demo/README.md
- docs/README.md
- models/README.md

## God Nodes (most connected - your core abstractions)
1. `DomainTest` - 33 edges
2. `AirRepository` - 32 edges
3. `GeoPoint` - 30 edges
4. `AppViewModel` - 28 edges
5. `AirSnapshot` - 27 edges
6. `Caption()` - 23 edges
7. `HomeScreen()` - 22 edges
8. `AqiCategory` - 21 edges
9. `AdviceAction` - 20 edges
10. `StationReading` - 20 edges

## Surprising Connections (you probably didn't know these)
- `buildContext()` --calls--> `clock()`  [INFERRED]
  app/src/main/java/kz/aeromind/domain/Advice.kt → app/src/main/java/kz/aeromind/domain/Format.kt
- `buildMapContext()` --calls--> `pm25ToAqi()`  [INFERRED]
  app/src/main/java/kz/aeromind/domain/Advice.kt → app/src/main/java/kz/aeromind/domain/Aqi.kt
- `buildMapContext()` --calls--> `micrograms()`  [INFERRED]
  app/src/main/java/kz/aeromind/domain/Advice.kt → app/src/main/java/kz/aeromind/domain/Format.kt
- `DomainTest` --calls--> `GeoPoint`  [INFERRED]
  app/src/test/java/kz/aeromind/DomainTest.kt → app/src/main/java/kz/aeromind/domain/Models.kt
- `DomainTest` --calls--> `Place`  [INFERRED]
  app/src/test/java/kz/aeromind/DomainTest.kt → app/src/main/java/kz/aeromind/domain/Models.kt

## Import Cycles
- None detected.

## Communities (33 total, 12 thin omitted)

### Community 0 - "AirRepository.kt"
Cohesion: 0.07
Nodes (36): AgBucket, AgCurrent, AgHistory, AgLink, AgLocation, AgLocations, AgMeta, AgPoint (+28 more)

### Community 1 - "AirRepository"
Cohesion: 0.07
Nodes (16): AeroApp, AdviceUnavailable, AirRepository, LocateResult, Ok, OutsideArea, Unavailable, DeepSeekProvider (+8 more)

### Community 2 - "AqiCategory"
Cohesion: 0.14
Nodes (14): allowedActions(), AqiCategory, GOOD, HAZARDOUS, MODERATE, SENSITIVE, UNHEALTHY, VERY_UNHEALTHY (+6 more)

### Community 3 - "Caption"
Cohesion: 0.08
Nodes (53): buildContext(), pm25ToAqi(), distance(), micrograms(), number(), AirSnapshot, adviceSignature(), compare() (+45 more)

### Community 4 - "DomainTest"
Cohesion: 0.15
Nodes (7): buildMapContext(), Fact, parseAdvice(), isInServiceArea(), southLimit(), Comparison, DomainTest

### Community 5 - "AppViewModel"
Cohesion: 0.07
Nodes (8): MainActivity, AppViewModel, LocationPrompt, ASK_PERMISSION, CHOOSE_DISTRICT, NONE, OUTSIDE, UNAVAILABLE

### Community 6 - "Widgets.kt"
Cohesion: 0.06
Nodes (22): clock(), AdviceBlock(), BaseReceiver, c(), ForecastChart(), Icon(), iconRes(), LargeWidget (+14 more)

### Community 8 - "Components.kt"
Cohesion: 0.07
Nodes (3): AirDial(), ForecastChart(), icon()

### Community 11 - "Locator.kt"
Cohesion: 0.08
Nodes (7): Fix, Locator, LocationSource, COARSE, DISTRICT, PRECISE, Notifier

### Community 12 - "DeepSeek.kt"
Cohesion: 0.08
Nodes (5): DsChoice, DsMessage, DsResponse, execute(), HttpStatusException

### Community 13 - "ChatScreen.kt"
Cohesion: 0.08
Nodes (3): almaty(), logo(), OnboardingScreen()

### Community 14 - "AeroMindVideo.tsx"
Cohesion: 0.11
Nodes (42): AeroMindVideo(), DEMO_FRAMES, FPS, SCENES, TOTAL, TOTAL_WITH_DEMO, DAYS_OVER, DAYS_TOTAL (+34 more)

### Community 15 - "Geo.kt"
Cohesion: 0.22
Nodes (5): Area, CITY, REGION, District, districtOf()

### Community 16 - "AdviceAction"
Cohesion: 0.20
Nodes (10): AdviceAction, AS_USUAL, AVOID, INDOORS, LATER, REDUCE, RESPIRATOR, SENSITIVE_REDUCE (+2 more)

### Community 22 - "package.json"
Cohesion: 0.06
Nodes (38): allowScripts, esbuild, dependencies, react@19.3.1, react-dom@19.3.1, remotion@4.0.549, @remotion/cli@4.0.549, @remotion/media@4.0.549 (+30 more)

### Community 23 - "evaluateAlerts"
Cohesion: 0.36
Nodes (7): Alert, AlertSource, LOCAL, MODEL, AlertState, evaluateAlert(), evaluateAlerts()

### Community 24 - "Aqi.kt"
Cohesion: 0.22
Nodes (4): Band, nowCast(), pm10Category(), scalePosition()

### Community 25 - "compilerOptions"
Cohesion: 0.14
Nodes (13): compilerOptions, esModuleInterop, forceConsistentCasingInFileNames, jsx, lib, module, moduleResolution, noEmit (+5 more)

### Community 26 - "AeroMind · Алматы"
Cohesion: 0.13
Nodes (14): AeroMind · Алматы, Демо, Деректер, ЖИ-әдіс және модельдер, Команда, Лицензия, Мәселе, Нәтижелер (+6 more)

### Community 27 - "Advice.kt"
Cohesion: 0.19
Nodes (12): Advice, AdviceContext, advicePrompt(), Answer, chatPrompt(), checkText(), InvalidAdvice, mapAdvicePrompt() (+4 more)

### Community 33 - "Remotion video"
Cohesion: 0.29
Nodes (6): Commands, Docs, Help, Issues, License, Remotion video

## Knowledge Gaps
- **39 isolated node(s):** `OutsideArea`, `Unavailable`, `AS_USUAL`, `WATCH`, `SENSITIVE_REDUCE` (+34 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 277 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **12 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GeoPoint` connect `AirRepository.kt` to `AirRepository`, `Caption`, `DomainTest`, `MapScreen.kt`, `Locator.kt`, `Geo.kt`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `DomainTest` (e.g. with `GeoPoint` and `Place`) actually correct?**
  _`DomainTest` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OutsideArea`, `Unavailable`, `AS_USUAL` to the rest of the system?**
  _39 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AirRepository.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06666666666666667 - nodes in this community are weakly interconnected._
- **Why does `AqiCategory` connect `AqiCategory` to `Caption`, `Widgets.kt`, `HomeScreen.kt`, `Components.kt`, `MapScreen.kt`, `Locator.kt`, `evaluateAlerts`, `Aqi.kt`, `Advice.kt`?**
  _High betweenness centrality (0.042) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `GeoPoint` (e.g. with `DomainTest` and `.placeLabelsForRegion()`) actually correct?**
  _`GeoPoint` has 4 INFERRED edges - model-reasoned connections that need verification._
- **Should `AirRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.06646825396825397 - nodes in this community are weakly interconnected._