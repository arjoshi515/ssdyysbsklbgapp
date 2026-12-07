# Change Log

## 2026-12-07 10:45 — Japa Tracker WhatsApp config (RTDB) + post-save flow

### Files
- `data/kotijapa/JapaTrackerWhatsAppConfig.kt`, `JapaTrackerConfigRepository.kt`
- `ui/japatracker/MainJapaTrackerActivity.kt`, `RecordAdapter.kt`
- `ui/admin/AdminJapaTrackerWhatsAppFragment.kt`, `AdminHubFragment.kt`
- `database.rules.json`, `rtdb_seed.json`, `strings.xml`

### Summary
Why: Firebase-configurable Kannada WhatsApp template after save (popup + optional auto-redirect) and for list-row share; admin screen to edit template and T/F auto-open.

### Impacted modules
- data/kotijapa, ui/japatracker, ui/admin, RTDB rules

### Risk
Medium — new RTDB path; publish `database.rules.json` and seed `config/whatsapp` on production.

## 2025-12-05 16:30 — Koti Nama Japa Yagna 2026 Room + RTDB

### Files
- `data/kotijapa/` — `ParticipantJapaEntity`, `JapaDao`, `AppDatabase`, `JapaRepository`
- `ui/kotijapa/` — `JapaViewModel`, `ParticipantJapaListFragment`, adapter + layouts
- `AdminHubFragment`, `strings.xml`, `database.rules.json`

### Summary
Why: track 16 weekly japa counts per participant locally (Room) and sync with Firebase RTDB `koti_nama_japa_2026/participants`.

### Impacted modules
- data/kotijapa, ui/kotijapa, admin hub, RTDB rules

### Risk
Medium — new DB file; RTDB rules must be published; requires Firebase Auth for read/write.

## 2026-08-19 08:45 — linktype 5 YouTube / Instagram player

### Files
- `YouTubePlayerHelper.kt`, `InstagramReelHelper.kt`, `VideoPlayerFragment.kt`, `fragment_video_player.xml`
- `DeeplinkHandler.TYPE_VIDEO` (`5`)
- `HSVJMainActivity.openVideoPlayer`
- `AdminSuggestFields` (type 5 + sample YT/IG URLs)
- strings, `NotificationRenderer` comment, ai-context

### Summary
Why: play YouTube videos and Shorts/Reels (and Instagram Reels) in a centered black WebView iframe, without changing in-app/WebView/external/PDF routing.

### Impacted modules
- ui/web, DeeplinkHandler, Admin suggest, shell HSVJMainActivity

### Risk
Low — new linktype only; existing 1–4 paths unchanged.

## 2026-08-19 08:15 — Admin link suggest, inbox CMS, popup banner_id

### Files
- `AdminSuggestFields.kt` (link type 1–4, `ALL##REDIRECT##…`, T/F)
- `AdminListFragment` / `AdminPushFragment` / `AdminPopupFragment`
- `AdminInboxFragment` (new)
- `AdminHubFragment` / `AdminContentRepository` (load/upsert/delete `notifications/all`)
- strings en/hi/kn, ai-context

### Summary
Why: admins need autosuggest for in-app redirects and T/F flags, an inbox add/edit/delete screen, and an editable popup `banner_id` without changing DeeplinkHandler or the user japa flow.

### Impacted modules
- ui/admin, data/firebase AdminContentRepository

### Risk
Medium — inbox CMS writes shared + personal notification paths (same as send-now fan-out); does not enqueue `push_queue`.

## 2026-08-19 01:45 — STARTJAPA phone continue → sheet submit dialog

### Files
- `StartJapaPhoneDialog` (ForceStart save on every STARTJAPA Continue)
- `JapaFragment.maybeShowForceStartSubmitThenHistory` (require `startJapaId` / tracked japa)
- `ForceStartJapaStore` kdoc
- `docs/USER_GUIDE.md`, ai-context

### Summary
Why: name/mobile/count sheet submit should run after completing a japa started via STARTJAPA + phone, not only the home popup banner. Normal JAPA menu is unchanged.

### Impacted modules
- dialog StartJapa, ui/japa, ForceStart store

### Risk
Low — same dialog; gate is STARTJAPA tracked japa + ForceStart flag.

## 2026-08-19 01:20 — Banner consume-once + Japa Tracked

