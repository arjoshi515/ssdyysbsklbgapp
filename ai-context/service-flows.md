# Service Flows

## App launch / auth gate

SplashActivity (`ui.BaseActivity`) → SplashViewModel.checkUserLoginStatus() → JapaRepository.getLoggedInUser() → JapaDao.getLoggedInUser  
→ LiveData `navigationEvent`: MAIN → `MainActivity`, else LOGIN → `LoginActivity`.

Lifecycle: Splash is LAUNCHER; portrait; language via `LanguageManager` in `ui.BaseActivity.attachBaseContext`.

## Login

LoginActivity → LoginViewModel.login(name, mobile) → validateInput (name ≥2, mobile 10 digits) → JapaRepository.loginUser  
→ DAO logoutAllUsers + insertUser(isLoggedIn=true) → `loginSuccess` → MainActivity.  
Language menu uses `LanguageSelectionDialogFragment` (restarts into MainActivity after setLanguage).  
**Side effect:** `LoginActivity.testDatabaseConnection()` inserts a test user on every open — pollutes auth state in debug.

## Main tabs (bottom navigation)

MainActivity (`ui.BaseActivity`) + NavHostFragment; graph startDestination `japaSelectionFragment`.  
Menu: `res/menu/bottom_navigation_menu.xml`.

| Tab | Destination ID | Notes |
|-----|----------------|-------|
| Sankalp | `sankalpFragment` | Always default `japaId=1L` from bottom tab — not last-selected japa |
| Japa selection (center) | `japaSelectionFragment` | |
| History | `historyFragment` | |
| Settings | `settingsFragment` | |

**Not a bottom tab:** `japaFragment` — opened only via nav actions with `japaId`.  
`setupWithNavController` + `OnItemSelectedListener` navigate by `R.id.*`. Options menu `main_menu.xml` → language dialog (theme is NoActionBar — menu may not show without a Toolbar).

## Select japa → sankalp → count

1. JapaSelectionFragment (`utils.common.BaseFragment`) / JapaSelectionViewModel observes `getAllJapas()`.  
2. Item click: started & not completed → japa; completed → CompletedJapaDialogFragment; else → sankalp. Gayatri shortcut assumes id `1L`.  
3. SankalpFragment / SankalpViewModel.loadJapa → onSankalpDone → `markJapaAsStarted` → `action_sankalp_to_japa`.  
4. JapaFragment / JapaViewModel.loadJapa → may `startJapaSession`; count via image click (increment setting) / +/-.  

**Known bugs in count path:** `loadJapa` does not seed `_currentCount` from DB; `startJapaSession` return id is not loaded into `currentSession` (session updates often no-op); `_showQuickCountDialog` is never set `true` (quick-count UI dead); Fragment timeout hardcodes `120000`.

## Add / restart japa

AddJapaDialogFragment → ViewModel.addCustomJapa → Repository.addJapa.  
CompletedJapaDialogFragment paths: restartJapa / createNewJapaFromTemplate → updateJapa / addJapa.

## History & remarks

HistoryFragment / HistoryViewModel observes `getAllJapas()`; `FilterType` UI exists but **filter logic incomplete**.  
`addRemarks` is a **no-op stub**. Working remarks: completion flow → `JapaViewModel.saveCompletionRemarks` → `updateJapaSession`.  
Uses `observeForever` on japas (no removeObserver — leak risk).

## Settings

SettingsFragment (plain `Fragment`) / SettingsViewModel: user, increment, LanguageManager display name; ChangeIncrementDialogFragment → setJapaIncrement; LanguageSelectionDialogFragment → setLanguage + restart Main; logout → Repository.logout → LoginActivity.

## Language switch

| Path | Storage | Codes | Status |
|------|---------|-------|--------|
| Feature | `LanguageManager` `language_pref`/`selected_language` | en, hi, kn | Live (Settings, Login, Main menu, feature BaseFragment) |
| Shell More | Encrypted `Constants.LANGUAGE` | en, ar | Legacy/broken (`changeLanguage` missing on root BaseActivity) |

`LanguageSelectionDialogFragment` always starts `MainActivity` after selection (even from Login).

## Home shell load (HSVJMainActivity)

