# Release Download Aliases

Tsuki provides moving GitHub Release aliases for public downloads:

- `stable-latest` points to the APKs from the latest published new-ID Stable release.
- `beta-latest` points to the APKs from the latest published new-ID Beta release.
- Alpha remains internal and is not published through a public download alias.

## Refreshing Stable manually

The normal Stable publishing workflow updates `stable-latest` automatically when it creates a published new-ID Stable release. Draft releases and legacy-ID releases do not change the alias.

If a Stable release was created as a draft before the automatic alias workflow was available, publishing that draft does not rerun the original build workflow. To refresh the alias without rebuilding:

1. Open **Actions** in the Tsuki repository.
2. Select **Refresh Stable Latest Alias**.
3. Choose **Run workflow** on the `devel` branch.
4. Enter the published versioned tag, for example `stable-new-v2.0.1`.
5. Run the workflow and check that it completes successfully.

The workflow accepts only an existing, published new-ID Stable release and verifies that all four APK variants are present. It downloads those APKs from the selected versioned release, replaces the assets under `stable-latest`, and moves the alias tag to the exact commit used by that release. It does not rebuild the app or modify the versioned release.

The alias is a separate GitHub Release, so its direct APK URLs remain stable:

`https://github.com/TsukiAndroid/Tsuki/releases/download/stable-latest/<apk-filename>`
