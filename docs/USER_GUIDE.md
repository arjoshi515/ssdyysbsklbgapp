# GYS App — User journey & user guide

End-user documentation for the Gayatri / GYS Android app (`HSVJMainActivity` shell).  
For push/FCM technical contracts see [PUSH_NOTIFICATIONS.md](PUSH_NOTIFICATIONS.md). For Play Store / privacy declarations see [PLAY_STORE_DOCUMENTATION.md](../PLAY_STORE_DOCUMENTATION.md).

---

## 1. Complete user journey (overview)

```mermaid
flowchart TD
  A[Open app] --> B[Splash]
  B --> C[Home]
  C --> D{Browse as guest}
  C --> E[Login / Profile]
  C --> F[Side menu]
  C --> G[Toolbar bell]
  C --> H{Popup banner?}

  F --> F1[JAPA]
  F --> F2[Upcoming Events]
  F --> F3[About Us / other links]
  F --> F4[Japa Tracker]
  F --> F5[Admin - role only]

  F1 --> J[Japa selection]
  J --> K[Sankalp]
  K --> L[Count japa]
  L --> M[Complete]
  M --> N[History]

  H -->|Yes - Start Japa| P[Phone dialog]
  P --> J2[New Gayatri + Sankalp]
  J2 --> L

  C --> Q[Feeds on Home]
  Q --> R[Feed details]

  F2 --> S[Events list]
  S --> T[Event details]

  G --> U[Notification inbox]
  U --> V[Open deeplink / mark read]

  E --> W[Settings / language / logout]
```

### Journey stages (happy path)

| Stage | What the user does | Outcome |
|-------|--------------------|---------|
| **1. Launch** | Opens the app | Splash → **Home** (guest allowed) |
| **2. Discover** | Scrolls Home: hero, banners, quick actions, feeds | Sees latest community content |
| **3. Optional campaign** | If a popup banner appears, taps it | Phone → guided **Start Japa** (Gayatri) |
| **4. Practice** | Side menu → **JAPA** (or quick action) | Selection → Sankalp → count → complete → History |
| **5. Stay informed** | Opens **Upcoming Events**, feeds, or the **bell** inbox | Reads events/news; opens linked screens from notifications |
| **6. Optional account** | Profile → Login | Syncs profile, unlocks inbox path & role features |

Guests can complete almost the entire spiritual / content journey. **Login** is required for a personal notification inbox, FCM token sync, Admin tools (if assigned), and a cloud-backed profile.

---

## 2. Getting started

1. Install and open **GYS APP**.
2. After the splash screen you land on **Home**. You do **not** have to log in first.
3. Use the **menu (☰)** for JAPA, Upcoming Events, About Us, and other links.
4. Use the **bell** for the notification inbox (works best after login).
5. Use the **profile** icon to log in or open Profile / Settings.

**Languages:** English, Hindi, and Kannada are available from the drawer language control or Profile / Settings.

---

## 3. How to start and end Japa

### Start a normal japa

1. Open the side menu (or a Home quick action) and tap **JAPA**.
2. On **Japa selection**, choose a japa (e.g. Gayatri):
   - **Not started** → opens **Sankalp**.
   - **In progress** → opens the **count** screen.
   - **Completed** → options such as restart, history, or start a new copy from the template.
3. On **Sankalp**, read the intention and tap the control to confirm (Sankalp done). The japa is marked started.
4. On the **count** screen:
   - Tap the main image / counter to add counts (by your increment setting).
   - Use **+** / **−** if available.
   - Targets such as 108 / 1008 may be offered depending on the japa.
5. When finished, use **Complete** (or the completion dialog when the target is reached). You may add **remarks** or skip.
6. You are taken to **History**, where past japas are listed.

### End / complete a japa (summary)

| Action | How |
|--------|-----|
| Finish counting | Tap **Complete** / confirm in the completion dialog |
| View past japas | History (from selection or toolbar history while in the japa host) |
| Change count step | Profile / Settings → change japa increment |
| Add another japa | Selection screen → add custom japa (if offered) |

