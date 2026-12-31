# Tsuki Cloud sync protocol (Phase 1 proposal)

Status: draft for architecture review. Routes and schemas below are proposed, not deployed APIs.

## Principles

- HTTPS only. Reject cleartext HTTP and invalid TLS certificates.
- Authentication and data encryption are separate.
- All library payloads are encrypted on the client before upload.
- The server stores opaque encrypted envelopes and never receives plaintext library data or the DEK.
- Every operation is authenticated, account-scoped, bounded, and safe to retry.
- API and record schema versions are explicit.

## API versioning

Use a versioned base path, proposed as /v1. Breaking changes require a new major API version. Unknown optional envelope fields may be ignored; unknown required versions must fail safely.

Timestamps are UTC Unix milliseconds. Server timestamps are authoritative for server receipt/retention, not for deciding every content conflict.

## Proposed endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | /v1/auth/register | Create account |
| POST | /v1/auth/login | Authenticate |
| POST | /v1/auth/refresh | Refresh session |
| POST | /v1/auth/logout | Revoke current session |
| POST | /v1/auth/verify-email | Verify email |
| POST | /v1/auth/password-reset/request | Start account password reset |
| POST | /v1/auth/password-reset/confirm | Complete account password reset |
| GET | /v1/devices | List registered devices |
| DELETE | /v1/devices/{deviceId} | Revoke a device |
| GET | /v1/sync/changes?cursor=... | Fetch encrypted changes |
| PUT | /v1/sync/objects/{objectId} | Create/update encrypted object |
| DELETE | /v1/sync/objects/{objectId} | Submit encrypted deletion marker |
| GET | /v1/sync/status | Quota and service status |

These are logical routes only. Exact schemas, pagination, rate limits, and error codes must be finalized with the backend.

## Encrypted object envelope

Proposed illustrative envelope:

    {
      "envelope_version": 1,
      "object_id": "stable-uuid",
      "record_type": "reading_progress",
      "record_schema_version": 1,
      "key_version": 1,
      "nonce": "base64",
      "ciphertext": "base64",
      "client_revision": 12,
      "client_updated_at": 1790000000000
    }

The encrypted plaintext is a serialized logical record or bounded batch. Authenticated-encryption additional data (AAD) should bind at least account ID, object ID, record type, record schema version, and key version to prevent silent relabeling.

The server may retain minimal routing metadata such as object ID, opaque cursor/revision, ciphertext size, and server receipt time. Avoid plaintext manga titles, chapter names, URLs, or record contents in server logs/indexes.

The final envelope must specify maximum sizes, canonical encoding, nonce rules, authentication-tag handling, and exact AAD encoding. The sample is illustrative, not cryptographically complete.

## Change feed and cursors

- Each account has an ordered change feed or equivalent opaque cursor.
- A response includes a page of encrypted envelopes, a next cursor, and a has_more indicator.
- The cursor is opaque and cannot be constructed/incremented by the client.
- Persist the cursor only after every object in the page is authenticated, decrypted, validated, and committed locally.
- Replaying a page must be safe.
- Revoked devices cannot fetch changes or upload objects.
- Cursor expiration returns a recoverable response that triggers a safe re-baseline, not silent data deletion.

## Upload semantics

An upload includes object ID, expected server revision (or explicit create-only condition), encrypted envelope, and an idempotency key. The server returns accepted server revision and change cursor.

A stale expected revision returns a conflict response with the current opaque envelope/revision or conflict reference. The client resolves the conflict using the data-type-specific policy and submits a new version. The server never resolves plaintext conflicts. Compound logical records such as category membership should use independently addressable object IDs or an atomic batch so concurrent changes to unrelated memberships do not overwrite one another.

## Deletion semantics

Deletion is an encrypted tombstone record, not immediate physical removal. Tombstones carry stable object ID, logical revision, and deletion metadata inside ciphertext. The client must persist a local change-journal entry in the same database transaction as a delete, before the source row can be hard-deleted or removed by a foreign-key cascade. This is especially important for bookmarks, whose local rows can disappear when a manga row is deleted. Tombstone retention must allow offline devices to reconnect. Physical garbage collection requires a documented policy and must not resurrect deleted records from stale devices.

For a baseline import, the client must not infer that an absent object is deleted unless the server explicitly marks the baseline as complete and the client has committed the full baseline. Partial pages, interrupted downloads, or filtered datasets must never cause mass local deletion.

## Error categories

At minimum:
- UNAUTHENTICATED, SESSION_EXPIRED, DEVICE_REVOKED
- EMAIL_UNVERIFIED
- ENCRYPTION_KEY_REQUIRED, KEY_VERSION_UNSUPPORTED
- SCHEMA_VERSION_UNSUPPORTED, INVALID_ENVELOPE
- REVISION_CONFLICT, CURSOR_EXPIRED
- QUOTA_EXCEEDED, RATE_LIMITED
- PAYLOAD_TOO_LARGE
- SERVICE_UNAVAILABLE, INTERNAL_ERROR

Responses must not reveal whether another user's object IDs or email addresses exist.

## Limits and pagination

Limits are not selected yet. Define maximum envelope size, batch size, page size, request rate, account quota, and device count based on provider costs and Android memory constraints. Process bounded pages rather than loading an entire account snapshot into memory.

## Account deletion

Account deletion revokes all sessions/devices and deletes server-side ciphertext and account metadata according to the published retention policy. Clearly warn that data cannot be recovered after recovery material is destroyed. Account deletion is distinct from local sign-out.
