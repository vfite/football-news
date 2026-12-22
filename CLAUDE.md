# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Architecture Overview

This is a multi-module project whose primary surface is a **home screen widget** — there is no main UI beyond `MainActivity` (a launcher stub) and `NewsActivity`.

- **`:app`** — Android application module. Owns the widget system classes, DI wiring, and view-layer rendering.
- **`:shared-domain`** — Kotlin Multiplatform library module (Android + iOS targets) added to make the domain/data/networking layer reusable outside `:app`. 
- All platform-agnostic business logic lives here now; `:app` only contains Android-specific glue.
- **`ios-app/`** — Xcode project for the iOS app and its news widget (`football.xcodeproj`). It is not a Gradle module: its widget target runs `:shared-domain:embedAndSignAppleFrameworkForXcode` and links the static `SharedDomain` framework.

### What lives where

| Package (root: `com.vfite.football`) | Module | Contents |
|---|---|---|
| `api/` | `:shared-domain` (commonMain) | `ApiClient` (raw Ktor calls + RSS parsing), `ApiRepository` (interface), `KtorApiRepository` (impl), `RssNewsMapper` (`RssItem` → `NewsItem`, Ukrainian `pubDate` parsing), `HttpClientEngine` (`expect`) |
| `api/` | `:shared-domain` (androidMain/iosMain) | `actual fun createHttpClientEngine()` — OkHttp on Android, Darwin on iOS |
| `data/`, `data/models/` | `:shared-domain` | `LatestNewsDataSource` / `MatchesDataSource` interfaces + Room-backed `Room*` impls (`data/db/`), `NewsRepository` / `MatchesRepository` (read cached data + `refresh()` from API), feed/item models |
| `domain/` | `:shared-domain` | `FeedResult`, `SyncService` (interface + `SyncState`), `RefreshDataUseCase` |
| `widget/IWidgetService.kt` | `:shared-domain` | Interface only — implementation is Android-specific |
| `di/` (`ApiModule.kt`, `DatabaseModule.kt`, `SharedDomainModule.kt`) | `:shared-domain` | Koin modules binding the above; `apiModule` builds the `HttpClient`/`RssParser`/`ApiClient`/`ApiRepository` graph, `databaseModule(builder)` binds the Room database, DAO + data sources, `sharedDomainModule` binds repositories + use cases. Shared code never resolves from a global Koin container (no `KoinComponent`, `GlobalContext`, `KoinPlatform`, `startKoin`): iOS builds an isolated `koinApplication` inside `SharedGraph` |
| `widget/system/`, `widget/renderer/`, `widget/ui/`, `widget/jobs/`, `widget/data/RemoteSyncService.kt` | `:app` | Android framework classes, `IRemoteViewRenderer` impls, `LatestNewsViewModel`, WorkManager job, `SyncService` impl |
| `di/` (`networkModule.kt`, `domainModule.kt`, `systemService.kt`) | `:app` | Koin modules binding Android-specific pieces (renderers, `SyncService` impl, `IWidgetService` impl, `LatestNewsViewModel`); `Context` comes from `androidContext()`. `FootballApplication` calls the global `startKoin { androidContext(...); modules(...) }` with these plus the shared modules; framework entry points (widget provider, receiver, `RemoteViewsService`, `SyncNewsJob`) resolve via `KoinComponent` (`get()` / `by inject()`) |

Rule of thumb: if new code has no Android framework dependency (pure data/business logic, or something an iOS target would also need), it belongs in `:shared-domain`'s `commonMain`. 
Widget rendering, `Context`-dependent services, and WorkManager jobs stay in `:app`.

### Data flow for widget update

1. `FootballWidgetProvider.onUpdate()` reads `LatestNewsViewModel.mode` (NEWS or MATCHES)
2. Retrieves the correct `IRemoteViewRenderer` from Koin by qualifier: `get(named(mode))` (`WidgetMode` enum)
3. Calls `renderer.render(widgetId)` → returns `RemoteViews`
4. User button taps go to `LatestNewsBroadcastReceiver` → mutates `LatestNewsViewModel` → calls `widgetService.invalidateWidget()`
5. Background sync is triggered via `RemoteSyncService` (`SyncService` impl) which enqueues a `SyncNewsJob` (WorkManager `CoroutineWorker`)

## Key Conventions

### FeedResult — result wrapper
All data operations return `FeedResult<T>` (`:shared-domain`, `domain/FeedResult.kt`), a sealed class with `Success` and `Error`. Use the chainable extensions instead of `when` where possible:
```kotlin
feedResult
    .onSuccess { data -> /* handle */ }
    .onError { e -> /* handle */ }
```

### SyncState — widget sync state machine
`SyncService.state` (interface in `:shared-domain`, implemented by `RemoteSyncService` in `:app`) is a `SyncState` sealed class: `Synced | Syncing | Failed | None`. Renderers switch on this state to show the loading/failure/content layout.

### IRemoteViewRenderer — tagged DI binding
Renderers are bound in Koin with a `WidgetMode` qualifier: `factory<IRemoteViewRenderer>(named(WidgetMode.X)) { ... }`. To add a new widget mode, bind a new `IRemoteViewRenderer` with `named(WidgetMode.X)` in `networkModule` and handle it in `LatestNewsViewModel.toggleMode()`.

### Ktor HTTP client and news source (shared-domain)
`ApiClient` wraps a Ktor `HttpClient` configured with `ContentNegotiation` (kotlinx.serialization JSON, `ignoreUnknownKeys = true`).
News comes from the fixed RSS feed. It is fetched with Ktor (`bodyAsText()`) and parsed by RSS-Parser `6.0.12` (the last release built with Kotlin 2.1.x — don't bump it without bumping Kotlin).
`RssNewsMapper` never drops an item: missing text becomes `""`, a missing or unparseable `pubDate` becomes `null`.
`getMatchesFeed` is a stub returning an empty success until a matches source is migrated.

### Data sources are cached in Room
`RoomLatestNewsDataSource` and `RoomMatchesDataSource` store the latest snapshot in a Room KMP database (`data/db/`).

### Testing shared-domain
After changing anything in `:shared-domain`, run its tests to check the domain logic isn't broken:
```bash
./gradlew :shared-domain:testDebugUnitTest
```
Tests live in `shared-domain/src/commonTest`; `MigrationTest` is in `shared-domain/src/androidUnitTest` because it needs the JVM SQLite driver. To run a single class, add `--tests "com.vfite.football.api.RssItemCategoryMapperTest"`.

### Logging
Use `Timber.d(...)` / `Timber.e(...)` throughout — never `Log.*` directly.

### Comments
Never write comments for code in this repository unless the user directly asks for them.

### CLAUDE.md
Do not put direct URLs into CLAUDE.md.

## Domain docs

Single-context: `CONTEXT.md` + `docs/adr/` at the repo root.
