# Graph Report - pidatyi app  (2026-12-08)

## Corpus Check
- 37 files · ~17,015 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 34 file(s) not represented in the graph (top: .xml 29, .properties 2, (none) 1)
- WARNING: 34 of 71 files seen (48%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 653 nodes · 1698 edges · 22 communities (12 shown, 10 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 113 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- AirRepository.kt
- AirRepository
- AirSnapshot
- Caption
- DomainTest
- AppViewModel
- Context
- Charts.kt
- MapScreen.kt
- Locator.kt
- DeepSeek.kt
- Components.kt
- OpenMeteo.kt
- Theme.kt

## God Nodes (most connected - your core abstractions)
1. `AirRepository` - 32 edges
2. `AppViewModel` - 28 edges
3. `GeoPoint` - 27 edges
4. `AirSnapshot` - 27 edges
5. `DomainTest` - 26 edges
6. `Caption()` - 22 edges
7. `HomeScreen()` - 22 edges
8. `AqiCategory` - 21 edges
9. `StationReading` - 20 edges
10. `AdviceAction` - 19 edges

## Surprising Connections (you probably didn't know these)
- `Устройство кода` --references--> `AirModelProvider`  [INFERRED]
  README.md → app/src/main/java/kz/aeromind/data/Providers.kt
- `Устройство кода` --references--> `StationProvider`  [INFERRED]
  README.md → app/src/main/java/kz/aeromind/data/Providers.kt
- `Устройство кода` --references--> `AirRepository`  [INFERRED]
  README.md → app/src/main/java/kz/aeromind/AirRepository.kt
- `Устройство кода` --references--> `LlmProvider`  [INFERRED]
  README.md → app/src/main/java/kz/aeromind/data/Providers.kt
- `buildContext()` --calls--> `pm25ToAqi()`  [INFERRED]
  app/src/main/java/kz/aeromind/domain/Advice.kt → app/src/main/java/kz/aeromind/domain/Aqi.kt

## Import Cycles
- None detected.

## Communities (22 total, 10 thin omitted)

### Community 0 - "AirRepository.kt"
Cohesion: 0.08
Nodes (30): AgBucket, AgCurrent, AgHistory, AgLink, AgLocation, AgLocations, AgMeta, AgPoint (+22 more)

### Community 1 - "AirRepository"
Cohesion: 0.06
Nodes (22): AeroApp, AdviceUnavailable, AirRepository, LocateResult, Ok, OutsideAlmaty, Unavailable, DeepSeekProvider (+14 more)

### Community 2 - "AirSnapshot"
Cohesion: 0.05
Nodes (34): allowedActions(), buildContext(), Alert, AlertSource, LOCAL, MODEL, AlertState, evaluateAlert() (+26 more)

### Community 3 - "Caption"
Cohesion: 0.10
Nodes (39): pm25ToAqi(), clock(), distance(), micrograms(), number(), ChatMessage, MapUi, AirDial() (+31 more)

### Community 4 - "DomainTest"
Cohesion: 0.08
Nodes (24): Advice, AdviceAction, AS_USUAL, AVOID, INDOORS, LATER, REDUCE, RESPIRATOR (+16 more)

### Community 5 - "AppViewModel"
Cohesion: 0.06
Nodes (15): MainActivity, AdviceUi, Error, Idle, Loading, NoData, NoKey, Ready (+7 more)

### Community 6 - "Context"
Cohesion: 0.09
Nodes (11): BaseReceiver, c(), LargeWidget, LargeWidgetReceiver, MiniChart(), SmallWidget, SmallWidgetReceiver, WidgetBody() (+3 more)

### Community 8 - "Charts.kt"
Cohesion: 0.09
Nodes (3): almaty(), logo(), OnboardingScreen()

### Community 9 - "MapScreen.kt"
Cohesion: 0.07
Nodes (3): addLayers(), hex(), meFeatures()

### Community 11 - "Locator.kt"
Cohesion: 0.12
Nodes (6): Fix, Locator, LocationSource, COARSE, DISTRICT, PRECISE

### Community 12 - "DeepSeek.kt"
Cohesion: 0.13
Nodes (5): DsChoice, DsMessage, DsResponse, execute(), HttpStatusException

### Community 16 - "OpenMeteo.kt"
Cohesion: 0.38
Nodes (6): localTime(), OmCurrent, OmHourly, OmResponse, OmUnits, valid()

## Knowledge Gaps
- **37 isolated node(s):** `OutsideAlmaty`, `Unavailable`, `AS_USUAL`, `WATCH`, `SENSITIVE_REDUCE` (+32 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 206 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **10 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GeoPoint` connect `AirRepository.kt` to `AirRepository`, `Caption`, `DomainTest`, `MapScreen.kt`, `Locator.kt`, `OpenMeteo.kt`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `DomainTest` (e.g. with `GeoPoint` and `Place`) actually correct?**
  _`DomainTest` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OutsideAlmaty`, `Unavailable`, `AS_USUAL` to the rest of the system?**
  _37 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AirRepository.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07701863354037267 - nodes in this community are weakly interconnected._
- **Why does `AqiCategory` connect `AirSnapshot` to `Caption`, `DomainTest`, `HomeScreen.kt`, `Charts.kt`, `MapScreen.kt`, `Components.kt`, `Widgets.kt`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **Should `AirRepository` be split into smaller, more focused modules?**
  _Cohesion score 0.05548654244306418 - nodes in this community are weakly interconnected._
- **Why does `AppViewModel` connect `AppViewModel` to `MainActivity.kt`, `Caption`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._