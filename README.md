# Book Finder

An Android app that searches [Open Library](https://openlibrary.org) as you type and keeps a list of favourite books that works offline.

## How to run

Requirements: a recent stable Android Studio, Android SDK 36.1, and a device or emulator with Android 11 (API 30) or newer. No API key is needed.

1. Unzip the project and open its root folder in Android Studio.
2. Let Gradle sync. The first sync needs a network connection to download dependencies (and JDK 21 for the Gradle daemon, if it is not installed).
3. Run the `app` configuration.

From the command line you also need a JDK (17 or newer) on the `PATH` or in `JAVA_HOME`; the one bundled with Android Studio works. With `ANDROID_HOME` set (or `sdk.dir` in `local.properties`):

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The unit tests run on the JVM. They need no device and make no network calls.

## Compose or XML

| Screen | Toolkit | Why |
|---|---|---|
| Search | Compose | The most state-driven screen: one state object maps to hint, loading, results, empty and error |
| Detail | Compose | A small declarative layout with one observed toggle, scrollable for long titles and large fonts |
| Favourites | XML, `RecyclerView` | A uniform list is the classic `ListAdapter` + `DiffUtil` case, and it shows the two toolkits working together |

Every screen is a Fragment, and the Compose screens live in a `ComposeView`. That gives all three the same navigation, lifecycle and ViewModel handling. In a Compose-only app I would use Compose Navigation and drop the Fragments.

Colours are defined once in `colors.xml` (with a dark variant), so both toolkits look the same.

## Architecture

One module, MVVM with one-way data flow.

```
ui/{search,detail,favourites}  Fragment, screen, ViewModel, state and events
data/                          Book, BookRepository (interface), FavouritesRepository
data/remote/                   Retrofit API and DTO mapping
data/local/                    Room database
di/                            Hilt modules
```

- **State:** each ViewModel exposes one `StateFlow`. Actions that change state are events (`onEvent`); plain navigation is a callback to the Fragment.
- **Search:** the query is kept in `SavedStateHandle`, trimmed, debounced by 500 ms and passed through `flatMapLatest`, so an old response can never replace a newer one. Queries under 3 characters are not sent, because the server rejects them.
- **Errors:** the repository returns `Success` or `Failure(Network | Server)`. Coroutine cancellation is rethrown, and raw exception text never reaches the UI.
- **Favourites:** Room is the single source of truth. The whole book is stored, so the list and the detail screen work offline.
- **Detail:** the book is passed as typed navigation arguments, so no second request is made and it survives process death.
- **No use cases:** with this little logic they would only forward calls. `BookRepository` is an interface so that ViewModel tests can use a fake.

Libraries: AndroidX/Jetpack, kotlinx, Retrofit (networking), Coil (images) and Hilt (dependency injection).

## With more time

- Pagination.
- UI tests for the three screens and an instrumented test for the Room queries.
- Save favourite covers to app storage, so they are guaranteed offline.
- Navigation as ViewModel actions, for one pattern on every screen and testable navigation.
- Translations (all user-facing text is already in `strings.xml`).
- Enable R8 for release builds.

## Known issues and limits

- Only the first 50 results are shown.
- Offline covers are best effort: they come from the image cache, which the system may clear. Book details are always available.
- A saved favourite is a snapshot and is not refreshed if Open Library changes it.
- Open Library can take several seconds to answer and limits the request rate.
- The Room queries have no automated test; they were checked by hand.
- Tested on an API 37 emulator only, not on API 30 or a physical device.
- Screen-reader support (labels and announcements) has not been tried with TalkBack itself.
- Once during testing, the system Back gesture did not leave the Favourites screen; I could not reproduce it.
