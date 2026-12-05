# Play Store Upload & Release Document

**Product:** SYS APP (Shri Suryanarayana Nāma Japa & GYS community shell)  
**Application ID:** `com.shreeramarchakaru.ssdyysbsklbgapp`  
**Current build (Gradle):** versionCode `1`, versionName `1.0.0`  
**Min SDK:** 24 | **Target SDK:** 36 | **Orientation:** Portrait only  
**Document purpose:** End-to-end guide for Google Play Console listing, policy declarations, assets, and production upload.  
**Last updated:** December 2026

**Related:** [USER_GUIDE.md](USER_GUIDE.md) · [PUSH_NOTIFICATIONS.md](PUSH_NOTIFICATIONS.md) · [privacy-policy.html](privacy-policy.html) · `database.rules.json` · `rtdb_seed.json`

---

## 1. App overview (for reviewers)

Single-activity shell (`HSVJMainActivity`) with:

| Module | Summary |
|--------|---------|
| **Home** | Hero, carousel banners, Quick Access grid, embedded **Japa analytics dashboard** (when enabled), feeds |
| **Japa (local)** | Room-backed counter; default template: **ಶ್ರೀ ಸೂರ್ಯನಾರಾಯಣ ನಾಮ ಜಪ** |
| **Japa Tracker** | Admin-oriented Activity: search/update **Koti Nāma Japa** participants in Firebase RTDB |
| **Japa Dashboard** | Live RTDB analytics (charts, KPIs, leaderboards) — full screen or Home embed |
| **Side menu / deeplinks** | `ALL##REDIRECT##…` routing (JAPA, JAPADASHBOARD, JAPATRACKER, ADMIN, etc.) |
| **Admin Hub** | Role-gated CMS: hero, banners, quick menu, side menu, feeds, popup, push queue, users |
| **Auth & push** | Optional Firebase Auth; FCM + RTDB notification inbox; encrypted prefs for profile |

**Data:** Firebase Realtime Database (primary), Room (local japa), EncryptedSharedPreferences (profile keys). **No Google Sheets / Apps Script** in the shipped app for registration or tracker sync.

---

## 2. Short description (Play Console — max 80 characters)

**Recommended (78 chars):**

```
Nāma japa counter, koti tracker, community home, and push updates — multilingual.
```

**Alternatives:**

```
Count śrī Sūryanārāyaṇa japa offline. Koti dashboard, feeds, and GYS inbox.
```
*(74 chars — adjust spelling for store policy)*

```
Spiritual japa app with Firebase home, analytics dashboard, and admin tools.
```
*(76 chars)*

---

## 3. Long description (Play Console — max 4000 characters)

Copy and localize (EN primary; HI/KN in-app strings exist):

```
SYS APP supports your śrī Sūryanārāyaṇa nāma japa practice and keeps you connected with GYS community updates — in one focused, portrait Android app.

PRACTICE
• Default japa: Śrī Sūryanārāyaṇa Nāma Japa (ಓಂ ಶ್ರೀ ಸೂರ್ಯನಾರಾಯಣಾಯ ನಮಃ)
• Sankalp → tap counter → complete → local history (works offline)
• Custom count increment and screen timeout in Settings
• Campaign “Start Japa” flow: phone entry → new japa session → optional koti tracking

HOME & NAVIGATION
• Hero image, promotional banners, Quick Access shortcuts
• Japa analytics dashboard on Home (when enabled in Firebase config)
• Role-based feeds and static pages (About Us, events, privacy)
• Side drawer: Japa, Japa analytics, Japa Tracker (roles), Admin (roles), language

KOTI NĀMA JAPA
• Japa Tracker (authorised roles): find participants by phone, view/update weekly counts in Firebase
• Japa Dashboard: grand totals, weekly trends, gender/area/age breakdowns, top contributors (live RTDB data)

STAY INFORMED
• Notification inbox and tray alerts (Firebase Cloud Messaging)
• Broadcast and personal notification deeplinks open the right in-app screen
• Optional email sign-in for profile, FCM token sync, and role-based menus

ADMIN (AUTHORISED ROLES ONLY)
• Manage home_common (banners, quick menu, side menu, japa_dashboard visibility)
• Feeds, popup banners, push queue, force-update config, user list

LANGUAGES
English, Hindi, and Kannada.

PRIVACY & OFFLINE
• Everyday japa counts stay on your device (Room database)
• Home layout is cached; offline asset fallback when the network fails
• Internet required for login, feeds, dashboard, tracker writes, and push
• HTTPS only (cleartext disabled)

Permissions: Internet, network state, notifications (Android 13+), wake lock for FCM.

Download SYS APP and practice with clarity and devotion.
```

---

## 4. Content rating (IARC) — review points

