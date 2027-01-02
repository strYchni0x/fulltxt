# FullTXT

**Full-text search across all your cloud storage — completely private, entirely on-device.**

FullTXT indexes files from connected cloud accounts and lets you search their content in seconds. The index lives exclusively on your phone. No data ever leaves your device.

> 📄 [Deutsche Dokumentation → README_DE.md](README_DE.md)

---

## Installation

[<img src="docs/assets/badge_obtainium.png" alt="Get it on Obtainium" height="80">](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/strYchni0x/fulltxt)

- **[Google Play](https://play.google.com/store/apps/details?id=me.fulltxt.app):** installs and updates like any other app.
- **[Obtainium](https://github.com/ImranR98/Obtainium) (without Google Play, with updates):** tap the badge on your phone, or add `https://github.com/strYchni0x/fulltxt` as an app in Obtainium.
- **Direct download:** [FullTXT-Android.apk](https://github.com/strYchni0x/fulltxt/releases/latest/download/FullTXT-Android.apk) from the [latest release](https://github.com/strYchni0x/fulltxt/releases/latest). Android asks once to allow installs from your browser. You have to install updates yourself.

Requires Android 8.0 or newer. Google Drive is not available in the published versions.

**Google Play or GitHub?** Both have the same features. They are separate apps, though (`me.fulltxt.app` on Google Play, `me.fulltxt.android` on GitHub), because Google signs the Play version with its own key. Neither can update the other. To switch, export an index backup in the settings of the old app, import it in the new one and reconnect your accounts.

**Verify the signature** of the GitHub APK (`apksigner verify --print-certs FullTXT-Android.apk`), SHA-256 of the certificate:

```
e6a45e0cb17735e8c308abf65b5ddc7adae76b1608e90cd098083f5466f771d9
```

---

## Features

- **Full-text search** across all connected cloud providers simultaneously
- **Local SQLite FTS5 index** — searches run offline, no round-trips to the cloud
- **Open files** directly from search results in the respective cloud or viewer app
- **Duplicate detection** — files that exist on multiple providers are marked automatically
- **Delta sync** — subsequent index runs only fetch changes, not all files again
- **Daily automatic sync** — optional per-account background update once every 24 hours
- **Light / dark theme** — follow the system or force light/dark in-app
- **Privacy by design** — no telemetry, no tracking, no third-party data transfer

---

## Supported Cloud Providers

| Provider | Protocol / API | Authentication |
|---|---|---|
| Google Drive | Google Drive API v3 | OAuth 2.0 |
| Microsoft OneDrive | Microsoft Graph API (delta) | OAuth 2.0 (MSAL) |
| Dropbox | Dropbox API v2 | OAuth 2.0 + PKCE |
| Nextcloud | WebDAV (PROPFIND / GET) | App password |
| ownCloud | WebDAV (PROPFIND / GET) | App password |
| MagentaCloud (Telekom) | WebDAV (Nextcloud backend) | App password |
| Strato HiDrive | WebDAV (PROPFIND / GET) | Username + password |
| Yandex Disk | WebDAV (PROPFIND / GET) | Username + password / app password |

Multiple accounts of the same provider are supported.

---

## Supported File Formats

| Format | Extensions | Notes |
|---|---|---|
| Plain text | `.txt` `.md` `.csv` `.log` | Directly readable, no library needed |
| PDF | `.pdf` | Searchable PDFs via PDFBox; scanned PDFs optionally via offline OCR (ML Kit, enabled in settings, off by default) |
| Word | `.docx` | Apache POI |
| Excel | `.xlsx` | Apache POI |
| PowerPoint | `.pptx` | Apache POI |
| OpenDocument Text | `.odt` | Built-in ZIP/XML parser |
| OpenDocument Spreadsheet | `.ods` | Built-in ZIP/XML parser |
| OpenDocument Presentation | `.odp` | Built-in ZIP/XML parser |

Files larger than **50 MB** are skipped to prevent out-of-memory errors.

---

## Getting Started

### 1 — Connect an account

Open **Settings** (gear icon, top right), tap **Cloud-Speicher & Konten**, then tap the provider you want to connect:

- **Google Drive / OneDrive / Dropbox** — a browser-based OAuth flow opens; sign in and grant read-only access.
- **Nextcloud / ownCloud / MagentaCloud** — enter your server URL and an *app password* (create one in your cloud's security settings to avoid using your main password).
- **Strato HiDrive** — enter your Strato username and password.
- **Yandex Disk** — enter your Yandex username and password (use an app password if two-factor authentication is enabled).

### 2 — Index files

After connecting, tap **Indexieren** on the account card. A persistent notification shows progress. The first run downloads and extracts text from every supported file; subsequent runs only fetch changes (delta sync).

> **Tip:** Indexing a large account (10 000+ files) can take several minutes. Keep the screen on or leave the app — the Foreground Service prevents Android from interrupting the process.

### 3 — Search

Return to the main screen and start typing. Results appear after two characters, ranked by relevance, with matched terms highlighted in the snippet.

Tap a result to open the file in the associated cloud app or browser.

---

## Search Results

### Snippets

Matched search terms are shown **bold** in a two-line preview extracted from the file content.

### Duplicate detection

If the same file (matching name *and* size) exists on more than one provider or account, each result shows an additional line:

```
OneDrive
Auch: Dropbox          ← visible on both the OneDrive and the Dropbox result
```

---

## Settings

### Network — mobile data

By default indexing only runs over **Wi-Fi** to avoid unexpected data charges.

Go to **Settings → Indexierung → Mobilfunk erlauben** to allow indexing over mobile networks (5G / LTE). A confirmation dialog reminds you of the potential data usage.

> Changing this setting takes effect the next time you tap **Indexieren** or when a daily sync fires. A running job that was started with the Wi-Fi constraint is not affected retroactively.

### Daily automatic delta sync

Each account card shows a **Tägl. Delta-Sync** toggle after the first full index has completed.

| State | Behaviour |
|---|---|
| Off (default) | Index is only updated when you tap "Neu indexieren" manually |
| On | WorkManager schedules a delta sync every 24 hours |

The periodic job uses the same network constraint as a manual sync (Wi-Fi only, unless mobile data is enabled). Android decides the exact execution time within the 24-hour window based on device state (charging, idle, network).

Disconnecting an account automatically cancels any scheduled daily sync.

### Appearance — light / dark theme

Go to **Settings → Darstellung** and choose **System**, **Hell** (light) or **Dunkel** (dark). The change applies instantly across the whole app. **System** (default) follows the device's day/night setting; on Android 12+ the palette also adapts via Material You dynamic color.

### Cloud storage & accounts

Connected accounts and the per-provider connect buttons live on their own page, reached via **Settings → Cloud-Speicher & Konten**, keeping the main settings screen compact.

---

## Privacy & Security

| Aspect | Detail |
|---|---|
| Index storage | Encrypted at rest with SQLCipher (AES-256) in the app's private internal storage; the key is generated on-device and kept in the Android Keystore |
| Index backups | Encrypted with a user-chosen passphrase (AES-256-GCM, PBKDF2) so the exported file is unreadable outside the app |
| Downloaded files | Deleted immediately after text extraction; WebDAV files opened for viewing stay in the private cache until the next file is opened or the app is restarted |
| OAuth tokens | Stored in Android `EncryptedSharedPreferences` |
| Telemetry | None — no analytics, no crash reporting, no third-party SDKs |
| Cloud sync of index | Not implemented; the index stays on-device |

---

## Architecture

```
┌──────────────────────────────────────────────────────┐
│                    FullTXT App                       │
│                                                      │
│  ┌─────────────────┐   ┌────────────────────────┐   │
│  │   UI Layer      │   │  WorkManager / Jobs    │   │
│  │  (Compose/MVVM) │   │  IndexingWorker        │   │
│  │  SearchScreen   │   │  (Foreground Service,  │   │
│  │  SettingsScreen │   │   Delta + Daily Sync)  │   │
│  └────────┬────────┘   └───────────┬────────────┘   │
│           │                        │                 │
│  ┌────────▼────────────────────────▼────────────┐   │
│  │              Repository Layer                │   │
│  │   SearchRepository   │   IndexRepository    │   │
│  └────────────────┬─────────────────────────────┘   │
│                   │                                  │
│  ┌────────────────▼─────────────────────────────┐   │
│  │          Local Database (Room / FTS5)        │   │
│  │   file_metadata  │  file_content_fts         │   │
│  └──────────────────────────────────────────────┘   │
│                                                      │
│  ┌──────────────────────────────────────────────┐   │
│  │           Cloud Connector Layer              │   │
│  │  Google Drive · OneDrive · Dropbox           │   │
│  │  Nextcloud · ownCloud · MagentaCloud ·       │   │
│  │  Strato · Yandex                             │   │
│  │  (Rate-limit middleware, OAuth, delta tokens)│   │
│  └──────────────────────────────────────────────┘   │
└──────────────────────────────────────────────────────┘
```

### Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVVM + Repository pattern |
| Database | Room (SQLite FTS5) |
| Background work | WorkManager (Foreground Service + PeriodicWork) |
| HTTP client | OkHttp + Retrofit |
| Google auth | Google Identity Services (OAuth 2.0) |
| Microsoft auth | MSAL (Microsoft Authentication Library) |
| Dropbox auth | PKCE OAuth 2.0 |
| PDF parsing | PdfBox-Android |
| Office parsing | Apache POI |
| Dependency injection | Hilt |

### Key design decisions

**FTS5 index** — SQLite FTS5 is built into Android and requires no additional dependencies. The `snippet()` auxiliary function is used to extract highlighted previews of matched terms directly from the database.

**Delta sync** — all connectors implement `getChanges(accountId, changeToken?)`. On first run `changeToken` is null, triggering a full file list. On subsequent runs, only items changed since the last token are returned. Google Drive and OneDrive return actual deletion IDs; WebDAV-based providers fall back to a full re-list with eTag-based deduplication.

**Foreground Service** — `IndexingWorker` calls `setForeground(ForegroundInfo(..., DATA_SYNC))` immediately on start. This prevents Android from killing the worker mid-run (critical for OneDrive accounts with 10 000+ files).

**50 MB file limit** — files exceeding 50 MB are skipped silently. This prevents OOM crashes on devices with limited heap.

**Duplicate detection** — after each search, `FileIndexDao.getByFileNames()` retrieves all indexed entries matching the result file names. Groups with more than one distinct `accountId` and the same `fileSizeBytes` are considered duplicates.

---

## Build Instructions

### Prerequisites

- Android Studio Hedgehog or newer
- JDK 17 (bundled with Android Studio)
- A physical or virtual Android device running API 26 or higher

### Google Drive setup

1. Create a project in [Google Cloud Console](https://console.cloud.google.com/)
2. Enable the **Google Drive API**
3. Create an **OAuth 2.0 client ID** (Android app), enter the package name `me.fulltxt.app.dev` and the SHA-1 fingerprint of your debug keystore
4. Add your test account(s) to the OAuth consent screen → Test users

### OneDrive / MSAL setup

1. Register an application in [Azure Portal](https://portal.azure.com/) → App registrations
2. Add an Android redirect URI: `msauth://<package-name>/<base64-sha1-of-your-keystore>` (Azure stores it URL-encoded automatically)
3. Copy the **Application (client) ID** into `app/src/<variant>/res/raw/msal_config.json`

### Dropbox setup

1. Create an app in [Dropbox App Console](https://www.dropbox.com/developers/apps)
2. Enable scopes: `files.metadata.read`, `files.content.read`, `account_info.read`
3. Add the redirect URI: `fulltxt://dropbox-auth`
4. Copy the **App key** and **App secret** into the Dropbox auth manager

### Run

```bash
# Install on connected device (Windows)
.\gradlew.bat installDevDebug

# Install on connected device (macOS / Linux)
./gradlew installDevDebug
```

> **Note:** If Gradle cannot find the JDK, set `JAVA_HOME` to the JDK bundled with Android Studio (e.g. `$env:JAVA_HOME = "path\to\AndroidStudio\jbr"` on Windows or `export JAVA_HOME="path/to/AndroidStudio/jbr"` on macOS/Linux).

---

## Roadmap

| Status | Feature |
|---|---|
| ✅ | Google Drive, OneDrive, Dropbox, Nextcloud, ownCloud, MagentaCloud, Strato HiDrive, Yandex Disk |
| ✅ | Local FTS5 full-text index |
| ✅ | PDF, DOCX, XLSX, PPTX support |
| ✅ | Foreground Service (prevents background kill) |
| ✅ | Delta sync (change tokens) |
| ✅ | Daily automatic sync (PeriodicWork) |
| ✅ | Duplicate file detection |
| ✅ | Mobile data toggle (per-device) |
| ✅ | Index backup (export / import) |
| ✅ | Filter by provider, file type, date |
| ✅ | Light / dark theme switch (System / Light / Dark) |
| ✅ | Local folder indexing (via Storage Access Framework, recursive, delta-sync) |
| 🔜 | Multiple accounts per provider |
| ✅ | OpenDocument format support (`.odt`, `.ods`, `.odp`) |
| ✅ | Index export / backup |
| ✅ | Releases via Google Play, GitHub and Obtainium |

---

## License

Copyright © 2026 Florian Willnat

This program is free software: you can redistribute it and/or modify it under the terms of the
[GNU General Public License](LICENSE) as published by the Free Software Foundation, either
version 3 of the License, or (at your option) any later version. This program is distributed
WITHOUT ANY WARRANTY; see the GNU General Public License for more details.

**Additional permission under GNU GPL version 3 section 7:** If you modify this Program, or any
covered work, by linking or combining it with Google Play services, Google ML Kit or the Google
API Client Libraries (or modified versions of those libraries), containing parts covered by the
terms of their respective proprietary licenses, the licensors of this Program grant you additional
permission to convey the resulting work.
