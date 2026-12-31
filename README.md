<div align="center">

# 月 Tsuki

<p align="center">
  <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/refs/heads/devel/screenshots/icon.png" width="120" alt="Tsuki Logo"/>
</p>

**A free and open-source manga / manhwa / manhua and novel reader for Android.**

[![Tsuki Project](https://img.shields.io/badge/%F0%9F%8C%99%20Tsuki%20Project-TsukiAndroid%2FTsuki-6a0dad?style=flat&logo=github)](https://github.com/TsukiAndroid/Tsuki)
[![Official Website](https://img.shields.io/badge/Official%20Website-tsukiapp.vercel.app-c8b8ff?style=flat&logo=vercel&logoColor=white)](https://tsukiapp.vercel.app/)
![Android 6.0+](https://img.shields.io/badge/android-6.0+-brightgreen)
![Forked from Yukimi](https://img.shields.io/badge/forked%20from-Yukimi-orange)
[![Discord](https://img.shields.io/badge/Discord-Join%20Us-5865F2?style=flat&logo=discord&logoColor=white)](https://discord.gg/gXsesG8G7H)
<a href="https://hosted.weblate.org/engage/tsuki/"><img src="https://hosted.weblate.org/widget/tsuki/svg-badge.svg" alt="Translation status"></a>
[![GitHub APK Downloads](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/.github/badge-downloads.json&style=for-the-badge&color=c8b8ff&logo=android&label=GitHub%20APK%20Downloads)](https://github.com/TsukiAndroid/Tsuki/releases)
</div>

---

## 🌙 The Story

Tsuki means Moon in Japanese. The moon disappears sometimes, but it always comes back. Every app I tried died, one by one they all went dark. Tsuki is the one that will keep coming back no matter what.

It started as a personal mission, just wanting to read manga on an old Android 7 device that kept breaking every app I tried. What followed was a long road through SSL handshake errors, dead parser repos, and a graveyard of apps that kept getting taken down one by one.

This is a fully **Vibe Coded** app so nothing is promised. I don't have any professional dev experience. No Android Studio knowledge. Just stubbornness, curiosity, and a lot of trial and error. Eventually I used AI to help fix, fork, and ship something that would actually survive. This is the era of AI and I used it to make it happen.

This is **Tsuki (月)** , the app that refused to die.

---

## ✨ Features

📚 **1200+ manga sources** built-in via kotatsu-parsers-redo

🌐 **In-App Parsers** — add any website as a custom source directly inside the app. Favourite site got taken down? Add the mirror. New mirror appeared? Add that too. Works even if the app never gets another update. This is what makes Tsuki truly immortal. As development continues, more and more parsers will be added so Tsuki stays compatible with more sites over time.

⚙️ **Keiyoushi Extension** Support

🌐 **Browser Sources** — turn manga websites into saved, reusable sources with an integrated browser, automatic chapter detection, native-reader handoff, reading history, and tracker synchronization.

🖼️ **Adjustable cover background transparency** in Appearance settings

📖 Standard and Webtoon-optimized reader modes

📚 **Novel Reading Support** (Thanks to Futon)

⬇️ Download manga for offline reading

📌 Favorites, history and bookmarks
☁️ **Google Drive Backup & Restore** — save manual or scheduled backups through Android's system file picker, including to Google Drive when its document provider is available.

🔍 Search by name, genre and filters

✨ Smooth fade and slide animations across the app

🎨 Material 3 icons throughout

⚡ Performance Mode for low-spec and older Android devices

🌙 AMOLED dark theme support

🔒 App lock support

---

<details>
<summary>☁️ Google Drive Backup & Restore</summary>

Tsuki can back up your reading data to a file and restore it later. The backup flow uses Android's system document picker, so you can choose Google Drive or another installed document provider as the destination. **Google Drive availability depends on the Drive app and document-provider support on your device.**

### Create a backup
1. Open **Settings → Backup and restore → Create data backup**.
2. Choose Google Drive in the Android file picker, then select where to save the backup.
3. Wait for Tsuki's backup notification to confirm that the file was saved.

### Restore a backup
1. On the device where you want your data, open **Settings → Backup and restore → Restore from backup**.
2. Browse to the backup file in Google Drive or another provider.
3. Select the data sections you want to restore and confirm.

### Schedule automatic backups
1. Open **Settings → Backup and restore → Periodic backups**.
2. Enable periodic backups and choose **Output directory**.
3. Select a folder in Google Drive or another available document provider.
4. Set the backup frequency and how many older backups Tsuki should retain.

Backups include supported library data such as reading history, favorites, bookmarks, and settings. Downloaded chapter files are not included. Keep a copy of important backups somewhere you can access independently; cloud-provider behavior and background scheduling can vary by device and provider.

</details>

<details>
<summary>🌙 Moonlight UI</summary>

Moonlight UI is Tsuki's refreshed interface, built around a darker, more immersive visual style and a consistent soft-lavender accent. It brings the app's main reading areas and everyday controls into a more cohesive design while keeping Tsuki's manga and novel reading features at the center.

### A calmer, more cohesive interface
- **Dark, AMOLED-friendly presentation:** deep near-black surfaces, dark purple panels, and light lavender text and accents.
- **Consistent rounded components:** pill-shaped actions, softly rounded cards, outlined controls, and a floating rounded bottom navigation bar.
- **Reading at a glance:** the home dashboard can surface the current reading item, cover art, chapter progress, and a quick Resume action.
- **Refined navigation:** quick access to Home, Explore, Library, History, and Updates, with prominent search and app shortcuts.
- **Updated library experience:** saved titles, collection shelves, and reading filters are presented in a dedicated library view.
- **Integrated tracking controls:** manga details and Browser Source pages can expose chapter progress and supported tracker actions through Tsuki's interface.
- **Browser Source styling:** the in-app browser and Tsuki Tracker popup use the same dark surfaces, lavender outlines, and rounded controls.

Moonlight UI is a visual redesign of Tsuki, not a separate reader or content service. The screenshots below show the current interface, including the home dashboard, library, manga details, and Browser Source tracking experience.


More Moonlight UI refinements and additional screen showcases are in development. **More updates are coming.**
---

</details>

<details>
<summary>🌐 Browser Sources</summary>

Tsuki's Browser Source is more than a generic in-app web browser. It lets you save a manga website as its own source, browse that site inside Tsuki, recognize likely manga and chapter pages, and connect supported chapter pages to Tsuki's native reading and tracking features. It is designed to work with ordinary websites without requiring every site to have a dedicated built-in parser. Detection is heuristic, so compatibility can vary between websites.

### Browse websites inside Tsuki
- **Save a website as a Browser Source:** enter a site URL, give it a display name, and let Tsuki suggest the site's favicon. Saved sources can be opened again from Tsuki.
- **Browser navigation:** use the address/search field, back, forward, and refresh controls. You can also open the current page in an external browser.
- **Website compatibility controls:** toggle JavaScript, switch to a desktop-style user agent, clear website cookies, and keep site sessions in the WebView.
- **Reading-friendly controls:** the browser toolbar can collapse while scrolling down and return when scrolling up. A page-loading indicator shows navigation progress.
- **Built-in ad blocking:** toggle network-level request filtering and supported cosmetic EasyList/EasyPrivacy rules. Ad blocking is designed to avoid disrupting Cloudflare verification pages.
- **Cloudflare challenge handling:** Tsuki detects supported Cloudflare challenge pages and provides an in-app verification flow. Results depend on the website's protection and the device's WebView.

### Detect chapters and read in Tsuki
- **Automatic chapter-page recognition:** Tsuki checks common chapter URL patterns and counts distinct image requests to identify likely chapter pages.
- **Image extraction:** when a chapter is opened in Tsuki's reader, the browser inspects the rendered page for regular and lazy-loaded images, common lazy-load attributes, `srcset` and `picture` sources, and reader-area CSS background images. It filters common decorative assets and duplicate URLs.
- **Native reader integration:** supported chapter images can be passed into Tsuki's standard reader instead of forcing the user to keep reading inside the website. The handoff carries relevant page URLs and browser-session request context such as the chapter referrer, user agent, and cookies needed by image hosts.
- **Site-specific handling:** the image collector includes a MangaFire-specific path that reuses the chapter API request already made by the browser, including its session-bound token, to retrieve the ordered page list.
- **Page metadata:** Tsuki reads available page title and Open Graph metadata, such as the cover image, to identify the chapter in its reading flow.

### Reading history and progress
- **Resume where you left off:** Tsuki remembers the last visited URL and the scroll position for each saved Browser Source.
- **Per-source chapter history:** chapters opened through the native reader are recorded with their title, cover when available, URL, and read state. History is stored locally by Browser Source.
- **Read indicators:** known read chapter links can be visually marked on supported website pages.
- **Automatic and manual chapter progress:** Tsuki can detect chapter numbers from supported URL patterns, lets you correct progress manually, and keeps the Browser Source's saved progress independently of tracker services.

### Anime-list and manga-progress tracking
A saved Browser Source can be linked to:
- **AniList**
- **MyAnimeList (MAL)**
- **Kitsu**
- **Shikimori**

When a service is linked and a chapter number can be identified, Tsuki can synchronize reading progress. You can also edit the chapter number and manually sync it. Tracker linking and synchronization require the relevant account authorization, and each service may have its own compatibility limits.

### Additional browser tools
- Capture a screenshot of the webpage viewport and save it in Tsuki's app-specific BrowserSourceScreenshots folder.
- Manage tracker links and chapter progress from the browser's tracking controls.
- Use Browser Source as a saved custom source, or open a URL directly in Tsuki's browser where a saved source is not required for simple browsing.

**Compatibility note:** Browser Source is intended to make more manga websites usable from one place, but it cannot guarantee that every site or chapter will work. Sites may use unusual image delivery, DRM, unsupported scripts, login checks, anti-bot systems, or layouts that defeat automatic detection. The native-reader handoff works when Tsuki can extract fetchable image URLs and the site permits those requests.


Browser Source continues to evolve, with more compatibility improvements and refinements planned. **More updates are coming.**
---

</details>

## 📸 Screenshots

### Moonlight UI

  <p align="center">
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/moonlight/home.png" width="30%" alt="Moonlight UI home dashboard with reading progress and navigation"/>
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/moonlight/library.png" width="30%" alt="Moonlight UI library with saved manga and collection filters"/>
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/moonlight/manga-details.png" width="30%" alt="Moonlight UI manga details page with metadata and reading controls"/>
  </p>

  <p align="center">
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/moonlight/browser-source.png" width="30%" alt="Tsuki Browser Source displaying a manga chapter in the in-app browser"/>
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/moonlight/browser-tracker.png" width="30%" alt="Tsuki Tracker popup for updating chapter progress and linking external trackers"/>
  </p>

### Classic UI

  <p align="center">
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/screenshot_1.png" width="30%" alt="Classic UI screenshot 1"/>
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/screenshot_2.png" width="30%" alt="Classic UI screenshot 2"/>
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/screenshot_3.png" width="30%" alt="Classic UI screenshot 3"/>
  </p>

  <p align="center">
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/screenshot_4.png" width="30%" alt="Classic UI screenshot 4"/>
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/screenshot_5.png" width="30%" alt="Classic UI screenshot 5"/>
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/screenshot_6.png" width="30%" alt="Classic UI screenshot 6"/>
  </p>

  <p align="center">
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/screenshot_8.png" width="30%" alt="Classic UI screenshot 8"/>
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/screenshot_9.png" width="30%" alt="Classic UI screenshot 9"/>
    <img src="https://raw.githubusercontent.com/TsukiAndroid/Tsuki/devel/screenshots/screenshot_10.png" width="30%" alt="Classic UI screenshot 10"/>
  </p>

---

## 📦 Download

Visit the [official Tsuki website](https://tsukiapp.vercel.app/) for project information, features and downloads, or grab the latest APK directly from the [GitHub Releases](https://github.com/TsukiAndroid/Tsuki/releases) page.


---

## 🔐 Privacy Policy

Tsuki stores core reading data locally, but optional features such as crash reporting, synchronization, backups and third-party integrations may transmit information when enabled. Requests to external manga and novel sources also go directly to those providers.

For the complete explanation of data handling, optional features, third-party services and deletion, read the [Tsuki Privacy Policy](https://tsukiapp.vercel.app/privacy/#privacy-policy).

## 🛠️ Source Code

This repository: https://github.com/TsukiAndroid/Tsuki/tree/devel

---

## 🤝 Contributing

Tsuki is a one-person project and contributions are very welcome! Whether you know Kotlin, want to help add parsers, improve the UI, be a mod of the server or just want to be part of the community — everyone is welcome.

Join the Discord: https://discord.gg/gXsesG8G7H

## Repository activity

<p align="center">
  <a href="https://star-history.com/#TsukiAndroid/Tsuki&Date">
    <img src="https://api.star-history.com/svg?repos=TsukiAndroid/Tsuki&type=Date" width="100%" alt="Tsuki star history"/>
  </a>
</p>

---

## 🙏 Credits

**_.captainpirate._** — funding support and UI redesign ideas that shaped how Tsuki looks today

**Futon team** — whose files rescued Tsuki when Yukimi alone wasn't enough

**Kotatsu team** — Tsuki's grandparent project

**kotatsu-parsers-redo** — the parser library keeping this alive

---

## 📜 License

GPL-3.0 — see [LICENSE](LICENSE).

---

## ⚠️ Disclaimer

Tsuki is an open source Android application designed to help users organize and read manga from publicly available online sources.

Tsuki does **not** host, store, or distribute any manga content. All content is sourced from third-party websites. Tsuki is **not** affiliated with any manga publisher or distributor. Users are responsible for ensuring their use of the app complies with the laws of their country.

If you are a content owner and believe your rights are being infringed, please open an issue or contact us directly.

This project is a fork of [Yumemi](https://github.com/YumemiProject/Yumemi) and is distributed under the same open source license.

## F-Droid

F-Droid build preparation and maintainer notes are documented in [docs/FDROID.md](docs/FDROID.md). F-Droid builds are unsigned until F-Droid signs them; GitHub release builds continue to require the production signing key.
