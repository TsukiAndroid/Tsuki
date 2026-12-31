# Tsuki Cloud Phase 1 repository audit notes

Status: implementation audit notes for the design PR. Reviewed against the devel branch snapshot used for this Phase 1 work.

## Database and migration baseline

- Room database version: 37.
- The migration chain is registered from versions 1 through 37 and has an Android instrumentation migration test that checks each migration step and full migration.
- Core user data is spread across multiple tables and repositories; a cloud model must not treat the SQLite database as one opaque portable file.
- Room local IDs and relationships are implementation details, not cloud identity.

## Existing sync behavior

- Sync is implemented using Android AccountManager, SyncAdapters, ContentProviders, SyncController, and SyncHelper.
- SyncController observes only history, favourites, and favourite categories for automatic sync triggers.
- SyncHelper sends JSON POST requests to resource endpoints for favourites/categories and history.
- The sync DTOs include manga metadata and local identifiers.
- History and favourites use local deleted_at fields and garbage collection. The sync controller's retention/GC behavior is tied to whether sync is enabled and a short time window.
- SyncInterceptor attaches a bearer token and app/database version headers.
- SyncAuthApi posts email/password to the selected host's /auth endpoint.
- The existing network client has a general app-level SSL-bypass preference. Tsuki Cloud must use a dedicated strict transport policy and must never inherit a user-configurable certificate bypass.
- Existing sync is not E2EE and does not expose device-management flows in the inspected client code.
- The legacy auth flow stores the account password in Android AccountManager when creating the sync account, alongside a cached bearer token. The selected sync host is user-configurable; `SyncSettings` can add an `http://` scheme when one is omitted. This legacy credential/host model must not be reused for Tsuki Cloud. Cloud migration must never copy the old password or bearer token, and the Cloud client must enforce its own fixed/allowlisted HTTPS origin with strict TLS validation.

## Backup and restore behavior

BackupRepository creates ZIP sections for:
- history
- categories
- favourites
- settings
- reader_grid
- bookmarks
- sources
- scrobbling
- statistics
- saved_filters

The full-backup agent uses BackupRepository to create and restore the ZIP backup. It excludes SETTINGS and SETTINGS_READER_GRID from the automatic agent restore path, while the normal backup/restore workflow can handle them.

The settings backup code explicitly removes these keys before writing the settings section:
- AppSettings.KEY_APP_PASSWORD
- AppSettings.KEY_PROXY_PASSWORD
- AppSettings.KEY_PROXY_LOGIN
- AppSettings.KEY_INCOGNITO_MODE

This is a useful safety precedent, but it is not a complete cloud allowlist. `AppSettings.getAllValues()` exposes the entire preference map, while `AppSettings.upsertAll()` clears the whole preference store before inserting a map. Tsuki Cloud must define its own explicit allowlist and apply it without clearing unrelated local preferences. The settings inventory also contains Discord token material, local manga/novel directory paths, proxy configuration, SSL-bypass, and Telegram backup destination identifiers, all of which require exclusion or separate review.

## Record identity and deletion observations

### History

HistoryEntity uses manga_id as its primary key and stores created_at, updated_at, chapter_id, page, scroll, percent, deleted_at, and chaptersCount. The DAO soft-deletes history by setting deleted_at and has a garbage-collection query that physically deletes old tombstones. Its update path overwrites chapter, page, scroll, percent, and updated_at, and resets deleted_at to zero. This permits legitimate backward progress and rereads, so max-percent merging is unsafe; updated_at alone is not a causal revision. A cloud sync must preserve explicit deletion intent across long-offline devices rather than copying the local GC policy blindly.

### Favourites and categories

FavouriteEntity uses the composite key (manga_id, category_id), with sort_key, pinned, created_at, and deleted_at. FavouriteCategoryEntity uses a local integer category_id and stores title, order, track, visibility, and deleted_at. Both need stable cloud IDs and independent tombstone semantics. Favourite membership rows soft-delete individually and are later garbage-collected; favourite-category deletion also soft-deletes the category, while its foreign key cascades membership deletion when the category row is physically collected. The cloud layer must capture both category and membership deletion intent before GC/cascade, and must define whether a deleted category's memberships can be restored independently.

