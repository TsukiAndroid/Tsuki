# Tsuki application ID migration

Tsuki is preparing to move to shorter application IDs:

| Variant | Current application ID | Planned application ID |
|---|---|---|
| Stable | `com.space4414.tsuki` | `app.tsuki` |
| Alpha | `com.space4414.tsuki.alpha` | `app.tsuki.alpha` |
| Beta | `com.space4414.tsuki.beta` | `app.tsuki.beta` |

Debug builds keep their separate `.debug` suffix. The generation-aware Gradle configuration now selects these IDs for release builds. Debug builds append `.debug` to each variant ID.

Release version formats and the staged Stable/Beta/Alpha workflow are documented in [RELEASING.md](RELEASING.md).

## Important: this is a two-stage rollout

**Do not change the application IDs in the same release that first introduces this notice.**

1. Ship the migration notice while the existing IDs are still in use. This lets current installations receive the warning as an ordinary in-place update.
2. Give users time to create and verify backups.
3. In a later change, switch the application IDs to the planned values and publish the replacement APKs.
4. Keep the legacy release downloads available and provide a clear download destination for each replacement variant.

If the IDs are changed before the notice reaches users, Android treats the replacement as a separate app and existing installations will not receive the warning.

## What users are told

The in-app notice explains that:

- The legacy installation will stop receiving updates after the replacement app is released.
- Users must download the new Tsuki app to continue receiving updates.
- Users should create a backup using **Settings → Backup & Restore** before switching.
- The backup must be restored and checked in the replacement app before uninstalling the legacy app.

The popup can be postponed for seven days or dismissed permanently. A persistent entry remains in Settings and the Backup & Restore screen. The settings reminders are automatically hidden when the app is running under an `app.tsuki...` application ID.

## Backup and restore expectations

The migration uses Tsuki's existing backup and restore flow. It does not copy Android's private app data between packages. Users must save the generated backup somewhere they can access from the new installation, restore it there, and verify the important sections before removing the old app.

Do not promise that every device-only item or downloaded file will migrate unless it is explicitly included in and tested with the backup format.

## Release checklist for the package-switch change

- [ ] Confirm the migration-notice release has shipped under all legacy IDs.
- [ ] Confirm the popup appears on Stable, Beta, and Alpha legacy installations.
- [ ] Confirm postponing the popup works and it returns after seven days.
- [ ] Confirm permanent dismissal hides only the popup, not the Settings reminders.
- [ ] Confirm backup creation and restore work across old-to-new package IDs on Android 6 through 16.
- [ ] Confirm the replacement app IDs and `.debug` suffixes in built APK manifests.
- [ ] Confirm sync account types and content-provider authorities use the matching package generation.
- [ ] Confirm each old variant points users to the correct replacement download.
- [ ] Keep legacy releases available during the transition.
- [ ] Do not tell users to uninstall the old app until they have verified their restored data.

## Data included in the existing in-app backup

The current backup implementation serializes these sections: reading history, favorite categories, favorites, app settings, reader tap-grid settings, bookmarks, enabled sources, enabled scrobbling integrations, statistics, and saved filters. The restore flow reads these sections from the ZIP backup without requiring the original package ID.

Downloaded chapter files, caches, and other arbitrary app-private files are not represented by those backup sections. Users should keep the old installation until they have checked their restored library and progress, and should be prepared to download chapters again where necessary.
