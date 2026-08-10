# GYS APP — Play Store Listing & Product Documentation

**Package:** `com.shreeramarchakaru.gysrayarmattapp`  
**Version:** 1.0 (versionCode 1)  
**Orientation:** Portrait only  
**Last updated:** July 2026

**End-user journey & how-to guide:** [docs/USER_GUIDE.md](docs/USER_GUIDE.md)

---

## 1. App summary (how it works)

**GYS APP** is a spiritual companion app for Gayatri japa practice and community updates from GYS (Gayatri Yajna / related organisational content).

### High-level flow

```
Splash → Home (browse as guest or signed-in user)
  ├─ Home: hero, banners, quick menu, role-based feeds, popup banners
  ├─ Japa: select mantra → sankalp → count locally → history
  ├─ Force-start japa (deeplink / campaign): phone lookup → count → submit to sheet
  ├─ Profile / Settings: name, phone, email, role, local photo, language, increment
  ├─ Notifications inbox (FCM + in-app)
  ├─ Japa Tracker list (search sheet records)
  └─ Admin (admin / superadmin only): CMS for home, feeds, push, force update, users
```

### Core systems

| Area | How it works |
|------|----------------|
| **Home & menus** | Loaded from Firebase Realtime Database; cached locally; falls back to bundled offline config if needed |
| **Auth** | Optional Firebase Auth (email/password). Register creates a `user` profile in RTDB. Guests can browse Home |
| **Local japa** | Counts and sessions stored in Room database on device; works offline |
| **Force-start japa** | Phone search / submit via HTTPS Google Apps Script linked to a spreadsheet |
| **Push** | Firebase Cloud Messaging; token saved to RTDB under the user; inbox stored in RTDB |
| **Force update** | Admin sets `app_config` in RTDB; app compares `min_version_code` with installed version and can open Play Store |
| **Languages** | English, Hindi, Kannada |
| **Analytics** | Firebase Analytics — screen views only |

---

## 2. Play Store — Short description

**Limit: 80 characters** (including spaces). Use one of these:

### Recommended (79 characters)

```
Gayatri japa counter, community updates, and GYS notifications — offline ready.
```

### Alternatives

```
Count Gayatri japa offline. Get GYS feeds, banners, and push updates.
```
*(72 characters)*

```
Spiritual japa tracker with GYS home feeds, inbox, and multilingual support.
```
*(77 characters)*

---

## 3. Play Store — Full description

**Limit: 4000 characters.** Copy below as-is (approx. 2,450 characters).

```
GYS APP helps you practice Gayatri japa with a simple, focused counter and stay connected with GYS community updates — all in one portrait-friendly Android app.

FEATURES
• Gayatri japa counter — set your sankalp, tap to count, and track daily progress
• Local japa history — review past sessions and remarks on your device
• Customisable increment — change how many counts are added per tap in Settings
• Home dashboard — hero image, banners, quick menu, and role-based feeds
• Push notifications & inbox — receive important updates from GYS
• Multilingual — English, Hindi, and Kannada
• Optional account — sign in with email to sync your profile and role-based content
• Japa Tracker — look up campaign / sheet records when enabled by GYS
• Admin tools (authorised roles only) — manage home content, feeds, and updates

BENEFITS
• Stay consistent in your japa practice with a clean, distraction-free counter
• Keep your counts private on the device for everyday practice
• See GYS news, banners, and menus without leaving the app
• Get notified when something important is shared
• Use the app in your preferred language
• Continue basic japa counting even when you are offline

PRIVACY
• We collect only what is needed to run the app (see Data safety in Play Console)
• Account email and phone are used for Firebase Authentication and your profile
• Profile photos stay on your device (not uploaded to our servers in this version)
• We do not sell your personal information
• You can use Home as a guest; login is optional for browsing community content
• Network traffic uses HTTPS; cleartext HTTP is disabled

OFFLINE SUPPORT
• Japa counting, sessions, and settings are stored locally (Room database)
• Home configuration is cached and can fall back to a built-in offline layout
• Profile photo and language preference are stored on the device
• Feeds, login, push delivery, and campaign sheet lookup need an internet connection

Permissions used:
• Internet — load content, sign in, and sync when online
• Notifications — show push messages (asked on Android 13+)

GYS APP is portrait-only for a calm, focused experience.

Download GYS APP and begin your japa practice with devotion and clarity.
Om Bhur Bhuvah Swaha.
```

---

## 4. Features (checklist for listing / website)

1. **Gayatri japa counter** with sankalp and local history  
2. **Adjustable tap increment** in Settings  
3. **Home** with hero, banners, quick actions, side menu  
4. **Role-based feeds** (user / admin / superadmin content paths)  
5. **Optional Firebase email login & profile** (name, email, phone, role)  
6. **Local profile photo** via system gallery picker  
7. **FCM push + in-app notification inbox**  
8. **Force-update prompt** when a newer store version is required  
9. **Deeplinks** (`gayatri://app/…`) for japa, inbox, admin, web, PDF, STARTJAPA  
10. **Force-start japa campaign flow** (phone → count → submit)  
11. **Japa Tracker** activity for sheet-backed records  
12. **Languages:** English, Hindi, Kannada  
13. **Portrait lock** on all screens  
14. **Admin CMS** for authorised users (home, feeds, push queue, users, force update)

---

## 5. Benefits

- Consistent spiritual practice with a simple counter  
- Local-first japa data for privacy and offline use  
- Organised GYS community content in one place  
- Timely push updates without needing another channel  
- Inclusive language support (EN / HI / KN)  
- Guest browsing of Home without forcing registration  

