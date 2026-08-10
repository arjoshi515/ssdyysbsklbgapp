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
| `Constants.PROFILE_PHOTO_PATH` | `profile_photo_path` | local profile image path |
| `Constants.FORCE_START_JAPA` | `forcestartjapa` | banner ForceStart session active |
| `Constants.FORCE_START_PHONE` / `_NAME` / `_RECORD_JSON` / `_SEARCH_JSON` | force-start payload | banner completion submit |
| `Constants.POPUP_BANNER_ID_CONSUMED` | `popup_banner_id_consumed` | last `banner_id` for which popup flow started |
| `home_config_cache` (repo const) | JSON home_common snapshot | `HomeConfigRepository` RTDB/asset cache |

### Firebase RTDB — notifications inbox

Path: `notifications/{userid}/List/{id}`

| Field | Notes |
|-------|--------|
| `id` | Same as `notifyid` from FCM |
| `title`, `text` | Display |
| `status` | `"1"` unread, `"2"` read |
| `transdate` | Display timestamp string |
| `deeplinkurl`, `linktype` | Navigation on tap |

Also: `users/{userid}/fcmToken`; Super Admin jobs `push_queue/{autoId}` (`notifytype`, `notifyid`, `imagepath`, `linkurl`, `linktype`, `code`, `type`, `title`, `message`, `targetUserId`, `fcmToken`, `status: pending|scheduled`, `scheduledAt`, `scheduledAtMillis`). Target UIDs = RTDB `users/` keys from Auth. See `docs/PUSH_NOTIFICATIONS.md`.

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

## Firebase Realtime Database (top-level content pages)

Same placement style as `app_config` (top-level nodes, not nested under `home_common`).

| Node | Fields | Used by |
|------|--------|---------|
| `about_us` | `imgurl`, `desc` (HTML), `title` | `StaticPageRepository` / `ContentDetailsFragment` |
| `privacy_policy` | same | same |
| `upcomming_events` | `feedname`, `count`, `list[]` (FeedItem-shaped) | Read: `EvENTS` deeplink; write: Admin/Super Admin CMS (`saveEvents`). Rules: admin + superadmin write. |

Deeplink: `ALL##REDIRECT##Details##{nodeName}`. Additional page keys need matching RTDB nodes + `database.rules.json` read rules.

### `popup_banner/{roleid}/data`

| Field | Notes |
|-------|--------|
| `showhomepopup` | `T`/`F` |
| `imageurl`, `deeplinkurl`, `linktype`, `interval` | existing |
| `banner_id` | once-per-device until value changes; consumed id in `POPUP_BANNER_ID_CONSUMED` |

## Deprecated

- None formally. Old package DB classes deleted with rename.
