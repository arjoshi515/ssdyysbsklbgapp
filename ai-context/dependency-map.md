# Dependency Map

## Gradle / libs dependencies

| Area | Libraries / notes |
|------|-------------------|
| Plugins | `kotlin-kapt`, `kotlin-parcelize`, `androidx.navigation.safeargs.kotlin` |
| AndroidX UI | core-ktx, appcompat, material, activity, constraintlayout, swiperefreshlayout |
| Shimmer | `com.facebook.shimmer:shimmer` (home full-screen loading) |
| Navigation | navigation-fragment-ktx, navigation-ui-ktx + Safe Args |
| Lifecycle | viewmodel-ktx, livedata-ktx (direct versions in `app/build.gradle.kts`) |
| Room | room-runtime, room-ktx, room-compiler (kapt) |
| Coroutines | kotlinx-coroutines-android |
| Images | Glide |
| Network (unused in app code) | Retrofit, Gson converter, OkHttp logging |
| Prefs / security | preference-ktx, security-crypto |
| Other | multidex, BuildConfig, ViewBinding, DataBinding |
| Test | JUnit; AndroidX JUnit; Espresso |

SDK: min 24, target/compile 36, JVM 11.  
Version catalog (`libs.versions.toml`) does not cover all direct deps above.

## Internal package graph

```
HSVJApplication
  └── tracks ui.MainActivity visibility

SplashActivity / LoginActivity / MainActivity  (ui.BaseActivity)
  └── *ViewModel → JapaRepository → JapaDao → Room entities

MainActivity
  └── NavHostFragment → navigation.xml
        ├── JapaSelectionFragment → JapaSelectionViewModel (+ JapaAdapter, dialogs)
        ├── SankalpFragment → SankalpViewModel
        ├── JapaFragment → JapaViewModel (+ completion/quick-count dialogs)
        ├── HistoryFragment → HistoryViewModel (+ HistoryAdapter)
        └── SettingsFragment → SettingsViewModel

LanguageSelectionDialogFragment → LanguageManager → restart MainActivity

HSVJMainActivity (shell) → DeeplinkHandler
  └── DETAILS → ContentDetailsFragment → StaticPageRepository.loadPage → RTDB `{pageKey}`
  └── EVENTS → ContentListFragment → StaticPageRepository.loadListPage → RTDB `{pageKey}`


common.SharedPref ← EncryptedSharedPreferences
utils.LanguageManager ← plain SharedPreferences
constants.Constants / HeaderTypes
dialog.* / callbacks.IDialogCallbacks
```

Every feature ViewModel **duplicates** DB + Repository construction.

## Navigation graph destinations

| ID | Class | Args | Bottom tab? |
|----|-------|------|-------------|
| japaSelectionFragment | `ui.selection.JapaSelectionFragment` | — | Yes (center) |
| sankalpFragment | `ui.selection.sankalp.SankalpFragment` | japaId: Long = 1L | Yes |
| japaFragment | `ui.japa.JapaFragment` | japaId: Long = 1L | **No** (actions only) |
| historyFragment | `ui.history.HistoryFragment` | — | Yes |
| settingsFragment | `ui.settings.SettingsFragment` | — | Yes |

Actions: `action_selection_to_sankalp`, `action_selection_to_japa`, `action_sankalp_to_japa`.  
Menu: `res/menu/bottom_navigation_menu.xml`. Also `main_menu.xml` / duplicate `fragment_menu.xml` (language).

## Manifest components & deep links

| Component | Exported | Theme | Role |
|-----------|----------|-------|------|
| `.HSVJApplication` | — | — | Application |
| `.ui.splash.SplashActivity` | true | `.Splash` | LAUNCHER (forwards FCM tap extras) |
| `.ui.auth.LoginActivity` | false | `.NoActionBar` | Login |
| `.HSVJMainActivity` | false | `.NoActionBar` | Firebase shell + deeplink host |
| `.DeepLinking` | true | `.NoActionBar` | Push trampoline + `gayatri://app` |
| `.firebase.AppFirebaseMessagingService` | false | — | FCM receive |
| `.ui.MainActivity` | false | `Theme.GayatriJapa` | Legacy japa host |

Permissions: INTERNET, ACCESS_NETWORK_STATE, WAKE_LOCK, POST_NOTIFICATIONS.

Push tap paths: `NotificationRenderer` → `DeepLinking` → Main; or system tray → Splash → Main (`pushdata`).