### Files
- `PopupBannerStore.kt` (new; consumed `banner_id` set)
- `Constants.POPUP_BANNER_IDS_CONSUMED`
- `HomeBannerDialog` (close marks consumed)
- `HomeFragment` / `HSVJMainActivity` / `DeeplinkHandler` / `JapaHostFragment`
- `Japa.startJapaId` + Room v3 `MIGRATION_2_3`
- `JapaSelectionViewModel.startNewGayatriForStartJapa`
- `item_japa.xml` / `item_history.xml` / `JapaAdapter` / `HistoryAdapter`
- `docs/USER_GUIDE.md`, ai-context

### Summary
Why: after a banner starts japa (or the user taps close), that `banner_id` must never show again across app restart and Home return. STARTJAPA from any page stamps a unique `startJapaId`; only those japas show “Japa Tracked”.

### Impacted modules
- data/popup, Room japas, shell Home/deeplink, japa selection/history UI

### Risk
Medium — Room schema + EncryptedPrefs key; close and continue both write the consumed set.

## 2026-08-16 15:45 — Admin tray + inbox de-dupe

### Files
- `BroadcastNotificationWatcher.kt` (new; tray on `notifications/all` child add)
- `NotificationInboxRepository` (stable id, fingerprint merge, idempotent upsert)
- `DeeplinkHandler` (inbox sync only for push payloads; no timestamp ids)
- `PushInboxFragment` (passes `notifyid` on tap)
- `AppFirebaseMessagingService` / `NotificationRenderer` (stable notify id)
- `HSVJMainActivity` (starts watcher)
- `docs/PUSH_NOTIFICATIONS.md`, ai-context

### Summary
Why: Admin enqueue wrote inbox but never showed a tray notification; inbox/tray taps omitted `notifyid` and created a new row each time (`currentTimeMillis`). Same notification now upserts one row and live clients get a tray from the shared inbox write.

### Impacted modules
- data/firebase inbox + watcher, FCM/tray, ui/inbox, docs

### Risk
Low — additive watcher; upsert/merge remain backward compatible.

## 2026-08-14 23:30 — Broadcast push to all users

### Files
- `AdminPushFragment.kt` (removed user picker; all-users audience)
- `AdminContentRepository.enqueuePush` (`targetUserId=all`, `targetTopic=all_users`, fan-out inbox)
- `NotificationInboxRepository` (merge `notifications/all` + personal; map writes)
- `FcmTokenStore` / `AppFirebaseMessagingService` / `DeeplinkHandler` / `AuthRepository`
- `database.rules.json` (`notifications/all` readable)
- strings en/hi/kn, `docs/PUSH_NOTIFICATIONS.md`, FIREBASE_SETUP, USER_GUIDE, `rtdb_seed.json`

### Summary
Why: Console/admin pushes reached the system tray but not every user's inbox because enqueue targeted a single UID and FCM upsert skipped messages without `notifyid`. Broadcast topic + shared inbox stores and displays for all users with no role filter.

### Impacted modules
- ui/admin push, data/firebase inbox + FCM, RTDB rules, docs

### Risk
Medium — new RTDB path + rules; inbox merge; admin form no longer per-user.

## 2026-08-08 00:25 — User journey & user guide


### Files
- `docs/USER_GUIDE.md` (new)
- `PLAY_STORE_DOCUMENTATION.md`, `FIREBASE_SETUP.md` (links)
- ai-context summary / change-log

### Summary
Why: document end-user journeys for japa, banner Start Japa, feeds, events, inbox, login rationale, and privacy handling.

### Impacted modules
- docs only

### Risk
Low — documentation; no runtime change.

## 2026-08-08 00:05 — Push queue user dropdown + schedule

### Files
- `AdminPushFragment.kt` (new; user Spinner from `listUsers`, Send now / Schedule + date-time)
- `AdminSimpleFragments` (removed inline push form)
- `AdminContentRepository.enqueuePush` (`sendNow`, `scheduledAt` / `scheduledAtMillis`)
- strings en/hi/kn, `docs/PUSH_NOTIFICATIONS.md`

### Summary
Why: Super Admins needed Auth UIDs from RTDB users list and schedule-for-later without typing UIDs by hand.

### Impacted modules
- ui/admin push, data/firebase enqueue

### Risk
Low — queue contract additive; scheduled inbox deferred until CF send.

## 2026-08-07 23:50 — Admin menu, events CMS, Super Admin push form

