# Closed testing — commit scope & review guide

**App:** Gayatri Japa / GYS (`com.shreeramarchakaru.gysrayarmattapp`)  
**Branch:** `dev_gys_26072026`  
**Build (gradle):** `versionName` **1.0.0** · `versionCode` **4**  
**Doc date:** 2026-08-05  
**Audience:** QA / closed testers / release reviewer  

Related docs: [FIREBASE_SETUP.md](../FIREBASE_SETUP.md) · [PUSH_NOTIFICATIONS.md](PUSH_NOTIFICATIONS.md)

---

## 1. Purpose

Use this document to:

1. Know **what is in scope** for the next closed-test build (Play Console / internal APK).  
2. Run a **structured review checklist** before and during closed testing.  
3. Track **pass / fail / blocked** for sign-off.

---

## 2. Commit & build status (as of doc date)

### Already on remote branch (prior commits)

Core Firebase shell, home, japa flows, banner force-start, feeds, content pages, admin enqueue, FCM service, inbox UI, etc. (see git history on `dev_gys_26072026`).

### Local changes ready for the closed-test commit (not all may be committed yet)

Confirm with `git status` before uploading the AAB/APK.

| Area | Changes |
|------|---------|
| Android 15/16 UI | Edge-to-edge status-bar spacer on toolbar; nav-bar padding; drawer header inset |
| Home loading | Full-screen shimmer until home config + feeds load |
| Offline | Default **JAPA** + **Bajane** menus; **About Us** in side menu (`offline_home_config.json` + repo defaults) |
| Push / inbox | Mark-read returns `status_code` / `status_desc`; tray tap marks read; read status preserved on FCM redelivery |
| Docs | `docs/PUSH_NOTIFICATIONS.md`, this review doc; ai-context + `FIREBASE_SETUP.md` updates |
| Dependency | Facebook Shimmer |

### Artifacts (do **not** commit unless release process requires)

- `apk/release/*.apk`, `app/release/*.aab`, `baselineProfiles/` — treat as build outputs, not source.

### Pre-upload checklist (release owner)

- [ ] Real `app/google-services.json` for the production/test Firebase project  
- [ ] RTDB rules published (`database.rules.json`)  
- [ ] Seed / live `home_common`, `feeds/{roleid}`, `notifications` as needed  
- [ ] `versionCode` bumped if Play already has code `4`  
- [ ] Release AAB signed with upload key  
- [ ] Closed-testing track testers email list updated in Play Console  
- [ ] Source changes committed & pushed (or tagged) for the exact binary under test  

Suggested tag (example): `closed-test-1.0.0-4`

---

## 3. Test environment

| Item | Recommendation |
|------|----------------|
| Track | Play Console → **Closed testing** (or internal) |
| Devices | At least one **Android 14**, one **Android 15/16** (status bar), one small phone |
| Network | Wi‑Fi online + **airplane / offline** pass |
| Accounts | Guest browse; logged-in user; optional admin/superadmin |
| Language | English + one of hi/kn if localized strings ship |

---

## 4. Review checklist — must pass

Mark each: **Pass** / **Fail** / **N/A** / **Blocked**.

### 4.1 Launch & shell

| # | Case | Steps | Expected |
|---|------|-------|----------|
| L1 | Cold start | Kill app → launch | Splash → Home; no crash |
| L2 | Status bar (API 35+) | Open Home on Android 15/16 | Toolbar icons **below** status bar; not overlapped |
| L3 | Non-home header | Open Profile / Inbox / About | Solid toolbar + status area aligned; back works |
| L4 | Drawer | Open menu | Profile header not under status bar; version + language visible |

### 4.2 Home

| # | Case | Steps | Expected |
|---|------|-------|----------|
| H1 | Shimmer | Clear data or slow network → open Home | Full-screen shimmer, then content |
| H2 | Online content | Home with network | Hero, banners, menu, feeds populate |
| H3 | Offline menus | Airplane mode (fresh install or cleared cache) → Home | Menu shows **JAPA** + **Bajane**; side menu has **About Us** |
| H4 | Banner carousel | Swipe banners | Peek/dots; auto-scroll if multiple |
| H5 | Menu actions | Tap JAPA / Bajane / others | Correct deeplink (japa / PDF / web) |

### 4.3 Japa flow