Japa counts and history are stored **on the device** (local database) so practice works offline after content is loaded.

---

## 4. Popup banner and the Start Japa flow

Sometimes Home shows a **full-screen popup banner** (campaign / force-start).

### When it appears

- Server flag `showhomepopup` is **T**, an image is set, and this `banner_id` has **not** already been used on this device (japa started from the banner, or you closed the popup with the X).
- The popup is **not** dismissed by tapping outside. If a close (X) button is shown, tapping it hides this banner **permanently** for that `banner_id` (including after you close and reopen the app, or leave Home and come back).

### Start Japa from the banner

1. Tap the banner image.
2. Enter your **phone number** in the Start Japa dialog and continue (validated against the campaign / tracker lookup).
3. On success:
   - This banner id is remembered so it **won’t show again**.
   - A **new Gayatri** japa is created (tagged as tracked) and you go to **Sankalp**, then the count screen.
   - The japa list shows **Japa Tracked** on that item (bottom-left). Japas started from the normal JAPA menu do not show this label.
4. After you complete that japa, a **name / mobile / count** dialog appears so the count can be submitted to the GYS japa tracker. This happens for **any STARTJAPA** (banner or other page), not for japas started from the normal JAPA menu.

### Difference from normal JAPA

| | Normal **JAPA** menu | Banner **Start Japa** |
|--|----------------------|------------------------|
| Entry | Side menu / quick action | Home popup |
| Phone first? | No | Yes |
| Auto new Gayatri? | No (you pick) | Yes |
| “Japa Tracked” on the list item? | No | Yes |
| Tracker submit dialog after complete? | No | Yes (STARTJAPA phone path) |
| Shown once? | N/A | Once per `banner_id` on the device (start or close) |

---

## 5. How the Feeds section works

Feeds appear on the **Home** screen under the community / updates list (title comes from the server, e.g. “Feeds & Updates”).

### What you can do

1. **Scroll** the feed list on Home.
2. **Tap a feed image / item** to open **Feed details**: image, title, short description, and HTML summary.
3. Use the system back / toolbar back to return to Home.

### What you cannot do yet

- Like, dislike, and comments are **not** available in the current release (read-only).

### Tips

- Feeds need a network connection to refresh; a cached or empty list may show offline.
- Content can differ by role group (`roleid`); most community users share the default group.

**Admins / Super Admins** can add or edit feeds from **Admin → Feeds** (not needed for regular users).

---

## 6. Upcoming Events — view and manage

### View (everyone)

1. Open the **side menu**.
2. Tap **Upcoming Events** (deeplink to the events list).
3. Browse the list (same card style as feeds).
4. Tap an event image to open **details** (title, description, summary).
5. Go back when finished.

### Manage (Admin and Super Admin only)

1. Log in with an **Admin** or **Super Admin** account.
2. Open **Admin** from the side menu (or Profile → Admin).
3. Tap **Upcoming events**.
4. **Add** an event, tap a row to **edit**, long-press to **remove**, then **Save**.
5. Changes appear for all users on the Upcoming Events list after refresh.

Regular users only **view** events; they do not see the CMS screens.

---

## 7. Notification Inbox

### Open the inbox

- Tap the **bell** icon on the Home toolbar, or  
- Follow a notification / deeplink to **INBOX**.

### What you see

| Field | Meaning |
|-------|---------|
| Title & text | Message content |
| Date | When it was stored |
| Unread / Read | Status `1` = unread, `2` = read |

### Using a notification

1. **In-app inbox:** tap a row → it is marked **read** and the app opens the linked screen (e.g. JAPA, WebView, external link, PDF) based on `linktype`.
2. **System tray:** tap the push → app opens and routes the same way; the inbox row is marked read when possible.

### Why the inbox may be empty

- You are not **logged in** (inbox is stored under your Firebase user id).
- No pushes have been sent to your account yet.
- Notification permission was denied (Android 13+): allow notifications in system settings.

