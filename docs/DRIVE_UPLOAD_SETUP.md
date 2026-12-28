# Google Drive feed image upload (OAuth)

Admin **Upload feed image (Drive)** uploads a device photo to the signed-in user's Google Drive, makes it publicly readable, and patches `imgurl` + `summery` on `feeds/{roleId}/list/{index}` (default `feeds/732/list/0`).

## Prerequisites

1. **Firebase Auth** — Admin must be signed into the app (email/password).
2. **Google Cloud project** — Use the same project as Firebase (`google-services.json`).
3. **Enable Google Drive API** — [Google Cloud Console](https://console.cloud.google.com/) → APIs & Services → Enable **Google Drive API**.

## OAuth client (Android)

1. Console → APIs & Services → **Credentials**.
2. Create **OAuth client ID** → type **Android**.
3. Package name: `com.shreeramarchakaru.ssdyysbsklbgapp`.
4. SHA-1: from your keystore (debug and release as needed):
   ```bash
   keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
   ```
5. Save the client.

No service account or embedded JSON keys are used. The app requests **`DriveScopes.DRIVE_FILE`** only (per-file access created by the app).

## App flow

1. Admin hub → **Upload feed image (Drive)**.
2. Enter summary, role id (`732`), list index (`0`).
3. **Choose image** (Android Photo Picker).
4. **Upload & save to Firebase** — if Drive scope is missing, Google account picker appears.
5. On success, RTDB receives `updateChildren` on `imgurl` and `summery`; other feed fields stay unchanged.

Public image URL format:

`https://drive.google.com/uc?export=view&id=FILE_ID`

## Troubleshooting

| Symptom | Check |
|--------|--------|
| Sign in to app message | Firebase Auth login |
| Google account / Drive access | Complete Google sign-in; accept Drive permission |
| OAuth expired | Sign in again when prompted |
| Upload failed | Drive API enabled; network; file size (auto-compressed above 2 MB) |
| Firebase write failed | RTDB rules allow admin/superadmin on `feeds` |

## Security notes

- Access tokens are not logged.
- Files are world-readable via `anyone` / `reader` permission — use only for public feed images.
- Release builds need the release SHA-1 on the OAuth Android client.