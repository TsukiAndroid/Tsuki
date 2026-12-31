# Release Download Aliases

Tsuki provides moving GitHub Release aliases for public downloads:

- `stable-latest` points to the APKs from the latest published new-ID Stable release (`app.tsuki`).
- `beta-latest` points to the APKs from the latest published new-ID Beta release (`app.tsuki.beta`).
- Alpha remains internal and is not published through a public download alias.

The legacy application IDs (`com.space4414.tsuki` and `com.space4414.tsuki.beta`) are retired. All future Stable and Beta releases use the new application IDs.

## Automatic updates

Aliases are updated automatically for every published new-ID Stable or Beta release:

- Publishing a Stable release updates `stable-latest`.
- Publishing a Beta release updates `beta-latest`.
- If a release is created as a draft, the alias updates when the draft is published, not when the draft is created.
- Legacy-ID releases and Alpha releases are ignored.

For releases published directly by the build workflows, the existing build workflow updates the alias after successfully creating the release. When a draft is later published from GitHub, the `release: published` workflow performs the update. This covers both release paths.

The updater validates the published release and verifies that all four channel-specific APKs exist before changing the alias. It downloads the APKs from the versioned release, replaces the assets under the moving alias, and moves the alias tag to the exact commit used by that release. It does not rebuild the app or modify the versioned release.

The Beta alias remains marked as a prerelease. Neither alias takes over GitHub's Latest release slot.

## Manual recovery

If an automatic update ever fails, you can refresh an alias without rebuilding:

1. Open **Actions** in the Tsuki repository.
2. Select **Refresh Latest Download Alias**.
3. Choose **Run workflow** on the `devel` branch.
4. Select **stable** or **beta**.
5. Enter the published versioned tag:
   - Stable: `stable-new-v2.0.1`
   - Beta: `beta-new-v2.0.0-beta.2`
6. Run the workflow and check that it completes successfully.

The manual workflow accepts only a published new-ID release matching the selected channel and checks all four APK variants before changing anything.

Direct APK URLs remain stable:

- `https://github.com/TsukiAndroid/Tsuki/releases/download/stable-latest/<apk-filename>`
- `https://github.com/TsukiAndroid/Tsuki/releases/download/beta-latest/<apk-filename>`

Alpha remains hidden and has no public download alias.
