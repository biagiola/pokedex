# Pokédex: Roadmap (Next Steps)

> The step-by-step plan from an empty folder to a project that fully meets `README.md`.
> Read with: `README.md` (the graded spec, which always wins) and `POKEDEX_CONTEXT.md` (decisions and rules).
> Last updated: 2026-12-21.

---

## How to use this file

- The work is split into **sessions**. Do **one session at a time**, in order: each one builds on the previous.
- Every session follows the same loop (see the working rules in `POKEDEX_CONTEXT.md` §2):
  1. The agent presents the plan for the session (files to create or change) → **the user approves**.
  2. The agent implements it file by file, explaining each file and any new concept (with a Java/Spring analogy).
  3. Close the session: run it on the emulator, do the manual tests listed in **Done when**, and tick the checkboxes here. **The user commits**: agents never run git commands (`POKEDEX_CONTEXT.md` §2, rule 6).
- **Status legend:** ⬜ not started · 🟨 in progress · ✅ done
- When a session finishes, update its status here and the "Status" line in `POKEDEX_CONTEXT.md` §7.

---

## Overview

| # | Session | README § | Main new topics | Status |
|---|---|---|---|---|
| 0 | Project setup and housekeeping | — | Android Studio wizard, Gradle version catalog | ✅ |
| 1 | Login → Home (architecture foundation) | 3.1, 9–13, 17, 18 | ViewModel, StateFlow, coroutines, Hilt, Navigation Compose | ✅ |
| 2 | Home shell with Bottom Navigation | 4, 11 | `Scaffold`, `NavigationBar`, nested navigation | ✅ |
| 3 | Pokémon list from PokéAPI | 5, 14, 15, 18 | Retrofit, DTOs + mappers, Coil, `LazyColumn` | 🟨 |
| 4 | Pokémon detail | 6, 11.1 | Route arguments, `SavedStateHandle` | ⬜ |
| 5 | Favorites persistence (Room) | 7, 16 | Room, `Flow` | ⬜ |
| 6 | Favorites tab and sync across screens | 6, 7, 19 | Combining flows, single source of truth | ⬜ |
| 7 | Final README compliance and polish | 20 | Audit, tests (optional), the project's own README | ⬜ |

Final flow to reach (README §19): **Login → Home → (Pokémon | Favoritos) → Detail → Favorite (Room)**.

---

## Session 0: Project setup and housekeeping ✅

**Goal:** an empty Compose project that builds and runs, with the spec living inside it.

**Tasks**
- [x] Create the project in Android Studio: the **Empty Activity** template (Compose), name `Pokedex`, package `com.example.pokedex`, Kotlin DSL, at `~/AndroidStudioProjects/Pokedex`. *(Generated with minSdk 26, AGP 9.5.3, Kotlin 2.2.10, compile/target SDK 37.)*
- [x] Run the template on the emulator once ("Hello Android!"), to confirm the toolchain works.
- [x] Copy the spec and docs into the project root: `README.md` (the spec), `POKEDEX_CONTEXT.md`, `ROADMAP.md`.
- [x] ~~Restore this repo's original README in `udemy-transcript-downloader`~~. *N/A here: the docs were drafted in another chat/repo; the user handles that repo.*
- [x] `git init` the Pokedex project and make the first commit (the template + docs). *(Remote: `https://github.com/biagiola/pokedex`. From now on the user does all git work.)*
- [x] Move the template's `ui/theme` into `presentation/theme` (update the package names). *(Done in Session 1.)*

**Done when:** the app launches on the emulator, the docs are in the project, and the first commit exists.

---

## Session 1: Login → Home (architecture foundation) ✅

**Goal:** a working login built the README way. This session sets up the patterns that every later screen copies. The full file list is in `POKEDEX_CONTEXT.md` §7.