### Files
- `HSVJMainActivity` (Admin side menu uses RoleGate; no hard strip)
- `UserRole` (`canManageEvents`, `canEnqueuePush`)
- `AdminHubFragment` / `AdminListFragment.TYPE_EVENTS`
- `AdminContentRepository` (`loadEvents`/`saveEvents`, full `enqueuePush`)
- `AdminPushFragment` (all FCM data fields)
- `database.rules.json` (`upcomming_events` write for admin)
- strings en/hi/kn, `docs/PUSH_NOTIFICATIONS.md`, FIREBASE_SETUP, ai-context

### Summary
Why: Admin users were hard-limited to Feeds/Japa Tracker in the drawer; events had no CMS; push form lacked notifytype/notifyid/code/type.

### Impacted modules
- Shell side menu, ui/admin, data/firebase, RTDB rules

### Risk
Medium — role visibility + RTDB write rule for events; push still queues (no client FCM send).

## 2026-08-07 23:10 — FCM tap deep-link + inbox sync

### Files
- `DeeplinkHandler` (FCM extras → JSON; tray tap upsert+read)
- `DeepLinking`, `SplashActivity` (forward push payload)
- `NotificationRenderer` (NEW_TASK/CLEAR_TOP; Glide fail still shows tray)
- `HSVJMainActivity` (defer cold-start deeplink after Home schedule)
- `docs/PUSH_NOTIFICATIONS.md`, ai-context service-flows/summary/dependency-map

### Summary
Why: tray taps often opened Splash without forwarding FCM data extras, so `ALL##REDIRECT##JAPA` never routed; background notification+data skipped inbox upsert.

### Impacted modules
- Root deep-link trampoline, Splash, NotificationRenderer, DeeplinkHandler

### Risk
Medium — Manifest/launcher + deeplink routing; requires signed-in `userid` for inbox RTDB path.

## 2026-08-05 00:37 — Push/inbox docs + mark-read contract

### Files
- `docs/PUSH_NOTIFICATIONS.md` (new)
- `NotificationInboxRepository` / `MarkReadResponse`
- `DeeplinkHandler` (tray tap → mark read)
- `FIREBASE_SETUP.md`, ai-context api/schema/summary

### Summary
Why: document FCM + inbox contracts; align mark-read response; mark read on tray tap; preserve read status on FCM redelivery.

### Impacted modules
- data/firebase inbox, DeeplinkHandler, docs

### Risk
Low — additive contract/docs; mark-read already existed on inbox tap.

## 2026-08-04 23:59 — Android 16 insets, home shimmer, offline defaults

### Files
- `HSVJMainActivity` (edge-to-edge + status/nav insets; About Us side-menu ensure)
- `layout_topbar.xml`, `activity_hsvj_main.xml`
- `HomeFragment` / `fragment_home.xml` / `layout_home_shimmer.xml`
- `offline_home_config.json`, `HomeConfigRepository.withOfflineDefaults`
- `libs.versions.toml` / `app/build.gradle.kts` (Facebook Shimmer)

### Summary
Why: targetSdk 36 draws under system bars (toolbar overlap); home had empty chrome while RTDB loaded; offline asset lacked Bajane + About Us.

### Impacted modules
- UI shell (`HSVJMainActivity`, `HomeFragment`)
- data/firebase home config + assets
- Gradle deps

### Risk
Medium — edge-to-edge + toolbar height change; offline menu shape; new shimmer dependency.

## 2026-07-31 — Banner flow: selection → new Gayatri → Sankalp

### Files
- `HSVJMainActivity.openJapaHomeForBannerGayatri`
- `JapaHostFragment.newInstanceForBannerGayatri` / `consumeAutoStartBannerGayatri`
- `JapaSelectionViewModel.startNewGayatriForBanner`
- `JapaSelectionFragment` auto-nav to Sankalp

### Summary
Why: after banner phone entry, land on Japa selection then auto-start a **new** Gayatri (not resume existing) and open Sankalp.

### Impacted modules
- UI shell / japa selection
- Banner ForceStart path

### Risk
Low — banner-only; manual Gayatri button unchanged.

## 2026-07-31 — Details list pages (`upcomming_events`)

### Files
- `StaticPageRepository.loadListPage`
- `ContentListFragment`, `fragment_content_list` (reuses `FeedsAdapter`)
- `DeeplinkHandler` (`DETAILS` single page, `EVENTS` list)
- `database.rules.json`, `rtdb_seed.json` (`upcomming_events`)

### Summary
Why: `ALL##REDIRECT##Details##about_us` is single-page HTML; list content uses `ALL##REDIRECT##EvENTS##upcomming_events`.

