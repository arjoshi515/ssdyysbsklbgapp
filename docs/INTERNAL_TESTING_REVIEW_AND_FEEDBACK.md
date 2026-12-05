# Internal Testing — Review & Feedback Document

**Application ID:** `com.shreeramarchakaru.ssdyysbsklbgapp`  
**Build under test:** versionName ______ | versionCode ______ | Build type: ☐ debug ☐ release  
**Firebase project:** `ssdyysbsklbgapp-default-rtdb` (confirm in `google-services.json`)  
**Test window:** ____________ to ____________  
**Document purpose:** Structured internal QA before Play Console internal testing track promotion.  
**Companion:** [PLAY_STORE_UPLOAD_RELEASE.md](PLAY_STORE_UPLOAD_RELEASE.md)

---

## 1. Roles & test accounts

| Role | Purpose | Test account (fill) |
|------|---------|---------------------|
| Guest (no login) | Home, Japa, public dashboard read, shared inbox | N/A |
| User | Login, profile, FCM token, personal notifications | ________________ |
| Admin | Japa Tracker write, feeds, partial CMS | ________________ |
| Superadmin | Full home_common, push broadcast, users | ________________ |

**Devices matrix (minimum):**

| Device | API level | Tester | Pass? |
|--------|-----------|--------|-------|
| Phone A | 24–28 | | ☐ |
| Phone B | 33+ (notifications) | | ☐ |
| Phone C | 34–36 | | ☐ |

---

## 2. Issue severity levels

Use when logging defects:

| Level | Definition | Examples |
|-------|------------|----------|
| **S0 Blocker** | Crash, data loss, cannot install, security bypass | RTDB write as guest; app won’t open |
| **S1 Critical** | Core flow broken; no workaround | Japa won’t count; tracker save always fails |
| **S2 Major** | Important feature broken; workaround exists | Dashboard empty with data in Firebase |
| **S3 Minor** | UI/copy/layout; non-blocking | Wrong Kannada string; padding |
| **S4 Trivial** | Cosmetic / nice-to-have | tools:text in layout |

**Release gate:** No open **S0**; no open **S1** without waiver; **S2** documented with fix plan.

---

## 3. Tester feedback format

Copy per issue:

```
ISSUE-ID: IT-____
Date:
Tester:
Build: versionCode ___ / versionName ___
Device: Model ___ / API ___
Role: Guest | User | Admin | Superadmin

Module: Home | Quick Access | Side menu | Deeplink | Japa | Dashboard | Tracker | Admin | Auth | Push | Firebase | Other

Summary: (one line)

Steps to reproduce:
1.
2.
3.

Expected result:

Actual result:

Severity: S0 | S1 | S2 | S3 | S4

Attachments: screenshot / screen recording / Logcat snippet

Workaround (if any):

Retest after fix: Pass ☐  Fail ☐  N/A ☐
```

---

## 4. Play Console checks (before internal track upload)

Complete **in Google Play Console** before or in parallel with device QA:

| # | Console area | Check | Pass ☐ |
|---|--------------|-------|--------|
| C1 | App integrity | App signing configured; upload key backed up | |
| C2 | Internal testing | Tester list created (email/Google groups) | |
| C3 | Store listing | Short + long description drafted (see Play Store doc) | |
| C4 | Privacy policy | URL added and loads on mobile browser | |
| C5 | Data safety | Form filled; matches app behaviour | |
| C6 | Content rating | Questionnaire complete; certificate saved | |
| C7 | App access | Instructions + demo accounts for reviewers | |
| C8 | Ads | Declared “No” unless added later | |
| C9 | Target SDK | Meets Play policy (target 36) | |
| C10 | Version code | Higher than any previous production/internal upload | |

---

## 5. App-side prerequisites (must pass before QA sign-off)

