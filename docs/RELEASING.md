# Tsuki release versioning

Tsuki uses semantic versions for user-facing Stable and Beta releases. Alpha is an internal testing channel and is not published as a GitHub Release.

## Stable

- Format: `MAJOR.MINOR.PATCH`
- The Stable workflow creates a **draft GitHub Release by default**. Review the generated changelog, edit the release description, and publish it manually when ready. You can turn off the Draft option when dispatching the workflow if you intentionally want an immediate public release.
- The Stable workflow defaults to `1.6.2` for the legacy-application-ID migration notice.
- Enter `2.0.0` when publishing the first Stable build with the new application ID.
- The separate tagged-release workflow accepts tags such as `v2.0.0`.

## Beta

- Format: `MAJOR.MINOR.PATCH-beta.N`
- Example sequence: `2.0.0-beta.1`, `2.0.0-beta.2`, `2.0.0-beta.3`.
- Run **Build and Publish Beta APK** from Actions. Leave the version override blank to increment the numeric prerelease identifier from the newest `beta-v*-beta.*` tag.
- The first automatic version is `2.0.0-beta.1`.
- A manual override is available for exceptional releases, such as the legacy-ID migration notice: `1.7.1-beta.1`.
- Beta releases are created as drafts by default. Review the APKs and release notes before publishing.
- The workflow also supports a test-only run that uploads an Actions artifact without creating a tag or release.

Beta tags use the form `beta-v2.0.0-beta.1`. The Gradle Beta flavor preserves the complete version string and does not append a duplicate `-beta` suffix.

## Alpha

- Alpha builds run automatically for commits pushed to `devel` and `main`.
- They are uploaded as GitHub Actions artifacts with a 30-day retention period.
- Alpha builds do not create public GitHub Releases or version tags.
- The first successful Alpha workflow after this change archives the download count from the old `alpha-latest` release and retires that public release/tag.

## Android version codes

Stable and Beta version codes are derived from the semantic version, so the code increases with each patch or Beta prerelease number. The encoding reserves 1,000 code points per patch: Stable `2.0.0` is `20000000`, Beta `2.0.0-beta.1` is `20000001`, and Beta `2.0.0-beta.2` is `20000002`. The supported bounds are major <= 210, minor/patch <= 99, and Beta prerelease number <= 999. Alpha uses its dedicated workflow run number because it is an internal build stream. This replaces the old commit-count-based codes and keeps upgrades monotonic for each application ID.

The local Gradle fallback in `app/version.properties` is `2.0.0` / `20000000`. CI release workflows override it for every published build.

## Application ID migration release sequence

1. Ship the migration notice using the existing application IDs. Stable can use `1.6.2`; Beta can use the manual override `1.7.1-beta.1`.
2. Allow users time to back up and verify their data.
3. Change application IDs in a separate migration PR.
4. Publish the first new-ID Stable as `2.0.0`; start the new-ID Beta sequence at `2.0.0-beta.1`.
5. Keep old downloads available during the transition. Alpha remains internal.