---

## 6. Privacy (user-facing summary)

| Topic | Statement for users |
|-------|---------------------|
| Account | Email/password via Firebase Auth; profile (name, email, phone, role) in Firebase Realtime Database |
| Photos | Chosen from gallery and saved only on the device (`profile_photo.jpg`); not uploaded in current release |
| Notifications | FCM token stored with your user profile so we can send you messages |
| Analytics | Firebase Analytics records which screens are opened (no advertising ID collected by our code) |
| Campaign japa | If you join a force-start / tracker flow, name and phone (and related sheet fields) are sent to GYS’s secure Google Apps Script endpoint |
| Sale of data | We do not sell personal data |
| Guest mode | You can open Home without signing in |

**Suggested privacy policy URL content** should cover the same points (host on your website; Play requires a URL).

---

## 7. Offline support

| Works offline | Needs network |
|---------------|---------------|
| Local japa count / history / settings | Sign-in / register |
| Cached or bundled home layout | Live feeds & banners refresh |
| Language preference | FCM push delivery |
| Local profile photo | Force-start sheet search & submit |
| | Admin CMS writes |
| | Force-update check (RTDB `app_config`) |

---

## 8. Data safety (Play Console answers)

Google asks whether the app **collects** certain data. Answer based on **this codebase**:

### Does the app collect…?

| Data type | Collect? | Answer detail for Play Console |
|-----------|----------|--------------------------------|
| **Email** | **Yes** | Collected for Firebase Authentication and stored in user profile (RTDB). Purpose: Account management. Optional for guests browsing Home. |
| **Phone** | **Yes** | Collected at registration / profile; stored in RTDB and local encrypted prefs. Also used in force-start / Japa Tracker sheet flows. Purpose: Account management / App functionality. |
| **Photos** | **No** *(current release)* | Profile image is picked and saved **only on device**. Not uploaded to Firebase Storage or our servers. Do **not** declare Photos as collected unless you later enable cloud upload. |
| **Device ID** | **No** *(Android ID / Advertising ID)* | App code does **not** read `ANDROID_ID` or Advertising ID. |
| **Analytics** | **Yes** | **Firebase Analytics is enabled.** App logs `screen_view` (screen name / class). Google may also collect standard Analytics diagnostics. Purpose: Analytics. Linked to user’s Google account via Firebase — declare as collected and processed by Google. |

### Related data you should also declare (recommended)

| Data type | Collect? | Notes |
|-----------|----------|-------|
| **Name** | Yes | Display name in profile / RTDB |
| **Other user IDs** | Yes | Firebase Auth UID |
| **App interactions** | Yes | Screen views via Analytics |
| **Crash logs** | No* | No Crashlytics dependency found (*re-check if you add it later*) |
| **Device or other IDs → FCM registration token** | Yes (as “Other user IDs” or device/other IDs per Play’s taxonomy) | Token synced to RTDB `users/{uid}/fcmToken` for push |

### Data sharing

| Shared with | What | Why |
|-------------|------|-----|
| **Google (Firebase)** | Auth, RTDB profile, FCM token, Analytics screen views | App functionality, messaging, analytics |
| **GYS Google Apps Script / Sheet** | Name, phone, japa count, related campaign fields when using tracker / force-start | App functionality (campaign japa) |

### Encryption & deletion (typical answers)

- Data is encrypted in transit (HTTPS / TLS).  
- User can request account deletion via your support / privacy process (implement admin or support flow if not already public).  
- Local japa data can be cleared by uninstalling the app.

### Permissions (for Data safety / App content)

- `INTERNET`  
- `ACCESS_NETWORK_STATE`  
- `WAKE_LOCK`  
- `POST_NOTIFICATIONS` (runtime on Android 13+)  
- **No CAMERA** permission (gallery picker only)

---

## 9. Firebase Analytics — how to answer

**Q: Does your app use Firebase Analytics?**  
**A: Yes.**

**What is logged today**

- Event: `screen_view`  
- Params: `screen_name`, `screen_class`  
- Triggered from base activities/fragments and main screens  

**What is not logged today**

- No custom purchase / login / japa-count business events found in code  
- No advertising ID collection in app code  

In Play Console Data safety → **App activity → App interactions** (and Analytics-related sections): mark **Yes, collected**, purpose **Analytics**, shared with **Google**.

---

## 10. Technical reference (for developers)

| Item | Value |
|------|--------|
| Application ID | `com.shreeramarchakaru.gysrayarmattapp` |
| Min / Target SDK | 24 / 36 |
| Release build | R8 minify + shrinkResources; `debuggable false` |
| Local DB | Room `japa_database` |
| Prefs | EncryptedSharedPreferences |
| Backend | Firebase Auth, Realtime Database, FCM, Analytics |
| External API | Google Apps Script (`ApiClient`) HTTPS |
| Deeplink scheme | `gayatri://app` |

---

## 11. Play Console checklist (beyond listing text)

- [ ] Privacy policy URL live  
- [ ] Data safety form filled using Section 8  
- [ ] Content rating questionnaire  
- [ ] Target audience & news apps declaration (if asked)  
- [ ] Upload **signed** AAB (`bundleRelease`) — unsigned APK is not enough  
- [ ] Screenshots (phone, portrait)  
- [ ] Feature graphic / icon  
- [ ] Confirm store listing short + full description character limits after paste  

---

*This document matches the current app implementation. Update Sections 8–9 if you add Firebase Storage photo upload, Crashlytics, Advertising ID, or new Analytics events.*
