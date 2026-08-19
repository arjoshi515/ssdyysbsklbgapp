# Push notifications & inbox

Implementation guide for FCM data messages, the notification inbox, and mark-as-read.

## Status

| Feature | Status |
|---------|--------|
| FCM receive + system tray | Implemented (`AppFirebaseMessagingService` + `NotificationRenderer`) |
| Token sync `users/{userid}/fcmToken` | Implemented (`FcmTokenStore`) |
| FCM topic `all_users` | Implemented (`FcmTokenStore.subscribeToBroadcastTopic`) |
| Inbox list + unread/read UI | Implemented (`PushInboxFragment`) |
| Mark read (`status=2`) | Implemented (inbox tap + tray tap) |
| Admin enqueue to `push_queue` | Implemented — **all users** (topic `all_users`, no role filter) |
| Shared inbox `notifications/all` | Implemented (merged into every user's inbox) |
| Auto-send FCM from `push_queue` | Not in app — use Console (topic `all_users`) or a Cloud Function |

---

## End-to-end flow

```
Admin / Firebase Console (topic all_users)
        │  FCM data message (all string values)
        ▼
AppFirebaseMessagingService.onMessageReceived
        ├── upsert → RTDB notifications/{userid}/List/{notifyid}  (status "1" unread)
        └── NotificationRenderer → system tray (optional big image)

Admin Send now
        ├── push_queue (targetUserId=all, targetTopic=all_users)
        └── notifications/all + fan-out to notifications/{each uid}
              └── BroadcastNotificationWatcher (live clients) → tray + idempotent personal upsert

User taps tray
        → DeepLinking (our PendingIntent)  OR  SplashActivity (system notification+data)
        → HSVJMainActivity (extra "pushdata" JSON, or FCM key extras normalized)
        → DeeplinkHandler
              ├── upsert inbox row + status "2" (covers background taps where FCM skipped onMessageReceived)
              └── route by linktype (1–4)

User opens inbox (toolbar bell / INBOX deeplink)
        → PushInboxFragment
        → NotificationInboxRepository.loadInbox()  (merge notifications/all + notifications/{userid})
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
| Admin tray (live) | `app/.../data/firebase/BroadcastNotificationWatcher.kt` |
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
2. Prefer **Additional options → Custom data** and add each key/value from the JSON above (include `notifyid` so inbox rows stay stable).
3. **Target:** topic **`all_users`** (every install subscribes on launch / login). You can still pick a single device token from Logcat `FCM token=...` for a one-device test.
4. For reliable inbox upsert while app is backgrounded, keep fields in **data** (Console “custom data”). Pure notification-only messages may not run `onMessageReceived` when the app is killed; the client still upserts on tray tap using title/body/`google.message_id`.

#### B. HTTP v1 API (server / Postman)

```http
POST https://fcm.googleapis.com/v1/projects/{PROJECT_ID}/messages:send
Authorization: Bearer {OAUTH2_ACCESS_TOKEN}
Content-Type: application/json
```

```json
{
  "message": {
    "topic": "all_users",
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

Every device subscribes to topic `all_users`. Device tokens are also stored at RTDB `users/{userid}/fcmToken` after login / `onNewToken` (use `"token"` instead of `"topic"` only for a single-device test).

#### C. In-app Super Admin → Push queue

The form broadcasts to **all application users** (no user picker, no role filter). Queue rows use `targetUserId=all` and `targetTopic=all_users`.

| UI field | Payload key | Default |
|----------|-------------|---------|
| Title | `title` | required |
| Message | `message` | required |
| Link URL | `linkurl` | `ALL##REDIRECT##JAPA` |
| Link type | `linktype` | `1` |
| imagepath | `imagepath` | optional |
| notifytype | `notifytype` | `update` |
| notifyid | `notifyid` | auto timestamp if blank |
| code | `code` | `adminconfig` |
| type | `type` | `image` / `text` (blank → derived from imagepath) |
| Send now | `status=pending` | shared inbox written immediately |
| Schedule for later | `status=scheduled` + `scheduledAt` / `scheduledAtMillis` | inbox deferred until send |

`enqueuePush` then:

1. Writes `push_queue/{autoId}` with full payload (`targetUserId=all`, `targetTopic=all_users`).
2. **Send now only:** inserts unread inbox at `notifications/all/List/{notifyId}` and fans out a copy to every `users/{uid}`.
3. Live app processes show a system-tray notification via `BroadcastNotificationWatcher` (same `notifyid`; repeats do not create a second inbox row).

**The Android client does not call the FCM HTTP API.** Devices that are running pick up admin sends from RTDB. For killed apps, send the same payload from Console Messaging targeting topic **`all_users`**, or drain `push_queue` with a Cloud Function.

---

## 2. Notification inbox — list

Client does **not** POST HTTP. It reads Firebase RTDB and **merges**:

- `notifications/all` — shared broadcasts (no role filter; readable by everyone)
- `notifications/{userid}` — personal copies and read state

`userid` / `roleid` come from `UserIdentity` (Firebase Auth uid + profile `roleid`). `roleid` is accepted for API compatibility only; it does **not** filter the inbox.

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
Writes a personal copy at `notifications/{userid}/List/{id}` (status `"2"`) so the shared `notifications/all` row stays unread for other users.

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
  all/
    List/
      {notifyid}/
        id, text, status, transdate, title, deeplinkurl, linktype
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
    title, message, targetUserId: "all", targetTopic: "all_users",
    fcmToken, status: "pending"|"scheduled"
```

Rules: see `database.rules.json` (`notifications/all` readable by all; `notifications/$uid` owner/superadmin; `push_queue`, `users`).

---

## 5. Deep-link types (`linktype`)

| Value | Behavior |
|-------|----------|
| `1` | In-app — `ALL##REDIRECT##JAPA`, `HOME`, `INBOX`, `Details##about_us`, etc. |
| `2` | In-app WebView |
| `3` | External browser |
| `4` | PDF reader |
| `5` | YouTube / Instagram Reel in-app player (`VideoPlayerFragment`) |

---

## 6. Prerequisites checklist

1. Real `app/google-services.json` for the Firebase project.  
2. Cloud Messaging API enabled.  
3. RTDB rules published (`database.rules.json`).  
4. Devices subscribe to FCM topic `all_users` on launch / login (no role required).  
5. Android 13+: grant **POST_NOTIFICATIONS** (requested from `HSVJMainActivity`).  
6. Publish RTDB rules so `notifications/all` is readable.  
7. Import seed or create `notifications/all/List/...` for inbox testing without FCM.

Related setup: [FIREBASE_SETUP.md](../FIREBASE_SETUP.md).
