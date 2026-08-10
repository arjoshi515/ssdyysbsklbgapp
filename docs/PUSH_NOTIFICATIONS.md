# Push notifications & inbox

Implementation guide for FCM data messages, the notification inbox, and mark-as-read.

## Status

| Feature | Status |
|---------|--------|
| FCM receive + system tray | Implemented (`AppFirebaseMessagingService` + `NotificationRenderer`) |
| Token sync `users/{userid}/fcmToken` | Implemented (`FcmTokenStore`) |
| Inbox list + unread/read UI | Implemented (`PushInboxFragment`) |
| Mark read (`status=2`) | Implemented (inbox tap + tray tap) |
| Admin enqueue to `push_queue` | Implemented (does **not** send FCM by itself) |
| Auto-send FCM from `push_queue` | Not in app — use Console or a Cloud Function |

---

## End-to-end flow

```
Admin / Firebase Console
        │  FCM data message (all string values)
        ▼
AppFirebaseMessagingService.onMessageReceived
        ├── upsert → RTDB notifications/{userid}/List/{notifyid}  (status "1" unread)
        └── NotificationRenderer → system tray (optional big image)

User taps tray
        → DeepLinking (our PendingIntent)  OR  SplashActivity (system notification+data)
        → HSVJMainActivity (extra "pushdata" JSON, or FCM key extras normalized)
        → DeeplinkHandler
              ├── upsert inbox row + status "2" (covers background taps where FCM skipped onMessageReceived)
              └── route by linktype (1–4)

User opens inbox (toolbar bell / INBOX deeplink)
        → PushInboxFragment
        → NotificationInboxRepository.loadInbox()
        → tap row → markRead(id,"2") → DeeplinkHandler → reload list
```

### Key files

| Role | Path |
|------|------|
| FCM service | `app/.../firebase/AppFirebaseMessagingService.kt` |
| Tray UI | `app/.../common/NotificationRenderer.java` |
| Inbox UI | `app/.../ui/inbox/PushInboxFragment.kt` |
| Inbox + mark-read | `app/.../data/firebase/NotificationInboxRepository.kt` |
| Models | `app/.../data/models/firebase/HomeConfigModels.kt` |
| Token | `app/.../data/firebase/FcmTokenStore.kt` |
| Tap trampoline | `app/.../DeepLinking.kt` |
| Router | `app/.../DeeplinkHandler.kt` |
| Admin enqueue | `AdminContentRepository.enqueuePush` / `AdminPushFragment` |

---

## 1. Push notification payload (FCM data message)

Send a **data** message (not only notification payload) so the app receives it in foreground and can upsert the inbox. All values must be **strings**.

### Request (FCM `data` map)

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

| Field | Required | Client use |
|-------|----------|------------|
| `notifyid` | Yes (or `id`) | Inbox row key; used for mark-read |
| `title` | Yes | Tray title + inbox |
| `message` | Yes | Tray body + inbox `text` (fallback: `text` / notification body) |
| `linkurl` | Yes for navigation | Deeplink / WebView / browser / PDF (`deeplinkurl` also accepted) |
| `linktype` | Yes | `1` in-app, `2` WebView, `3` external, `4` PDF |
| `type` | Optional | `image` → load `imagepath` as big picture |
| `imagepath` | If `type=image` | Big-picture URL |
| `notifytype`, `code` | Optional | Passed through; not branched in client today |

### How to send

#### A. Firebase Console (manual test)

1. Firebase Console → **Engage → Messaging → Create campaign → Firebase Notification messages**.
2. Prefer **Additional options → Custom data** and add each key/value from the JSON above.
3. Target: single device (FCM registration token from Logcat `FCM token=...` or RTDB `users/{uid}/fcmToken`), or a topic / app.
4. For reliable inbox upsert while app is backgrounded, also keep fields in **data** (Console “custom data”). Pure notification-only messages may not run `onMessageReceived` when the app is killed.

#### B. HTTP v1 API (server / Postman)

```http
POST https://fcm.googleapis.com/v1/projects/{PROJECT_ID}/messages:send
Authorization: Bearer {OAUTH2_ACCESS_TOKEN}
Content-Type: application/json
```

```json
{
  "message": {
    "token": "{DEVICE_FCM_TOKEN}",
    "data": {
      "notifytype": "update",
      "notifyid": "1008",
      "imagepath": "https://lh3.googleusercontent.com/d/1cxkyh9-NZ01DZQgQh0fl-BaknMhyy_sF",
      "linkurl": "ALL##REDIRECT##JAPA",
      "linktype": "1",
      "code": "adminconfig",
      "type": "image",
      "title": "JAPA",
      "message": "updated news"
    },
    "android": {
      "priority": "HIGH"
    }
  }
}
```

Device token is stored at RTDB `users/{userid}/fcmToken` after login / `onNewToken`.

#### C. In-app Super Admin → Push queue

**Target user IDs** are Firebase Auth UIDs stored as keys under RTDB `users/{uid}`. The push form loads them via `AuthRepository.listUsers()` into a dropdown (`Name · email · uid`). Create users under **Admin → Manage users** (or seed `users/`) so the list is populated.

