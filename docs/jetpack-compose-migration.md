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

Choose a self-contained, low-risk screen or component and migrate it to Compose.
The pilot must preserve existing navigation, ViewModel state, accessibility,
localization, and theme behavior. Compare behavior on Android 6, Android 7,
and a current Android version before expanding the migration.

## Phase 3: shared UI building blocks

Create reusable Compose components for cards, buttons, dialogs, navigation
items, loading and empty states. Keep design tokens aligned with the existing
Tsuki and Moonlight UI options.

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

Phase 1 foundation is being introduced. No existing production screen has been
switched to Compose yet; the first production pilot is the next step.
