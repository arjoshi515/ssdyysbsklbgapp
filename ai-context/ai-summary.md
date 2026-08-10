# AI Summary

## Current project state

Firebase-oriented Android shell on `HSVJMainActivity` with edge-to-edge system-bar insets. **Data:** Realtime Database SDK — `home_common` (sections 1–3 + side menu), separate `feeds/{roleid}`, `notifications/{userid}`, `popup_banner/{roleid}`, top-level static pages (`about_us`, `privacy_policy`) via `ALL##REDIRECT##Details##{key}`, `app_config`. **Push:** FCM → tray + `notifications/{userid}` inbox; tray/Splash tap → `DeeplinkHandler` (route + upsert read). Docs: `docs/PUSH_NOTIFICATIONS.md`, end-user guide `docs/USER_GUIDE.md`. Home shows full-screen shimmer until config+feeds bind. Offline fallback: `assets/offline_home_config.json` (JAPA + Bajane + About Us). Replace placeholder `google-services.json` with a real project file.

## Recent changes (last 10)

1. **2026-08-08** — User journey & guide: `docs/USER_GUIDE.md` (japa, banner, feeds, events, inbox, login, privacy). Risk: Low.
2. **2026-08-08** — Push queue: user UID dropdown from RTDB users; Send now vs Schedule + datetime. Risk: Low.
3. **2026-08-07** — Admin side menu RoleGate; events CMS; Super Admin push form fields + `fcmToken` on queue. Risk: Medium.
4. **2026-08-07** — FCM tray tap: Splash/DeepLinking forward payload; DeeplinkHandler upserts inbox + routes. Risk: Medium.
5. **2026-08-05** — Push/inbox docs + mark-read response contract; tray tap marks read. Risk: Low.
6. **2026-08-04** — Android 16 status-bar insets, home shimmer, offline JAPA/Bajane/About Us. Risk: Medium.
7. **2026-07-31** — Banner flow: phone → Japa selection → new Gayatri → Sankalp. Risk: Low.
8. **2026-07-31** — Details list pages (`upcomming_events` + `FeedsAdapter`). Risk: Low.
9. **2026-07-31** — Banner STARTJAPA → phone → Sankalp; once-per-`banner_id`; ForceStart only from banner. Risk: Medium.
10. **2026-07-28** — Home overlay vs non-Home spacing, drawer language/version/GYS, DayNight theme attrs, string localization sync. Risk: Medium.

## Known risks

- Placeholder Firebase project — Auth/Firestore/FCM will fail until real `google-services.json`.
- Custom claims not yet synced from Cloud Functions (Firestore role field only).
- Push still queues to `push_queue` (no Cloud Function FCM drain yet).
- Feed like/dislike/comments not implemented.
- Legacy `ui.MainActivity` still present but not launcher / not post-login.
- Some dialog binding expressions still concatenate English (e.g. completed-japa summary line).

## Open follow-ups

- Replace `app/google-services.json`; follow `FIREBASE_SETUP.md`; deploy `firestore.rules`.
- Wire LoginActivity to Firebase Auth; seed first Superadmin.
- Optional `values-night` palette if product wants branded dark colors beyond Material defaults.
- Cloud Function to drain `push_queue` → FCM; feed interactions for User role.
- Remove or fully retire `ui.MainActivity` once verified.
