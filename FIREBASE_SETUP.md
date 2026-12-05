# Firebase setup — project `ssdyysbsklbgapp`

Console: [ssdyysbsklbgapp overview](https://console.firebase.google.com/project/ssdyysbsklbgapp/overview)

Android package / `applicationId`: `com.shreeramarchakaru.ssdyysbsklbgapp`

**Auth error `CONFIGURATION_NOT_FOUND` on register/login?** → follow **[docs/FIREBASE_AUTH_ENABLE.md](docs/FIREBASE_AUTH_ENABLE.md)** (enable Email/Password, add SHA fingerprints, re-download `google-services.json`).

---

## Legacy note (old project name in older docs)

Some older links referred to `com-shreeramarchakaru-gysrmapp` / `gysrayarmattapp`. This app build uses **`ssdyysbsklbgapp`** and RTDB URL `https://ssdyysbsklbgapp-default-rtdb.firebaseio.com`.

> The agent cannot log into your Gmail or Firebase Console. Complete the steps below while signed in.

End-user product guide (journeys, japa, feeds, events, inbox, privacy): [docs/USER_GUIDE.md](docs/USER_GUIDE.md)

## Checklist

### 1. Confirm Realtime Database
1. Open [Realtime Database data](https://console.firebase.google.com/u/1/project/com-shreeramarchakaru-gysrmapp/database/com-shreeramarchakaru-gysrmapp-default-rtdb/data).
2. If DB was never created: **Build → Realtime Database → Create database** (pick a region) → start in **locked** mode (rules will be replaced next).

### 2. Import seed JSON
1. In the data viewer, open the **⋮** (three dots) at the root → **Import JSON**.
2. Select project file: `rtdb_seed.json` (repo root).
3. Confirm. You should see nodes: `home_common`, `feeds`, `popup_banner`, `notifications`.

Or import only under a path: create child `home_common` → Import JSON from `assets/offline_home_config.json` (without the top-level `feeds` if you prefer feeds under `feeds/732` only — prefer full `rtdb_seed.json`).

### 3. Deploy / paste rules (`database.rules.json`)
**Console:** Realtime Database → **Rules** tab → paste contents of `database.rules.json` → **Publish**.

**CLI (optional, after you run `firebase login` yourself):**
```bash
npm i -g firebase-tools
firebase login
firebase use com-shreeramarchakaru-gysrmapp
firebase deploy --only database
```

### 4. `google-services.json`
1. Project settings → Your apps → Android app `com.shreeramarchakaru.gysrayarmattapp`.
2. If the app is missing: **Add app** → Android → package `com.shreeramarchakaru.gysrayarmattapp`.
3. Download `google-services.json` → replace `app/google-services.json`.

Also ensure `google-services.json` includes:

```json
"firebase_url": "https://com-shreeramarchakaru-gysrmapp-default-rtdb.asia-southeast1.firebasedatabase.app"
```

The app uses [Rtdb.DATABASE_URL](app/src/main/java/com/shreeramarchakaru/ssdyysbsklbgapp/data/firebase/Rtdb.kt) explicitly (asia-southeast1). Default `FirebaseDatabase.getInstance()` without this URL returns no data.

### 5. Cloud Messaging
1. **Engage → Messaging** (or Project settings → Cloud Messaging) — ensure API is enabled for the project.
2. No extra client file is required beyond `google-services.json` + `AppFirebaseMessagingService` (already in the Manifest).

### 6. Auth (email/password) + first Super Admin
1. **Build → Authentication → Sign-in method → Email/Password → Enable.**
2. Create your account in the app (**Register**) or Console (**Authentication → Users → Add user**).
3. After first login, open RTDB `users/{yourUid}` and set:
   - `role`: `"superadmin"`
   - `roleid`: `"732"` (feeds/popup path)
4. New self-registered users default to `role: "user"`. Super Admin assigns `admin` / `superadmin` from **Admin → Manage users**.

Inbox path is `notifications/{firebaseAuthUid}` merged with shared `notifications/all`. Push jobs land in `push_queue` (`targetTopic: all_users`); send the FCM data message from **Engage → Messaging** targeting topic **`all_users`** (or a Cloud Function later).

## App path map

| Node | Used by |
|------|---------|
| `home_common` | Hero, banners, quick menu, side menu (role-filtered via item `roles`) |
| `feeds/{roleid}` | Feed list |
| `popup_banner/{roleid}` | Home popup (`showhomepopup`, `imageurl`, `deeplinkurl`, `linktype`, `interval`, `banner_id`) |
| `notifications/{uid}/List/{id}` | Personal inbox + read state |
| `notifications/all/List/{id}` | Shared broadcast inbox (all users, no role filter) |
| `users/{uid}` | Profile + `role` + `roleid` + `fcmToken` |
| `push_queue/{autoId}` | Super Admin queued FCM jobs (`targetTopic: all_users`, `status: pending`) |
| `app_config` | Force-update dialog |
| `about_us` / `privacy_policy` (top-level) | Static HTML content pages via `ALL##REDIRECT##Details##{key}` |
| `upcomming_events` (top-level) | List content via `ALL##REDIRECT##EvENTS##upcomming_events` (feed-style) |

## Roles (in-app Admin menu)

| Role | Can do |
|------|--------|
| `user` | Normal home / feeds / japa |
| `admin` | Side menu (minus `roles: superadmin` only items), feeds, upcoming events |
| `superadmin` | Users/roles, home_common, side menu, popup, push_queue, feeds, upcoming events |

Menu/feed items may include `"roles": "user,admin,superadmin"` (empty = all). Use `"roles": "superadmin"` for Super Admin–only side menu entries.

## App update dialog
Optional RTDB node `app_config`:

```json
{
  "min_version_code": 2,
  "force_update": "F",
  "title": "New Version Available",
  "description": "...",
  "buttontext": "Update",
  "skipbuttontext": "Later"
}
```

Shown on Home when `VERSION_CODE < min_version_code`. Update opens Play Store package page.

## Static content pages
Top-level RTDB nodes (same placement style as `app_config`), e.g. `about_us`, `privacy_policy`:

```json
{
  "imgurl": "https://...",
  "desc": "<p>HTML body</p>",
  "title": "Toolbar title"
}
```

Opened by in-app link `ALL##REDIRECT##Details##about_us` (page token case-insensitive; key is the RTDB node name). Empty `imgurl` hides the image. Missing node / load failure → toast and back.

## Storage (profile photos)
Enable **Build → Storage** if not already. Profile uploads go to `users/{uid}/profile.jpg`.  
Suggested rules (authenticated users can write their own folder):

```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /users/{userId}/{allPaths=**} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

## FCM test payload (data message — all values strings)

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

Full push + inbox + mark-read contracts, send steps, and RTDB layout: **[docs/PUSH_NOTIFICATIONS.md](docs/PUSH_NOTIFICATIONS.md)**.

## After you finish
1. Publish updated `database.rules.json` (role-based writes).
2. Rebuild/run. Login with email/password → drawer shows **Admin** for admin/superadmin.
3. Super Admin: assign roles, edit home sections, enqueue push (then send from Console Messaging).
