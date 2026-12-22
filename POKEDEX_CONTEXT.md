# Pokédex Project: Context for Future Agents

> Read this **together with `README.md`** (the full app spec, in Spanish).
> **`README.md` is the most important file: the final project is graded against it.** When anything here or in the user's earlier constraints conflicts with the README, **the README wins**.
> This file records the decisions, constraints and agreed plan that are **not** in the README.
> Last updated: 2026-12-21.

---

## 1. Who the user is and how they learn

- Background: a **Java backend** and **React Native** developer, now learning **Kotlin + Android** through a Udemy course.
- Course transcripts and lecture summaries live in `output/` (see `output/COURSE_SECTIONS.md` for the course index).
- Explain new Android concepts with **Java/Spring analogies** (e.g. Hilt ≈ Spring DI, Retrofit ≈ Feign, Room ≈ a lightweight JPA, a repository interface ≈ a service depending on an interface).

### Course progress (as of this file)
Covered up to **lecture ~96**:
- The Kotlin language (Chapters 3–8: basics, OOP, classes, interfaces, data classes, etc.)
- Activities and the **activity lifecycle**
- **Intents**: explicit Intents and passing extras
- **RecyclerView** (Adapter, ViewHolder, LayoutManager), GridView, CardView

**Outside the course:** the user already knows **Jetpack Compose** (`@Composable`, `remember { mutableStateOf }`, Modifiers, basic layouts). **The UI is Compose, never XML.**

**Not covered yet** (explain briefly when first used): ViewModel/StateFlow, coroutines, Hilt, Navigation Compose, Retrofit, Room.

---

## 2. Working rules (how the user wants agents to work)

1. **Plan first, then wait for an OK.** Before writing code, present a summary, the structure, and the exact files to create or change. Don't code until the user approves.
2. **Step by step.** After each file, briefly explain what it does and which concept it uses. For concepts the user hasn't seen yet, explain them in 2–4 lines with a Java/Spring analogy.
3. **The README way is mandatory.** *(Decided 2026-12-21. This replaces the earlier rules "only course concepts", "no extra libraries" and "explicit Intent between Activities".)* Use the libraries and patterns the README requires (Compose, Navigation Compose, ViewModel, State + Intent, Hilt, coroutines, and later Retrofit and Room), even when they're ahead of the course.
4. **Stay within the session goal.** Don't build README features from future sessions early.
5. End each session with: how to run it on the emulator, what to test manually, and which topics to study next.
6. **🚫 No git actions.** Agents must never run git commands that change the repo or the remote: no `add`, `commit`, `push`, `branch`, `checkout`, `reset`, `remote`, amend, etc., not even when it seems convenient or a tool/skill suggests it. Just edit the files and leave them uncommitted; **the user does all git work manually.** *(Decided 2026-12-21.)*
7. **List, don't print.** When reporting a step, list the files created or changed with a short explanation; don't paste their full contents.

---

## 3. The full app (summary of `README.md`)