| UI field | Payload key | Default |
|----------|-------------|---------|
| Target user (dropdown) | `targetUserId` | required |
| Title | `title` | required |
| Message | `message` | required |
| Link URL | `linkurl` | `ALL##REDIRECT##JAPA` |
| Link type | `linktype` | `1` |
| imagepath | `imagepath` | optional |
| notifytype | `notifytype` | `update` |
| notifyid | `notifyid` | auto timestamp if blank |
| code | `code` | `adminconfig` |
| type | `type` | `image` / `text` (blank → derived from imagepath) |
| Send now | `status=pending` | inbox written immediately |
| Schedule for later | `status=scheduled` + `scheduledAt` / `scheduledAtMillis` | inbox deferred until send |

`enqueuePush` then:

1. Looks up `users/{targetUserId}/fcmToken` and stores it on the queue row.
2. Writes `push_queue/{autoId}` with full payload.
3. **Send now only:** inserts unread inbox at `notifications/{targetUserId}/List/{notifyId}`.

**It does not call FCM.** Deliver via Console Messaging or a Cloud Function that drains `pending` immediately and `scheduled` when `scheduledAtMillis` is due.

---

## 2. Notification inbox — list

Client does **not** POST HTTP. It reads Firebase RTDB:

`notifications/{userid}`

`userid` / `roleid` come from `UserIdentity` (Firebase Auth uid + profile `roleid`). Path uses **userid only**; `roleid` is accepted for API compatibility with the legacy request shape.

### Logical request

```json
{
  "userid": "b2d86b59a44631dc4d4a20010e",
  "roleid": "732"
}
```

### Response shape (`InboxListResponse`)

```json
{
  "List": [
    {
      "id": "1008",
      "text": "Registration already stated please enrole gyatri japa",
      "status": "1",
      "transdate": "4/1/2026 11:07:13 AM",
      "title": "Registration Your self",
      "deeplinkurl": "https://script.google.com/macros/s/AKfycbxl4Ff1jNaAHycnpF1HLd318XVXHJakfKNkmjSZ5KC33ucVc21N8KkftF1LTvRaUFsm/exec",
      "linktype": "2"
    },
    {
      "id": "1009",
      "text": "Gayatri Japa has been stated click on notification stated doing japa",
      "status": "2",
      "transdate": "4/1/2026 10:46:44 AM",
      "title": "Gayatri Japa Stated!",
      "deeplinkurl": "ALL##REDIRECT##JAPA",
      "linktype": "1"
    }
  ],
  "count": 2,
  "status_code": "0",
  "status_desc": "Success"
}
```

| `status` | Meaning |
|----------|---------|
| `"1"` | Unread |
| `"2"` | Read |

UI: toolbar notification icon → `PushInboxFragment`. Each row shows title, text, date, and Read/Unread.

Seed example: `rtdb_seed.json` → `notifications`.

---

## 3. Mark message read

### Logical request

```json
{
  "userid": "b2d86b59a44631dc4d4a20010e",
  "roleid": "732",
  "id": "1008",
  "status": "2"
}
```

Client: `NotificationInboxRepository.markRead(id, status = "2")`  
Writes RTDB: `notifications/{userid}/List/{id}/status` = `"2"`.

### Response (`MarkReadResponse`)

```json
{
  "status_code": "0",
  "status_desc": "Success."
}
```

Triggered when:

1. User taps a row in the inbox (`PushInboxFragment` → `markRead`), or  
2. User taps the system-tray notification (`notifyid` / `id` present in payload) — `DeeplinkHandler` upserts the row (status `"2"`) so inbox stays in sync even if `onMessageReceived` never ran.

---

## 4. RTDB layout

```
notifications/
  {userid}/
    List/
      {notifyid}/
        id, text, status, transdate, title, deeplinkurl, linktype
users/
  {userid}/
    fcmToken: "..."
    role, roleid, ...
push_queue/
  {autoId}/
    notifytype, notifyid, imagepath, linkurl, linktype, code, type,
    title, message, targetUserId, status: "pending"
```

Rules: see `database.rules.json` (`notifications`, `push_queue`, `users`).

---

## 5. Deep-link types (`linktype`)

| Value | Behavior |
|-------|----------|
| `1` | In-app — `ALL##REDIRECT##JAPA`, `HOME`, `INBOX`, `Details##about_us`, etc. |
| `2` | In-app WebView |
| `3` | External browser |
| `4` | PDF reader |

---

## 6. Prerequisites checklist

1. Real `app/google-services.json` for the Firebase project.  
2. Cloud Messaging API enabled.  
3. RTDB rules published (`database.rules.json`).  
4. User signed in (or otherwise has a stable `UserIdentity.userId`) so inbox path and `fcmToken` sync work.  
5. Android 13+: grant **POST_NOTIFICATIONS** (requested from `HSVJMainActivity`).  
6. Import seed or create `notifications/{uid}/List/...` for inbox testing without FCM.

Related setup: [FIREBASE_SETUP.md](../FIREBASE_SETUP.md).