| # | Prerequisite | Owner | Done ☐ |
|---|--------------|-------|--------|
| P1 | Production `google-services.json` | Dev | |
| P2 | `database.rules.json` published to Firebase | Dev | |
| P3 | Email/Password Auth + SHA fingerprints | Dev | |
| P4 | RTDB seeded: `home_common`, `japa_dashboard`, sidemenu `JAPADASHBOARD` | Dev | |
| P5 | At least one superadmin in `users/{uid}/role` | Dev | |
| P6 | Release AAB signed; versionCode bumped | Dev | |
| P7 | No live menu links to Google Sheets / Apps Script | Dev/Content | |
| P8 | Privacy policy hosted; in-app link works | Dev | |
| P9 | Participant data present under `koti_nama_japa_2026/participants` (for dashboard QA) | Dev | |

---

## 6. Master test suites

**Legend:** Pass ☐ | Fail ☐ | Blocked ☐ | N/A ☐

---

### 6.1 Splash & launch

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| L-01 | Cold start | Install → open app | Splash → Home; no crash | ☐ | ☐ | |
| L-02 | Cold start offline | Airplane mode → open | Home loads from cache/assets; shimmer ends | ☐ | ☐ | |
| L-03 | Rotation lock | Rotate device | Portrait locked; no broken layout | ☐ | ☐ | |
| L-04 | Force update | Set `app_config.min_version_code` > installed | Update dialog; Play link works | ☐ | ☐ | |

---

### 6.2 Home screen & Quick Access

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| H-01 | Home layout | Open Home | Hero, banners, Quick Access, feeds visible | ☐ | ☐ | |
| H-02 | Shimmer | Slow network | Loading shimmer; then content | ☐ | ☐ | |
| H-03 | Banner carousel | Swipe banners; wait | Auto-scroll; tap doesn’t crash | ☐ | ☐ | |
| H-04 | Quick Access JAPA | Tap JAPA tile | Opens japa host / counter flow | ☐ | ☐ | |
| H-05 | Quick Access deeplink | Each configured tile | Correct destination per linktype | ☐ | ☐ | |
| H-06 | Feeds list | Scroll feeds | Items load; tap opens details | ☐ | ☐ | |
| H-07 | Popup banner | If `popup_banner` enabled | Shows once per `banner_id`; STARTJAPA works | ☐ | ☐ | |
| H-08 | Japa dashboard embed | `japa_dashboard.show_on_home` = T | Section title + charts visible below Quick Access | ☐ | ☐ | |
| H-09 | Dashboard hidden | `show_on_home` = F | No dashboard block on Home | ☐ | ☐ | |
| H-10 | Role-gated feed | User vs guest roleids | Correct feed set per `feeds/{roleid}` | ☐ | ☐ | |

---

### 6.3 Side menu navigation

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| S-01 | Drawer open | Tap ☰ | Side menu lists items from RTDB | ☐ | ☐ | |
| S-02 | JAPA | Tap JAPA | Japa flow opens | ☐ | ☐ | |
| S-03 | Japa analytics | Tap item with `JAPADASHBOARD` | Full-screen Japa Dashboard | ☐ | ☐ | |
| S-04 | Japa Tracker | Admin → JAPA TRACKER | `MainJapaTrackerActivity` opens | ☐ | ☐ | |
| S-05 | About Us | Tap About | Content details page | ☐ | ☐ | |
| S-06 | Admin Hub | Admin role only | Non-admin does not see or open ADMIN | ☐ | ☐ | |
| S-07 | Language | Change language in drawer | UI strings update (EN/HI/KN) | ☐ | ☐ | |
| S-08 | Numeric linktype | RTDB item with `linktype: 1` (number) | Navigation still works | ☐ | ☐ | |

---

### 6.4 Deep linking

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| D-01 | In-app JAPADASHBOARD | Menu / quick link `ALL##REDIRECT##JAPADASHBOARD` | Dashboard screen | ☐ | ☐ | |
| D-02 | JAPADASHBOARD##HOME | Configure link | Home + dashboard section | ☐ | ☐ | |
| D-03 | JAPATRACKER | Side menu | Tracker activity | ☐ | ☐ | |
| D-04 | STARTJAPA | Popup / banner | Phone dialog → new japa | ☐ | ☐ | |
| D-05 | Custom scheme | `gayatri://app?...` | `DeepLinking` routes correctly | ☐ | ☐ | |
| D-06 | Push tap | Tap FCM notification | Inbox upsert + route to target | ☐ | ☐ | |
| D-07 | WebView linktype 2 | Menu item | In-app WebView | ☐ | ☐ | |
| D-08 | PDF linktype 4 | Menu item | PDF reader fragment | ☐ | ☐ | |
| D-09 | Video linktype 5 | YouTube / Reel URL | In-app player | ☐ | ☐ | |
| D-10 | Invalid page | Broken redirect | Toast / log; no crash | ☐ | ☐ | |

