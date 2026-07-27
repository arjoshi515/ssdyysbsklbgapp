# Database & Storage Schema

## Room entities & tables

**Database:** `japa_database` — `JapaDatabase` version **2**, `exportSchema = false`.

### `users` (`User`)

| Column | Type | Notes |
|--------|------|-------|
| id | Long PK autoGenerate | |
| name | String | |
| mobileNumber | String | |
| isLoggedIn | Boolean | auth gate |
| createdAt | Long | epoch ms |

### `japas` (`Japa`)

| Column | Type | Notes |
|--------|------|-------|
| id | Long PK autoGenerate | |
| name | String | |
| mantra | String | |
| targetCount | Int | |
| currentCount | Int | default 0 |
| imageUrl | String? | |
| localImagePath | String? | |
| isCompleted | Boolean | |
| isStarted | Boolean | v2 |
| completedAt | Long? | v2 |
| createdAt | Long | |
| updatedAt | Long | |

Seed onCreate: Gayatri Japa, target 1008 (Kannada mantra text).

### `japa_sessions` (`JapaSession`)

| Column | Type | Notes |
|--------|------|-------|
| id | Long PK autoGenerate | |
| japaId | Long FK → japas.id | ON DELETE CASCADE |
| sessionCount | Int | |
| startTime | Long | |
| endTime | Long? | |
| isCompleted | Boolean | |
| remarks | String? | written by Japa completion flow |

### `app_settings` (`AppSettings`)

| Column | Type | Notes |
|--------|------|-------|
| key | String PK | |
| value | String | |

Seed: `japa_increment`=`10`, `screen_timeout`=`120000`.  
**Drift:** Repository exposes `getScreenTimeout()`; `JapaFragment` hardcodes `120000`.

## DAO query index

**User:** `insertUser`, `getLoggedInUser`, `logoutAllUsers`  
**Japa:** `insertJapa`, `updateJapa`, `deleteJapa`, `getAllJapas`, `getJapaById`, `updateJapaCount`, `updateJapaCompletion`, `updateJapaStarted`, `updateJapaCompleted`, `getStartedJapas`  
**Session:** `insertJapaSession`, `updateJapaSession`, `getJapaSessionsForJapa`, `getActiveSession`  
**Settings:** `insertSetting`, `getSettingValue`, `getAllSettings`

## Migrations

| From → To | Changes |
|-----------|---------|
| 1 → 2 (`MIGRATION_1_2`) | `japas.isStarted INTEGER NOT NULL DEFAULT 0`; `japas.completedAt INTEGER` |

Also: `.fallbackToDestructiveMigration()` enabled (dev risk).

## SharedPref / EncryptedSharedPreferences keys (Constants)

**File:** `"ooredoo_isimpel"` — MasterKey AES256_GCM + PrefKey AES256_SIV (`common/SharedPref.kt`).

| Key | Value string | Usage |
|-----|--------------|--------|
| `Constants.LANGUAGE` | `language` | Legacy MoreFragment (en/ar) |
| `Constants.PUSHTOKEN` | `pushtoken` | push token |
| `Constants.PROMOTECONTENT` | `promocontent` | deep-link / promo payload |
| `Constants.ACTIONURL` | `action_url` | action URL |
| `Constants.MORE` | `more` | more |
| `Constants.ACTION` | `action` | action |
| `Constants.SCANNER` | `scanner` | scanner |
| `Constants.PROFILE_NAME` | `profile_name` | Drawer/profile display name (login + Firebase sync) |
| `Constants.PROFILE_MOBILE` | `profile_mobile` | Drawer/profile mobile (login + Firebase sync) |
| `Constants.PROMOTECONTENT` | `promocontent` | deep-link URI extra |
| `Constants.ACTIONURL` | `action_url` | action URL |
| `Constants.MORE` | `more` | more menu |
| `Constants.ACTION` | `action` | action |
| `Constants.SCANNER` | `scanner` | scanner |
| `Constants.PROFILE_NAME` | `profile_name` | Drawer/profile display name (login + Firebase sync) |
| `Constants.PROFILE_MOBILE` | `profile_mobile` | Drawer/profile mobile (login + Firebase sync) |
| *(ad hoc)* | `Authorization` | cleared in root `BaseActivity.clear()` |

### LanguageManager plain SharedPreferences

| Pref file | Key | Values | Used by |
|-----------|-----|--------|---------|
| `language_pref` | `selected_language` | `en`, `hi`, `kn` | `LanguageManager`, feature language UI |

Do not add a third language store.

## In-memory / Application state

- `HSVJApplication.isMainActivityVisible`
- `JapaViewModel`: `currentSession`, `sessionId`, completion-dialog once flag
- `HistoryViewModel.observeForever` on japas LiveData
- No DI graph / no global notifiers

## Deprecated

- None formally. Old package DB classes deleted with rename.
