# Firebase setup

1. Create a Firebase project in the console.
2. Add an Android app with package name `com.example.app`.
3. Download the real `google-services.json` and replace `app/google-services.json` (placeholder currently).
4. Enable **Authentication** → Email/Password (and Phone later if needed).
5. Create Firestore database; deploy `firestore.rules` from the project root.
6. Create collections:
   - `users/{uid}` with fields: `displayName`, `email`, `phone`, `photoUrl`, `role` (`superadmin`|`admin`|`user`)
   - `app_config/home` — optional mirror of `assets/offline_home_config.json`
   - `feeds`, `japa_tracker` as needed
7. Seed the first Superadmin by creating a user in Auth, then setting `users/{uid}.role = "superadmin"` in Firestore (Console).
8. Enable Cloud Messaging for push; `AppFirebaseMessagingService` is registered in the Manifest.

Offline: home banners/menus/feeds/side menu load from Firestore when online, else SharedPref cache, else `assets/offline_home_config.json`.
