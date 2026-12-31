# Tsuki Cloud security design (Phase 1 proposal)

Status: threat-model and design proposal. No cryptographic implementation or algorithm choice is approved here.

## Security goals

- The cloud service/storage provider cannot read synced library contents.
- Network observers cannot read or modify requests.
- A revoked device cannot continue accessing the account.
- Account-password reset does not silently destroy or bypass E2EE.
- Encryption-key recovery is explicit and tested.
- Secrets and plaintext are not written to logs, crash reports, analytics, or unintended backups.

## Threat model

Protect against network interception, malicious/compromised storage infrastructure, accidental server-side disclosure, stolen session tokens, and unauthorized account access.

E2EE does not protect data on an already unlocked and compromised device, screenshots, malicious accessibility services, or a user who shares recovery material. It does not hide all metadata: the service may still learn account identity, device/session activity, ciphertext sizes, and sync timing.

## Separate account authentication from data encryption

Account credentials authenticate the user to Tsuki Cloud. They are not the only key capable of decrypting user data.

Proposed model:

1. Generate a random data-encryption key (DEK) on the client using a cryptographically secure random source.
2. Derive a wrapping key from a user-selected encryption passphrase using a vetted password-based KDF, unique random salt, and reviewed parameters.
3. Wrap the DEK using authenticated encryption.
4. Generate a high-entropy recovery secret and create a second independent wrapped copy of the DEK.
5. Store wrapped DEK records and KDF parameters on the server. Never upload the raw DEK, passphrase, or recovery secret.
6. Keep an unlocked DEK in memory only as long as practical. Protect locally persisted key material using Android Keystore where compatible, with an explicit fallback for supported older Android versions.

Show the recovery secret once, ask the user to confirm they saved it, and warn that account-password reset cannot recover encrypted data without the encryption passphrase or recovery secret.

## Account password reset versus encryption recovery

A normal account password reset changes authentication credentials only. It must not rewrap or replace the DEK automatically.

If the user still has an unlocked trusted device, a deliberate key-rewrap flow may allow a new encryption passphrase. If all trusted devices are lost and the recovery secret is unavailable, encrypted cloud data is unrecoverable. The UI must say this plainly before enabling sync.

## Cryptographic requirements

Do not implement cryptographic primitives manually.

Before selecting a library/algorithms, verify:

- Android 7/API 24 compatibility and supported CPU architectures.
- Library maintenance and availability in app distribution channels.
- Authenticated encryption and nonce uniqueness requirements.
- Password KDF resistance to offline guessing, with tunable parameters and reasonable low-memory-device performance.
- Secure random generation and constant-time authentication-tag verification.
- Key rotation/migration strategy.
- Interoperability test vectors and independent review.

A candidate design may use AES-256-GCM or XChaCha20-Poly1305 and a memory-hard KDF such as Argon2id, but no choice is committed until compatibility and implementation review. PBKDF2 is a possible compatibility fallback only after documented security review and carefully selected parameters.

## Transport and authentication

- HTTPS is mandatory for every production endpoint.
- Reject http://, redirects that downgrade HTTPS to HTTP, invalid certificates, and insecure custom hosts.
- Do not disable certificate validation for Tsuki Cloud.
- Use short-lived access tokens and rotating refresh tokens in Android-appropriate protected storage.
- Refresh-token reuse should revoke the affected token family/session.
- Device revocation blocks future server access but cannot erase plaintext already downloaded.
- Never send account passwords to arbitrary configurable hosts.
- Rate-limit login, registration, password reset, and recovery attempts.
- Never log authorization headers, passwords, recovery material, plaintext payloads, or keys.

## Device model

Each installation registers a device with a user-visible name, app channel/version, creation time, and last-seen time. Device identifiers are random and not derived from hardware serial numbers or persistent hardware identifiers.

Users can revoke another device. Explain that revocation cannot erase data already downloaded to that device.

## Data minimization

Do not sync source credentials, browser cookies, WebView state, proxy passwords, tracker tokens, or downloaded chapter files by default. Future credential sync requires a separate threat model and explicit opt-in.

## Backups and observability

- Server database/object backups contain ciphertext only.
- Encrypt server-side backups at rest as defense in depth, not as a replacement for client-side E2EE.
- Logs contain request IDs, coarse error categories, and operational metrics only.
- Crash reports must not include decrypted payloads, secrets, or key material.
- Define deletion and backup-expiry windows before launch.

## Required security tests/reviews

- Known-answer tests for encryption, decryption, key wrapping, and recovery.
- Tampered ciphertext, nonce, AAD, envelope, and wrong-key tests.
- Wrong passphrase/recovery-secret rate and UX tests.
- Password reset does not alter encryption access.
- Device revocation and refresh-token rotation tests.
- Interrupted upload/download and replay/idempotency tests.
- Android 7 low-memory/performance tests.
- Independent review of the chosen crypto library/protocol before production launch.