**Study first (short):** ViewModel and `StateFlow`; `suspend` + `viewModelScope`; Hilt basics (`@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, `@Inject`, `@Module/@Binds`); Navigation Compose (`NavHost`, `composable()`, `popUpTo`).

**Tasks**
- [x] Add the dependencies: Navigation Compose, Hilt + KSP, `hilt-lifecycle-viewmodel-compose` (the current home of `hiltViewModel()`), the lifecycle ViewModel/runtime Compose libraries.
- [x] `PokedexApp` (`@HiltAndroidApp`) + the manifest `android:name`.
- [x] Domain: `User`, `LoginResult`, `AuthRepository` (suspend), `LoginUseCase` (validation).
- [x] Data: `FakeAuthRepository` (`admin` / `123456`). DI: `AuthModule` (`@Binds`).
- [x] Presentation: `LoginState`, `LoginIntent`, `LoginViewModel`, stateless `LoginScreen(state, onIntent)`.
- [x] Navigation: the `PokemonRoutes` sealed class (`Login`, `Home`), `PokedexNavGraph`, `MainActivity` hosting it.
- [x] `HomeScreen(username)` placeholder: "Welcome, <username>". *(Replaced in Session 2.)*
- [x] Strings in `strings.xml`.

**Done when (manual tests)**
- [x] Empty username → an error under the username field; same for the password.
- [x] Wrong credentials → an "invalid credentials" error.
- [x] `admin` / `123456` → Home shows "Welcome, admin".
- [x] Back on Home → the app closes (no return to Login).
- [ ] Rotating the screen on Login keeps the typed text (the ViewModel survives). *(Not tested yet: the user checks it.)*
- [x] The button is disabled / shows a spinner while logging in.

**README checklist items started:** State + Intent, ViewModel, use cases, repository, Hilt, Navigation Compose, loading/error.

---

## Session 2: Home shell with Bottom Navigation ✅

**Goal:** Home becomes the README's main screen, with a bottom bar and the two tabs **Pokémon** and **Favoritos** (README §4).

**Study first:** `Scaffold`, `NavigationBar` / `NavigationBarItem`, nested `NavHost` (or a nested graph), `currentBackStackEntryAsState()`.

**Tasks**
- [x] Extend `PokemonRoutes` with the tab routes (`PokemonList`, `Favorites`).
- [x] `HomeScreen`: `Scaffold` + `TopAppBar` + `NavigationBar` + an inner `NavHost` for the tabs (`HomeNavGraph`); tabs described by the `BottomNavItem` enum.
- [x] Placeholder screens for `PokemonListScreen` and `FavoritesScreen`.
- [x] Tab state survives switching (`saveState` / `restoreState`, `launchSingleTop`).
- [x] Decide whether to keep the "Welcome" text: **dropped**, along with the `home/{username}` argument. Home is now the plain `home` route; the top bar shows the current tab's title. Tab labels are the README's "Pokémon" / "Favoritos".

**Done when**
- [x] Both tabs are reachable and the selected tab is highlighted.
- [x] Back from a tab behaves sensibly (goes to the first tab, then exits).

---

## Session 3: Pokémon list from PokéAPI 🟨 *(implemented and building; emulator tests pending)*

**Goal:** the Pokémon tab shows a real list from the API, with image, name and id, plus loading and error states (README §5, §15, §18).

**Study first:** Retrofit + a converter (kotlinx.serialization or Moshi/Gson), the `INTERNET` permission, DTO vs domain model, mappers, Coil `AsyncImage`, `LazyColumn`.

**Tasks**
- [x] Data/remote: `PokemonApi` (`GET pokemon?offset&limit`), DTOs (`PokemonListResponseDto`, `PokemonResultDto`). JSON via kotlinx.serialization.
- [x] Mapper: DTO → domain `Pokemon(id, name, imageUrl)`. The id comes from the result `url`; the image is the official-artwork sprite URL built from the id. *(Ids are not consecutive: after 1025 they jump to 10001+.)*
- [x] Domain: `Pokemon` model, a `PokemonRepository` interface (`getPokemons(offset, limit): Result<List<Pokemon>>`; the other §14 methods come in Sessions 4–5), `GetPokemonsUseCase` (page size 20).
- [x] Data: `PokemonRepositoryImpl` (remote only for now).
- [x] DI: `NetworkModule` (Json, OkHttp + logging in debug, Retrofit, `PokemonApi`), `RepositoryModule` (`@Binds`).
- [x] Presentation: `PokemonState(pokemons, isLoading, isLoadingMore, error, endReached)`, `PokemonIntent` (`LoadNextPage`, `Retry`), `PokemonViewModel`, stateless `PokemonListScreen` + `PokemonListItem`. *(Decided: no `OnPokemonSelected` / `ToggleFavorite` stubs; they arrive in Sessions 4 and 6, so there are no dead buttons.)*
- [x] Loading spinner, error message + Retry button (full screen for the first page, a row at the end of the list for later pages).
- [x] *(Improvement)* pagination / load more on scroll (next page requested 5 items before the end).

**Done when**
- [ ] The list shows images, names and ids.
- [ ] Airplane mode → an error with Retry; Retry after reconnecting loads the list.
- [x] The ViewModel never touches Retrofit (it goes through the use case → repository).

---

## Session 4: Pokémon detail ⬜

**Goal:** tapping a Pokémon opens the detail screen, with image, name, ID, types, height, weight, stats and abilities (README §6).

**Study first:** route arguments (`pokemon/{pokemonId}`, `navArgument`), `SavedStateHandle` in a `@HiltViewModel`.

**Tasks**
- [ ] `PokemonRoutes.PokemonDetail` + `createRoute(id)` (README §11.1).
- [ ] API: `GET pokemon/{id}` → `PokemonResponse` DTO (types, height, weight, stats, abilities, sprites).
- [ ] Mapper → a domain `PokemonDetail` model (convert height: decimetres → m; weight: hectograms → kg).
- [ ] `GetPokemonDetailUseCase`; repository method `getPokemonDetail(id)`.
- [ ] `PokemonDetailState`, `PokemonDetailIntent`, `PokemonDetailViewModel` (reads the id from `SavedStateHandle`), stateless `PokemonDetailScreen`.
- [ ] Navigation from the list → detail, and back.
- [ ] Favorite button present but stubbed (wired in Session 5).

**Done when**
- [ ] Every required field is shown and readable; loading and error states work.
- [ ] Back returns to the list in the same scroll position.

---

## Session 5: Favorites persistence (Room) ⬜

**Goal:** favorites are stored in Room and survive an app restart (README §7, §16).

**Study first:** Room (`@Entity`, `@Dao`, `@Database`), KSP for Room, `Flow` from the DAO, `suspend` DAO functions.

**Tasks**
- [ ] Data/local: `PokemonEntity(id, name, imageUrl)`, `PokemonDao` (README §16: `getFavorites`, `insert`, `delete`, `isFavorite`), `PokedexDatabase`.
- [ ] Mappers: entity ↔ domain.
- [ ] Repository: `getFavorites(): Flow`, `addFavorite`, `removeFavorite`, `isFavorite(id): Flow<Boolean>`.
- [ ] Use cases: `GetFavoritePokemonsUseCase`, `AddPokemonToFavoriteUseCase`, `RemovePokemonFromFavoriteUseCase`, `IsPokemonFavoriteUseCase`.
- [ ] DI: `DatabaseModule` (database + DAO).
- [ ] Wire the favorite toggle in **detail** (an `IsPokemonFavorite` flow drives the icon).

**Done when**
- [ ] Marking a favorite in detail, then killing and reopening the app → it's still a favorite.
- [ ] The ViewModels never touch Room directly.

---

## Session 6: Favorites tab and sync across screens ⬜

**Goal:** the Favoritos tab lists the favorites, and the favorite state is **in sync** across the list, detail and favorites screens (README §6, §7, §19).

**Study first:** `combine()` on flows, `stateIn`, Room as the single source of truth.

**Tasks**
- [ ] `FavoritesState`, `FavoritesIntent`, `FavoritesViewModel`, stateless `FavoritesScreen` (list, empty state, remove, open detail).
- [ ] Navigation favorites → detail (the same detail route).
- [ ] The Pokémon list: `combine` the API list with the favorites flow, so each item shows its favorite state and toggles it.
- [ ] Remove the stubs from Sessions 3 and 4.

**Done when (README §19 user flow, all 8 points)**
- [ ] 1 Log in · 2 See the list · 3 Open the detail · 4 Add a favorite · 5 Remove a favorite · 6 See the favorites tab · 7 Open the detail from favorites · 8 Favorites persist after restarting.
- [ ] Toggling in any screen updates the other two immediately.

---

## Session 7: Final README compliance and polish ⬜

**Goal:** check the whole project against the README before it's graded.

**Tasks**
- [ ] Go through the **README §20 checklist** in `POKEDEX_CONTEXT.md` §3 and tick every item, with a file reference for each.
- [ ] Search for violations: business logic in Composables, `remember { mutableStateOf }` used for screen state, ViewModels importing Retrofit or Room, manual `Retrofit.Builder()` / `Room.databaseBuilder()` outside `di/`, hard-coded route strings outside `PokemonRoutes`.
- [ ] Check that the models are separate: DTO ≠ Entity ≠ domain model everywhere.
- [ ] Consistent loading, error and empty states on every screen.
- [ ] *(Improvement)* unit tests for the use cases and `LoginViewModel` (fake repositories).
- [ ] *(Improvement)* logout, a search/filter, pagination, a dark theme.
- [ ] Write a short "how to run + architecture" section in the project (in a separate file, or appended without changing the spec).
- [ ] A final clean build and a manual run through the README §19 flow (the user makes the final commit).

**Done when:** every §20 item is ticked and the §19 flow works end to end.