### Impacted modules
- UI content / deeplink
- data/firebase
- RTDB rules / seed

### Risk
Low — whitelist branch only; Home feeds unchanged.

## 2026-07-31 — Banner STARTJAPA → phone → Sankalp (once per banner_id)

### Files
- `PopupBannerData.banner_id`, `Constants.POPUP_BANNER_ID_CONSUMED`
- `HomeFragment`, `HomeBannerDialog` (non-dismissible)
- `StartJapaPhoneDialog` (ForceStart only when `from_banner`)
- `DeeplinkHandler` / `HSVJMainActivity.openStartJapaFlow` / `JapaHostFragment.newInstanceForSankalp`
- `rtdb_seed.json` popup sample; Admin popup preserves `banner_id` on save

### Summary
Why: home popup drives STARTJAPA with phone entry, opens Sankalp (Gayatri id=1), shows name/mobile submit only for banner-started ForceStart; suppress popup per `banner_id` after flow starts.

### Impacted modules
- UI shell / home popup / japa host
- ForceStart prefs
- RTDB popup payload

### Risk
Medium — deeplink + nav skip selection; non-banner STARTJAPA no longer sets ForceStart.

## 2026-07-31 — Dynamic Details content pages (RTDB)

### Files
- `StaticPageContent`, `StaticPageRepository`
- `ContentDetailsFragment`, `fragment_content_details`
- `DeeplinkHandler` (`DETAILS` + page key)
- `database.rules.json`, `rtdb_seed.json` (`about_us`, `privacy_policy`)
- strings (en/hi/kn); `FIREBASE_SETUP.md`

### Summary
Why: open static HTML+image pages from top-level RTDB nodes via `ALL##REDIRECT##Details##{key}` without affecting feed details.

### Impacted modules
- UI (shell deep links + content page)
- data/firebase + models
- RTDB rules / seed

### Risk
Medium — new RTDB nodes and deeplink route; feed path unchanged.

## 2026-07-28 — Toolbar spacing, drawer footer, DayNight attrs, localization

### Files
- `HSVJMainActivity` (overlay vs below-toolbar constraints; no extra padding)
- `activity_hsvj_main` (Language Settings, version, GYS)
- `styles.xml` + layouts (theme attrs for DayNight)
- `values` / `values-hi` / `values-kn` strings; hardcoded UI → `@string`

### Summary
Why: remove double top gap on non-Home pages, Home transparent overlay, drawer language/version/developer, system dark mode via Material attrs, keep en/hi/kn in sync.

### Impacted modules
- UI shell / drawer
- Resources / themes
- Localization

### Risk
Medium — constraint switching for Home overlay; Material default dark palette (no custom night colors).

## 2026-07-27 01:30 — Home overlay, banner carousel, feed details, login→Home

### Files
- `HSVJMainActivity`, `layout_topbar`, `activity_hsvj_main`, `HomeFragment`, `fragment_home`
- `FeedsAdapter`, `item_feed`, `FeedDetailsFragment` (replaces bottom sheet)
- `JapaHostFragment` (toolbar history), `LoginActivity` → `HSVJMainActivity`
- `Constants.PROFILE_NAME` / `PROFILE_MOBILE`; Settings reused as Profile

### Summary
Why: Home uses transparent overlay icons over hero; banner peek (~5%) + dots; feed image-only opens full-page details; post-login always lands Home shell (no legacy bottom nav); drawer shows name/mobile from Firebase/SharedPref; Profile opens SettingsFragment.

### Impacted modules
- UI (shell + home + feeds + japa host)
- Auth navigation
- SharedPref keys
- Documentation

### Risk
Medium — header modes and full-bleed Home must stay in sync with fragment `onResume` header calls.

## 2026-07-26 23:35 — Firebase shell + home config + japa flow

### Files
- Firebase Gradle, `google-services.json` placeholder, `AuthRepository`, `HomeConfigRepository`
- `HSVJMainActivity`, `HomeFragment`, adapters, offline JSON, deep links, FCM service
- Japa selection/history/increment UX; nav graph without Settings
- `firestore.rules`, `FIREBASE_SETUP.md`, `ai-context/ai-summary.md`

### Summary
Why: convert the app toward the Firebase single-activity shell with role-ready auth, offline home config, and updated Japa navigation while reusing existing Room japa feature and DeeplinkHandler.

