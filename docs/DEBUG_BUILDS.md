# Persistent CI Debug APK Signing

Tsuki's CI debug APKs use a dedicated signing key so a newer debug build can update an older one without uninstalling it. This key is separate from the production release key.

## Create the key once

Run this locally with a JDK installed. Choose and safely store your own strong passwords:

```bash
keytool -genkeypair -v \
  -keystore tsuki-debug-signing.jks \
  -storetype JKS \
  -storepass 'CHOOSE_A_STORE_PASSWORD' \
  -keypass 'CHOOSE_A_KEY_PASSWORD' \
  -alias tsuki-debug \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Tsuki CI Debug, OU=Android, O=Tsuki"
```

Do not regenerate this key after CI builds have been distributed. Keep a secure backup. Never use the production release keystore as the debug key.

## Add GitHub Actions repository secrets

In the Tsuki repository, open **Settings → Secrets and variables → Actions → New repository secret** and add:

| Secret | Value |
|---|---|
| `DEBUG_KEYSTORE_BASE64` | Base64 encoding of the complete `tsuki-debug-signing.jks` file |
| `DEBUG_KEYSTORE_PASSWORD` | The keystore password |
| `DEBUG_KEY_ALIAS` | `tsuki-debug` |
| `DEBUG_KEY_PASSWORD` | The key password |

To produce the base64 value:

- macOS/Linux: `base64 -w 0 tsuki-debug-signing.jks` (on macOS, use `base64 tsuki-debug-signing.jks | tr -d '\\n'`)
- PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("tsuki-debug-signing.jks"))`

When all four secrets are present, the workflow uses this persistent key for Alpha, Beta, and Stable debug builds; their package IDs remain separate. If all four secrets are absent, CI falls back to the runner's default debug key so compilation and tests can still run, but those APKs are not guaranteed to update APKs from earlier CI runs. A partially configured set of secrets fails early. Configure all four secrets to retain install-over-existing-debug-APK behavior. CI debug builds use the new application-ID generation.

## Debug package IDs

- Alpha Debug: `app.tsuki.alpha.debug`
- Beta Debug: `app.tsuki.beta.debug`
- Stable Debug: `app.tsuki.debug`

Debug APK version codes use the GitHub Actions workflow run number, which increases between runs so Android can install each build as an update.

## First install after this change

The new `.debug` package IDs are intentionally different from the old debug IDs. Install the new debug APKs alongside the old ones once. After that first install, later CI builds with the same package ID and persistent signing key can update them in place while preserving app data.

Local Android Studio debug builds continue to use the machine's normal Android debug keystore. The persistent key is used by the CI debug workflow.
