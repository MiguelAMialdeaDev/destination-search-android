# Destination Search

[![CI](https://github.com/MiguelAMialdeaDev/destination-search-android/actions/workflows/ci.yml/badge.svg)](https://github.com/MiguelAMialdeaDev/destination-search-android/actions/workflows/ci.yml)

Android app to search travel destinations by name and see their details with the current weather. Built with Kotlin and Jetpack Compose, split into domain, data and presentation layers. The UI is in Spanish.

<p>
  <img src="docs/screenshots/popular.png" width="200" alt="Popular destinations" />
  <img src="docs/screenshots/results.png" width="200" alt="Search results" />
  <img src="docs/screenshots/detail.png" width="200" alt="Destination detail" />
  <img src="docs/screenshots/error.png" width="200" alt="Error with retry" />
</p>

## API

[Open-Meteo](https://open-meteo.com), no key or sign-up needed:

- Geocoding API to search (`/v1/search`) and to load a destination by id (`/v1/get`).
- Forecast API for the current weather (`/v1/forecast`).

I chose it because the search runs on the server with partial text, so cancelling requests and caching by query really matter. It is also stable and fits a travel app.

## Running it

Requirements: a recent Android Studio and JDK 17. The app runs on Android 8.0 (API 26) and above.

```
./gradlew installDebug                    # install on a device or emulator
./gradlew test                            # unit tests for the three modules
./gradlew ktlintCheck test assembleDebug  # what CI runs
```

To try it without building, install the APK attached to the [v1.0.0 release](https://github.com/MiguelAMialdeaDev/destination-search-android/releases/tag/v1.0.0).

## Architecture

Three Gradle modules:

- `:domain` (pure Kotlin): models, repository contract, use cases and domain errors.
- `:data` (pure Kotlin): Retrofit, DTOs, mappers, cache and the repository implementation.
- `:app` (Android): Compose screens, ViewModels, navigation and Hilt.

Gradle enforces the dependency direction: `:domain` has neither Android nor Retrofit on its classpath, so it cannot use them by mistake. For two screens I did not split further; in a bigger project I would split by feature.

Network errors are translated into `DomainError` (`Network`, `Server`, `NotFound`, `Unknown`) inside `:data`, and the presentation layer only knows those types.

## Search and cancellation

The query lives in `SavedStateHandle`, so it survives rotation and process death. From there:

1. It is trimmed and repeated values are dropped (`distinctUntilChanged`).
2. Every new query goes through `flatMapLatest`, which cancels the previous search right away, whether it was still waiting for the debounce or already on the network.
3. Inside each search the ViewModel emits `Loading`, waits 300 ms and then calls the use case.

The debounce sits inside `flatMapLatest` on purpose: the result of an old search can never reach the screen, because its flow no longer exists when the result would arrive. Cancellation travels through the `suspend` functions down to Retrofit, which aborts the HTTP call.

Errors are caught with `suspendRunCatching`, which rethrows `CancellationException`, so a cancelled search is never shown as a failure.

Queries shorter than 3 characters are not sent. That rule lives in the use case because it is business logic, not screen logic. Before typing, the screen shows a fixed list of popular destinations that open their detail directly, with no network call.

## Cache

In memory, keyed by the normalized query (`trim().lowercase()`):

- **Expiry:** 5 minutes. Geocoding data barely changes.
- **Size:** up to 50 queries; when full, the least recently used one is dropped.
- **Concurrency:** guarded by a `Mutex`.
- **Time:** it takes a `TimeSource`, so tests check expiry without real waits.

A valid entry means no network call. An expired one is fetched again and replaced. Only successful responses are stored. The detail and the weather are not cached, because the weather changes.

I do not use OkHttp's HTTP cache on purpose: the API answers with `max-age=86400`, which would override the 5 minute expiry.

## Detail

Tapping a destination navigates with type-safe routes (`Route.Detail(id)`); all routes live in `navigation/Route.kt`. The screen shows:

- region and country;
- latitude and longitude;
- population and elevation, when the API has them;
- time zone;
- the current weather: temperature, conditions and wind.

If only the weather call fails, the detail is still shown with the weather marked as unavailable.

## Tests

77 unit tests with JUnit 5:

- **Domain** (11): use cases with the repository mocked with MockK, and `suspendRunCatching`.
- **Data** (33): parsing of real JSON responses, mappers, error mapping, cache (hits, expiry, LRU) and the repository with fake APIs.
- **Presentation** (33): ViewModels on virtual time. They include a test where a slow search is cancelled by a new query and its result never reaches the screen.
