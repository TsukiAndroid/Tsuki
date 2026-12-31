# Tsuki Cloud data model (Phase 1 proposal)

Status: mapping draft based on current devel Room and backup code. Not a final schema.

## Mapping rules

- Never expose Room auto-generated/local numeric IDs as global cloud identity.
- Use stable UUIDs for cloud records and maintain a local mapping to Room rows.
- Manga references need a source-qualified stable identity. A candidate is (source_key, canonical_manga_url), with aliases/migration for source renames and URL changes.
- Store user-authored state separately from source-provided manga metadata where possible.
- Use explicit record schema versions, logical revisions, and update metadata.
- Represent deletion with tombstones.
- Keep source credentials and other secrets outside the sync model.

## Initial candidate records

| Cloud record | Current local source | Mapping notes |
|---|---|---|
| favourite_category | FavouriteCategoryEntity | Local integer categoryId becomes stable cloud UUID. Preserve title, ordering, tracking, and visibility. |
| favourite_membership | FavouriteEntity | Composite local key (manga_id, category_id) becomes stable cloud record ID. Preserve pinned/sort state. |
| reading_progress | HistoryEntity | One progress record per manga cannot use naïve timestamp merge. Define progress merge and deletion semantics. |
| bookmark | BookmarkEntity | Composite local key (manga_id, page_id) is not assumed globally stable. Need stable bookmark UUID and chapter/page identity. |
| manga_reference | MangaEntity plus source identity | Store metadata needed to reconstruct references. Re-fetch source metadata where possible rather than treating cached metadata as authoritative. |

## Later candidates

| Cloud record | Current local source | Open questions |
|---|---|---|
| enabled_source | MangaSourceEntity/source repository | Source IDs may differ across parser versions/devices. Map by stable source key and validate availability. |
| saved_filter | SavedFiltersRepository/PersistableFilter | Requires stable source key and filter schema version. |
| reading_event/session | `ReadingEventEntity` / `ReadingSessionEntity` | Both use local auto-generated IDs. Events intentionally survive library removal and preserve title/source snapshots; sessions include snapshots and an optional unique `legacy_key`. Introduce stable cloud event/session UUIDs and deterministic import deduplication. |
| reading_statistic | StatsEntity | Current stats use (manga_id, started_at) as primary key and reference history. Need stable event/session identity and migration behavior. |
| scrobbling_state | ScrobblingEntity | Exclude credentials/tokens and define per-tracker semantics. |

## Backup format relationship

BackupRepository currently writes ZIP entries represented by BackupSection, including history, categories, favourites, settings, reader_grid, bookmarks, sources, scrobbling, statistics, and saved_filters.

The backup format is a useful import/export reference, but not the cloud protocol. It contains local identifiers and snapshot-oriented sections; cloud sync needs stable identities, incremental revisions, tombstones, and conflict rules.

The Android full-backup agent also creates/restores the ZIP backup while excluding selected settings sections from automatic restore. Preserve this behavior independently of Tsuki Cloud.

## Preferences allowlist

Do not sync `AppSettings.getAllValues()` wholesale. The existing ZIP backup removes the app password, proxy password/login, and incognito-mode key before serializing settings, but that is only a partial exclusion list, not a cloud-safe allowlist. Also, `AppSettings.upsertAll()` clears the complete SharedPreferences store before inserting its input map, so cloud restore must not call it with a partial allowlist; it must apply approved keys without deleting unrelated device-local preferences.

Review settings by purpose and approve individual keys only. Likely candidates include user-facing presentation choices (theme, language, list layout, Moonlight layout, dashboard arrangement, and reader controls), subject to schema/version compatibility. Keep device-local paths and URIs, download directories, cache/performance/network settings, notification and background-work controls, transient UI state, and hardware-specific options local unless explicitly justified.

Explicitly exclude authentication and credential material, including app/proxy credentials, source/browser cookies and passwords, tracker tokens, Discord tokens, and any future Tsuki Cloud session or key material. Do not sync security overrides such as SSL-certificate bypass. Local manga/novel directory paths and selected storage directories are device-bound. Telegram backup destination identifiers and similar integration routing values require separate privacy review rather than being treated as ordinary preferences.

Reader grid settings may be considered user data, but should be separately versioned because their representation may change with UI updates. A complete key-by-key allowlist remains an implementation blocker.

## Conflict policy candidates

| Record | Proposed merge direction | Must resolve before implementation |
|---|---|---|
| Favourite membership | Per-membership revision; independent add/remove tombstones | Concurrent add/remove and category deletion |
| Category | Per-category UUID/revision plus independently versioned membership edges | Local category ID is an integer; category title/order/visibility and favourite membership can change independently. Category deletion is soft first, but physical category GC cascades membership-row deletion. The cloud journal must capture category and membership tombstones before GC/cascade and define deterministic behavior when another device adds a membership during deletion. |
| Reading progress | Per-device revision with explicit user-action semantics; never blindly take the largest percent | Current `HistoryDao.update()` overwrites chapter/page/scroll/percent and clears `deleted_at`; users can move backward, reread, or reset. Percent alone is not a safe merge key, and `updated_at` is not a causal revision. |
| Bookmark | Per-bookmark UUID, immutable source locator snapshot, and durable tombstone | Local primary key is `(manga_id, page_id)`; both IDs are device-local. Bookmark rows hard-delete and cascade when the parent manga is deleted, so a cloud change journal/tombstone must record deletion before local rows disappear. |
| Preferences | Per-key or grouped revision | Device-specific versus account-wide preferences |

A single account-wide last-write-wins timestamp is not an acceptable universal conflict policy.

## Migration from existing sync

1. Keep existing local Room data untouched.
2. Introduce stable cloud IDs and a mapping table in a future database migration.
3. On first cloud enablement, create an encrypted baseline from current local records.
4. Do not automatically merge legacy remote data until it can be authenticated, mapped, and conflict-checked.
5. Offer an explicit migration/import path if legacy server data can be retrieved safely.
6. Disable old sync only after the new system is proven and the user confirms migration; do not silently delete old account or remote data.
7. Preserve manual ZIP backup/restore as a recovery path.

## Remaining audit gaps

Moonlog entity and session identity behavior has been inspected, but the cloud mapping and deduplication rules are not finalized. The full settings key inventory still needs a key-by-key allowlist review. Source identity stability and parser/source rename aliases remain unresolved. Bookmark page/chapter identity needs a stable cross-device mapping. The current history update path permits backward progress and resets deletion state, so timestamp-only or max-percent conflict resolution is unsafe. Bookmark hard deletion and manga-delete cascades require a change journal that survives row removal. Tracker credential boundaries must remain separate from tracker progress state. Conflict rules and tombstone retention also remain open.
