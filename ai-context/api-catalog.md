# API / Data Operations Catalog

Local-first app. Retrofit is a Gradle dependency; **no network API modules exist**.

## Local data operations (grouped by feature)

### Auth / User — Entity `User`

| Operation | Repository method | DAO method(s) | Return |
|-----------|-------------------|---------------|--------|
| Login (logout all, insert logged-in user) | `loginUser(name, mobile)` | `logoutAllUsers`, `insertUser` | suspend `User` |
| Get logged-in user | `getLoggedInUser()` | `getLoggedInUser` | suspend `User?` |
| Logout | `logout()` | `logoutAllUsers` | suspend Unit |

### Japa catalog — Entity `Japa`

| Operation | Repository method | DAO method(s) | Return |
|-----------|-------------------|---------------|--------|
| Add japa | `addJapa` | `insertJapa` | suspend `Long` |
| STARTJAPA auto Gayatri | `JapaSelectionViewModel.startNewGayatriForStartJapa(startJapaId)` | `insertJapa` (template id=1 + `startJapaId`) | navigates Sankalp |
| List all | `getAllJapas` | `getAllJapas` | `LiveData<List<Japa>>` |
| Get by id | `getJapaById` | `getJapaById` | suspend `Japa?` |
| Update count | `updateJapaCount` | `updateJapaCount` | suspend Unit |
| Mark started | `markJapaAsStarted` | `updateJapaStarted` | suspend Unit |
| Mark completed | `markJapaAsCompleted` | `updateJapaCompleted` | suspend Unit |
| Update entity | `updateJapa` | `updateJapa` | suspend Unit |
| Delete | — (DAO only, unused by UI) | `deleteJapa` | suspend |
| Started incomplete list | — (DAO only, unused) | `getStartedJapas` | suspend `List` |
| Completion flag (legacy) | — (DAO only, unused; prefer `updateJapaCompleted`) | `updateJapaCompletion` | suspend |

### Sessions — Entity `JapaSession`

| Operation | Repository method | DAO method(s) | Return |
|-----------|-------------------|---------------|--------|
| Start session | `startJapaSession` | `insertJapaSession` | suspend `Long` |
| Update session | `updateJapaSession` | `updateJapaSession` | suspend Unit |
| Active session | `getActiveSession` | `getActiveSession` | suspend `JapaSession?` |
| Sessions for japa | — (DAO only) | `getJapaSessionsForJapa` | `LiveData<List>` |
| Save completion remarks | via `JapaViewModel.saveCompletionRemarks` → `updateJapaSession` | `updateJapaSession` | suspend |
| History add remarks | `HistoryViewModel.addRemarks` | — | **STUB / no-op** |

### Settings — Entity `AppSettings`

| Operation | Repository method | DAO method(s) | Key | Return |
|-----------|-------------------|---------------|-----|--------|
| Get increment | `getJapaIncrement` | `getSettingValue` | `japa_increment` | suspend `Int` (default 10) |
| Set increment | `setJapaIncrement` | `insertSetting` | `japa_increment` | suspend Unit |
| Get screen timeout | `getScreenTimeout` | `getSettingValue` | `screen_timeout` | suspend `Long` (default 120000) |
| All settings | — | `getAllSettings` | — | suspend `List` |

Note: `JapaFragment` hardcodes timeout `120000` and does not call `getScreenTimeout()`.

## Network APIs

None. When added, document: method, path, caller, request/response models under a future `data/remote/` (or similar).

### Firebase RTDB — Home config

| Operation | Repository method | Path / source | Return |
|-----------|-------------------|---------------|--------|
| Load home | `HomeConfigRepository.loadHomeConfig` | `home_common` → cache → `assets/offline_home_config.json` | `HomeConfig` |
| Offline defaults | `withOfflineDefaults` (fallback path only) | ensures JAPA + Bajane menus, About Us side item | `HomeConfig` |

### Firebase RTDB / FCM — Push inbox

| Operation | Repository method | Path / source | Return |
|-----------|-------------------|---------------|--------|
| Inbox list | `NotificationInboxRepository.loadInbox` | `notifications/all` + `notifications/{userid}` (merged; no role filter) | `InboxListResponse` |
| Mark read | `NotificationInboxRepository.markRead` | personal `List/{id}` copy, status `"2"` | `MarkReadResponse` |
| Upsert from push | `upsertFromPush` | personal List path; reuse id or title+text+link; keeps status if already `"2"` | Unit |
| Broadcast tray | `BroadcastNotificationWatcher.start` | listen `notifications/all/List` (new children only) | Unit |
| Token sync | `FcmTokenStore.syncToRealtimeDb` | `users/{userid}/fcmToken` + subscribe topic `all_users` | Unit |
| Enqueue (superadmin) | `AdminContentRepository.enqueuePush` | `push_queue` (`targetTopic=all_users`) + `notifications/all` fan-out | Unit |
| Inbox CMS load | `loadBroadcastInbox` | `notifications/all/List` | `List<InboxMessage>` |
| Inbox CMS upsert | `upsertBroadcastInbox` | `notifications/all` + fan-out to `users/{uid}` | Unit |
| Inbox CMS delete | `deleteBroadcastInbox` | remove `List/{id}` from `all` + each uid | Unit |
| Load/save events | `loadEvents` / `saveEvents` | `upcomming_events` | `List<FeedItem>` / Unit |

Docs: `docs/PUSH_NOTIFICATIONS.md`.

### Firebase RTDB — Static content pages

| Operation | Repository method | Path | Return |
|-----------|-------------------|------|--------|
| Load page by key | `StaticPageRepository.loadPage(pageKey)` | top-level `{pageKey}` (e.g. `about_us`) | `StaticPageContent?` (`imgurl`, `desc`, `title`) |
| Load list page by key | `StaticPageRepository.loadListPage(pageKey)` | top-level `{pageKey}` (e.g. `upcomming_events`) | `FeedListResponse` (empty on miss) |
| Admin events CMS | `AdminListFragment.TYPE_EVENTS` | same `upcomming_events` via `saveEvents` | — |

Caller: `ContentDetailsFragment` via `ALL##REDIRECT##Details##{pageKey}`; `ContentListFragment` via `ALL##REDIRECT##EvENTS##{pageKey}`.

## Deprecated

- None formally marked. Old package `com.shreeramarchakaru.gayatrijapa` removed from tree (git history only).
- DAO methods `deleteJapa`, `getStartedJapas`, `updateJapaCompletion` are live but unused by Repository/UI — candidates for future use or deprecation.
