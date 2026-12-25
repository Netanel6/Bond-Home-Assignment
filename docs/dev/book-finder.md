# Book Finder (Android)

Status: implement (phase 7/7 on `feature/phase-7-packaging`; ZIP built and verified; awaiting approval to commit and the candidate's walkthrough, R34)
Last updated: 2026-12-25
Internal AI-SDLC file. Must NOT be included in the submission ZIP.

Evidence tags: **[V]** verified by running or reading the source, **[A]** assumption. Our decisions are the ADRs.

## Brief

- **User:** someone who wants to find a book quickly and keep a list of favourites.
- **Outcome:** search as you type, open a book, toggle favourite, see favourites later without a network.
- **Budget:** the assignment says 3–4 hours and "no need to keep polishing". Scope is a requirement, not a preference.
- **Interview:** the candidate walks through the code and makes a small change live. Every construct must be explainable.
- **Non-goals:** pagination, edition details, book descriptions, sorting/filtering, tablet two-pane, accounts/sync, multi-module, offline search.

## How the plan follows `CLAUDE.md`

| Rule | How it is applied |
|---|---|
| Assignment document is the source of truth | Every mandatory statement has a row (R01–R34); each is assigned to a phase below |
| `dev-cycle` with approval gates | One phase per turn, stop after each; no commits without explicit approval |
| Simple, maintainable, testable | One module, one app model, one repository interface (ADR-10) |
| No unnecessary abstractions or dependencies | No use cases, base classes, event/action layer, Material Views, mocking library or Robolectric |
| Respect AI restrictions | AI is allowed; `AI_USAGE.md` is mandatory and built only from the true log below |
| Verify before marking complete | A row becomes Verified only with an entry in the verification log |
| Keep context files updated | This file is the single state file; updated at the end of every phase |
| Internal artefacts excluded | Packaging excludes `CLAUDE.md` and `docs/` |

## Requirements traceability matrix

Source = section of `docs/Book_Finder_Android.docx`. Priority: M = mandatory, O = optional/permission, E = engineering recommendation (ours).
Status: Planned → Implemented → Verified.

| ID | Requirement | Source | Priority | Implementation | Verification | Status |
|---|---|---|---|---|---|---|
| R01 | Use Open Library search endpoint `search.json?q=` | API | M | `OpenLibraryApi` (Retrofit) | JSON fixture test + manual | Verified |
| R02 | Read `key`, `title`, `author_name` (list), `first_publish_year`, `cover_i` | API | M | `BookDto` → `Book` | Mapping test | Verified |
| R03 | "Some fields may be missing" is handled | API | M | Nullable DTO fields, mapper rules, UI fallbacks | Mapping test + manual | Verified (data mapping; fallbacks on all three screens) |
| R04 | Covers from `covers.openlibrary.org/b/id/<cover_i>-M.jpg` | API | M | `CoverSize`/URL helper, Coil | URL test + manual | Verified (size M in results, size L on Detail) |
| R05 | Search field that searches as the user types | Search | M | Debounced query flow in `SearchViewModel` | VM tests + manual | Verified |
| R06 | Results list shows cover, title, first author, year | Search | M | `SearchScreen` row (Compose) | Manual, screenshot | Verified |
| R07 | Loading state | Search | M | `SearchContent.Loading` | VM test + manual | Verified |
| R08 | Empty state | Search | M | `SearchContent.Empty` | VM test + manual | Verified |
| R09 | Error state | Search | M | `SearchContent.Error` | VM test + airplane mode | Verified |
| R10 | Retry on error | Search | M | `onRetry()` | VM test + manual | Verified |
| R11 | Detail shows larger cover, title, **all** authors, year | Detail | M | `DetailScreen` (Compose), size `L` | Manual, multi-author book | Verified |
| R12 | Favourite toggle on detail | Detail | M | `FavouritesRepository.setFavourite` | Repository test + manual | Verified |
| R13 | Favourites screen lists favourite books | Favourites | M | `FavouritesFragment` (XML, RecyclerView) | Manual | Verified |
| R14 | Favourites persist between launches | Favourites | M | Room | Force-stop and relaunch | Verified |
| R15 | Favourites available offline | Favourites | M | Full book stored in Room; covers from Coil disk cache | Airplane mode + relaunch | Verified on the emulator (metadata guaranteed; covers best effort, ADR-6) |
| R16 | Local unit tests for search logic: the states | Tests | M | `SearchViewModelTest` | `testDebugUnitTest` | Verified |
| R17 | Local unit tests for search logic: error handling | Tests | M | `SearchViewModelTest` | `testDebugUnitTest` | Verified |
| R18 | Tests use no device/emulator and no network | Tests | M | Fake `OpenLibraryApi`, coroutine test dispatcher | Run Gradle test task `--offline` | Verified |
| R19 | Min SDK 30 | Technical | M | Already `minSdk = 30` in skeleton | Read merged manifest | Verified |
| R20 | Kotlin | Technical | M | 100% Kotlin | Inspection | Verified (no Java sources) |
| R21 | Both Compose and Views (XML), at least one screen in each | Technical | M | Search + Detail = Compose; Favourites = XML | Inspection | Verified (Search and Detail in Compose, Favourites in XML) |
| R22 | Explain the Compose/XML choice in README | Technical, Submit | M | README section, per screen | Doc review | Verified (candidate went over the docs) |
| R23 | Only AndroidX/Jetpack, kotlinx, and **one** library each for networking, images, DI; no other third-party deps (except tests if really needed) | Technical | M | See stack; dependency audit | `:app:dependencies` review | Verified (release dependencies, phase 6) |
| R24 | Architecture of our choice, defensible | Technical | M | See Design | Code review | Verified (code review, phase 6) |
| R25 | `AI_USAGE.md`: where AI helped | AI tools | M | Root file | Doc review by candidate | Verified (candidate went over the docs) |
| R26 | `AI_USAGE.md`: at least one place AI was wrong or its output was changed, and why | AI tools | M | Real entries only, from the log below | Candidate confirms each is true | Verified (candidate went over the docs) |
| R27 | Submit a ZIP | Submit | M | Packaging phase | List + extract + build | Verified (`dist/BookFinder.zip`, extracted and built) |
| R28 | ZIP includes the Gradle wrapper | Submit | M | `gradlew`, `gradlew.bat`, `gradle/wrapper/*` incl. jar | ZIP listing | Verified (ZIP listing) |
| R29 | ZIP excludes `build/` and `.gradle/` | Submit | M | Packaging excludes | ZIP listing | Verified (ZIP listing) |
| R30 | Opens and runs in the latest stable Android Studio | Submit | M | AGP 9.2.1 is in the supported range (7.1–9.5) | Candidate opened and ran it in Android Studio throughout development (their report) | Verified by the candidate |
| R31 | README: how to run | Submit | M | README | Follow it on a clean extract | Verified (command-line steps on a clean extract, existing Gradle cache) |
| R32 | README: what you'd do with more time | Submit | M | README | Doc review | Verified (candidate went over the docs) |
| R33 | README: known issues | Submit | M | README | Doc review | Verified (candidate went over the docs) |
| R34 | Candidate understands everything submitted | Submit | M | Small codebase, short decision log | Walkthrough before submission | Planned |
| O01 | AI tools may be used | AI tools | O | Allowed; disclosure in R25/R26 | – | – |
| O02 | Extra test-only libraries allowed if really needed | Technical | O | Only `kotlinx-coroutines-test` + JUnit | Dependency audit | Verified (JUnit and `kotlinx-coroutines-test` only) |
| E01 | Survive rotation and process death | – | E | ViewModel + `SavedStateHandle` | Rotation, "don't keep activities" | Verified for Search (rotation, process death) |
| E02 | Dark theme, RTL, TalkBack labels, 48 dp targets | – | E | Theme colours, start/end, descriptions | Manual spot check | Verified by spot check (phases 2–5); TalkBack itself not run |

There are no bonus requirements in the document, and no design mock-up.

## API findings (live probe 2026-12-24 + `docs/api_response.json`)

| Finding | Evidence | Consequence |
|---|---|---|
| `q` shorter than 3 chars → HTTP **422** ("Query too short") | [V] live `q=a`, `q=ab` | Never send < 3 chars; show a hint. Otherwise the first two keystrokes show an error |
| Blank `q` → 200 with `docs: []` | [V] live | Treat blank as Idle, not Empty |
| No matches → 200, `numFound: 0`, `docs: []` | [V] live | Empty state |
| Missing cover id → HTTP **200** with a 43-byte blank GIF | [V] live | Use `?default=false` → 404, so Coil shows the placeholder |
| Sample: authors missing 3/100, cover 7/100, year 1/100; `key` and `title` 100/100 | [V] sample | Optional fields nullable; drop docs without `key` or `title` |
| Schema "not guaranteed to be stable" | [V] official docs | `ignoreUnknownKeys`, nullable fields |
| `fields=` + `limit=` cuts the payload from 60 KB to ~3 KB (20 results) | [V] live | Request only the 5 fields |
| Observed latency 0.7–6.4 s | [V] live, one session | Loading state and cancellation matter; keep OkHttp's 10 s timeouts |
| Rate limit 1 req/s; 3 req/s with a User-Agent containing a contact email | [V] official docs | 500 ms debounce; User-Agent without personal contact data |
| Pagination via `page`/`limit` or `offset` | [V] docs + live | Not required; first 50 results only |
| Duplicate titles are common; no duplicate keys seen | [V] sample + 300 live docs | List identity = `key`; `distinctBy { key }` guards against a LazyColumn crash |
| Some titles exceed 110 chars | [V] sample | 2-line ellipsis in lists, full title in detail |
| `docs/api_response.json` is not valid UTF-8 (8 bad bytes, consistent with Mac Roman); the live API is valid UTF-8 | [V] | File-saving artefact, not an API problem. Do not use it as a test fixture; write a small UTF-8 fixture |

Negative or zero `cover_i` was not observed; the mapper treats `<= 0` as "no cover" defensively [A].

## Acceptance criteria

1. Given the app opens, then a hint is shown and no request is sent.
2. Given 1–2 characters, then a "type at least 3 characters" hint is shown and no request is sent.
3. Given the user types continuously, then only the text left after a 500 ms pause is searched. Dropping below 3 characters returns to the hint immediately, without the pause.
4. Given a slow request is running, when the query changes, then the old result never replaces the new one.
5. Given results, then each row shows cover or placeholder, title, first author and year; missing values do not leave broken text.
6. Given no matches, then the empty state names the query.
7. Given no network, a timeout, a non-2xx status or malformed JSON, then an understandable error and Retry appear. Raw exception text is never shown.
8. Given an error, when Retry is tapped, then Loading appears and the same query runs again.
9. Given a result is tapped, then Detail shows a larger cover, title, all authors and year, without another metadata request.
10. Given the toggle is tapped, then the icon changes and the choice survives a force-stop.
11. Given airplane mode and a fresh launch, then Favourites shows all saved books and Detail opens from it.
12. Given rotation or return from Detail, then the query, results and scroll position remain, and no new request is sent.
13. Given process death, then the query is restored and searched again.

## Design

### Stack

| Concern | Choice | Version | Why |
|---|---|---|---|
| Build | AGP / Gradle | 9.2.1 / 9.4.1 | Skeleton versions; supported by Studio 2026.1 (installed) and 2026.2.3 (latest stable) [V] |
| Language | Kotlin / KSP | 2.3.21 / 2.3.9 | Same pair as AndroidStarter; built together with this whole set in the spike [V] |
| SDK | min 30, target 36, compile 36.1 | – | min from the assignment; rest from the skeleton |
| Compose | BOM 2026.02.01, Material 3 | – | Skeleton version |
| Views | AppCompat 1.7.1, RecyclerView 1.4.0, ViewBinding | – | AndroidX only |
| Navigation | navigation-fragment (Kotlin DSL, typed routes) | 2.9.8 | See ADR-1 |
| Networking | **Retrofit** + its kotlinx.serialization converter | 3.0.0 | The one networking library (OkHttp is its engine) |
| JSON | kotlinx.serialization | 1.9.0 | kotlinx is allowed |
| Images | **Coil** (`coil-compose`, `coil-network-okhttp`) | 3.4.0 | One library for both Compose and ImageView; 3.6+ needs compileSdk 37 [V] |
| DI | **Hilt** | 2.59.2 | See ADR-4 |
| Persistence | Room | 2.8.4 | See ADR-3 |
| Tests | JUnit 4, kotlinx-coroutines-test | 4.13.2 / 1.10.2 | Hand-written fakes; no MockK, Turbine or Robolectric |

`com.google.android.material` is deliberately not used: it is not AndroidX, so it could be read as a breach of R23. It is not pulled in transitively either [V]. Icons are vector drawables shared by both UI toolkits.

### Structure

```
com.netanel.bond
├── BookFinderApp.kt            @HiltAndroidApp
├── MainActivity.kt             hosts NavHostFragment, builds the graph
├── navigation/Routes.kt        SearchRoute, DetailRoute, FavouritesRoute (@Serializable)
├── data/
│   ├── Book.kt                 the one app model
│   ├── CoverUrl.kt             cover id + size → URL
│   ├── remote/                 OpenLibraryApi, SearchDto (+ mapping)
│   ├── local/                  AppDatabase, FavouriteDao, FavouriteEntity (+ mapping)
│   ├── BookRepository.kt       interface: search → SearchResult
│   ├── OpenLibraryBookRepository.kt  the implementation
│   ├── SearchResult.kt         SearchResult, SearchError
│   └── FavouritesRepository.kt observeAll, observeIsFavourite, setFavourite
├── logging/AppLogger.kt        only Logcat entry point, silent in release
├── di/                         NetworkModule (Retrofit), RepositoryModule (@Binds); a Room module joins in phase 3
└── ui/
    ├── theme/                  shared colours for Compose and XML
    ├── search/                 SearchFragment (ComposeView), SearchScreen, SearchViewModel, SearchModel (state, events)
    ├── detail/                 DetailFragment (ComposeView), DetailScreen, DetailViewModel
    └── favourites/             FavouritesFragment (XML), FavouritesAdapter, FavouritesViewModel
```

One Gradle module, no use cases. `BookRepository` is an interface (ADR-10); repository tests replace `OpenLibraryApi`, ViewModel tests replace `BookRepository`. `FavouritesRepository` stays a concrete class: `FavouriteDao` is already an interface.

### Component diagram

```mermaid
flowchart TD
  subgraph UI
    SF["SearchFragment<br/>Compose"] --> SVM[SearchViewModel]
    DF["DetailFragment<br/>Compose"] --> DVM[DetailViewModel]
    FF["FavouritesFragment<br/>XML + RecyclerView"] --> FVM[FavouritesViewModel]
  end
  subgraph Data
    BR[BookRepository] --> API["OpenLibraryApi<br/>Retrofit"]
    FR[FavouritesRepository] --> DAO["FavouriteDao<br/>Room"]
  end
  SVM --> BR
  DVM --> FR
  FVM --> FR
  API --> OL[(Open Library)]
  DAO --> DB[(SQLite)]
```

Navigation: Search (start) → Detail; Search → Favourites (heart icon in the top bar); Favourites → Detail; back returns.

### Search data flow

```mermaid
flowchart LR
  T[Typing] --> Q["query in SavedStateHandle"]
  Q --> N["trim, debounce 500 ms,<br/>distinctUntilChanged"]
  N -->|under 3 chars| I[Idle]
  N -->|3 or more| L[Loading]
  R[Retry] --> L
  L -->|flatMapLatest cancels the old call| B[BookRepository.search]
  B -->|books| S[Results]
  B -->|none| E[Empty]
  B -->|failure| X["Error: Network or Server"]
```

### Contracts

```kotlin
data class Book(val key: String, val title: String, val authors: List<String>, val year: Int?, val coverId: Long?)

sealed interface SearchResult {
    data class Success(val books: List<Book>) : SearchResult
    data class Failure(val error: SearchError) : SearchResult
}
enum class SearchError { Network, Server }   // Network = IOException; Server = HTTP status or unreadable body

data class SearchUiState(val query: String = "", val content: SearchContent = SearchContent.Idle)
sealed interface SearchContent {
    data object Idle; data object Loading
    data class Results(val books: List<Book>); data class Empty(val query: String); data class Error(val error: SearchError)
}
```

`OpenLibraryBookRepository` rethrows `CancellationException` first, then maps every other exception: `IOException` → Network, anything else → Server (logged as an error).

State ownership: query → `SavedStateHandle`; search content → `SearchViewModel`; favourites → Room (single source of truth, observed as `Flow`); Detail's book → navigation arguments.

### Screens

| Screen | Toolkit | Why | States |
|---|---|---|---|
| Search | Compose | Most state-driven screen: one state object maps to five visual states | Idle/hint, Loading, Results, Empty, Error + Retry |
| Detail | Compose | Small declarative layout with one observed toggle; scrolls at large font sizes | Cover/placeholder, missing author/year, toggle on/off |
| Favourites | XML | Simple uniform list: the classic RecyclerView + `ListAdapter`/`DiffUtil` case, and it shows real interop | List, empty |

### Decisions

**ADR-1: Fragment host with Navigation Component.** Options: (a) fragments, with Compose screens in `ComposeView`; (b) Compose NavHost with the XML screen embedded; (c) one activity per screen. Chose (a): Google's navigation guide recommends fragment-based navigation for a mix of Views and Compose [V], and all screens get the same lifecycle, back and ViewModel handling. Cost: a thin fragment per Compose screen. For a Compose-only app we would choose (b).

**ADR-2: Pass the whole book as typed navigation arguments.** Options: refetch by key, a shared ViewModel, or arguments. Chose arguments: search already returned every field Detail needs, it works offline, and it survives process death. Cost: `toRoute()` cannot run in plain JVM tests [V: `Bundle` not mocked], so Detail logic stays trivial and toggle behaviour is tested in the repository.

**ADR-3: Room rather than DataStore.** Observable list, per-item lookup by primary key and newest-first ordering are database operations. Cost: KSP and a few more files.

**ADR-4: Hilt rather than Koin or manual DI.** Compile-time checked graph, first-class ViewModel support, already familiar to the candidate. Manual DI would be enough for this size; Hilt mainly removes ViewModel factory code.

**ADR-5: Debounced Flow with `flatMapLatest`.** The pause is 500 ms for a searchable query and 0 for a short one. Gives cancellation and duplicate suppression in a few lines. The source is the query in `SavedStateHandle`, not the whole state, so new content never restarts the pause. `MIN_QUERY_LENGTH` is on `BookRepository`; the debounce time is in the ViewModel. Collected in `viewModelScope`, not `stateIn(WhileSubscribed)`: that would repeat the search after returning from a long stay on Detail.

**ADR-6: Offline covers are best effort.** Metadata is guaranteed by Room. Covers come from Coil's disk cache, which the system may evict. Storing image files would guarantee them but adds file lifecycle code. Listed under known issues.

**ADR-7: Fixed brand colours, no dynamic colour (candidate's request).** A purple-to-blue gradient sampled from the button on Bond's site, used on the top bar and the primary button. All colours live in `colors.xml` / `values-night`, so Compose and XML screens match.

**ADR-8: Screen events (candidate's decision, replaces "no event classes").** Each screen has a sealed `<Screen>UiEvent` in `<Screen>Model.kt`, next to its state, and the ViewModel exposes one `onEvent`. No `UiAction` flow until a screen has a real one-off effect. Phases 3–4 follow the same pattern. The rule (candidate confirmed, 2026-12-25): an action that changes state is an event to the ViewModel; navigation with no logic is a callback to the Fragment; private components take plain lambdas. If navigation ever depends on logic (a check or a save first), it moves to an event and a `UiAction`.

**ADR-9: One `AppLogger` object (user request).** `d`, `w` and `e` each check `BuildConfig.DEBUG`; messages are inline lambdas, so release builds contain neither the calls nor the text. No Timber (third-party) and no HTTP logging interceptor. Cost: `unitTests.isReturnDefaultValues = true`, because `android.util.Log` throws in local tests. Logged now: app start, activity created, search start/finish/failure. To add with their phases: search state changes and retry (2), favourite added/removed (3), favourites list loaded (4).

**ADR-10: `BookRepository` is an interface (candidate's decision, replaces the earlier "no repository interfaces").** Gain: the ViewModel depends on a contract, so its tests use a simple fake repository, and another source (cache, different API) can be bound in `RepositoryModule` without touching callers. Cost: one more file and a `@Binds`. Limited to this repository on purpose.

**ADR-11: Where strings live (candidate's request).** Configuration (API base URL, covers base URL, User-Agent) → `buildConfigField` in `app/build.gradle.kts`. User-facing text → `strings.xml`, from phase 2 on, shared by Compose and XML. Stays in code: the endpoint path and query fields, `@SerialName` keys (the API contract) and log messages (debug only, never translated).

### Risks

| Risk | Mitigation | Status |
|---|---|---|
| Library set incompatible with AGP 9 | Spike in a scratch copy: Hilt, Room, Navigation, Retrofit, Coil built together; both JSON files parsed | Build closed [V]; runtime not yet exercised |
| Edge-to-edge insets on the XML screen (target 36) | Apply window insets explicitly; check on emulator | Open |
| Compose scroll state lost when the fragment view is recreated | Check return-from-Detail and rotation early, in phase 2 | Open |
| Rate limiting (429) or API slowness during review | Debounce, cancellation, Retry | Open |
| Only an API 37 emulator is installed; min SDK 30 untested | Needs an API 30 image (download, ask first) or stays documented | Open |
| Scope exceeds 3–4 hours | Fixed non-goals above | Ongoing |

## UI spec: Search (phase 2)

Goal: find a book by typing. Entry: app launch. Exit: tap a book (wired in phase 3). Primary action: typing. The favourites icon is added in phase 4, when its screen exists.
Assumption: English UI (the assignment is in English). Compact phones are the target; wider windows stretch the same single column.

```
+------------------------------+
| Book Finder                  |  TopAppBar (small)
+------------------------------+
| (search) harry pot       (x) |  OutlinedTextField, stays put
+------------------------------+
| [cover] Title, up to 2 lines |  LazyColumn row
|         First author         |
|         1997                 |
|------------------------------|
```

| State | Content under the field | Component |
|---|---|---|
| Idle, blank | "Search for a book by title or author" | centred `Text` |
| Idle, 1-2 chars | "Type at least 3 characters" | centred `Text` |
| Loading | spinner | `CircularProgressIndicator` |
| Results | list, scrolls to top for a new query | `LazyColumn`, `ListItem`, Coil `AsyncImage` |
| Empty | "No books found for “<query>”" | centred `Text` |
| Error, network | "No connection. Check your internet and try again." + "Retry" | `Text` + `Button` |
| Error, server | "The server had a problem. Try again." + "Retry" | `Text` + `Button` |

- Row: cover 56x80 dp, neutral book placeholder when missing or failed; missing author → "Unknown author"; missing year → line omitted.
- Keyboard: `ImeAction.Search` hides it; scrolling the list hides it too. Clear button appears when the field is not empty.
- Insets: `Scaffold` handles system bars; `imePadding` keeps centred messages above the keyboard.
- Tokens: `MaterialTheme` colour roles and type (`titleMedium`, `bodyMedium`), 4/8/16 dp spacing. Brand gradient (ADR-7) on the top bar and Retry button; light/dark roles in `colors.xml`.
- Accessibility: field has a label; clear button "Clear search"; cover is decorative; row merges into one TalkBack item; state messages are a polite live region; targets at least 48 dp; text scales and states scroll.
- RTL: start/end only; icons used here are not directional.
- Strings in `strings.xml`. Previews: each state, plus dark and font scale 2.0.
- Not in this phase: favourites icon, detail navigation, pull-to-refresh.

## Implementation phases

Every phase ends with: focused tests + `assembleDebug`, matrix and verification log updated, short report, approval gate.

- [x] **1. Foundation + data** (R01–R04, R19, R20, R23)
  - Scope: version catalog and plugins, Hilt application, INTERNET permission, `Book`, `CoverUrl`, API, DTO mapping, `BookRepository`, Retrofit provider. Remove template tests and `Greeting`.
  - Not included: any real screen.
  - Exit: `OpenLibraryBookRepositoryTest` passes; debug APK builds; dependency list audited against R23.
- [x] **2. Search** (R05–R10, R16–R18, E01)
  - Scope: `SearchViewModel` and state, Compose screen, fragment host and navigation, shared theme.
  - Exit: `SearchViewModelTest` passes with `--offline`; emulator: results, empty, airplane mode, Retry, rotation.
- [x] **3. Detail + favourite toggle** (R11, R12, R14)
  - Scope: Room, `FavouritesRepository`, Compose detail screen, navigation from Search.
  - Exit: `FavouritesRepositoryTest` passes; emulator: toggle survives force-stop; query and scroll position kept on return.
- [x] **4. Favourites** (R13, R15, R21)
  - Scope: XML layouts, RecyclerView adapter, empty state, window insets, navigation to Detail.
  - Exit: emulator: airplane mode + fresh launch shows the list and opens Detail; removal updates the list.
- [x] **5. Hardening + docs** (R22, R24–R26, R31–R33, E02)
  - Scope: dark theme, RTL, 200% font, accessibility labels, app name; `README.md`, `AI_USAGE.md`.
  - Exit: lint and full test run; candidate confirms every `AI_USAGE.md` entry.
- [x] **6. Verify + review**: all acceptance criteria mapped to evidence; `dev-agent:code-reviewer` (read-only diff review), then `dev-agent:e2e-tester`. Critical and Major findings fixed and re-checked.
- [ ] **7. Packaging** (R27–R30, R34): clean ZIP, listing check, extract to an empty directory, build and test there; code walkthrough with the candidate. No external submission without approval.

Orchestration: implementation runs in the main session because the slices are small and sequential. Subagents are used where independence adds value: code review and end-to-end testing.

### Test plan (local JVM, no network)

`SearchViewModelTest`: starts Idle · under 3 chars makes no call · rapid typing makes one call · Loading then Results · Empty · network error · HTTP 500 · malformed response · Retry succeeds · Retry can fail again · a new query cancels the slow old one · trailing space does not search again · clearing returns to Idle.
`OpenLibraryBookRepositoryTest`: missing fields · doc without key/title dropped · duplicate keys · invalid cover id · fixture decodes with unknown fields · body without `docs` is an error, not "no results" · unexpected exception → Server · cancellation is not swallowed.
`FavouritesRepositoryTest`: add, remove, repeated add is idempotent, all fields round-trip.

### Submission contents

Include: `app/` (sources only), `gradle/`, `gradlew`, `gradlew.bat`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `.gitignore`, `README.md`, `AI_USAGE.md`.
Exclude: `build/`, `.gradle/`, `.kotlin/`, `.idea/`, `local.properties`, `.DS_Store`, `.git/`, `CLAUDE.md`, `docs/`.

## AI usage log (raw material for `AI_USAGE.md`; true events only)

1. AI first looked up the newest version of each library. Coil 3.7.0 turned out to need compileSdk 37, so the choice was changed to 3.4.0 after checking the AAR metadata.
2. An AI-written compatibility spike assumed `SavedStateHandle.toRoute()` works in local unit tests. It failed (`Bundle` not mocked), which shaped ADR-2 and the test plan.
3. AI proposed concrete repositories without interfaces. The candidate added a `BookRepository` interface, so ViewModel tests can use a fake and the data source can be replaced.
4. AI wrote three separate `catch` blocks. The candidate restructured them into one `catch (e: Exception)` with a `when` and a fallback for unexpected errors. A unit test then showed that this also caught coroutine cancellation, so an explicit rethrow was added before it.
5. AI proposed a plain Material purple scheme. The candidate replaced it with a purple-to-blue gradient taken from Bond's own button, so the app matches the company's look.
6. AI passed one lambda per action to the screen and had no event types. The candidate asked for events, now `SearchUiEvent` with a single `onEvent`.
7. AI defined the minimum query length in the ViewModel. The candidate pointed out it belongs lower; it moved to `BookRepository`, since the server enforces it.
8. The candidate questioned two `distinctUntilChanged` calls in one chain. The source was changed from the whole UI state to the query alone, leaving one call, and the undo case got the test it was missing.
9. AI mapped `Book` to `DetailRoute` with a member and a `companion` factory, unlike the entity mapping. The candidate asked for extension functions.
10. AI showed only a static placeholder while the large cover downloaded. The candidate said it looked wrong on the device, and a spinner was added.

11. AI's XML list rows set no text alignment; in an RTL locale title and author aligned left and the year right. Found on the emulator in phase 5.

The candidate should add at least one correction of their own made during implementation or review.

## Verification log

| Date | Check | Result |
|---|---|---|
| 2026-12-24 | Unmodified skeleton (scratch copy): `assembleDebug` + `testDebugUnitTest` | Passed |
| 2026-12-24 | Dependency spike (scratch copy): debug APK | Built |
| 2026-12-24 | Spike tests | 3 passed, 1 failed (`toRoute` on JVM; finding, not a regression) |
| 2026-12-24 | Live API and cover probes | See API findings |
| 2026-12-24 | Phase 1: `testDebugUnitTest` | 12 passed, 0 failed |
| 2026-12-24 | Phase 1: `assembleDebug`, `lintDebug` | Passed; 0 lint errors, 23 warnings (15 newer versions or SDK available, 7 unused template colours, 1 redundant label) |
| 2026-12-24 | Phase 1: live search through the real Retrofit setup (scratch copy, not in the test suite) | 50 books; accents and special characters work; 2-char query → Server error; no matches → empty list |
| 2026-12-24 | Phase 1: app launch on the API 37 emulator | Process running, no crash; blank screen as planned |
| 2026-12-24 | Phase 1: release dependency groups | AndroidX, Kotlin/kotlinx, Hilt, Retrofit and their own transitive dependencies only |
| 2026-12-24 | `AppLogger`: unit tests, debug build, lint | 12 passed; 0 lint errors |
| 2026-12-24 | `AppLogger`: `Log` calls in compiled classes | Debug: present; release: none |
| 2026-12-24 | `AppLogger`: Logcat on the emulator | App start and activity lines shown; search lines not yet seen on a device (no search screen) |
| 2026-12-24 | `catch (e: Exception)` without a cancellation rethrow (scratch copy) | Cancellation test failed: `Failure(Server)` instead of no result |
| 2026-12-24 | Repository interface + logs + rethrow: unit tests, debug build, lint | 13 passed; 0 lint errors |
| 2026-12-24 | Config moved to `BuildConfig`: unit tests, debug build, lint, launch | 13 passed; 0 lint errors; app starts |
| 2026-12-24 | Phase 2: unit tests, debug build, lint | 25 passed (12 of them `SearchViewModelTest`); 0 lint errors |
| 2026-12-24 | Phase 2, API 37 emulator: hint, short query, results, empty, offline, Retry offline and online, clear, dark mode | Passed |
| 2026-12-24 | Phase 2: rotation with a scrolled list | Results and position kept, no new request |
| 2026-12-24 | Phase 2: process death (another app on top, `am kill`, Back) | Query restored and searched again |

Not yet checked for Search: TalkBack, RTL, 200% font (phase 5). Relaunching with `am start` after `am kill` did not restore state; returning with Back did.
| 2026-12-25 | Events, min length move, single `distinctUntilChanged`: unit tests, debug build, lint | 26 passed; 0 lint errors |
| 2026-12-25 | Same change on the API 37 emulator: short query hint, search, results | Passed |
| 2026-12-25 | Phase 3: unit tests, debug build, lint | 30 passed (4 of them `FavouritesRepositoryTest`); 0 lint errors |
| 2026-12-25 | Phase 3, API 37 emulator: open Detail, three authors, book without a year, add favourite, force-stop, relaunch, remove | Passed |
| 2026-12-25 | Phase 3: Back from Detail; rotation and dark mode on Detail | Query and scroll position kept, no new request; passed |
| 2026-12-25 | Route mapping as extensions, cover spinner: unit tests, debug build, lint | Passed |
| 2026-12-25 | Detail on the emulator with a slowed network and empty cache; a book without a cover | Spinner, then cover; placeholder shown |

Not yet checked for Detail: scrolling in landscape, offline, TalkBack, RTL, 200% font, process death. The DAO's SQL has no runtime test (the repository test uses a fake DAO); it was exercised on the emulator for insert, exists and delete, `observeAll` not until phase 4.

| 2026-12-25 | Phase 4: unit tests, debug build, lint, release dependency list | 30 passed; 0 lint errors; only AndroidX, kotlinx, Hilt, Retrofit, Coil and their transitive dependencies |
| 2026-12-25 | Phase 4, API 37 emulator: empty state, three favourites, airplane mode + fresh launch, offline Detail, removal, rotation, dark mode, 200% font | Passed |

Not checked for Favourites: scroll position after returning from Detail (the list never exceeded the screen), TalkBack, RTL, process death. Seen once and not reproduced in 10 further tries: system Back did not leave the Favourites screen on its first visit.

| 2026-12-25 | Phase 5: unit tests, debug build, lint | 30 passed; 0 lint errors |
| 2026-12-25 | Phase 5, API 37 emulator, Hebrew locale + 200% font: Search results, Detail (portrait and landscape scroll), Favourites | RTL alignment bug found in XML rows, fixed and re-checked; rest passed |
| 2026-12-25 | Phase 5: accessibility tree dump of Search, Detail, Favourites | Icon buttons labelled, toggle checkable, 48 dp targets; TalkBack itself not run |

Phase 5 also: app label `Book Finder`; loading spinner named and announced (not observed on the device); template backup XML files and a redundant activity label removed. Dark theme was checked in phases 2–4.

| 2026-12-25 | Phase 6: clean build, unit tests, debug + release, lint, direct release dependencies | 30 passed; 0 lint errors, 5 warnings; only allowed libraries |
| 2026-12-25 | Phase 6 e2e, API 37 emulator, AC1–AC13 | All pass. AC7: offline and timeout seen on the device; non-2xx and malformed JSON covered by unit tests only |
| 2026-12-25 | Phase 6 e2e: Favourites scroll position, process death on Detail and Favourites, offline Detail | Passed |
| 2026-12-25 | Phase 6 e2e: system Back on first Favourites visit | Not reproduced in 14 fresh launches |

| 2026-12-25 | Phase 6 fixes: unit tests, lint, release build, install | 37 passed; 0 lint errors, 5 warnings |
| 2026-12-25 | Phase 6 fixes: Favourites in landscape on the emulator | No regression; no side cutout there, so the inset change is not exercised. M2 and M4 checked by code and tests, not re-observed on the device |
| 2026-12-25 | Phase 7: requirements re-checked against the brief and the sources; clean build, unit tests, debug + release, lint (`--offline --no-build-cache`) | 37 passed; 0 lint errors, 5 warnings |
| 2026-12-25 | Phase 7: ZIP listing and content scan | Wrapper included; no `build/`, `.gradle/`, `.kotlin/`, `.idea/`, `local.properties`, `docs/`, `CLAUDE.md`; no local paths or e-mail found |
| 2026-12-25 | Phase 7: extract to an empty directory, `testDebugUnitTest assembleDebug` | 37 passed; debug APK built. Used the machine's Gradle dependency cache, so a first-time download was not exercised |

Phase 7 also added the missing README note that `./gradlew` needs a JDK (a phase 6 follow-up). The ZIP is built from the working tree without `CLAUDE.md` and `docs/`; rebuild it after any further change.

Phase 1 also removed the template instrumented test and its Espresso/androidx.test dependencies: the plan has no instrumented tests.

Not verified: behaviour on API 30 or a physical device; a first Gradle sync with an empty dependency cache. Opening in Android Studio is the candidate's report (R30).

## Open questions

1. Are best-effort offline covers acceptable (ADR-6)? Default: yes.

## Review findings

Phase 6 code review (read-only) and e2e: no Critical or Major.

| ID | Severity | Finding | Status |
|---|---|---|---|
| M1 | Minor | Unused imports in `OpenLibraryBookRepository` | Fixed (by the candidate) |
| M2 | Minor | General hint flashes during the typing pause for 3+ characters | Fixed |
| M3 | Minor | Heart button does not clear focus (possible cause of the Back issue, unproven) | Accepted: not reproduced, dropped by the candidate |
| M4 | Minor | Timeout is reported as "No connection" (also seen on the device) | Fixed |
| M5 | Minor | Favourite toggle: changing label plus checked state is confusing for screen readers | Not selected |
| N1–N7 | Nit | Composable/route name clash; merged error branches; unused colour; unused parameter and template keep rules; XML top bar in landscape; `onEach`+`collect`; inaccurate test comment | Fixed |

Test gaps closed: `OpenLibraryApiTest` (request wiring, decoding, error mapping) and a trimmed-query test. README: mention that `./gradlew` needs a JDK.

### To revisit in the full review (phase 6)

- **Navigation: callbacks or events + actions (ADR-8).** Kept as callbacks by the candidate on 2026-12-25, to avoid over-engineering. The other option gives one pattern on every screen (`onEvent` and a `UiAction` over a `Channel`) and testable navigation, at the cost of more types and a collector per Fragment. Also worth rehearsing as a live change for the interview.