### Bookmarks

BookmarkEntity uses (manga_id, page_id) as its composite primary key and stores chapter_id, page, scroll, image URL, created_at, and percent. The bookmark DAO supports hard deletion, and the entity has a foreign key to MangaEntity with ON DELETE CASCADE. A sync layer therefore needs a durable cloud tombstone/change journal recorded before either direct bookmark deletion or parent manga deletion; it cannot infer deletions by looking only at current rows. page_id and chapter_id are local numeric identifiers and need a stable mapping strategy.

### Manga/source identity

MangaEntity uses a local manga ID and stores source, URL, public URL, titles, cover URLs, tags, and metadata. MangaSourceEntity uses the source string as its primary key. Source-qualified canonical URL is a candidate identity, but source renames and URL canonicalization need explicit alias handling.

### Preferences and restore safety

- AppSettings exposes the complete SharedPreferences map through `getAllValues()`.
- `upsertAll()` clears the entire preference store before inserting the supplied map. It is unsafe for partial cloud restore because unlisted device-local values would be erased.
- The inventory includes user-facing UI/reader choices, but also device-specific paths/URIs, cache and network controls, notification/background scheduling, app lock settings, source/tracker integrations, and transient preference keys.
- Explicit sensitive examples include app password, proxy login/password, Discord token, and SSL-bypass. Local manga/novel directories are device-bound. Telegram backup destination identifiers need separate privacy review.
- A final allowlist must be based on the actual key inventory and must use typed validation/versioning. Restore should update only approved keys, preserving every other local preference.

## Moonlog

The Moonlog tables are registered in Room under wrapped_reading_events, wrapped_reading_sessions, wrapped_legacy_progress, and wrapped_meta. The Kotlin package is currently wrapped/data, while the types use the io.github.space4414.tsuki.moonlog.data package.

ReadingEventEntity and ReadingSessionEntity use auto-generated local IDs. Reading events intentionally have no foreign key to history/manga, preserving recap snapshots after library removal. Reading sessions also store snapshot titles/source labels and an optional legacy_key with a unique index. These are strong candidates for separate stable cloud event IDs and deduplication keys.

The current BackupSection enum does not contain dedicated Moonlog event/session/legacy-progress sections. BackupRepository exports the older statistics table and history, and its restore path calls Moonlog import routines to synthesize legacy progress/sessions. Therefore current ZIP backups do not represent the complete modern Moonlog event/session dataset. This must be addressed before promising Moonlog cloud sync or claiming backup parity.

### Tracker/scrobbling

The inspected ScrobblingBackup stores tracker type, IDs, manga ID, target ID, status, chapter, comment, and rating. It is state, not an authentication token. Tracker credentials/tokens must remain excluded unless separately designed and reviewed.

## Testing

- The inspected database instrumentation test validates the complete migration chain and prepopulation.
- The inspected tree did not show dedicated sync protocol, sync conflict, or E2EE tests.
- Existing backup instrumentation tests exist, but new cloud-specific unit/instrumentation coverage will be required.

## Phase 1 implementation blockers

1. Design a local cloud-ID mapping/change journal, especially for hard-deleted bookmarks and records that are currently garbage-collected.
2. Define manga/source identity and alias migration.
3. Define per-record conflict behavior, especially reading progress, bookmark identity, category deletion, and favourites.
4. Build a reviewed preferences allowlist and a non-destructive allowlisted restore path. Do not reuse the entire settings backup map or call `AppSettings.upsertAll()` with a partial cloud map.
5. Ensure legacy AccountManager passwords, bearer tokens, and user-configurable sync hosts are never migrated into Tsuki Cloud.
6. Implement a durable cloud change journal for bookmarks and manga-delete cascades before any bookmark sync is enabled.
7. Treat reading progress as a non-monotonic user-controlled value; define an explicit conflict UX/policy instead of max-percent or timestamp-only merging.
6. Decide whether Moonlog events/sessions should become part of local backup format before cloud sync, and how historical records deduplicate across devices.
7. Select and test an Android 7-compatible E2EE library and recovery flow.
8. Define strict Cloud-only HTTPS networking that cannot inherit SSL bypass or arbitrary host configuration.
