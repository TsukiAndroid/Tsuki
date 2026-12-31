# Tsuki Cloud architecture (Phase 1 proposal)

Status: design proposal, not an implementation contract.

## Goals

Tsuki Cloud provides account-based cross-device synchronization for a user's library and selected preferences. It must be offline-first, preserve local data, support Android 7+, and keep user content unreadable to the service operator through end-to-end encryption (E2EE).

Existing manual and Android backup/restore paths remain available. Cloud sync is an additional service, not a replacement for local backups.

## Current application foundations

The current devel branch contains:

- Room database version 37, with migrations through Migration36To37.
- Room entities for manga metadata, history, favourites/categories, bookmarks, tracker/scrobbling data, statistics, and Moonlog-related records.
- BackupRepository, which serializes named ZIP sections and restores them into Room/settings repositories.
- Existing sync code under app/src/main/kotlin/io/github/space4414/tsuki/sync/, using Android AccountManager, SyncAdapters/ContentProviders, and JSON /resource/... requests.
- WorkManager is already a project dependency, but the current sync implementation is not designed around a dedicated WorkManager sync engine.

The existing sync implementation is a behavioral reference, not a safe backend to repoint unchanged. It has no E2EE envelope, uses local database identifiers in payloads, and its configurable host/authentication flow needs a stricter HTTPS-only trust model.

## Proposed components

### Android client

1. Account/authentication layer: account creation, email verification, session refresh/revocation, and device listing/revocation.
2. Encryption vault: creates and unlocks the user's data-encryption key (DEK), wraps it for passphrase and recovery-key access, and encrypts/decrypts records.
3. Sync repository: maps Room/settings data to stable cloud records, applies downloaded changes transactionally, tracks a durable cursor, and resolves conflicts.
4. Sync scheduler: WorkManager for constrained background work and an explicit Sync Now action. Scheduling must not interrupt foreground reading.
5. Settings UI: account state, encryption/recovery setup, sync status, last successful sync, manual sync, automatic sync, Wi-Fi-only, device management, and sign-out.

### Tsuki Cloud service

1. Account and email-verification/recovery service.
2. Device/session registry and revocable authentication tokens.
3. Encrypted-object storage and incremental change feed.
4. Quota/rate-limit enforcement and operational monitoring that does not log plaintext or secrets.

The server stores ciphertext and minimum routing/version metadata. It must never receive the DEK or plaintext library records.

## Data flow

1. The user signs in. Authentication proves account access but does not unlock encrypted library data.
2. The client unlocks the encryption vault using the encryption passphrase or recovery key.
3. Local changes are serialized into versioned logical records, encrypted on-device, and uploaded as opaque ciphertext.
4. The server validates account ownership, envelope size, versions, quotas, and object revision. It does not decrypt content.
5. Other devices fetch changed ciphertext after their stored cursor, verify and decrypt locally, then apply changes in a Room transaction.
6. The client advances its cursor only after successful local application. Failed/interrupted work is retried idempotently.

## Initial scope

Initial candidates:
- Favourites and favourite categories.
- Reading history and progress.
- Bookmarks.
- A reviewed allowlist of non-secret app and reader preferences.

Later candidates, after separate audits:
- Enabled source configuration and saved filters.
- Moonlog reading events/sessions and reading goals.
- Selected tracker state, only after defining safe credential handling and stable identity.

Excluded by default:
- Downloaded manga/novel chapter files and caches.
- Browser cookies, website passwords, source login credentials, proxy credentials, and other secrets.
- Parser caches and transient HTTP/WebView state.
- Tracker access tokens. Users reconnect tracker accounts on a new device unless a separately reviewed secure credential-transfer design is introduced.

## Local data and record identity

Local Room primary keys are not assumed globally stable across installations. The cloud model must use stable logical IDs, such as UUIDs, and a mapping layer to local database IDs.

For manga identity, source identifier plus canonical source manga URL is a candidate natural key, but source migrations, URL changes, and duplicate entries require explicit reconciliation. Title or cover URL must not be treated as unique identity.

## Sync behavior

- Local writes succeed without network access.
- Sync is incremental; no full database upload on every change.
- Deletions use encrypted tombstones retained until relevant devices acknowledge them or a conservative retention policy applies.
- Each record has a schema version, stable ID, logical revision, and update metadata.
- Conflict handling is data-type-specific. A global last-write-wins policy is insufficient for reading progress, bookmarks, and category membership.
- Server change cursors are opaque and account-scoped.
- Upload/download operations are idempotent and safe to retry.
- The client must not advance its cursor until a downloaded batch is committed locally.
- The UI distinguishes local saved state, pending upload, last successful sync, and errors.

## Build variants and environments

Alpha, Beta, and Stable need explicit environment configuration. Production data must not mix with development/test accounts or servers. Recommended default: released channels share the production account and data, while debug/test builds use a separate environment. Confirm this before implementation.

## Deployment boundary

The backend should be independently deployable and versioned. It may live in a dedicated server/ directory in this repository if a monorepo is preferred, but it needs its own build, deployment, secrets, and operational documentation. No production host/provider is selected in this phase.

## Non-goals

- Replacing existing ZIP backup/restore.
- Uploading downloaded chapters by default.
- Making server-side content search possible over plaintext.
- Syncing every preference without review.
- Promising unlimited storage or a fixed device quota before infrastructure costs are known.

## Open decisions

1. Production hosting/provider, region, database, object storage, backups, and budget.
2. Account sign-in method and email delivery provider.
3. Recovery model and cryptographic library/algorithms after Android 7 compatibility review.
4. Production environment sharing across app variants.
5. Initial free storage quota and device limit.
6. Data-type-specific conflict behavior and user-visible conflict handling.
7. Retention/deletion policy, including account deletion and stale-device tombstones.