Complete the Play Console questionnaire honestly:

| Topic | Typical declaration for this app |
|-------|----------------------------------|
| Violence | None |
| Sexuality | None |
| Language | None / infrequent (community text in feeds) |
| Controlled substances | None |
| Gambling | None |
| User-generated content | **Yes (limited)** — admin-published feeds/notifications; no public UGC posting by end users |
| Location sharing | No |
| Personal info | Email, phone (optional login & tracker admin flows) |
| Religious content | **Yes** — spiritual / devotional purpose |

**Notes for reviewer:**

- Admin-uploaded HTML in feeds/events may contain external links (YouTube, PDF, WebView). Ensure production content is appropriate before release.
- Japa Tracker may expose participant name/phone to **admin/superadmin** roles only (app + RTDB rules).

---

## 5. Data safety (Play Console) — review points

Declare aligned with [privacy-policy.html](privacy-policy.html) and actual code paths.

### 5.1 Data collected (typical declarations)

| Data type | Collected? | Purpose | Shared? | Encrypted in transit | User can delete |
|-----------|------------|---------|---------|----------------------|-----------------|
| Email | Optional (Auth) | Account | Firebase Google | Yes (TLS) | Request / in-app account |
| Phone number | Optional (profile, tracker, STARTJAPA) | Profile, koti japa | Firebase project only | Yes | Admin/user per policy |
| Name | Optional | Profile, participants | Firebase | Yes | Per policy |
| App interactions (Analytics) | Yes | Firebase Analytics screen events | Google | Yes | N/A |
| Device IDs (FCM token) | Yes | Push | Firebase | Yes | Logout / reinstall |
| Crash logs | If enabled (Firebase Crashlytics — confirm build) | Stability | Google | Yes | N/A |

### 5.2 Data NOT collected by app (current scope)

- No Google Sheets registration or sheet API in APK  
- Profile photos: local device storage (not uploaded in current version)  
- No precise location  
- No contacts / SMS read (WhatsApp share uses `ACTION_VIEW` with user-chosen app)

### 5.3 Security practices

- `usesCleartextTraffic="false"`  
- EncryptedSharedPreferences for sensitive prefs (see `SharedPref` / Constants)  
- RTDB rules: public read only where intended (`home_common`, `notifications/all`, `koti_nama_japa_2026/participants` read — **verify rules before release**)

### 5.4 Data safety checklist (Console)

- [ ] Privacy policy URL is **public HTTPS** and matches declarations  
- [ ] Account deletion process documented (email or in-app if available)  
- [ ] “Data is encrypted in transit” = Yes  
- [ ] “Users can request deletion” answered per your organisation policy  
- [ ] No undeclared SDK data collection (review Firebase BOM in `app/build.gradle.kts`)

---

## 6. Required store assets

| Asset | Spec | Project reference |
|-------|------|-------------------|
| App icon | 512×512 PNG, 32-bit | `app/src/main/res/mipmap-*` |
| Feature graphic | 1024×500 PNG/JPG | Create marketing asset |
| Phone screenshots | Min 2; 16:9 or 9:16, max dimension 3840px | Capture: Home, Japa counter, Dashboard, Tracker (admin), Login |
| 7-inch / 10-inch tablet | Optional (app is phone-first portrait) | Skip or use phone frames |
| Promo video | Optional | YouTube link |

**Screenshot storyboard (recommended order):**

1. Home — hero, banners, Quick Access, embedded dashboard  
2. Japa counter — mantra + count  
3. Japa Dashboard — KPI cards + chart  
4. Side menu — navigation items  
5. Notification inbox  
6. Japa Tracker (blur PII in public store shots)  
7. Settings / language

---

## 7. Release notes (template)

**Version 1.0.0 (versionCode 1)**

```
• Śrī Sūryanārāyaṇa nāma japa counter with sankalp and local history
• Home screen with banners, Quick Access, feeds, and optional Japa analytics dashboard
• Koti Nāma Japa: Japa Tracker and live Japa Dashboard (Firebase)
• Push notifications and in-app inbox with deeplinks
• Side menu navigation: Japa, analytics, tracker, events, About Us
• Admin Hub for authorised roles (home, feeds, popup, push)
• English, Hindi, and Kannada
• Offline japa counting with cached home layout
```

---

## 8. Play Console review before Internal testing

Complete **before** uploading the first AAB to an internal testing track:

### 8.1 App identity

- [ ] Application ID matches signed AAB: `com.shreeramarchakaru.ssdyysbsklbgapp`  
- [ ] Store listing **title** matches brand decision (`SYS APP` vs marketing name)  
- [ ] Default language and translations planned for listing (EN minimum)

### 8.2 Policy & compliance