---

### 6.5 Local Japa (Room)

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| J-01 | Default japa | Open JAPA from cold start | Śrī Sūryanārāyaṇa name & mantra (id=1) | ☐ | ☐ | |
| J-02 | Sankalp → count | New session | Counter increments; screen stays on | ☐ | ☐ | |
| J-03 | Complete | Finish target | Completed state; history entry | ☐ | ☐ | |
| J-04 | History | Open history | Past sessions listed | ☐ | ☐ | |
| J-05 | Offline count | Airplane mode | Count persists locally | ☐ | ☐ | |
| J-06 | Custom japa | Add custom | Saves to Room; navigable | ☐ | ☐ | |
| J-07 | Increment setting | Change increment in Settings | Tap adds configured amount | ☐ | ☐ | |
| J-08 | STARTJAPA track | Complete forced session | Shows tracked fields / koti upsert path | ☐ | ☐ | |

---

### 6.6 Japa Dashboard (analytics)

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| DA-01 | Full screen load | Side menu → analytics | KPI cards, charts, lists | ☐ | ☐ | |
| DA-02 | Home embed | Home with show_on_home T | Visible height > 0; scroll with Home | ☐ | ☐ | |
| DA-03 | Empty RTDB | No participants | Empty state message | ☐ | ☐ | |
| DA-04 | With data | Seeded participants | Grand total, weekly bar, pies populate | ☐ | ☐ | |
| DA-05 | Week spinner | Change week | Weekly leaders update | ☐ | ☐ | |
| DA-06 | RTDB denial | Break rules (test project) | Error toast; no crash | ☐ | ☐ | |
| DA-07 | Back navigation | From full screen | Returns to previous screen | ☐ | ☐ | |

---

### 6.7 Japa Tracker (Koti Firebase)

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| T-01 | Open tracker | Admin side menu | Activity opens | ☐ | ☐ | |
| T-02 | Search phone | Enter registered phone | Participant found | ☐ | ☐ | |
| T-03 | Search invalid | Unknown phone | Appropriate empty / message | ☐ | ☐ | |
| T-04 | Update counts | Save weekly/total | RTDB updates; success feedback | ☐ | ☐ | |
| T-05 | Permission denied | Non-admin save | Permission denied message | ☐ | ☐ | |
| T-06 | Dial / WhatsApp | Actions on record | Intent opens dialer / WA with template | ☐ | ☐ | |
| T-07 | No sheet URLs | WhatsApp message | No Google Drive / sheet links in text | ☐ | ☐ | |

---

### 6.8 Admin Hub & Firebase CMS

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| A-01 | Hub access | Admin login → ADMIN | Hub sections visible | ☐ | ☐ | |
| A-02 | Hero / banners | Save URLs | Home reflects after refresh | ☐ | ☐ | |
| A-03 | Quick menu | Add/edit item | Quick Access updates | ☐ | ☐ | |
| A-04 | Side menu | Add JAPADASHBOARD | Drawer item works | ☐ | ☐ | |
| A-05 | japa_dashboard | Set show_on_home T/F | Home embed toggles | ☐ | ☐ | |
| A-06 | Feeds CRUD | Add feed | Appears for role | ☐ | ☐ | |
| A-07 | Push send now | Broadcast | Live tray + `notifications/all` | ☐ | ☐ | |
| A-08 | Popup banner | Save with banner_id | Popup obeys consume rules | ☐ | ☐ | |
| A-09 | User list | View users | No crash; PII only for admins | ☐ | ☐ | |

---

