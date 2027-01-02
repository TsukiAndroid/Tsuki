# Jetpack Compose migration

## Goal

Move Tsuki's user interface to Jetpack Compose gradually without replacing the
existing application architecture or risking the reading, parser, backup,
database, download, and source systems.

## Why incremental

Tsuki is a mature app with many Activities, Fragments, custom Views, and
ViewBinding screens. A full rewrite in one step would create a large regression
surface, especially for older Android devices. Compose and the existing View
system can coexist, so each screen can be migrated and verified independently.

## Phase 1: foundation

- Enable the Kotlin Compose compiler plugin and Compose build feature.
- Add Compose UI, Material 3, Preview, and Activity integration dependencies.
- Establish Tsuki's Compose color scheme, including Moonlight's dark palette.
- Keep all existing View-based screens and themes operational.

## Phase 2: first production pilot

- Migrated the Profile and Achievements screen to Compose.
- Migrated the Moonlight Home welcome panel, reading-activity companion card, quick-action rail, recent-reading carousel, and updates/recommendations/library manga shelves to Compose. The hero continue-reading banner remains on ViewPager2 while its adapter, animation policy, and page indicator are preserved.
- Kept ProfileViewModel, achievement domain state, image picking, name editing,
  refresh behavior, and unlock/error feedback in place.
- Retained the existing AppCompat toolbar and Activity window-inset handling.

## Phase 3: shared UI building blocks

- Added reusable TsukiCard, TsukiSectionHeader, TsukiEmptyState, and
  TsukiLoadingState composables.
- Migrated the Announcements screen to Compose, including announcement cards, empty state, refresh-frequency control, and secure external links. The existing repository, read-state behavior, and SwipeRefreshLayout pull-to-refresh integration remain in place.
- Migrated the Reading Statistics screen to Compose, including period selection, favourite-category filters, statistics list, empty state, and Compose-hosted legacy pie chart. Existing statistics ViewModel/repository, manga-stat navigation, Moonlog action, and clear confirmation remain intact.
- Migrated the per-manga Reading Statistics adaptive sheet to Compose, including a native Compose Canvas daily-pages chart, manga details action, start-date context, and total-pages summary. The existing MangaStatsViewModel and StatsRepository remain the source of truth.
- Migrated shared RecyclerView list headers, empty states, and informational rows to Compose. These shared building blocks now cover History, Bookmarks, and other screens using the common list adapters, while retaining existing item models and callbacks.
- Migrated the All Bookmarks grid's page-thumbnail cards to Compose, retaining the existing bookmark image pipeline, reading-progress display, RecyclerView adapter, click handling, and multi-selection decoration.
- Migrated Moonlight Library's header, saved-title/shelf summary, manage-shelves action, and scrollable category navigation to Compose. Category selection now uses subtle animated color/size transitions, and the live library summary animates when counts change. Existing category counts, ViewPager2-backed category pages, selection-mode locking, hide/edit/delete/manage actions, and the existing manga-list selection/sorting flows remain connected.
- Migrated both Moonlight and standard Explore recommendation manga cards to Compose, retaining
  the existing ViewPager2 paging, indicator, recommendation models, cover-image
  loader, and manga detail click callback.
- Refreshed the Moonlight Settings root brand card and category cards with a more premium rounded layout, lavender-accent icon surfaces, clearer hierarchy, and improved spacing while retaining the existing PreferenceFragment navigation and settings storage.
- Components use Material 3 theme tokens and can be shared by future screens.
- Explore's multi-selection and source-management behavior remain on their existing implementations.

## Phase 4: screen-by-screen migration

Prioritize screens with limited platform-specific behavior. Keep complex
reader, WebView, source-authentication, and system integration flows on their
existing implementations until a dedicated migration is justified.

## Compatibility and safety rules

- Preserve minSdk 23 and Android 6 support.
- Do not remove ViewBinding or Fragment dependencies during the migration.
- Do not rewrite repositories, database, WorkManager jobs, parsers, or backup
  code as part of UI migration.
- Keep navigation and state ownership in existing ViewModels where possible.
- Avoid introducing a second source of truth for settings or UI state.
- Require Alpha, Beta, Stable, and F-Droid CI checks for each migration batch.
- Migrate incrementally and retain a rollback path until each screen is proven.

## Current status

Compose foundation and the Profile/Achievements pilot are implemented on the
migration branch. Shared building blocks are now available. The Profile/Achievements screen and Moonlight Home welcome panel now use Compose.
The Home dashboard's continue-reading hero banner remains on ViewPager2; quick actions, recent reading, and updates/recommendations/library shelves now render with Compose. Existing ViewModel flows, cover loading, section visibility/order settings, and navigation callbacks remain intact. Announcements and Reading Statistics now use Compose for their screen content while retaining their existing repositories and platform integrations. All Bookmarks now uses Compose for its individual page-thumbnail cards while keeping the existing grid, selection, save/remove actions, and reader navigation. Shared list headers, empty states, and informational rows are also Compose-backed across History and Bookmarks. Moonlight Library's category manga grids remain on the shared list implementation for now, while its container chrome is Compose-backed. Moonlight Settings keeps the existing preference destinations and settings behavior, with refreshed premium card styling. Category selection and live summary changes have lightweight Compose animations. The overall Statistics pie chart remains the existing custom View hosted inside Compose; the per-manga daily-pages chart is now drawn natively with Compose Canvas. Explore's Moonlight quick actions, grouped-source destination, source cards, and both recommendation card styles now render with Compose, while the existing data, image loading, paging, and navigation layers are retained. The source-selection controller and ViewPager2 container remain on their existing implementations.