- [ ] Privacy policy URL live  
- [ ] Data safety form submitted (draft → review)  
- [ ] Content rating certificate obtained  
- [ ] Target audience / children: **not designed for children** unless explicitly declared  
- [ ] News / health claims: none; spiritual content only

### 8.3 App access (review credentials)

Provide for Google reviewers if login is required for any path:

- [ ] Test **guest** path documented (Home, Japa without login)  
- [ ] Test **user** account (email/password)  
- [ ] Test **admin** account for Admin Hub + Japa Tracker write  
- [ ] Instructions: how to open Japa Dashboard (side menu → Japa analytics)

### 8.4 Technical release settings

- [ ] **App signing:** Play App Signing enabled; upload key secure  
- [ ] **Release bundle:** `bundleRelease` AAB (not APK for production track)  
- [ ] **Version code** incremented from any prior Play upload (note: local `release/output-metadata.json` may show older code `6` — align Gradle before upload)  
- [ ] ProGuard/R8 mapping file uploaded for crash deobfuscation  
- [ ] `POST_NOTIFICATIONS` permission justification in Console if prompted

### 8.5 Firebase / backend (Console-external but blocking)

- [ ] Production `google-services.json` in `app/` (not placeholder)  
- [ ] RTDB rules published (`database.rules.json`)  
- [ ] Email/Password Auth enabled + SHA-1/256 in Firebase Console  
- [ ] FCM: `all_users` topic strategy documented  
- [ ] `home_common/japa_dashboard` + side menu `JAPADASHBOARD` in RTDB (see `rtdb_seed.json`)

---

## 9. Pre-submission checklist (app + build)

### 9.1 Must complete on app side before release

| # | Item | Status |
|---|------|--------|
| 1 | Replace placeholder Firebase config; verify Auth + RTDB + FCM on release build | ☐ |
| 2 | Publish RTDB rules; confirm tracker **write** requires admin/superadmin | ☐ |
| 3 | Seed RTDB: `home_common`, feeds, `app_config`, at least one admin user role | ☐ |
| 4 | Confirm **no** `script.google.com` / sheet URLs in live `home_common` menus | ☐ |
| 5 | Bump `versionCode` / `versionName` in `app/build.gradle.kts` | ☐ |
| 6 | Run `assembleRelease` / `bundleRelease`; fix R8 issues | ☐ |
| 7 | Align store branding (app label `SYS APP`, descriptions, in-app Gayatri legacy strings/drawables) | ☐ |
| 8 | Host privacy policy; link in Play Console and in-app About/privacy deeplink | ☐ |
| 9 | Internal test on physical devices API 24–36; notification permission on 33+ | ☐ |
| 10 | Verify Japa Dashboard on Home + side menu on release build | ☐ |
| 11 | Remove debug-only logging of PII in production (audit `LogUtils` usage) | ☐ |
| 12 | Optional: Cloud Function to drain `push_queue` if scheduled push required | ☐ |

### 9.2 Upload steps (production path)

1. `./gradlew bundleRelease`  
2. Play Console → **Testing → Internal testing** (first) → Create release → Upload AAB  
3. Add release notes; save → Review release → Roll out to internal testers  
4. After sign-off ([INTERNAL_TESTING_REVIEW_AND_FEEDBACK.md](INTERNAL_TESTING_REVIEW_AND_FEEDBACK.md)) → Promote to closed/open/production per policy  

### 9.3 Post-upload monitoring

- [ ] Vitals: crashes, ANRs (first 48 hours)  
- [ ] Firebase Analytics: key screens (Home, JapaDashboardFragment, MainJapaTrackerActivity)  
- [ ] RTDB usage and rule denials in Firebase Console  
- [ ] User reports via internal tester feedback form

---

## 10. Deeplink & menu reference (for store “instructions” field)

**In-app redirect format:** `ALL##REDIRECT##<PAGE>[##<EXTRA>]`

| Page token | Behaviour |
|------------|-----------|
| `JAPA` | Local japa host |
| `JAPADASHBOARD` | Full-screen analytics |
| `JAPADASHBOARD##HOME` | Home + scroll to dashboard |
| `JAPATRACKER` | Tracker Activity |
| `ADMIN` | Admin Hub |
| `STARTJAPA` | Phone dialog → new japa |
| `INBOX` | Notification inbox |
| `Details##about_us` | Static content page |

**Custom URL scheme:** `gayatri://app?...` via `DeepLinking` activity (document test URLs for QA).

---

## 11. Contact & ownership (fill before submit)

| Field | Value |
|-------|-------|
| Developer name | _[Organisation]_ |
| Support email | _[support@]_ |
| Website | _[optional]_ |
| Physical address | _[if required for policy]_ |

---

*End of Play Store Upload & Release Document*