| # | Case | Steps | Expected |
|---|------|-------|----------|
| J1 | Start japa | Home → JAPA → select → Sankalp → count | Flow completes; count updates |
| J2 | Banner force-start | Trigger home popup STARTJAPA (if configured) | Phone → new Gayatri (Japa Tracked) → Sankalp; popup never returns for that `banner_id` (start or close) |
| J3 | History | Toolbar history (from japa host) | History list opens |

### 4.4 Content & side menu

| # | Case | Steps | Expected |
|---|------|-------|----------|
| C1 | About Us | Drawer → About Us | Details page loads (online) |
| C2 | Upcoming events | If menu item present | List page + feed-style rows |
| C3 | Feeds | Home feed image | Feed details |

### 4.5 Push & inbox

| # | Case | Steps | Expected |
|---|------|-------|----------|
| P1 | Permission | First launch Android 13+ | Notification permission prompt; grant |
| P2 | Token | Login / open app | `users/{uid}/fcmToken` set in RTDB (or Logcat `FCM token=`) |
| P3 | Receive push | Send data payload from Console (see PUSH_NOTIFICATIONS.md) | Tray notification; inbox row `status=1` |
| P4 | Tray tap | Tap notification | Deeplink opens; inbox row becomes `status=2` |
| P5 | Inbox UI | Toolbar bell | List matches RTDB; Unread/Read label |
| P6 | Inbox tap | Tap unread row | Marks read (`status=2`); navigates by `linktype` |
| P7 | Image push | `type=image` + `imagepath` | Big-picture style where supported |

Payload to use for P3–P7:

```json
{
  "notifytype": "update",
  "notifyid": "1008",
  "imagepath": "https://lh3.googleusercontent.com/d/1cxkyh9-NZ01DZQgQh0fl-BaknMhyy_sF",
  "linkurl": "ALL##REDIRECT##JAPA",
  "linktype": "1",
  "code": "adminconfig",
  "type": "image",
  "title": "JAPA",
  "message": "updated news"
}
```

### 4.6 Auth / profile (if enabled in this build)

| # | Case | Steps | Expected |
|---|------|-------|----------|
| A1 | Login | Profile → login | Returns to shell; drawer name/mobile |
| A2 | Language | Drawer → Language | Preference applied; UI strings update where localized |

### 4.7 Regression / smoke

| # | Case | Steps | Expected |
|---|------|-------|----------|
| R1 | Rotate / recreate | Rotate on Home / Japa | No crash; state acceptable |
| R2 | Back stack | Deep screen → back | Returns without blank container |
| R3 | Force update | If `app_config.min_version_code` > installed | Dialog; Update / policy as configured |

---

## 5. Known limitations (do not file as new regressions)

| Item | Notes |
|------|--------|
| Admin **Push** enqueue | Writes `push_queue` + inbox; **does not** auto-send FCM |
| Feed like / comments | Not implemented |
| About Us offline body | Menu entry offline OK; page content needs RTDB |
| Placeholder Firebase | Wrong `google-services.json` → Auth/FCM/RTDB fail |
| Legacy `ui.MainActivity` | Not the launcher; ignore unless deep-linked |

---

## 6. Closed testing — Play Console notes

1. Upload **AAB** to Closed testing track.  
2. Add tester emails (or Google Group).  
3. Testers: opt-in link → install from Play (or sideload signed APK if internal-only).  
4. Collect: device model, Android version, screenshot + steps for failures.  
5. Blockers for production: crash on launch, status-bar overlap on ship devices, broken japa start, push crash, login data loss.

---

## 7. Sign-off

| Role | Name | Date | Build (versionCode / SHA or tag) | Result |
|------|------|------|----------------------------------|--------|
| Dev | | | | Ready / Not ready |
| QA | | | | Pass / Fail |
| Product | | | | Approve closed track / Hold |

**Build under test:** _______________________  
**Notes / failed cases:** _______________________  

---

## 8. Quick smoke (15 minutes)

1. Install → Home shimmer → content.  
2. Android 15/16: toolbar not under status bar.  
3. Airplane: JAPA + Bajane + About Us in drawer.  
4. JAPA → Sankalp → count once.  
5. Send one FCM data push → tray + inbox unread → tap → read + open Japa.  
6. Drawer language + version visible.

If all six pass, build is fit for wider closed testers.
