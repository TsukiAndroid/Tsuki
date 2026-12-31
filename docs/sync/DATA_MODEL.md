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
| reading_event/session | Moonlog entities | Inspect entity/DAO behavior; define deduplication, retention, and privacy controls. |
| reading_statistic | StatsEntity | Current stats use (manga_id, started_at) as primary key and reference history. Need stable event/session identity and migration behavior. |
| scrobbling_state | ScrobblingEntity | Exclude credentials/tokens and define per-tracker semantics. |

## Backup format relationship

BackupRepository currently writes ZIP entries represented by BackupSection, including history, categories, favourites, settings, reader_grid, bookmarks, sources, scrobbling, statistics, and saved_filters.

The backup format is a useful import/export reference, but not the cloud protocol. It contains local identifiers and snapshot-oriented sections; cloud sync needs stable identities, incremental revisions, tombstones, and conflict rules.

The Android full-backup agent also creates/restores the ZIP backup while excluding selected settings sections from automatic restore. Preserve this behavior independently of Tsuki Cloud.

## Preferences allowlist

Do not sync all SharedPreferences wholesale. Build an explicit allowlist of user-facing, non-secret preferences and review each key. Exclude authentication tokens, source credentials, cookies, proxy credentials, device-local paths, download directories, cache settings, notification/device settings, and transient UI state unless a specific preference is deliberately approved.

Reader grid settings may be considered user data, but should be separately versioned because their representation may change with UI updates.

## Conflict policy candidates

| Record | Proposed merge direction | Must resolve before implementation |
|---|---|---|
| Favourite membership | Per-membership revision; independent add/remove tombstones | Concurrent add/remove and category deletion |
| Category | Per-category revision; stable category UUID | Concurrent rename/reorder and deletion with memberships |
| Reading progress | Merge by chapter identity and monotonic progress where valid | Backward navigation, rereads, reset progress, different chapter ordering |
| Bookmark | Per-bookmark UUID and revision | Page identity changes, duplicate bookmarks, chapter removal |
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

## Audit gaps

Moonlog entity/DAO details, full settings dump allowlist, source identity stability, bookmark page identity, and tracker credential boundaries need deeper code inspection before this model is finalized.