---

## 8. Why users need to log in

Login is **optional** for browsing Home, reading feeds/events, and doing japa locally. You should log in when you want:

| Benefit | Why login helps |
|---------|-----------------|
| **Personal notification inbox** | Shared broadcasts at `notifications/all` plus your copy at `notifications/{your user id}` |
| **Push delivery** | Your device FCM token is saved on your user profile |
| **Cloud profile** | Name, email, phone, role stay synced across sessions |
| **Admin / Super Admin tools** | Content and user management require an elevated role |
| **Account security** | Email/password via Firebase Authentication |

### How to log in

1. Tap **profile** (or “Login / profile”).
2. Sign in or register with **email and password**.
3. You return to Home with your profile available under the same icon (Settings / Profile).

### Logout

From Profile / Settings (or a logout menu link): confirms, clears the local profile session, and returns you to the login screen.

---

## 9. Data privacy and how information is handled

This section is a **user-facing summary** aligned with the current app behaviour. Host a full privacy policy URL for Play Store (content can mirror RTDB `privacy_policy` / your website).

### What we use and why

| Data | Where it lives | Purpose |
|------|----------------|---------|
| Email, password | Firebase Authentication | Sign-in |
| Name, email, phone, role | Firebase Realtime Database `users/{uid}` | Profile & permissions |
| FCM token | Local prefs + `users/{uid}/fcmToken` | Push notifications |
| Profile photo | **On device only** (current release) | Display in profile |
| Japa counts, sessions, history | **On device** (Room database) | Offline practice |
| Language, increment, banner “already shown” | Encrypted local prefs | Preferences & campaign UX |
| Campaign phone / name / count | GYS Google Apps Script / Sheet (force-start / tracker) | Community japa campaigns |
| Screen views | Firebase Analytics | Improve the app (not ads from our code) |

### Principles

- **Guest mode:** You can use Home and japa without creating an account.
- **No sale of personal data.**
- **Encryption in transit** (HTTPS / TLS) for network calls.
- **Local-first japa:** Counts stay on the phone unless you use a campaign submit flow.
- **Notifications:** Require permission on newer Android versions; token is tied to your logged-in user when available.
- **Admin content** (feeds, events, banners) is published by GYS admins for the community; it is not your private data.

### Your controls

- Change language and japa increment in Profile / Settings.
- Log out to end the cloud session on that device.
- Uninstall the app to remove local japa data and prefs.
- Request account deletion via your organisation’s support / privacy process (as published in the official privacy policy).
- Open **Privacy Policy** in the app when linked from the menu (`Details` → privacy policy page).

### Permissions you may see

- Internet / network state — load Home, feeds, login, pushes  
- Notifications — show tray messages (Android 13+)  
- (Gallery only if you pick a profile photo — stored locally)

---

## 10. Quick reference — where is everything?

| Goal | Path |
|------|------|
| Home | After splash (default) |
| Start japa | Menu → **JAPA** → select → Sankalp → count |
| Campaign start | Home **popup banner** → phone → Gayatri Sankalp |
| Feeds | Home feed list → tap for details |
| Upcoming Events | Menu → **Upcoming Events** → tap for details |
| Inbox | Toolbar **bell** |
| Login / profile | Toolbar / drawer **profile** |
| Language | Drawer language or Profile / Settings |
| Privacy text | Menu link to Privacy Policy (when configured) |
| Admin CMS | Menu → **Admin** (Admin / Super Admin only) |

---

## 11. Roles (brief)

| Role | Typical access |
|------|----------------|
| **Guest** | Home, feeds, events, japa (local) |
| **User** | Above + cloud profile, inbox, pushes |
| **Admin** | Above + manage Feeds & Upcoming Events |
| **Super Admin** | Above + users, home layout, popup banner, push queue, force update |

---

*Document version: 2026-08-08 — matches the Firebase shell (`HSVJMainActivity`) user flows.*
