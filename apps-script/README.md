# Host GYS APP Privacy Policy on Google Apps Script

Files in this folder are copied into your [Apps Script project](https://script.google.com/u/0/home/projects/1EoioZuml6MNvvaBeGU8Ysq7BUDh0QWyoVUTyqAevQvWSMdGeZ2JJoZJy/edit).

## Files to add in Apps Script

| Repo file | Apps Script editor |
|-----------|-------------------|
| `PrivacyPolicy.html` | **+** → **HTML** → name it exactly `PrivacyPolicy` |
| `PrivacyWebApp.gs` | **+** → **Script** → paste, or merge into existing `Code.gs` |
| `doGet-merge-example.gs` | Reference only — do **not** deploy two `doGet()` functions |

## Setup (5 minutes)

### 1. Open your project

[Apps Script editor](https://script.google.com/u/0/home/projects/1EoioZuml6MNvvaBeGU8Ysq7BUDh0QWyoVUTyqAevQvWSMdGeZ2JJoZJy/edit)

### 2. Add the HTML file

1. **+** → **HTML**
2. Name: `PrivacyPolicy` (must match `createHtmlOutputFromFile('PrivacyPolicy')`)
3. Paste contents of `PrivacyPolicy.html`
4. Replace yellow `[placeholder]` fields (entity name, address, email)

### 3. Wire `doGet`

**If this project already has `doGet` for Japa Tracker API** (likely — same project as `ApiClient`):

- Open your existing `Code.gs`
- Add the privacy branch from `doGet-merge-example.gs` at the **top** of `doGet(e)`
- Do **not** also paste `PrivacyWebApp.gs` `doGet` — one `doGet` per project

**If this is a new / empty project:**

- Paste all of `PrivacyWebApp.gs` as `Code.gs`

### 4. Deploy as web app

1. **Deploy** → **New deployment**
2. Type: **Web app**
3. Description: `GYS Privacy Policy`
4. Execute as: **Me**
5. Who has access: **Anyone** (required for Play Store public URL)
6. **Deploy** → copy the **Web app URL**

It looks like:

```text
https://script.google.com/macros/s/AKfycb....../exec
```

### 5. Privacy policy URLs

| Use case | URL |
|----------|-----|
| Default (privacy only deploy) | `https://script.google.com/macros/s/.../exec` |
| Same deploy as Japa API | `https://script.google.com/macros/s/.../exec?page=privacy` |

Paste the URL into **Google Play Console → App content → Privacy policy**.

### 6. Preview without deploying

In the script editor, select function **`previewPrivacyPolicy`** → **Run** (needs a bound Spreadsheet for modal dialog), or use **Deploy → Test deployments**.

## Important notes

- **One `doGet` per project.** Merging privacy + Japa API keeps a single deployment URL; use `?page=privacy` for the policy and leave API calls unchanged (no `page` param).
- **Do not break Japa Tracker:** The Android app calls `ApiClient.BASE_URL` with GET/POST and no `page=privacy`. Your existing API logic must still run when `page` is absent.
- **Play Store** requires a stable public HTTPS URL — “Anyone” access on the web app deployment satisfies this.
- Update contact placeholders in `PrivacyPolicy.html` before going live.

## Optional: separate deployment

You can deploy **two** web apps from one project (Manage deployments → New):

1. **Japa API** — existing `doGet`/`doPost` (Execute as Me, Anyone)
2. **Privacy only** — a second deployment is not possible with different entry points unless you use query routing on one `doGet`

Recommended: **one deployment**, route with `?page=privacy`.
