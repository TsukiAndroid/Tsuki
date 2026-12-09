# Release Download Aliases

Tsuki provides moving GitHub Release aliases for public downloads:

- `stable-latest` points to the APKs from the latest published new-ID Stable release.
- `beta-latest` points to the APKs from the latest published new-ID Beta release.
- Alpha remains internal and is not published through a public download alias.

The normal Stable and Beta publishing workflows update their respective aliases automatically when they create a published new-ID release. Draft releases, test-only Beta builds, and legacy-ID releases do not change either alias.

## Refreshing an alias manually

If a release was created as a draft before automatic alias updates were available, publishing that draft does not rerun the original build workflow. You can refresh either alias without rebuilding:

1. Open **Actions** in the Tsuki repository.
2. Select **Refresh Latest Download Alias**.
3. Choose **Run workflow** on the `devel` branch.
4. Select **stable** or **beta** as the channel.
5. Enter the published versioned tag:
   - Stable example: `stable-new-v2.0.1`
   - Beta example: `beta-new-v2.0.0-beta.2`
6. Run the workflow and check that it completes successfully.

The workflow accepts only an existing, published new-ID release that matches the selected channel. It also verifies that all four APK variants are present before changing anything:

- Stable: `Tsuki-stable-arm32-release.apk`, `Tsuki-stable-arm64-release.apk`, `Tsuki-stable-universal-release.apk`, and `Tsuki-stable-x86_64-release.apk`.
- Beta: `Tsuki-beta-arm32-release.apk`, `Tsuki-beta-arm64-release.apk`, `Tsuki-beta-universal-release.apk`, and `Tsuki-beta-x86_64-release.apk`.

It downloads the APKs from the selected versioned release, replaces the assets under the corresponding moving alias, and moves the alias tag to the exact commit used by that release. It does not rebuild the app or modify the versioned release. The Beta alias remains marked as a prerelease; neither alias takes over GitHub's Latest release slot.

Direct APK URLs remain stable:

- `https://github.com/TsukiAndroid/Tsuki/releases/download/stable-latest/<apk-filename>`
- `https://github.com/TsukiAndroid/Tsuki/releases/download/beta-latest/<apk-filename>`

Alpha remains hidden and has no public download alias.