### Impacted modules
- Application / DI entry
- UI (shell + home)
- Manifest / Deep links
- Navigation
- Repository (firebase)
- Rules / Documentation

### Risk
High — new Firebase dependency and launcher path; requires real Firebase project config before Auth/Firestore/FCM work online.

## 2026-07-26 23:05 — Migrate .cursorrules → .cursor/rules/*.mdc

### Files
- `.cursor/rules/android-architecture.mdc`
- `.cursor/rules/android-code-conventions.mdc`
- `.cursor/rules/kotlin-android-style.mdc`
- `.cursor/rules/android-ui-resources.mdc`
- `.cursor/rules/android-data-layer.mdc`
- `.cursor/rules/android-testing.mdc`
- `.cursor/rules/ai-context-maintenance.mdc`
- `.cursorrules` (deleted)
- `ai-context/architecture.md`, `ai-summary.md`, `change-log.md`

### Summary
Why: Cursor loads project rules from `.cursor/rules/*.mdc`; migrating from monolithic `.cursorrules` JSON keeps enforcement discoverable, scoped by globs, and aligned with `ai-context/` narrative docs.

### Impacted modules
- Rules
- Documentation

### Risk
Medium — rules system change; agents must use `.mdc` files going forward (old `.cursorrules` removed to avoid dual sources of truth).

## 2026-07-26 23:00 — Merge full source-scan findings into context

### Files
- `ai-context/ai-summary.md`
- `ai-context/service-flows.md`
- `ai-context/architecture.md`
- `ai-context/change-log.md`

### Summary
Why: the post-regeneration source scan surfaced shipping bugs and wiring gaps (japa count/session desync, login test user insert, push stack fully unwired, shell ClassCast/compile blockers) that must be in session-start context so agents do not assume those flows work.

### Impacted modules
- Documentation (`ai-context/**`)

### Risk
Low — docs only; highlights existing product risks (japa counter / push / auth helpers).

## 2026-07-26 22:58 — Full AI context regeneration from source

### Files
- `ai-context/architecture.md`
- `ai-context/api-catalog.md`
- `ai-context/service-flows.md`
- `ai-context/database-schema.md`
- `ai-context/dependency-map.md`
- `ai-context/module-responsibilities.md`
- `ai-context/change-log.md`
- `ai-context/ai-summary.md`

### Summary
Why: regenerate application context end-to-end from the live Android codebase using `.cursorrules` `ai_context_auto_update` schemas so session-start docs match shipping MVVM/Room/Navigation reality (not incremental review fragments).

### Impacted modules
- Documentation (`ai-context/**`)

### Risk
Low — narrative documentation only; no runtime/security change. Risk if regeneration drifts from code is mitigated by source-grounded rewrite.

## 2026-07-26 22:55 — Audit follow-up: remaining context + test package

### Files
- `ai-context/*` (language/deeplink/login/timeout/dead-API/dialog notes)
- `.cursorrules` (dimens guidance)
- `app/src/androidTest/.../ExampleInstrumentedTest.kt` (package assert → `com.example.app`)

### Summary
Why: close leftover inaccuracies from the full codebase audit — deep-link not handled on Main, login trampoline target, screen-timeout drift, unused DAO/dialog/utils, Authorization key, dimens rule realism.

### Impacted modules
- Rules, Documentation, androidTest

### Risk
Low — docs + one test assertion; no product behavior change.

## 2026-07-26 22:50 — Review pass: close documentation gaps

### Files
- `.cursorrules` (lint, language/nav/custom-view rules, self_update + refresh triggers)
- `ai-context/*`

### Summary
Why: first review found inaccurate or missing project facts that would mislead future AI edits — dual language stores, bottom-nav vs japaFragment, History remarks stub, NotificationRenderer→DeepLinking Manifest gap, ktlint not configured, orphan CustomTextView.

### Impacted modules
- Rules
- Documentation (ai-context)

### Risk
Low — docs/rules only; no runtime change.

## 2026-07-26 22:45 — Bootstrap AI application context

### Files
- `.cursorrules`
- `ai-context/*` (initial scaffold)

### Summary
Why: enable session-start context for AI agents so changes stay aligned with the real MVVM + Room + Navigation Android codebase (rules were previously Flutter-oriented).

### Impacted modules
- Rules (`.cursorrules`)
- Documentation (`ai-context/**`)

### Risk
Medium — documentation/rules only; incorrect context could misguide future edits (mitigated by grounding in source).
