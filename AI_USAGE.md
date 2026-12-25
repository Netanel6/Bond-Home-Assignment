# AI usage

## Where AI helped

I used Claude Code for planning, probing the Open Library API, writing most of the code and unit tests, checking the app on an emulator, and drafting the documentation. I made the design decisions and reviewed the work phase by phase.

## Where it was wrong or I changed its output

- **Cancellation swallowed.** I restructured three `catch` blocks into one `catch (e: Exception)`. A test the AI wrote then showed it also caught coroutine cancellation, so an explicit rethrow was added.
- **Library version.** The AI first picked the newest Coil, which needs `compileSdk 37`. It was changed to 3.4.0.
- **No repository interface.** The AI proposed concrete classes only. I added the `BookRepository` interface so ViewModel tests use a fake and the data source can be replaced.
- **Screen events.** The AI passed one lambda per action. I asked for event types with a single `onEvent`, so each screen's actions are listed in one place.
- **Duplicate `distinctUntilChanged`.** The search chain had two calls. I questioned why, and the source was changed from the whole UI state to the query alone. That left one call, and a missing test for the undo case was added.
- **Missing loading state for the large cover.** The AI showed a static placeholder while it downloaded. On the device it looked broken, so I had a spinner added.
- **Right-to-left alignment.** In the XML rows the AI did not set text alignment, so in an RTL locale the title and author went to one side and the year to the other. An emulator check found it.
