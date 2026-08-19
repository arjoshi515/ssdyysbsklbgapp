# Architecture

## Layers

| Layer | Path | Role |
|-------|------|------|
| Application | `com.example.app.HSVJApplication` | `MultiDexApplication`; tracks whether `ui.MainActivity` is visible |
| UI (shipping) | `com.example.app.ui.**` | Activities, Fragments, DialogFragments, Adapters; ViewBinding / DataBinding |
| UI (legacy shell) | root `HomeFragment`, `MoreFragment`, `HSVJMainActivity` | Unregistered / incomplete migration leftovers |
| ViewModel | `ui/**/**ViewModel.kt` | `AndroidViewModel` + `viewModelScope`; `LiveData` / `ObservableBoolean` |
| Repository | `data/repository/JapaRepository.kt` | Sole Room gateway; `Dispatchers.IO` |
| Room | `data/database/`, `data/models/` | `JapaDatabase` v2, `JapaDao`, entities |
| Common | `common/SharedPref.kt`, `NotificationRenderer.java` | Encrypted prefs; push notification UI |
| Constants | `constants/Constants.kt`, `HeaderTypes.kt` | Keys + shell header enum |
| Utils | `utils/**` | `LanguageManager`, `LogUtils`, `DateUtils`, language UI helpers |
| Dialog | `dialog/**` | `BaseDialog`, `MessageDialog`, unused `BottomBaseDialog` |
| Navigation | `res/navigation/navigation.xml` | Nav graph + Safe Args; bottom nav in `MainActivity` |
| Deep links | `DeepLinking.kt`, `DeeplinkHandler.kt` | Trampoline + router (partially stubbed; Manifest gaps) |

Strict flow: **UI → ViewModel → Repository → DAO / SharedPref → LiveData back to UI**.

No DI framework: every ViewModel builds `JapaDatabase.getDatabase(app)` + `JapaRepository` in `init`.

## Key Abstractions

- **`JapaRepository`** — auth, japa, sessions, settings (`japa_increment`, `screen_timeout`).
- **`JapaDatabase`** — DB name `japa_database`; seed Gayatri japa + settings; `MIGRATION_1_2`; `fallbackToDestructiveMigration()`.
- **`ui.BaseActivity`** — `LanguageManager.attachBaseContext` / `changeLanguage` for Splash, Login, Main.
- **Root `BaseActivity`** — Glide, deep-link extras, external browser, `launchLoginActivity` (currently starts Main, not Login).
- **`utils.common.BaseFragment`** — feature fragments (selection, sankalp, japa, history).
- **Root `BaseFragment`** — shell Home/More + `OnFragmentInteractionListener` / `HeaderTypes`.
- **`LanguageSelectionDialogFragment`** — sets `LanguageManager` language then restarts into `MainActivity`.
- **`DeeplinkHandler`** — `linktype` 1–5 (in-app, WebView, external, PDF, YouTube/Instagram player). Supersedes “1–4 only TYPE_EXTERNAL live”.
- **Navigation Component** — startDestination `japaSelectionFragment`; `japaId: Long` on sankalp/japa.

## Cross-cutting Concerns

- **Language (dual stores):** feature = `LanguageManager` (`language_pref` / `selected_language`, en|hi|kn); shell More = Encrypted `Constants.LANGUAGE` (en|ar, broken vs root BaseActivity). Locales: `values`, `values-hi`, `values-kn`.
- **Security storage:** EncryptedSharedPreferences file `ooredoo_isimpel` (AES256_SIV / AES256_GCM) via `SharedPref`.
- **Auth:** local Room `users.isLoggedIn` only.
- **Push:** FCM topic `all_users` → tray + inbox upsert (`notifications/all` merged with `notifications/{userid}`); admin RTDB writes also raise a tray on live clients (`BroadcastNotificationWatcher`); tap → `DeepLinking` or Splash → `HSVJMainActivity` → `DeeplinkHandler` (same `notifyid`, no duplicate rows).
- **Networking:** Retrofit/OkHttp on classpath; no app API layer.
- **Images / logging / coroutines:** Glide; `LogUtils`; `viewModelScope` + IO in repository.
- **Resources gaps:** no `dimens.xml`; `fragment_home.xml` references external `com.okw.salesforce.controls.*` and `@dimen/_10sdp`.
- **Performance risks:** `HistoryViewModel.observeForever` without remove; duplicate Repository instances per VM.
- **Host mismatch:** root `BaseFragment` requires root `BaseActivity` — Home/More cannot attach to `ui.MainActivity` without ClassCastException.
- **Japa counter bugs:** `_currentCount` not seeded on load; session id not bound to `currentSession`; quick-count LiveData never true.
- **Legacy compile blockers:** `HSVJMainActivity` / `MoreFragment` reference missing layouts, `AppAnalytic`, `com.okw.salesforce.constants`.

## Decisions Log

- **2026-08-19** — Popup `banner_id` is stored in a consumed set (close or STARTJAPA continue) and is not shown again after process death or returning to Home. Each STARTJAPA generates `startJapaId` (Room v3); selection/history show “Japa Tracked” only for those rows.
- **2026-08-19** — `linktype` 5: in-app YouTube (16:9 / Shorts 9:16) and Instagram Reel player (`VideoPlayerFragment` + `YouTubePlayerHelper`).
- **2026-08-19** — Admin linktype/redirect autosuggest (`AdminSuggestFields`); Super Admin inbox add/edit/delete on `notifications/all`; popup CMS exposes `banner_id` and closeBtn T/F.
- **2026-08-16** — Inbox upsert is idempotent (stable `notifyid` / title+text+link). Admin RTDB writes show a tray on live clients via `BroadcastNotificationWatcher`. Side-menu taps do not create inbox rows.
- **2026-08-14** — Broadcast notifications: FCM topic `all_users`; shared RTDB `notifications/all` merged into every inbox; admin push has no per-user/role target. Per-user read status stays under `notifications/{userid}`.
- **2026-08-04** — `HSVJMainActivity` uses `enableEdgeToEdge` + status-bar spacer view on topbar (home yellow / non-home primary) and nav-bar padding on fragment container for Android 15+/16.
- **2026-08-04** — Home loading uses Facebook Shimmer full-screen overlay until config+feeds bind; offline fallback guarantees JAPA + Bajane + About Us.
- **2026-07-26** — Migrated enforced rules from `.cursorrules` → `.cursor/rules/*.mdc` (narrative docs stay in `ai-context/`).
- **2026-07-26** — Full context regeneration from live source per `ai_context_auto_update` schemas (supersedes incremental review notes for narrative accuracy; prior decision bullets retained below).
- **2026-07-26** — Package migrated from `com.shreeramarchakaru.gayatrijapa` to `com.example.app`; MVVM + Room + Navigation remain source of truth.
- **2026-07-26** — Application context lives in `ai-context/`; enforced coding rules in `.cursor/rules/*.mdc`.
- **2026-07-26** — Review pass documented dual language stores, bottom-nav vs `japaFragment`, History remarks stub, NotificationRenderer→DeepLinking Manifest gap.
- **Prior** — Room v3 adds `japas.startJapaId` via `MIGRATION_2_3` for STARTJAPA tracking.
- **Prior** — Room v2 adds `japas.isStarted` and `japas.completedAt` via `MIGRATION_1_2`.
- **Prior** — Default seed: Gayatri Japa target 1008; `japa_increment=10`, `screen_timeout=120000`.
- **Prior** — Dual BaseActivity kept: root shell vs `ui` language-aware feature base (consolidate later).
