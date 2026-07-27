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

## Deep link / push

Intended: FCM/JSON → NotificationRenderer → DeepLinking → extras → DeeplinkHandler.  
Actual: no FCM service / no `POST_NOTIFICATIONS`; DeepLinking not in Manifest; NotificationRenderer has no in-repo caller; shipping MainActivity never calls DeeplinkHandler; only TYPE_EXTERNAL works when handler is invoked (HSVJMainActivity path, unregistered).

## Navigation actions (graph)

- `action_selection_to_sankalp` → sankalpFragment  
- `action_selection_to_japa` → japaFragment  
- `action_sankalp_to_japa` → japaFragment  