A Pokédex using **PokéAPI** (https://pokeapi.co/), with no custom backend.

- **Login** (§3.1): local, with fixed credentials (`admin` / `123456`). Validation lives in the architecture's domain layer, **not in the Composable**.
- **Home** (§4) with a **Bottom Navigation Bar**: the *Pokémon* and *Favoritos* tabs.
- **Pokémon list** (§5): image, name and id from the API. Tapping an item opens the detail screen; each item can be added to or removed from favorites.
- **Detail** (§6): image, name, ID, types, height, weight, stats, abilities, and a favorite toggle.
- **Favorites** (§7) stored in **Room**, surviving an app restart. The favorite state stays **in sync** across the list, detail and favorites screens. Don't rely on in-memory state alone.
- **Flow** (§9): Composable → (State + Intent) → ViewModel → UseCase → Repository → Remote (Retrofit) / Local (Room).
- **Use cases** (§13): `LoginUseCase`, `GetPokemonsUseCase`, `GetPokemonDetailUseCase`, `GetFavoritePokemonsUseCase`, `AddPokemonToFavoriteUseCase`, `RemovePokemonFromFavoriteUseCase`, `IsPokemonFavoriteUseCase`, **injected into the ViewModels with Hilt**.
- **Separate models** (§15, §20): DTO → Mapper → domain model; Room `Entity` kept separate too.

### README checklist (§20, what the grade looks at)
- [ ] Clear separation of responsibilities
- [ ] No business logic in Composables
- [ ] ViewModels never call Retrofit or Room directly
- [ ] Use cases for business logic
- [ ] Repository as the data-source abstraction (interface in domain, implementation in data)
- [ ] API, domain and DB models kept separate
- [ ] Hilt for DI
- [ ] Room for favorites
- [ ] Navigation Compose for navigation (sealed-class routes recommended, §11.1)
- [ ] Loading and error states handled
- [ ] **State + Intent** communication between the UI and the ViewModel
- [ ] Maintainable, readable code

---

## 4. Architecture reference (agreed with the user)

### Clean Architecture: dependencies point **inward**
- **presentation**: Compose screens, ViewModels, State/Intent, navigation
- **domain**: pure Kotlin business logic (models, repository interfaces, use cases). No Android, Retrofit or Room imports.
- **data**: implementations (API, database, stubs), DTOs, entities, mappers
- **di**: Hilt modules that wire everything together

### Key patterns
- **Use cases:** one class per business action. The ViewModel calls use cases, never the repositories directly.
- **Repository interface in domain, implementation in data:** dependency inversion, as in Spring.
- **State + Intent (MVI on top of MVVM):**
  - `State`: one immutable data class for the whole screen, exposed by the ViewModel as a `StateFlow`.
  - `Intent`: a sealed class of user actions, sent to a single `onIntent()` on the ViewModel.
  - Loop: UI sends an Intent → the ViewModel calls a use case → updates the State → the UI redraws.
  - Screens are **stateless**: `XScreen(state: XState, onIntent: (XIntent) -> Unit)`.
- **Loading/error states:** every screen shows loading, success and error through fields in its State.

### Library roles
| Library | Role | Java/Spring analogy |
|---|---|---|
| Jetpack Compose | Declarative UI | (similar to React Native) |
| ViewModel + StateFlow | Screen logic and state that survives rotation | — |
| Coroutines | `suspend` functions, `viewModelScope` | `CompletableFuture` / virtual threads |
| Navigation Compose | `NavHost` with routes in a sealed class | — |
| Hilt | Dependency injection | Spring DI (`@Module/@Provides` ≈ `@Configuration/@Bean`) |
| Retrofit | REST client built from annotated interfaces | Feign |
| Room | Local SQLite with entities and DAOs | A lightweight JPA |

---

## 5. Package structure for the whole project (plan)

```
com.example.pokedex/
├── PokedexApp.kt              @HiltAndroidApp              ← session 1
├── MainActivity.kt            single Activity, hosts NavGraph ← session 1
├── presentation/
│   ├── navigation/            PokemonRoutes (sealed), PokedexNavGraph ← session 1; HomeNavGraph (tabs) ← session 2
│   ├── login/                 LoginScreen, LoginState, LoginIntent, LoginViewModel ← session 1
│   ├── home/                  HomeScreen (Scaffold + bottom nav), BottomNavItem ← session 2
│   ├── pokemon/               PokemonListScreen (placeholder ← session 2; real list ← session 3)
│   ├── detail/                detail (later)
│   ├── favorites/             FavoritesScreen (placeholder ← session 2; real screen ← session 6)
│   └── theme/                 Compose theme (moved from the template's ui/theme)
├── domain/
│   ├── model/                 User, LoginResult ← session 1; Pokemon (later)
│   ├── repository/            AuthRepository    ← session 1; PokemonRepository (later)
│   └── usecase/               LoginUseCase      ← session 1; the other use cases (later)
├── data/
│   ├── repository/            FakeAuthRepository ← session 1; PokemonRepositoryImpl (later)
│   ├── remote/api, remote/dto, mapper    Retrofit (later)
│   └── local/dao, entity, database       Room (later)
└── di/                        AuthModule ← session 1; NetworkModule, DatabaseModule (later)
```

---

## 6. Conflict review against the README (decided 2026-12-21)

The user's original Session 1 constraints were re-checked against the README and classified. **Decision: follow the README way.**

### Category 1: required by the README (now part of the plan)
| # | Conflict | README | Resolution |
|---|---|---|---|
| 1.1 | Navigation | §11, §20: Navigation Compose with a NavGraph | **A single Activity + `NavHost`.** "Back doesn't return to login" is done with `popUpTo(Login) { inclusive = true }`. No more explicit Intent or `finish()`. |
| 1.2 | ViewModel per screen | §12 | `LoginViewModel` receives the Intents, calls `LoginUseCase` and holds the state |
| 1.3 | State + Intent | §10, §18, §20: no scattered local variables in Composables | `LoginState` data class + `LoginIntent` sealed class + a stateless `LoginScreen(state, onIntent)`. No `remember { mutableStateOf }` for screen state. |
| 1.4 | Hilt | §13, §17: use cases injected; no manual instantiation in screens | `@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel`, `@Inject constructor`, and `@Binds AuthRepository → FakeAuthRepository` |

Already compliant: validation in `LoginUseCase` (not the Composable), the repository interface in domain with its implementation in data, and a pure-Kotlin domain layer.

### Category 2: improvements (adopted)
| # | Item | Reason |
|---|---|---|
| 2.1 | Fixed credentials `admin` / `123456` (instead of "any non-empty") | The exact example in §3.1 |
| 2.2 | Routes in a sealed class (`PokemonRoutes`) | Recommended in §11.1 |
| 2.3 | `suspend fun login`, called from `viewModelScope` | Consistent with the README's `suspend` repositories (§14) |
| 2.4 | `isLoading` + per-field errors in `LoginState`; button disabled while loading | §18: loading and error states |

### Category 3: irrelevant (the README allows any choice)
- Extra packages (`home/`, `theme/`, `di/`). §8: "la estructura exacta de paquetes puede variar".
- Class names (`LoginResult`, `FakeAuthRepository`, `HomeScreen`). §20: there's no need to copy names exactly.
- The "Welcome, <username>" text on Home is an extra.
- Home has no bottom nav yet. That's for a later session, but it's **required by the end** (§4).
- Using our own `LoginResult` instead of Kotlin's `Result<User>`.

---

## 7. Session 1 goal: Login → Home (status: **implemented 2026-12-21**, verified on the emulator)

### Requirements
1. A login screen with a username field, a password field and a Login button (Compose).
2. Validation in the **domain** (`LoginUseCase`): empty fields show per-field errors; wrong credentials show an error; `admin` / `123456` passes. The check sits behind `AuthRepository`, so the stub can be swapped later.
3. On success, **Navigation Compose** moves to Home, passing the username as a **route argument**. Home shows "Welcome, <username>".
4. Pressing back on Home must **not** return to login (`popUpTo(Login) { inclusive = true }`).
5. Wiring is done by **Hilt**: no `LoginUseCase(FakeAuthRepository())` anywhere in the UI.

### Login success → navigation
The ViewModel stays free of navigation code. `LoginState` carries `loggedInUser: User?`. The NavGraph route observes the state and, when it isn't null, calls `navController.navigate(Home.createRoute(username)) { popUpTo(Login) { inclusive = true } }`, then sends an intent to reset the flag. (Chosen: this state-based approach with `LaunchedEffect(state.loggedInUser)`. The alternative is a one-shot `Channel`/`SharedFlow` event.)

### New dependencies (added to `gradle/libs.versions.toml` + `build.gradle.kts`)
- `androidx.navigation:navigation-compose`
- `com.google.dagger:hilt-android` + `hilt-compiler` (via the **KSP** plugin)
- `androidx.hilt:hilt-lifecycle-viewmodel-compose` (for `hiltViewModel()`; the newer home of it, `hilt-navigation-compose` is deprecated for this)
- `androidx.lifecycle:lifecycle-viewmodel-compose` / `lifecycle-runtime-compose` (for `collectAsStateWithLifecycle()`)
- Coroutines come in through lifecycle/compose; add `kotlinx-coroutines-android` only if needed.
- Pick versions compatible with the Kotlin/AGP versions the wizard generates.

### Files to create or change (package `com.example.pokedex`)
| File | New/Changed | Purpose |
|---|---|---|
| `gradle/libs.versions.toml`, root and `app/build.gradle.kts` | changed | Add the libraries and the Hilt + KSP plugins above |
| `PokedexApp.kt` | new | `@HiltAndroidApp class PokedexApp : Application()` |
| `AndroidManifest.xml` | changed | `android:name=".PokedexApp"`; MainActivity stays the only launcher |
| `MainActivity.kt` | changed | `@AndroidEntryPoint`; `setContent { PokedexTheme { PokedexNavGraph() } }` |
| `presentation/navigation/PokemonRoutes.kt` | new | `sealed class PokemonRoutes(val route)`: `Login`, `Home` (`home/{username}` + `createRoute()`) |
| `presentation/navigation/PokedexNavGraph.kt` | new | `NavHost`; each route gets its ViewModel via `hiltViewModel()`, collects the state, and passes `(state, onIntent)` to the screen |
| `presentation/login/LoginState.kt` | new | `username`, `password`, `usernameError`, `passwordError`, `generalError`, `isLoading`, `loggedInUser` |
| `presentation/login/LoginIntent.kt` | new | `UsernameChanged(text)`, `PasswordChanged(text)`, `LoginClicked`, `NavigationHandled` |
| `presentation/login/LoginViewModel.kt` | new | `@HiltViewModel`, `@Inject constructor(loginUseCase)`; `StateFlow<LoginState>`; `onIntent()`; calls the use case in `viewModelScope` |
| `presentation/login/LoginScreen.kt` | new | Stateless `LoginScreen(state, onIntent)`: `OutlinedTextField`s (password with `PasswordVisualTransformation`), error texts, a Button (disabled + spinner while loading) |
| `presentation/home/HomeScreen.kt` | new | `HomeScreen(username)`: "Welcome, <username>" (a placeholder until the bottom nav is built) |
| `presentation/theme/*` | moved | The template's `ui/theme` files |
| `domain/model/User.kt` | new | `data class User(val username: String)` |
| `domain/model/LoginResult.kt` | new | `sealed class`: `Success(user)`, `EmptyFields(isUsernameEmpty, isPasswordEmpty)` (both fields can be flagged at once), `InvalidCredentials` |
| `domain/repository/AuthRepository.kt` | new | `interface AuthRepository { suspend fun login(username, password): User? }` (null = invalid; the use case maps it to `LoginResult`) |
| `domain/usecase/LoginUseCase.kt` | new | `@Inject constructor(repo: AuthRepository)`; trims input, validates empty fields, delegates to the repository |
| `data/repository/FakeAuthRepository.kt` | new | `@Inject constructor()`; accepts only `admin` / `123456`, with an 800 ms `delay()` so the loading state is visible. **The class to swap for a real backend later.** |
| `di/AuthModule.kt` | new | `@Module @InstallIn(SingletonComponent::class)`; `@Binds AuthRepository → FakeAuthRepository` |
| `res/values/strings.xml` | changed | Labels, error texts, `welcome_message` = `Welcome, %1$s` |

Note: `@Inject` comes from `javax.inject` (the JSR-330 standard annotation, not an Android one), so using it in domain classes is an accepted compromise. The alternative is to `@Provides` the use cases from `di/` so that domain has zero annotations.

---

## 7b. Session 2: Home shell with Bottom Navigation (status: **implemented 2026-12-21**, verified on the emulator)

- **Two NavHosts.** The outer `PokedexNavGraph` has `login`, `home` and (Session 4) `pokemon/{pokemonId}`. The inner `HomeNavGraph`, inside `HomeScreen`, has the tabs `pokemon_list` (start) and `favorites`. Detail will live in the **outer** graph, so it opens full screen from either tab and Back returns to Home on the same tab.
- **The username route argument was dropped**: Home is the plain `home` route and the top bar shows the selected tab's title. (Supersedes the `home/{username}` + "Welcome, <username>" parts of §7.)
- The selected tab is derived from the inner navController's back stack (`currentBackStackEntryAsState()`), not stored in a variable. Tab switching uses `popUpTo(start) { saveState = true }`, `launchSingleTop`, `restoreState`.
- Icons are vector drawables in `res/drawable` (`ic_catalog`, `ic_favorite`, `ic_favorite_border`): the project has no Material icons library. Reuse the hearts for the favorite toggles.
- Tab labels follow the README: "Pokémon" / "Favoritos".
- **API details:** the user will send the PokéAPI request/response info before Session 3. Base the DTOs and mappers on it.

---

## 7c. Session 3: Pokémon list (status: **implemented 2026-12-22**, builds; emulator tests pending)

- **Library versions are pinned to Kotlin 2.2.10**: Retrofit 3.0.0, OkHttp 5.5.1, kotlinx.serialization 1.9.0, Coil 3.3.0. Newer kotlinx.serialization (≥1.10) and Coil (≥3.4) are built with Kotlin 2.3+/2.4+ and won't compile here. Upgrading Kotlin would unlock them; it's a separate decision.
- `buildConfig = true` in `app/build.gradle.kts`, so the HTTP logging interceptor only runs in debug builds.
- PokéAPI list facts (checked 2026-12-22): `count` was 1351 and changes, so don't rely on it. The id comes only from `url` (trailing slash). Ids jump from 1025 to 10001+ (alternate forms). Names are lowercase with hyphens; `displayName()` / `displayNumber()` in `presentation/pokemon/PokemonListItem.kt` format them. Move these to a shared file when Detail needs them (Session 4).
- Errors: the repository returns `Result`; the ViewModel maps `IOException` to "No internet connection" and anything else to a generic message. While an error is shown, scrolling doesn't retry; only Retry does.

---

## 8. Environment

- Android SDK: `~/Android/Sdk` (build-tools, emulator, platform-tools, platforms and system-images installed).
- Java: via SDKMAN (`~/.sdkman/candidates/java/current`).
- **No `gradle` and no `studio.sh` on PATH**, so the project gets scaffolded with Android Studio's wizard.
- Existing projects in `~/AndroidStudioProjects/`: only `MyApplication` (unrelated).
- Proposed project setup: the **Empty Activity** template (the **Compose** one, NOT "Empty Views Activity"), name `Pokedex`, package `com.example.pokedex`, Kotlin, minSdk 24, location `~/AndroidStudioProjects/Pokedex`.

### ⚠️ Repo housekeeping
This repo (`udemy-transcript-downloader`) had its **own** `README.md` for the transcript tool. The Pokédex spec **overwrote it** (git shows `README.md` modified). Proposal: copy the spec (and this file) into the Android project, e.g. `~/AndroidStudioProjects/Pokedex/README.md`, then restore this repo's README with `git checkout README.md`. **Waiting on the user's approval; don't do it unasked.**

---

## 9. ❓ Open questions (waiting on the user)

1. ~~Compose or XML?~~ **Resolved: Compose.**
2. ~~Course-only rules vs the README?~~ **Resolved: the README way** (section 6).
3. **Who creates the project?** The user via the Android Studio wizard, or the agent? Confirm the package name and path in section 8.
4. **Move the spec** into the Android project and restore this repo's README? (section 8)
5. **Final OK on the Session 1 plan** (section 7) before implementing.

---

## 10. Topics to study next (for the following README features)

| Next feature (README) | Topics |
|---|---|
| Session 1 (login) | ViewModel, StateFlow, coroutines basics, Hilt basics, Navigation Compose |
| Pokémon list (§5) | Retrofit, DTOs + mappers, `suspend`, `LazyColumn`, image loading (Coil) |
| Home bottom nav (§4) | `Scaffold` + `NavigationBar`, nested navigation graphs |
| Detail (§6) | Route arguments (`pokemon/{pokemonId}`), `SavedStateHandle` |
| Favorites (§7) | Room (entity, DAO, database), `Flow`, combining flows for the favorite state |
| Loading/error (§18) | UI state modeling, error handling with `try/catch` or `Result` |