Splash → `HSVJMainActivity` (edge-to-edge: status-bar spacer on topbar, nav-bar padding on fragment).  
`HomeFragment` shows full-screen shimmer → `HomeConfigRepository.loadHomeConfig` + `FeedRepository.loadFeeds` → bind hero/banners/menu/feeds → hide shimmer.  
Offline / RTDB miss: cache or `assets/offline_home_config.json`, then `withOfflineDefaults()` ensures JAPA + Bajane quick menu and About Us side item. Side menu uses RoleGate (`roles` CSV); Admin sees all except `roles: superadmin`-only; Admin hub injects for Admin + Super Admin.

**Admin hub:** Super Admin → users/home/popup (`banner_id` + T/F + link autosuggest)/force update/push/inbox CMS; Admin + Super Admin → feeds + upcoming events (`TYPE_EVENTS` → `upcomming_events`). Link type (1–4) and `ALL##REDIRECT##…` fields use `AdminSuggestFields`. Inbox CMS add/edit/delete writes `notifications/all` (and user copies) without `push_queue`.

## Deep link / push

FCM topic `all_users` (all installs subscribe) / data → `AppFirebaseMessagingService` → upsert `notifications/{userid}/List/{notifyid}` (status `1`, `notifyid` falls back to FCM message id) + `NotificationRenderer` tray.  
Admin Send now → `push_queue` (`targetUserId=all`, `targetTopic=all_users`) + `notifications/all` fan-out to every uid (no role filter). Live clients: `BroadcastNotificationWatcher` → tray + idempotent personal upsert (same `notifyid`). Inbox/tray taps pass `notifyid` and never insert a second row.  
Tray tap (our PendingIntent) → `DeepLinking` → `HSVJMainActivity` (`pushdata`) → `DeeplinkHandler` (upsert+read `status=2` + route).  
Tray tap (system notification+data while backgrounded) → launcher `SplashActivity` forwards FCM extras → same `DeeplinkHandler` path.  
Inbox UI: toolbar bell → `PushInboxFragment` → merge `notifications/all` + personal / tap → `markRead` (personal copy) → deeplink.  
Full contracts: `docs/PUSH_NOTIFICATIONS.md`.  
HSVJMainActivity side menu / banners / inbox also call `DeeplinkHandler.handle`.

In-app: `ALL##REDIRECT##<PAGE>` — known pages include JAPA, HOME, ADMIN, INBOX, etc.  
**linktype 5:** YouTube or Instagram Reel URL → `VideoPlayerFragment` (black full-screen WebView, 16:9 video or 9:16 Short/Reel). Types 1–4 unchanged.  
**Details:** `ALL##REDIRECT##Details##{pageKey}` → `ContentDetailsFragment` → single `imgurl`/`desc`/`title` (e.g. `about_us`). Missing → toast + `popBackStack`.  
**Events list:** `ALL##REDIRECT##EvENTS##{pageKey}` → `ContentListFragment` → `StaticPageRepository.loadListPage` → RecyclerView + `FeedsAdapter` (e.g. `upcomming_events`); image click → `FeedDetailsFragment`. Missing/empty → empty list. Toolbar: `feedname`, else first item title.

**Home popup banner (`popup_banner/{roleid}`):** shown when `showhomepopup=T`, image present, and consume-key (`banner_id`, else `imageurl`) is not in SharedPref `POPUP_BANNER_IDS_CONSUMED`. Outside tap does not dismiss. Close (X, when `closeBtn`) marks that id consumed. Click → `STARTJAPA` with `from_banner=true` → phone dialog → on success: consume `banner_id`, `ForceStartJapaStore.save`, generate/use unique `startJapaId` (banner uses `banner_id`; other STARTJAPA uses UUID) → `JapaHostFragment` auto-creates **new** Gayatri from template id=1 with `startJapaId` → Sankalp. Selection/history show **Japa Tracked** only when `startJapaId` is non-blank. Any STARTJAPA phone Continue sets ForceStart; completing that tracked japa shows name/mobile/count sheet submit. Normal JAPA menu does not set ForceStart and does not show the submit dialog.

## Navigation actions (graph)

- `action_selection_to_sankalp` → sankalpFragment  
- `action_selection_to_japa` → japaFragment  
- `action_sankalp_to_japa` → japaFragment  