### 6.9 Authentication, profile, notifications

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| N-01 | Register | New email | User row in RTDB; can log in | ☐ | ☐ | |
| N-02 | Login / logout | Standard flow | Profile label updates | ☐ | ☐ | |
| N-03 | Notification permission | Android 13+ first launch | System prompt; tray works if granted | ☐ | ☐ | |
| N-04 | FCM token | Login | Token under `users/{uid}` | ☐ | ☐ | |
| N-05 | Inbox | Bell icon | Shared + personal messages | ☐ | ☐ | |
| N-06 | Mark read | Open notification | Status updates; no duplicates | ☐ | ☐ | |
| N-07 | Encrypted prefs | Profile name/mobile | Survives app restart | ☐ | ☐ | |

---

### 6.10 Firebase data handling & security

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| F-01 | Rules published | Firebase Console | Matches `database.rules.json` | ☐ | ☐ | |
| F-02 | Guest read home | Logged out | `home_common` loads | ☐ | ☐ | |
| F-03 | Guest write denied | Attempt tracker save | Denied | ☐ | ☐ | |
| F-04 | Admin write tracker | Admin save | Success | ☐ | ☐ | |
| F-05 | Offline cache | Kill app; offline open | Cached home usable | ☐ | ☐ | |
| F-06 | Cache refresh | Change RTDB; reopen | Fresh config after online load | ☐ | ☐ | |

---

### 6.11 Release build–specific

| ID | Test case | Steps | Expected result | Pass | Fail | Notes |
|----|-----------|-------|-----------------|------|------|-------|
| R-01 | Release install | Sideload release AAB/APK | Installs; no debug-only crash | ☐ | ☐ | |
| R-02 | R8 / ProGuard | Exercise all modules | No ClassNotFound on charts/Firebase | ☐ | ☐ | |
| R-03 | Backup | Android backup enabled | No accidental leak of secrets | ☐ | ☐ | |

---

## 7. Regression smoke (10-minute pass)

Run before every internal track upload:

1. Open app → Home loads  
2. Quick Access → JAPA → count 5 → back  
3. Side menu → Japa analytics → KPI visible  
4. Side menu → Japa Tracker (admin) → search one phone  
5. Bell → inbox opens  
6. Toggle airplane mode → japa still counts  

**Smoke pass:** ☐ Yes ☐ No — Date: ______ Tester: ______

---

## 8. Known limitations (document, do not file as bugs unless changed)

- `push_queue` may require Cloud Function for background FCM drain when app is killed.  
- Feed like/comment not implemented.  
- Legacy `ui.MainActivity` not launcher.  
- Some branding still references Gayatri theme asset names internally.  
- Admin UI may not expose every `home_common` key (e.g. `japa_dashboard`) — RTDB or seed required.

---

## 9. Defect summary log

| ISSUE-ID | Severity | Module | Status | Fixed in build |
|----------|----------|--------|--------|----------------|
| | | | Open / Fixed / Won’t fix | |
| | | | | |

---

## 10. Final sign-off checklist

| Role | Name | Signature / Date | Approved ☐ |
|------|------|-------------------|------------|
| QA Lead | | | |
| Product / Content | | | |
| Firebase / Backend | | | |
| Release Manager | | | |

**Sign-off criteria:**

- [ ] All sections 6.1–6.11 executed on agreed device matrix  
- [ ] No open S0/S1 defects  
- [ ] Play Console checks (Section 4) complete  
- [ ] App prerequisites (Section 5) complete  
- [ ] Release notes match tested build  
- [ ] [PLAY_STORE_UPLOAD_RELEASE.md](PLAY_STORE_UPLOAD_RELEASE.md) pre-submission checklist signed  

**Decision:**

☐ **Approve** for Play Console **Internal testing** upload  
☐ **Approve with waivers** (list S2+ ids): ______________________  
☐ **Reject** — return to development  

**Waivers / notes:**

_______________________________________________________________________________

_______________________________________________________________________________

---

## 11. End-to-end release flow (summary)

```
Development complete
    → App prerequisites (Section 5)
    → Play Console setup (Section 4)
    → Internal QA (Section 6) + defect log (Section 9)
    → Smoke (Section 7)
    → Sign-off (Section 10)
    → Upload AAB to Internal testing track
    → Tester group validation (1–2 days)
    → Promote to Closed/Open/Production per [PLAY_STORE_UPLOAD_RELEASE.md]
    → Post-release monitoring
```

---

*End of Internal Testing Review & Feedback Document*