# Module Responsibilities

## ui/

**Purpose:** Shipping feature screens — Activities, Fragments, DialogFragments, Adapters, ViewModels.  
**Owners:** `auth`, `splash`, `selection` (+ `sankalp`, `adapter/JapaAdapter`), `japa`, `history` (+ `adapter/HistoryAdapter`), `settings`, `feeds`, `content` (`ContentDetailsFragment`, `ContentListFragment`), `admin` (`AdminHubFragment`, `AdminSuggestFields`, `AdminInboxFragment`), `web` (`WebViewFragment`, `PdfReaderFragment`, `VideoPlayerFragment`, `YouTubePlayerHelper`), `MainActivity`, `ui.BaseActivity`.  
**Do:** Keep UI thin; observe LiveData; navigate via NavController / Safe Args / matching bottom-nav IDs. Prefer `ui.BaseActivity` + `utils.common.BaseFragment` for new screens. Follow `.cursor/rules/*.mdc`.  
**Don't:** Call DAO directly; hardcode user-facing strings/colors; treat `japaFragment` as a bottom tab; extend root BaseActivity for new features.

SettingsFragment currently extends plain `Fragment` — OK until shared fragment helpers are needed.

## data/database

**Purpose:** `JapaDatabase`, `JapaDao`, migrations, seed data.  
**Do:** Bump version + Migration for schema changes; keep SQL in DAO.  
**Don't:** Put business rules here; ship with `fallbackToDestructiveMigration()` without an explicit decision.

## data/models

**Purpose:** Room `@Entity` classes — `User`, `Japa`, `JapaSession`, `AppSettings`.  
**Do:** Keep columns aligned with migrations.  
**Don't:** Put ViewModel/UI logic in models.

## data/repository

**Purpose:** `JapaRepository` — IO dispatch, logging, feature-facing API.  
**Do:** All Room access from ViewModels goes through here.  
**Don't:** Hold View/Activity references.

## data/popup + data/forcejapa

**Purpose:** `PopupBannerStore` (consumed `banner_id` set); `ForceStartJapaStore` (STARTJAPA sheet-submit session after phone continue).  
**Do:** Persist via EncryptedSharedPreferences `Constants` keys.  
**Don't:** Call from Room DAOs.

## common/

**Purpose:** `SharedPref` (encrypted), `NotificationRenderer` (push UI → DeepLinking).  
**Do:** Prefs via SharedPref + Constants keys; keep notification tap routing aligned with DeeplinkHandler linktypes.  
**Don't:** New SharedPreferences files/keys ad hoc; assume DeepLinking is Manifest-registered.

## constants/

**Purpose:** `Constants` key strings; `HeaderTypes` (shell headers only).  
**Do:** Add cross-cutting keys here first (including replacing ad hoc `"Authorization"`).  
**Don't:** Duplicate magic strings in Fragments.

## dialog/

**Purpose:** `BaseDialog`, `MessageDialog`; `BottomBaseDialog` has **no callers**.  
**Do:** Feature dialogs today use raw `DialogFragment`/`AlertDialog` — consolidate onto BaseDialog only when shared chrome is needed.  
**Don't:** Assume every dialog subclasses `dialog.BaseDialog`.

## utils/

**Purpose:** `LanguageManager`, `LogUtils`, `DateUtils` (unused outside file), `utils.common` language UI + `BaseFragment`.  
**Do:** Prefer LanguageManager for feature i18n; reuse helpers.  
**Don't:** Feature business logic in utils; third language preference store.

## callbacks/

**Purpose:** `IDialogCallbacks` for dialog OK/Cancel.  
**Do:** Implement on hosts that use MessageDialog-style flows.  
**Don't:** Parallel callback interfaces without consolidating.

## Root package

**Purpose:** `HSVJApplication`, root `BaseActivity`/`BaseFragment`, `DeepLinking`, `DeeplinkHandler`, transitional `HomeFragment`/`MoreFragment`/`HSVJMainActivity`.  
**Do:** Treat as shell/legacy; prefer new features under `ui/`; register Manifest components before enabling push/deep links.  
**Don't:** Grow parallel feature trees; use MoreFragment en/ar SharedPref path for new i18n.

## res/navigation & resources

**Purpose:** Nav graph, layouts, menus, values (en/hi/kn), drawables, anims, themes.  
**Do:** Update `navigation.xml` + `bottom_navigation_menu.xml` together; strings in `strings.xml` (+ locales); add `dimens.xml` when introducing shared sizes.  
**Don't:** Hardcode copy; Intent-navigate to in-graph destinations; inflate `fragment_home.xml` until external widgets/dimens are fixed.
