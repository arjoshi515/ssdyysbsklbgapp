# Fix `CONFIGURATION_NOT_FOUND` (sign-up / sign-in)

Project: **`ssdyysbsklbgapp`**  
Android package: **`com.shreeramarchakaru.ssdyysbsklbgapp`**

Log example:

```text
RecaptchaAction(signUpPassword) … CONFIGURATION_NOT_FOUND
```

This means **Firebase Authentication is not fully enabled** for this project in the Console (not an app bug). Complete every step below while signed into the Google account that owns the project.

---

## 1. Turn on Authentication

1. Open [Firebase Console → ssdyysbsklbgapp](https://console.firebase.google.com/project/ssdyysbsklbgapp/overview).
2. **Build → Authentication**.
3. If you see **Get started**, click it (creates the Auth service for the project).
4. **Sign-in method** tab → **Email/Password** → **Enable** → **Save**.

Wait 2–5 minutes after saving.

---

## 2. Register this Android app + SHA fingerprints

Auth + reCAPTCHA/Play Integrity on Android needs SHA certificates on the app registration.

1. **Project settings** (gear) → **Your apps**.
2. If there is no Android app with package `com.shreeramarchakaru.ssdyysbsklbgapp`, click **Add app → Android**, enter that package name, register the app.
3. Under that app, **Add fingerprint** and add **both** (debug — for local installs):

| Type   | Fingerprint |
|--------|-------------|
| SHA-1  | `09:7E:BF:E6:12:F2:0F:A7:DC:21:09:77:5B:73:37:E3:15:48:2A:6B` |
| SHA-256 | `B0:C2:D1:17:72:72:FB:27:91:E2:26:38:CC:27:13:90:FD:9A:98:FF:28:38:BC:DF:E5:CC:7E:33:93:1A:00:18` |

4. For **Play Store / release** builds, also add SHA-1 and SHA-256 from **Play Console → App integrity** (or your release keystore).

5. **Download `google-services.json`** again and **replace** `app/google-services.json` in this repo.

After SHA is added, the new JSON usually contains non-empty `oauth_client` entries. Your current file has `"oauth_client": []`, which often causes Auth configuration errors.

6. Rebuild and reinstall the app (uninstall old build if needed).

---

## 3. First admin (for Japa Tracker cloud save)

After you can register / sign in:

1. **Authentication → Users** — confirm the user exists.
2. **Realtime Database** → `users` → `<uid>` and set:
   - `role`: `superadmin` (or `admin`)
   - `roleid`: `732`
3. **Realtime Database → Rules** — paste from repo `database.rules.json` → **Publish**.

---

## 4. Optional: deploy rules from this machine

```bash
npm i -g firebase-tools
firebase login
cd "path/to/My1Application"
firebase deploy --only database
```

(Uses `.firebaserc` → project `ssdyysbsklbgapp`.)

---

## 5. Workaround if sign-up still fails

Create the user in Console:

**Authentication → Users → Add user** (email + password).

Then sign in from the app with the same credentials.

---

## Verify

- Sign-in / register in the app completes without `CONFIGURATION_NOT_FOUND`.
- Japa Tracker save no longer shows `Permission denied` when logged in as `admin` / `superadmin`.