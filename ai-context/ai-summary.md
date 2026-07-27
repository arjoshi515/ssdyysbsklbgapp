# AI Summary

## Current project state

Firebase-oriented Android shell on `HSVJMainActivity` (drawer + **overlay** top bar + FragmentTransaction). **Home:** transparent icons (menu / notification / profile) over full-bleed hero; banner ViewPager2 with ~5% peek + dots; menu grid unchanged; news-style feeds — **image tap only** opens `FeedDetailsFragment` (full page, image ~30%). Non-Home: solid primary toolbar with back + title; Japa list (`JapaSelectionFragment` via `JapaHostFragment`) also shows history on toolbar. After login always `HSVJMainActivity` Home — never legacy `ui.MainActivity` bottom nav. Profile reuses `SettingsFragment`. Drawer name/mobile from Firebase displayName/phone with SharedPref (`PROFILE_NAME` / `PROFILE_MOBILE`) fallback. Roles via `AuthRepository`. Local Room still stores japa counts. Placeholder `google-services.json` must be replaced.

## Recent changes (last 10)

1. **2026-07-27 01:30** — Home overlay toolbar, banner peek+dots, feed full page, login→Home, Settings-as-Profile, drawer prefs. Risk: Medium.
2. **2026-07-26 23:35** — Firebase shell, home config, japa flow updates, deep links. Risk: High.
3. **2026-07-26 23:05** — Migrate rules to `.cursor/rules/*.mdc`. Risk: Medium.

## Known risks

- Placeholder Firebase project — Auth/Firestore/FCM will fail until real `google-services.json`.
- Custom claims not yet synced from Cloud Functions (Firestore role field only).
- Superadmin CMS UI not built (config writable via Console / rules).
- Feed like/dislike/comments not implemented.
- Legacy `ui.MainActivity` still present but not launcher / not post-login.

## Open follow-ups

- Replace `app/google-services.json`; follow `FIREBASE_SETUP.md`; deploy `firestore.rules`.
- Wire LoginActivity to Firebase Auth (email/phone); seed first Superadmin.
- Build Superadmin screens for banners/menus/feeds/roles.
- Persist push inbox; feed interactions for User role.
- Remove or fully retire `ui.MainActivity` once verified.
