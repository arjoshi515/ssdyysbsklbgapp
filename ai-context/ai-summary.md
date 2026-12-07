# AI Summary

## Current project state

Firebase-oriented Android shell on `HSVJMainActivity` with edge-to-edge system-bar insets. **Data:** Realtime Database SDK — `home_common` (sections 1–3 + side menu), separate `feeds/{roleid}`, `notifications/all` + `notifications/{userid}`, `popup_banner/{roleid}` (once per `banner_id`), top-level static pages (`about_us`, `privacy_policy`) via `ALL##REDIRECT##Details##{key}`, `app_config`. STARTJAPA japas store `startJapaId` and show “Japa Tracked”. **Push:** FCM topic `all_users` → tray + shared/personal inbox; admin Send now writes `notifications/all` and live clients show a tray via `BroadcastNotificationWatcher`; taps upsert the same `notifyid` (no duplicates). Docs: `docs/PUSH_NOTIFICATIONS.md`, end-user guide `docs/USER_GUIDE.md`. Home shows full-screen shimmer until config+feeds bind. Offline fallback: `assets/offline_home_config.json` (JAPA + Bajane + About Us). Replace placeholder `google-services.json` with a real project file.

## Recent changes (last 10)

1. **2026-12-07** — Japa Tracker: RTDB `config/whatsapp` (message + auto redirect T/F); success dialog with Share on WhatsApp; admin editor. Risk: Medium.
2. **2026-08-19** — `linktype` 5: YouTube (16:9 / Shorts 9:16) and Instagram Reel in-app player. Risk: Low.
2. **2026-08-19** — Admin autosuggest for link type / `ALL##REDIRECT##…` / T/F; inbox add-edit-delete; popup `banner_id`. Risk: Medium.
3. **2026-08-19** — STARTJAPA + phone Continue always sets ForceStart; complete shows name/mobile/count submit only for tracked STARTJAPA japas. Risk: Low.
4. **2026-08-19** — Popup banner consumed per `banner_id` (close or STARTJAPA); Room `startJapaId` + “Japa Tracked” on STARTJAPA japas. Risk: Medium.
5. **2026-08-16** — Admin sends show tray on live clients; inbox taps no longer duplicate rows (stable `notifyid`). Risk: Low.
6. **2026-08-14** — Broadcast push: FCM topic `all_users`, shared inbox `notifications/all`, admin form sends to all users. Risk: Medium.
7. **2026-08-08** — User journey & guide: `docs/USER_GUIDE.md` (japa, banner, feeds, events, inbox, login, privacy). Risk: Low.
8. **2026-08-08** — Push queue: user UID dropdown from RTDB users; Send now vs Schedule + datetime. Risk: Low.
9. **2026-08-07** — Admin side menu RoleGate; events CMS; Super Admin push form fields + `fcmToken` on queue. Risk: Medium.
10. **2026-08-07** — FCM tray tap: Splash/DeepLinking forward payload; DeeplinkHandler upserts inbox + routes. Risk: Medium.

## Known risks

- Placeholder Firebase project — Auth/Firestore/FCM will fail until real `google-services.json`.
- Custom claims not yet synced from Cloud Functions (Firestore role field only).
- Push still queues to `push_queue` (no Cloud Function FCM drain yet). Admin tray works on live clients via RTDB watcher; killed apps still need Console topic `all_users` or a CF.
- RTDB rules for `notifications/all` must be published or shared inbox reads fail.
- Feed like/dislike/comments not implemented.
- Legacy `ui.MainActivity` still present but not launcher / not post-login.
- Some dialog binding expressions still concatenate English (e.g. completed-japa summary line).

## Open follow-ups

- Replace `app/google-services.json`; follow `FIREBASE_SETUP.md`; deploy `firestore.rules` and `database.rules.json`.
- Wire LoginActivity to Firebase Auth; seed first Superadmin.
- Optional `values-night` palette if product wants branded dark colors beyond Material defaults.
- Cloud Function to drain `push_queue` → FCM topic `all_users`; feed interactions for User role.
- Remove or fully retire `ui.MainActivity` once verified.
