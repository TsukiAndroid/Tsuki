## Stable 2.0.1 (Build [#25](https://github.com/TsukiAndroid/Tsuki/actions/runs/48286094768))

_2026-12-09 10:55 UTC_

- fix(release): exclude download aliases from totals (72e765f7)
- ci(release): publish beta-latest download alias (888e8013)
- ci(release): publish stable-latest download alias (11593e86)


## Stable 2.0.0 (Build [#24](https://github.com/TsukiAndroid/Tsuki/actions/runs/48270002451))

_2026-12-09 09:22 UTC_

- fix(ci): place stable keystore where Gradle expects it (2cc5b0a9)
- ci: trigger PR validation for Hilt repository fix (e1910a9a)
- ci: add dependency resolution diagnostics to F-Droid smoke test (3c1ac925)
- ci: make Hilt plugin resolution explicit for F-Droid (bd24efd7)
- docs: explain CI debug signing fallback (ca6e37c6)
- ci: stabilize Hilt resolution and debug signing fallback (ace894a5)
- chore: update total downloads badge [skip ci] (7660bf24)
- Clarify foreground announcement polling behavior (b5ba4ec7)
- Poll announcements at the selected interval while foregrounded (a1ff3f0b)
- Keep announcement frequency control visible (a9196113)
- Add announcement audience targeting and configurable polling (135c5e8d)
- fix: generate unique sync identifiers for Nightly variants (3737657e)
- fix: use and clean the configured Stable signing key (8c87861f)
- fix: derive sync authorities from final variant application ID (266937ee)
- build: generate sync identifiers from application ID (5d4be5e8)
- build: generate sync identifiers from application ID (4ee9cd55)
- build: generate sync identifiers from application ID (46e0cb84)
- docs: document the new Tsuki release package IDs (c43c4201)
- docs: update CI debug package IDs (33c40f20)
- docs: finalize application ID migration checklist (f42ff143)
- build: use new package IDs for CI debug APKs (ace284e9)
- fix: rebuild tagged Stable releases with their original app ID (3d7a59d4)
- fix: validate Beta app ID generation for manual versions (52394c0f)
- fix: make sync authorities follow the selected app ID (750919f5)
- docs: document generation-specific application IDs and Beta tags (f2f6021d)
- build: use the new application ID for internal Alpha (eae0e7d8)
- feat: add generation-aware Beta release builds (2bcadf10)
- fix: pass selected app ID generation to Stable builds (dfbd6879)
- feat: make Gradle application IDs generation-aware (5193da8c)
- Fix NavItem import in main activity (1d054a45)
- Fix announcement fragment R import (388ff9ff)
- Open announcements directly from settings and alert (3fe7b6d8)
- Clarify announcement read and publishing behavior (4d6d9b0e)
- Move announcements into Settings and harden publishing (d46b89fe)
- Respect fully customized navigation when showing announcement badges (2bf71892)
- Serialize feed refreshes and honor expiry in offline cache (5fd94395)
- Align announcement icon tint with app resources (6da199ce)
- Harden announcement publisher input handling (dba287f1)
- Make announcement feed scrollable (5846eb97)
- chore: archive legacy Alpha downloads (+8) [skip ci] (1fb27f5c)
- Show announcements by default for existing navigation layouts (57e582d8)
- Read announcements from the dedicated feed branch (ad2b3bd2)
- Keep the live announcement feed on its dedicated branch (264ead29)
- Publish announcements from a dedicated feed branch (fef6cb67)
- Add announcement publishing workflow and guide (2b90dc65)
- Add announcements navigation and in-app feed UI (59603928)
- Add announcement feed model and repository (bb48d1d0)
- fix: correct semantic version tag validation regex (183e42e4)
- ci: avoid announcing Stable drafts as public releases (25d379a4)


## Stable 1.6.2 (Build [#22](https://github.com/TsukiAndroid/Tsuki/actions/runs/48238678587))

_2026-12-09 05:47 UTC_

- Clarify foreground announcement polling behavior (b5ba4ec7)
- Poll announcements at the selected interval while foregrounded (a1ff3f0b)
- Keep announcement frequency control visible (a9196113)
- Add announcement audience targeting and configurable polling (135c5e8d)
- Fix NavItem import in main activity (1d054a45)
- Fix announcement fragment R import (388ff9ff)
- Open announcements directly from settings and alert (3fe7b6d8)
- Clarify announcement read and publishing behavior (4d6d9b0e)
- Move announcements into Settings and harden publishing (d46b89fe)
- Respect fully customized navigation when showing announcement badges (2bf71892)
- Serialize feed refreshes and honor expiry in offline cache (5fd94395)
- Align announcement icon tint with app resources (6da199ce)
- Harden announcement publisher input handling (dba287f1)
- Make announcement feed scrollable (5846eb97)
- chore: archive legacy Alpha downloads (+8) [skip ci] (1fb27f5c)
- Show announcements by default for existing navigation layouts (57e582d8)
- Read announcements from the dedicated feed branch (ad2b3bd2)
- Keep the live announcement feed on its dedicated branch (264ead29)
- Publish announcements from a dedicated feed branch (fef6cb67)
- Add announcement publishing workflow and guide (2b90dc65)
- Add announcements navigation and in-app feed UI (59603928)
- Add announcement feed model and repository (bb48d1d0)
- fix: correct semantic version tag validation regex (183e42e4)
- ci: avoid announcing Stable drafts as public releases (25d379a4)
- docs: explain permanent generation-specific Stable releases (39cee256)
- ci: keep tagged Stable releases versioned and draft-first (cd1f48c6)
- ci: preserve versioned Stable releases across app ID migration (33ebaa9c)
- docs: explain Stable draft publishing (c0cdba03)
- ci: default Stable releases to draft (4ebeb5e0)
- build: fix version properties line endings (a41480d5)
- ci: declare empty Alpha manual trigger explicitly (dabbe4fa)
- docs: correct semantic version code example (6fa923ee)
- build: derive release version codes from semantic versions (d73f76e3)
- build: derive release version codes from semantic versions (7691db4f)
- build: derive release version codes from semantic versions (06efafe0)
- build: derive release version codes from semantic versions (f1bba2cb)
- build: derive release version codes from semantic versions (99801b70)
- build: derive release version codes from semantic versions (d359debe)
- ci: finish release workflow setup (53438da1)
- ci: finish release workflow setup (97738d9b)
- ci: finish release workflow setup (25b65c7e)
- ci: finish release workflow setup (ae933f6e)
- build: make Beta suffix conditional explicit (39b9990c)
- ci: calculate internal Alpha version codes in shell (ac18e757)
- docs: document semantic Stable and Beta releases (7f487a62)
- build: set 2.0.0 as the next version baseline (dec7e292)
- build: avoid duplicate Beta prerelease suffix (9ea1d91c)
- ci: restrict tagged releases to semantic Stable versions (48c1138d)
- ci: use semantic versions and monotonic codes for Stable (7c201ba1)
- ci: keep Alpha builds internal to Actions artifacts (babe94d4)


## Alpha 1.1504 (Build [#447](https://github.com/TsukiAndroid/Tsuki/actions/runs/48196915265))

_2026-12-09 00:32 UTC_

- copy: clarify update requirement in migration reminders (9b94c3bd)
- feat: add migration popup settings action (dfbc2a39)
- feat: add shortcut to migration backup instructions (86502d68)
- docs: clarify backup migration coverage (8e79387b)
- docs: document staged Tsuki app ID migration (348d7265)
- feat: add migration warning to backup settings (7bdeca50)
- feat: show migration reminder above backup controls (424e10b3)
- feat: keep migration notice limited to legacy app IDs (d16e058e)
- feat: add persistent app migration backup entry (7f207230)
- feat: add app migration notice copy (d5fb7f69)
- feat: announce upcoming Tsuki app ID migration (86161315)
- chore: update total downloads badge [skip ci] (8c42b1ce)
- chore: archive alpha-latest downloads (+4) [skip ci] (640d3cd3)
- chore: update total downloads badge [skip ci] (d44bddf2)
- chore(deps): bump kotatsu-parsers-redo 11ee619b96 → 7106b015db [auto] (49914c51)


## Alpha 1.1489 (Build [#446](https://github.com/TsukiAndroid/Tsuki/actions/runs/48191432705))

_2026-12-08 23:56 UTC_

- chore: update total downloads badge [skip ci] (d44bddf2)
- chore: archive alpha-latest downloads (+9) [skip ci] (0ce1af47)
- chore: refresh GitHub APK download counter [skip ci] (f03b45aa)
- Document persistent CI debug APK signing setup (acf5b449)
- Use persistent signing and monotonic version codes for CI debug APKs (ab0644e2)
- Add isolated package IDs and persistent signing for debug APKs (e4377f22)
- chore(deps): bump kotatsu-parsers-redo 11ee619b96 → 7106b015db [auto] (49914c51)
- chore: update total downloads badge [skip ci] (562261e6)
- chore: archive stable-latest downloads (+387) [skip ci] (7fbd3f31)


## Alpha 1.1484 (Build [#445](https://github.com/TsukiAndroid/Tsuki/actions/runs/48138495145))

_2026-12-08 19:08 UTC_

- chore: refresh GitHub APK download counter [skip ci] (f03b45aa)
- Document persistent CI debug APK signing setup (acf5b449)
- Use persistent signing and monotonic version codes for CI debug APKs (ab0644e2)
- Add isolated package IDs and persistent signing for debug APKs (e4377f22)
- chore: update total downloads badge [skip ci] (562261e6)
- chore: archive stable-latest downloads (+387) [skip ci] (7fbd3f31)
- chore: update total downloads badge [skip ci] (330ee8d9)


## Stable 1.6.1 (Build [#21](https://github.com/TsukiAndroid/Tsuki/actions/runs/48029133963))

_2026-12-08 09:25 UTC_

- chore: update total downloads badge [skip ci] (330ee8d9)
- chore: archive alpha-latest downloads (+13) [skip ci] (f16eb368)
- Schedule Moonlog welcome after restoring History or Stats backups (861e1ab7)
- Keep private manga titles out of shared Moonlog story PNGs (2b53a902)
- Keep missing cover slots aligned in Moonlog story exports (08555cd2)
- Improve Moonlog story controls, welcome notification, and full-page sharing (26418245)
- Fix Moonlog tracking defaults, covers, and heading style (4ee15b12)
- Fix Moonlog pager clipping and estimate formatting (30ce39ab)
- Polish Moonlog pages and add estimated first-year highlights (5c5a884b)
- Port settings and reader fixes from PR #26 (59e07f2b)
- Fix duplicate Moonlog activity declarations and Coil target (94e5a2e8)
- Preserve the existing Moonlog metadata table name for Room migrations (ff35b643)
- Keep Top Manga cover selection aligned with ranking tie-breaks (65dced5f)
- Restrict Top Manga to source-confirmed manga metadata (8bf9be8e)
- Assert the Loyalist stat reflects its top series share (67b767ce)
- Correct Loyalist's personalized top-series percentage (3f90e725)
- Refine Completionist and Explorer match criteria (4da5137c)
- Load cached cover metadata with a suspend-safe loop (5f96aaeb)
- Align legacy Top Manga ranking with available session counts (04230280)
- Brand the share action as Moonlog (0fa9d158)
- Reduce Moonlog aggregation work on large reading histories (080bece5)
- Keep Moonlog share cards free of manga titles (5191a9da)
- Start Moonlog count-up and Top Manga animations when slides become visible (e9034b61)
- Use Coil's read-only disk cache for offline Top Manga covers (7b96f54f)
- Complete the final Moonlog progress segment (4521da1c)
- Improve Moonlog share-card personality stat wrapping (773cdbb0)
- Label legacy Top Manga rankings using available session history (80af2b5c)
- Update Moonlog metadata documentation (6c29463b)
- Ensure Top Manga covers load strictly from local Coil cache (152a29b9)
- Update Moonlog documentation and tidy identifiers (d6f49124)
- Update Moonlog documentation and tidy identifiers (e8d9c4a0)
- Update Moonlog documentation and tidy identifiers (25be286d)
- Update Moonlog documentation and tidy identifiers (48794d1f)
- Update Moonlog documentation and tidy identifiers (46bf84f4)
- Update Moonlog documentation and tidy identifiers (b86db4ab)
- Update Moonlog documentation and tidy identifiers (903ba75c)
- Update Moonlog documentation and tidy identifiers (a5af2a05)
- Rename reader tracking identifiers to Moonlog (45049a02)
- Rename reader tracking identifiers to Moonlog (f386310f)
- Rename reader tracking identifiers to Moonlog (ac9be11e)
- Rename reader tracking identifiers to Moonlog (a7e3b8b1)
- Rename reader tracking identifiers to Moonlog (36665824)
- Rename reader tracking identifiers to Moonlog (8ae94e0c)
- Rename reader tracking identifiers to Moonlog (90f2e485)
- Rename reader tracking identifiers to Moonlog (134d4413)
- Rename reader tracking identifiers to Moonlog (4bfd64df)
- Rename reader tracking identifiers to Moonlog (bf21fd70)
- Test Moonlog personality selection rules (d9dcec01)
- Include 4 AM in Moonlog night-reading window (bdc43011)
- Use Moonlog welcome state names (ee73573d)
- Rename Moonlog welcome state methods (9c03312c)
- Finish Moonlog dashboard and share card branding (5ed6abc7)
- Rename Moonlog labels and entry points (8f6489d6)
- Rename Moonlog labels and entry points (bbb0ca3c)
- Rename Moonlog labels and entry points (ed2d4208)
- Rename Moonlog labels and entry points (d4ef708b)
- Rename Moonlog labels and entry points (a361aac5)
- Rename Moonlog labels and entry points (dc233115)
- Update Moonlog data references (4d9e9ae6)
- Update Moonlog data references (90d0ec4e)
- Update Moonlog data references (9b4093cf)
- Update Moonlog data references (3e469919)
- Update Moonlog data references (b2c2b0b8)
- Update Moonlog data references (c0a01eab)
- Update Moonlog data references (2a11e70c)
- Move recap data code under Moonlog namespace (2b48be0b)
- Move recap data code under Moonlog namespace (1835851a)
- Move recap data code under Moonlog namespace (2a96441a)
- Move recap data code under Moonlog namespace (1dbd9225)
- Move recap data code under Moonlog namespace (e25181f9)
- Move recap data code under Moonlog namespace (7fd39ca6)
- Move recap data code under Moonlog namespace (139b2851)
- Add animated Moonlog stats and Top Manga story slides (45e5a23d)
- Add lightweight Moonlog slide transitions and timed progress (fa1faf92)
- Prepare Moonlog animation and cached-cover support (d8e90d68)
- Add Moonlog cover ranking and personality analytics (6efd239d)
- Rebrand yearly recap as Moonlog (71750701)
- Rename recap analytics to Moonlog (5b7bd56b)
- Rename recap DAO and expose cached cover lookup (24460883)
- Add offline Moonlog reading personality picker (5b4e800b)
- chore: refresh GitHub APK download counter [skip ci] (d229047c)
- Fix ViewPager2 story page sizing crash (5f650722)
- Fix Wrapped story interpolation and navigation controls (fcfa7467)
- Add swipeable Tsuki Wrapped story experience (8444355f)
- Preserve legacy reading progress and add Wrapped welcome (8e703198)
- Use themed Material buttons in Wrapped (2204f5bc)
- Fix Wrapped theme attribute and summary arguments (8ff695a2)
- Avoid duplicating sessions already tracked by Wrapped (bcd47796)
- Import restored Stats into Wrapped sessions (e3010523)
- Use imported sessions in Wrapped reading rankings (d704dcb4)
- Import legacy Stats into Wrapped and polish year navigation (4b546f0c)
- Fix duplicate Wrapped comparison helpers (68bdc1fc)
- Tighten Wrapped privacy and zero-data display (08f4ac07)
- Finish Wrapped metadata, PDF tracking, and history cleanup safeguards (6cd986a2)
- Complete first Tsuki Wrapped experience and reader tracking (7c12b7c4)
- Add Tsuki Wrapped recap screen and novel tracking (7b38b19c)
- Fix Wrapped reader tracking compilation errors (771ff2a6)
- Finalize Wrapped session when reader closes (caa5e3c7)
- Record completed chapters and reader sessions for Wrapped (c3c07efb)
- Align Wrapped event index with reread tracking (966c8dc6)


## Alpha 1.1365 (Build [#443](https://github.com/TsukiAndroid/Tsuki/actions/runs/48025111327))

_2026-12-08 09:01 UTC_

- chore: refresh GitHub APK download counter [skip ci] (d229047c)
- chore: update total downloads badge [skip ci] (a7c4e72b)
- chore: archive alpha-latest downloads (+35) [skip ci] (2e0fc4a0)
- Keep navigation opacity summary in its own settings screen (b5a78c8d)
- Show live percentage for adaptive navigation opacity (ed90b1e6)
- Add adaptive navigation opacity setting labels (88250258)
- Add adjustable adaptive navigation background opacity (b2823cc4)
- Add adjustable adaptive navigation background opacity (a2b9e904)
- Add adjustable adaptive navigation background opacity (979af7cd)
- Add adjustable adaptive navigation background opacity (acb920a7)
- Make adaptive bottom navigation background fully transparent (7f3e16a2)
- Match adaptive navigation fill to Search bar tint (f7e7c892)
- Remove unavailable ChipDrawable surface API (5c10589b)
- Use ChipDrawable API for transparent quick filter surface (a5a125ae)
- Match adaptive navigation fill to Search glass (aa7584c0)
- Fix transparent quick filter chip surface (c4b58786)
- Allow adaptive Explore outlines without glass fill (ea75e438)
- Add Explore outline/content/transparency preference accessors (5b636ec5)
- Add independent Explore outline and transparency preferences (4a580e2f)
- Separate Explore shortcut outline, content and fill styling (7d0081c2)
- Pass independent Explore appearance options (93334797)
- Wire Explore button appearance preferences (2b8545c0)
- Clarify independent adaptive outline and content options (84fb737b)
- Add independent outline and content appearance controls (4a439537)
- Separate quick-filter outline, content and transparent fill (1b2f2b2b)
- Separate top action icon outline and icon colour (04e1e5aa)
- Separate outline and content appearance preferences (a0318bb0)
- Correct F-Droid smoke test shell line continuations (174d2ccb)
- Fix F-Droid shell continuations and PR comment formatting (7790de75)
- Correct shell continuations and PR comment newlines (a4a5fe10)
- Run F-Droid smoke test alongside debug matrix (51d76dfa)
- Report artifacts after all debug variants pass (8191a771)
- Speed up PR debug builds and split ABI artifacts (37f1f627)
- chore(deps): bump kotatsu-parsers-redo 7346e4db8e → 11ee619b96 [auto] (23ebba57)
- Fix nullable top action view bindings (eec8a13a)
- Add optional theme-aware top icons and quick filters (a449ab3a)
- Add optional theme-aware top icons and quick filters (238ffe63)
- Add optional theme-aware top icons and quick filters (a53e4f2a)
- Add optional theme-aware top icons and quick filters (adea8916)
- Add optional theme-aware top icons and quick filters (53676166)
- Add optional theme-aware top icons and quick filters (8107c774)
- Use a single ripple-backed Continue button shape (1aea8ff7)
- Add theme-adaptive Explore buttons and refine transparent Continue button (6742f95b)
- Add theme-adaptive Explore buttons and refine transparent Continue button (cb3f0bb7)
- Add theme-adaptive Explore buttons and refine transparent Continue button (d59813cf)
- Add theme-adaptive Explore buttons and refine transparent Continue button (2e9a9ee7)
- Add theme-adaptive Explore buttons and refine transparent Continue button (61ea16d7)
- Add theme-adaptive Explore buttons and refine transparent Continue button (41a9310a)
- Add theme-adaptive Explore buttons and refine transparent Continue button (982a50e8)
- Limit PR CI Gradle resource usage (6e69ff5e)
- chore: refresh GitHub APK download counter [skip ci] (a51d4d54)
- Include nested appearance controls in settings search (6ad6409d)
- Add theme-adaptive glass styling to search and navigation bars (69791e92)
- Add theme-adaptive glass bar labels (f3c8a52c)
- Add appearance setting for adaptive glass bars (57e2cb6c)
- Add optional theme-adaptive glass bars preference (73a3bc2e)
- Add Explore Sources submenu label (a5b23d69)
- Label Explore source submenu clearly (3f13c0d0)
- Add Explore menu submenu title (120303d5)
- Update Explore menu provider constructor (302bb959)
- Remove unused Add Source Visually action and handler (ba9092c3)
- Organize Explore overflow menu into submenus (714d7fcd)
- Restore Material resource import and fix Kotlin syntax (82fb3690)
- Resolve Continue button theme colours through AppCompat attributes (ab0a527b)
- Fix Continue button primary theme attribute reference (d859a9d3)
- Use Material theme attributes for Continue button colours (48610b08)
- Define Continue button settings in AppSettings (72485869)
- Use active theme colours for Continue button (eb2da936)
- Make Continue button theme-adaptive and transparent (8355e779)
- Add Continue button setting labels (b89fb246)
- Show Continue opacity as a percentage (1107e9e6)
- Add optional Continue button transparency controls (614d485f)
- Add Continue button appearance preferences (873a0670)
- Use existing Tab backgrounds title resource (89bc49e5)
- Describe appearance sub-settings (e92945d6)
- Add descriptions to appearance sub-settings (8b6b1f1e)
- Show percentage summaries for blur controls (3383ab14)
- Keep appearance sub-settings searchable (8ead1f62)
- Remove unused appearance glass preferences file (34d003af)
- Remove unused appearance submenu label (c1f09428)
- Remove unused glass submenu fragment (f24c8cf8)
- Keep appearance customization to two clear groups (7138fc55)
- Group glassy Explore control with tab backgrounds (adba0462)
- Keep blur tint with navigation blur controls (44838fb9)
- Add labels for appearance sub-settings (02b3aaa3)
- Add appearance customization sub-settings (a266847f)
- Add appearance customization sub-settings (35fb33fa)
- Add appearance customization sub-settings (54f946e4)
- Add appearance customization sub-settings (100abac1)
- Link appearance customization sub-settings (9e342460)
- Keep Explore glass toggle in Glass Effects submenu (eafcb6a2)
- Organize appearance settings into submenus (2b94cfb5)
- Wire Explore context into menu provider (96b70e88)
- Pass Explore context to visual source flow (3d5cdfee)
- Remove parser import from Explore menu (942ecd0d)
- Fix visual source menu action (9ebf810b)
- chore: refresh GitHub APK download counter [skip ci] (936ceca3)
- chore: refresh GitHub APK download counter [skip ci] (038b73e6)
- chore: refresh GitHub APK download counter [skip ci] (32bd267d)
- chore: refresh GitHub APK download counter [skip ci] (a78f8e0a)


## Alpha 1.1359 (Build [#442](https://github.com/TsukiAndroid/Tsuki/actions/runs/47875237688))

_2026-12-07 17:10 UTC_

- Keep navigation opacity summary in its own settings screen (b5a78c8)
- Show live percentage for adaptive navigation opacity (ed90b1e)
- Add adaptive navigation opacity setting labels (8825025)
- Add adjustable adaptive navigation background opacity (b2823cc)
- Add adjustable adaptive navigation background opacity (a2b9e90)
- Add adjustable adaptive navigation background opacity (979af7c)
- Add adjustable adaptive navigation background opacity (acb920a)
- Make adaptive bottom navigation background fully transparent (7f3e16a)
- Match adaptive navigation fill to Search bar tint (f7e7c89)
- Remove unavailable ChipDrawable surface API (5c10589)
- Use ChipDrawable API for transparent quick filter surface (a5a125a)
- Match adaptive navigation fill to Search glass (aa7584c)
- Fix transparent quick filter chip surface (c4b5878)
- Allow adaptive Explore outlines without glass fill (ea75e43)
- Add Explore outline/content/transparency preference accessors (5b636ec)
- Add independent Explore outline and transparency preferences (4a580e2)
- Separate Explore shortcut outline, content and fill styling (7d0081c)
- Pass independent Explore appearance options (9333479)
- Wire Explore button appearance preferences (2b8545c)
- Clarify independent adaptive outline and content options (84fb737)
- Add independent outline and content appearance controls (4a43953)
- Separate quick-filter outline, content and transparent fill (1b2f2b2)
- Separate top action icon outline and icon colour (04e1e5a)
- Separate outline and content appearance preferences (a0318bb)
- Correct F-Droid smoke test shell line continuations (174d2cc)
- Fix F-Droid shell continuations and PR comment formatting (7790de7)
- Correct shell continuations and PR comment newlines (a4a5fe1)
- Run F-Droid smoke test alongside debug matrix (51d76df)
- Report artifacts after all debug variants pass (8191a77)
- Speed up PR debug builds and split ABI artifacts (37f1f62)
- Fix nullable top action view bindings (eec8a13)
- Add optional theme-aware top icons and quick filters (a449ab3)
- Add optional theme-aware top icons and quick filters (238ffe6)
- Add optional theme-aware top icons and quick filters (a53e4f2)
- Add optional theme-aware top icons and quick filters (adea891)
- Add optional theme-aware top icons and quick filters (5367616)
- Add optional theme-aware top icons and quick filters (8107c77)
- Use a single ripple-backed Continue button shape (1aea8ff)
- Add theme-adaptive Explore buttons and refine transparent Continue button (6742f95)
- Add theme-adaptive Explore buttons and refine transparent Continue button (cb3f0bb)
- Add theme-adaptive Explore buttons and refine transparent Continue button (d59813c)
- Add theme-adaptive Explore buttons and refine transparent Continue button (2e9a9ee)
- Add theme-adaptive Explore buttons and refine transparent Continue button (61ea16d)
- Add theme-adaptive Explore buttons and refine transparent Continue button (41a9310)
- Add theme-adaptive Explore buttons and refine transparent Continue button (982a50e)
- Limit PR CI Gradle resource usage (6e69ff5)
- chore: refresh GitHub APK download counter [skip ci] (a51d4d5)
- Include nested appearance controls in settings search (6ad6409)
- Add theme-adaptive glass styling to search and navigation bars (69791e9)
- Add theme-adaptive glass bar labels (f3c8a52)
- Add appearance setting for adaptive glass bars (57e2cb6)
- Add optional theme-adaptive glass bars preference (73a3bc2)
- Add Explore Sources submenu label (a5b23d6)
- Label Explore source submenu clearly (3f13c0d)
- Add Explore menu submenu title (120303d)
- Update Explore menu provider constructor (302bb95)
- Remove unused Add Source Visually action and handler (ba9092c)
- Organize Explore overflow menu into submenus (714d7fc)
- Restore Material resource import and fix Kotlin syntax (82fb369)
- Resolve Continue button theme colours through AppCompat attributes (ab0a527)
- Fix Continue button primary theme attribute reference (d859a9d)
- Use Material theme attributes for Continue button colours (48610b0)
- Define Continue button settings in AppSettings (7248586)
- Use active theme colours for Continue button (eb2da93)
- Make Continue button theme-adaptive and transparent (8355e77)
- Add Continue button setting labels (b89fb24)
- Show Continue opacity as a percentage (1107e9e)
- Add optional Continue button transparency controls (614d485)
- Add Continue button appearance preferences (873a067)
- Use existing Tab backgrounds title resource (89bc49e)
- Describe appearance sub-settings (e92945d)
- Add descriptions to appearance sub-settings (8b6b1f1)
- Show percentage summaries for blur controls (3383ab1)
- Keep appearance sub-settings searchable (8ead1f6)
- Remove unused appearance glass preferences file (34d003a)
- Remove unused appearance submenu label (c1f0942)
- Remove unused glass submenu fragment (f24c8cf)
- Keep appearance customization to two clear groups (7138fc5)
- Group glassy Explore control with tab backgrounds (adba046)
- Keep blur tint with navigation blur controls (44838fb)
- Add labels for appearance sub-settings (02b3aaa)
- Add appearance customization sub-settings (a266847)
- Add appearance customization sub-settings (35fb33f)
- Add appearance customization sub-settings (54f946e)
- Add appearance customization sub-settings (100abac)
- Link appearance customization sub-settings (9e34246)
- Keep Explore glass toggle in Glass Effects submenu (eafcb6a)
- Organize appearance settings into submenus (2b94cfb)
- Wire Explore context into menu provider (96b70e8)
- Pass Explore context to visual source flow (3d5cdfe)
- Remove parser import from Explore menu (942ecd0)
- Fix visual source menu action (9ebf810)
- chore: refresh GitHub APK download counter [skip ci] (936ceca)
- chore: refresh GitHub APK download counter [skip ci] (038b73e)
- chore: refresh GitHub APK download counter [skip ci] (32bd267)
- chore: refresh GitHub APK download counter [skip ci] (a78f8e0)
- chore: refresh GitHub APK download counter [skip ci] (26a115b)
- chore: refresh GitHub APK download counter [skip ci] (fdf5e71)
- chore: update total downloads badge [skip ci] (b238105)
- chore: archive beta-latest downloads (+24) [skip ci] (50fcb73)


## Beta 1.6.9 (Build [#22](https://github.com/TsukiAndroid/Tsuki/actions/runs/47165058181))

_2026-12-03 17:40 UTC_

- chore: update total downloads badge [skip ci] (044e64e)
- chore: archive alpha-latest downloads (+22) [skip ci] (b4d8d00)
- chore: refresh GitHub APK download counter [skip ci] (f31bd8d)
- chore(deps): bump kotatsu-parsers-redo 950e0b05ba → 7346e4db8e [auto] (453dfd8)
- chore: update total downloads badge [skip ci] (c200fae)
- chore: archive alpha-latest downloads (+27) [skip ci] (3b27a4e)
- chore: refresh GitHub APK download counter [skip ci] (44c3ec0)
- chore(deps): bump kotatsu-parsers-redo 8e4b04f3df → 950e0b05ba [auto] (01fcfac)
- chore: refresh GitHub APK download counter [skip ci] (e4aae0f)
- chore: refresh GitHub APK download counter [skip ci] (60423b9)
- chore: refresh GitHub APK download counter [skip ci] (9d98894)
- chore: refresh GitHub APK download counter [skip ci] (db84c15)
- chore: refresh GitHub APK download counter [skip ci] (1b512b8)
- chore: update total downloads badge [skip ci] (d20578e)
- chore: archive alpha-latest downloads (+5) [skip ci] (087facf)
- Remove temporary lockfile generation workflow (a79ba81)
- Update Ruby security dependencies (a1c9d1c)
- Generate security lockfile with Bundler (65d7bb9)
- chore: update total downloads badge [skip ci] (74b1995)
- chore: archive alpha-latest downloads (+15) [skip ci] (19df125)
- Add ylat claim meta tag to index.html (e40794d)
- chore: refresh GitHub APK download counter [skip ci] (0996e4c)
- chore: update total downloads badge [skip ci] (53e71f8)
- chore: archive stable-latest downloads (+194) [skip ci] (2e2a8e1)
- chore: refresh GitHub APK download counter [skip ci] (54b28b4)
- chore: refresh GitHub APK download counter [skip ci] (7b89fb6)
- chore: archive beta-latest downloads (+11) [skip ci] (1bc7f30)
- chore: update total downloads badge [skip ci] (d9b82d3)
- chore: archive alpha-latest downloads (+24) [skip ci] (f041fca)
- chore: refresh GitHub APK download counter [skip ci] (6a13815)
- chore: refresh GitHub APK download counter [skip ci] (1048641)
- Add reader visibility icon resource (28936dd)
- Use supported Material text button style (90a3e43)
- Remove duplicate textAppearance from transparent reader switch (e09b3c7)
- Fix reader overlay geometry and themed controls (243bd41)
- Fix reader overlay geometry and themed controls (c6f527b)
- Fix reader overlay geometry and themed controls (1e5c46d)
- Connect opacity slider to reader preferences (6b0b12a)
- Add adjustable reader controls opacity (f1443b4)
- Add adjustable reader controls opacity (739d5ad)
- Add adjustable reader controls opacity (4311a3e)
- Persist reader controls opacity (b234876)
- Match Usagi reader control background opacity (50%) (8ae6062)
- Fix reader controls compilation for docked toolbar (7b19aff)
- Complete conditional reader control insets (814104b)
- Apply reader control transparency on resume (455bfab)
- Add transparent reader controls preference (fabc4a9)
- Add transparent reader controls preference (8ae5875)
- Add transparent reader controls preference (bf9388d)
- Add reader transparency preference (6c6d8d9)
- Allow reader artwork beneath translucent controls (11dd60c)
- Prototype translucent reader dock (fd31e7c)
- chore: update total downloads badge [skip ci] (42042fe)


## Alpha 1.1254 (Build [#441](https://github.com/TsukiAndroid/Tsuki/actions/runs/47102842784))

_2026-12-03 12:09 UTC_

- chore: refresh GitHub APK download counter [skip ci] (f31bd8d)
- chore(deps): bump kotatsu-parsers-redo 950e0b05ba → 7346e4db8e [auto] (453dfd8)
- chore: update total downloads badge [skip ci] (c200fae)
- chore: archive alpha-latest downloads (+27) [skip ci] (3b27a4e)
- chore: refresh GitHub APK download counter [skip ci] (44c3ec0)
- chore(deps): bump kotatsu-parsers-redo 8e4b04f3df → 950e0b05ba [auto] (01fcfac)
- chore: refresh GitHub APK download counter [skip ci] (e4aae0f)
- chore: refresh GitHub APK download counter [skip ci] (60423b9)
- chore: refresh GitHub APK download counter [skip ci] (9d98894)
- chore: refresh GitHub APK download counter [skip ci] (db84c15)
- chore: refresh GitHub APK download counter [skip ci] (1b512b8)
- chore: update total downloads badge [skip ci] (d20578e)


## Alpha 1.1248 (Build [#440](https://github.com/TsukiAndroid/Tsuki/actions/runs/46887566859))

_2026-12-02 13:04 UTC_

- chore: refresh GitHub APK download counter [skip ci] (44c3ec0)
- chore(deps): bump kotatsu-parsers-redo 8e4b04f3df → 950e0b05ba [auto] (01fcfac)
- chore: refresh GitHub APK download counter [skip ci] (e4aae0f)
- chore: refresh GitHub APK download counter [skip ci] (60423b9)
- chore: refresh GitHub APK download counter [skip ci] (9d98894)
- chore: refresh GitHub APK download counter [skip ci] (db84c15)
- chore: refresh GitHub APK download counter [skip ci] (1b512b8)
- chore: update total downloads badge [skip ci] (d20578e)
- chore: archive alpha-latest downloads (+5) [skip ci] (087facf)
- Remove temporary lockfile generation workflow (a79ba81)
- Update Ruby security dependencies (a1c9d1c)
- Generate security lockfile with Bundler (65d7bb9)
- chore: update total downloads badge [skip ci] (74b1995)


## Alpha 1.1237 (Build [#439](https://github.com/TsukiAndroid/Tsuki/actions/runs/46139254646))

_2026-11-28 11:18 UTC_

- Remove temporary lockfile generation workflow (a79ba81)
- Update Ruby security dependencies (a1c9d1c)
- Generate security lockfile with Bundler (65d7bb9)
- chore: update total downloads badge [skip ci] (74b1995)
- chore: archive alpha-latest downloads (+15) [skip ci] (19df125)
- Add ylat claim meta tag to index.html (e40794d)
- chore: refresh GitHub APK download counter [skip ci] (0996e4c)
- chore: update total downloads badge [skip ci] (53e71f8)
- chore: archive stable-latest downloads (+194) [skip ci] (2e2a8e1)
- chore: refresh GitHub APK download counter [skip ci] (54b28b4)
- chore: refresh GitHub APK download counter [skip ci] (7b89fb6)
- chore: archive beta-latest downloads (+11) [skip ci] (1bc7f30)
- chore: update total downloads badge [skip ci] (d9b82d3)


## Alpha 1.1230 (Build [#438](https://github.com/TsukiAndroid/Tsuki/actions/runs/46132669674))

_2026-11-28 09:55 UTC_

- Add ylat claim meta tag to index.html (e40794d)
- chore: refresh GitHub APK download counter [skip ci] (0996e4c)
- chore: update total downloads badge [skip ci] (53e71f8)
- chore: archive stable-latest downloads (+194) [skip ci] (2e2a8e1)
- chore: refresh GitHub APK download counter [skip ci] (54b28b4)
- chore: refresh GitHub APK download counter [skip ci] (7b89fb6)
- chore: archive beta-latest downloads (+11) [skip ci] (1bc7f30)
- chore: update total downloads badge [skip ci] (d9b82d3)
- chore: archive alpha-latest downloads (+24) [skip ci] (f041fca)
- chore: refresh GitHub APK download counter [skip ci] (6a13815)
- chore: refresh GitHub APK download counter [skip ci] (1048641)
- Add reader visibility icon resource (28936dd)
- Use supported Material text button style (90a3e43)
- Remove duplicate textAppearance from transparent reader switch (e09b3c7)
- Fix reader overlay geometry and themed controls (243bd41)
- Fix reader overlay geometry and themed controls (c6f527b)
- Fix reader overlay geometry and themed controls (1e5c46d)
- Connect opacity slider to reader preferences (6b0b12a)
- Add adjustable reader controls opacity (f1443b4)
- Add adjustable reader controls opacity (739d5ad)
- Add adjustable reader controls opacity (4311a3e)
- Persist reader controls opacity (b234876)
- Match Usagi reader control background opacity (50%) (8ae6062)
- Fix reader controls compilation for docked toolbar (7b19aff)
- Complete conditional reader control insets (814104b)
- Apply reader control transparency on resume (455bfab)
- Add transparent reader controls preference (fabc4a9)
- Add transparent reader controls preference (8ae5875)
- Add transparent reader controls preference (bf9388d)
- Add reader transparency preference (6c6d8d9)
- Allow reader artwork beneath translucent controls (11dd60c)
- Prototype translucent reader dock (fd31e7c)
- chore: update total downloads badge [skip ci] (42042fe)
- chore: archive beta-latest downloads (+19) [skip ci] (9a15399)
- chore: refresh GitHub APK download counter [skip ci] (5ee9ace)
- chore: update total downloads badge [skip ci] (8e99ec9)


## Stable 1.5.9 (Build [#19](https://github.com/TsukiAndroid/Tsuki/actions/runs/46114801761))

_2026-11-28 06:03 UTC_

- chore: refresh GitHub APK download counter [skip ci] (54b28b4)
- chore: refresh GitHub APK download counter [skip ci] (7b89fb6)
- chore: archive beta-latest downloads (+11) [skip ci] (1bc7f30)
- chore: update total downloads badge [skip ci] (d9b82d3)
- chore: archive alpha-latest downloads (+24) [skip ci] (f041fca)
- chore: refresh GitHub APK download counter [skip ci] (6a13815)
- chore: refresh GitHub APK download counter [skip ci] (1048641)
- Add reader visibility icon resource (28936dd)
- Use supported Material text button style (90a3e43)
- Remove duplicate textAppearance from transparent reader switch (e09b3c7)
- Fix reader overlay geometry and themed controls (243bd41)
- Fix reader overlay geometry and themed controls (c6f527b)
- Fix reader overlay geometry and themed controls (1e5c46d)
- Connect opacity slider to reader preferences (6b0b12a)
- Add adjustable reader controls opacity (f1443b4)
- Add adjustable reader controls opacity (739d5ad)
- Add adjustable reader controls opacity (4311a3e)
- Persist reader controls opacity (b234876)
- Match Usagi reader control background opacity (50%) (8ae6062)
- Fix reader controls compilation for docked toolbar (7b19aff)
- Complete conditional reader control insets (814104b)
- Apply reader control transparency on resume (455bfab)
- Add transparent reader controls preference (fabc4a9)
- Add transparent reader controls preference (8ae5875)
- Add transparent reader controls preference (bf9388d)
- Add reader transparency preference (6c6d8d9)
- Allow reader artwork beneath translucent controls (11dd60c)
- Prototype translucent reader dock (fd31e7c)
- chore: update total downloads badge [skip ci] (42042fe)
- chore: archive beta-latest downloads (+19) [skip ci] (9a15399)
- chore: refresh GitHub APK download counter [skip ci] (5ee9ace)
- chore: update total downloads badge [skip ci] (8e99ec9)
- chore: archive alpha-latest downloads (+15) [skip ci] (51ca210)
- chore: refresh GitHub APK download counter [skip ci] (dc250f4)
- Wire compact browser toolbar navigation menu (75cc309)
- Move secondary navigation actions into browser menu (27a6baa)
- Simplify Browser Source toolbar to one address row (d5b67e5)
- Fix Browser Source ad-block tint resource (cf77f93)
- chore: update total downloads badge [skip ci] (de2a464)
- chore: archive alpha-latest downloads (+16) [skip ci] (0003636)
- Add Browser Source toolbar accessibility labels (d8827ea)
- Add responsive Browser Source toolbar behavior (7fb036b)
- Polish Browser Source toolbar layout (764c513)
- Avoid AdBlock rule failures when public suffix data is unavailable (f559437)
- Handle nullable WebView request paths in AdBlock detection (69052c1)
- Remove duplicated Browser Source activity implementation (cb00241)
- Fix Browser Source class structure (507fe64)
- Update Browser Source documentation for website-first reading (a0ca4e9)
- Document Browser Source reader and adblock architecture (4a49913)
- Use Kotlin character conversion for filter delimiters (5cf161f)
- Keep cosmetic filter cleanup compatible with older WebView engines (8ee05a1)
- Refresh cosmetic filtering when the ad blocker is toggled (9bf93ee)
- Prevent MyAnimeList progress from moving backwards (7e553c6)
- Expose current MyAnimeList chapter progress (bfc06e8)
- Style Browser Source address field as integrated search (7521040)
- Reload parsed ad filters when list files update (6c70e7e)
- Escape unsupported modifier in Kotlin test (38fc7e4)
- Test fail-open behavior for unsupported filter modifiers (95c1ccb)
- Fail open for unsupported network filter modifiers (a66da34)
- Add safe no-match rule for unsupported filter syntax (dcd3f7d)
- Make in-browser website reading the primary experience (421604a)
- Fix MangaFire polling loop control flow (032e917)
- Improve WebView resource type detection for filter rules (2e2eb04)
- Test domain-scoped cosmetic filter exceptions (417d106)
- Fix cosmetic filter JavaScript injection (fa4b4fe)
- Repair and complete cosmetic filter parser (42ac71a)
- Inject domain-scoped cosmetic ad filters in Browser Source (b46899b)
- Expose page-specific cosmetic filter styles (d9e4958)
- Add domain-aware cosmetic filter rules (4392aaa)
- Add MyAnimeList linking action to Browser Source (e8b59f4)
- Add MyAnimeList linking and chapter progress sync (3cd1e26)
- Add AniList linking to Browser Source menu (ad8a593)
- Connect Browser Source to AniList progress tracking (3a6ae4a)
- Polish Browser Source address and search experience (3453a50)
- Escape filter modifiers in Kotlin test strings (a4375da)
- Add tests for filter-list matching and exceptions (c008b48)
- Apply resource-aware filter rules in Browser Source (7148c9b)
- Fix URL parsing fallback in ad blocker (8668cb3)
- Add EasyPrivacy and resource-aware ad blocking (0df5d42)
- Support EasyList exceptions and request modifiers (33b3457)
- Improve adblock rule matching and modifiers (9eb89b7)
- Await MangaFire API extraction result in WebView (f290426)
- Make MangaFire API extraction compatible with WebView JavaScript callbacks (6572187)
- Fix MangaFire URL matching in page extraction script (d15f74f)
- Document MangaFire browser-session page extraction (27a1674)
- Correct MangaFire API matching regexes (e1297db)
- Use MangaFire's tokenized chapter API for reader handoff (80dc8da)
- Add MangaFire chapter API extraction using browser VRF session (685657a)
- Document non-scrolling browser reader handoff (1a93710)
- Clean up obsolete browser extraction helpers (5f0501c)
- Stop browser auto-scroll and preserve reader chapter handoff (ecfc4a7)
- Restore Browser Source chapter when reader reloads manga details (8ef9227)
- Preserve Browser Source chapter across reader parcel handoff (dd362ad)
- chore: refresh GitHub APK download counter [skip ci] (21b292d)
- Document bounded browser extraction safeguards (17bc904)
- Synchronize browser image detection state (7e5d84c)
- Bound progressive browser reader extraction (2120945)
- chore: update total downloads badge [skip ci] (f5b5d4d)
- chore: archive alpha-latest downloads (+10) [skip ci] (9d41412)
- Fix duplicate companion object in browser activity (f00fa64)


## Beta 1.6.8 (Build [#21](https://github.com/TsukiAndroid/Tsuki/actions/runs/45925929796))

_2026-11-27 02:02 UTC_

- chore: update total downloads badge [skip ci] (d9b82d3)
- chore: archive alpha-latest downloads (+24) [skip ci] (f041fca)
- chore: refresh GitHub APK download counter [skip ci] (6a13815)
- chore: refresh GitHub APK download counter [skip ci] (1048641)
- Add reader visibility icon resource (28936dd)
- Use supported Material text button style (90a3e43)
- Remove duplicate textAppearance from transparent reader switch (e09b3c7)
- Fix reader overlay geometry and themed controls (243bd41)
- Fix reader overlay geometry and themed controls (c6f527b)
- Fix reader overlay geometry and themed controls (1e5c46d)
- Connect opacity slider to reader preferences (6b0b12a)
- Add adjustable reader controls opacity (f1443b4)
- Add adjustable reader controls opacity (739d5ad)
- Add adjustable reader controls opacity (4311a3e)
- Persist reader controls opacity (b234876)
- Match Usagi reader control background opacity (50%) (8ae6062)
- Fix reader controls compilation for docked toolbar (7b19aff)
- Complete conditional reader control insets (814104b)
- Apply reader control transparency on resume (455bfab)
- Add transparent reader controls preference (fabc4a9)
- Add transparent reader controls preference (8ae5875)
- Add transparent reader controls preference (bf9388d)
- Add reader transparency preference (6c6d8d9)
- Allow reader artwork beneath translucent controls (11dd60c)
- Prototype translucent reader dock (fd31e7c)
- chore: update total downloads badge [skip ci] (42042fe)
- chore: archive beta-latest downloads (+19) [skip ci] (9a15399)
- chore: refresh GitHub APK download counter [skip ci] (5ee9ace)
- chore: update total downloads badge [skip ci] (8e99ec9)
- chore: archive alpha-latest downloads (+15) [skip ci] (51ca210)
- chore: refresh GitHub APK download counter [skip ci] (dc250f4)
- Wire compact browser toolbar navigation menu (75cc309)
- Move secondary navigation actions into browser menu (27a6baa)
- Simplify Browser Source toolbar to one address row (d5b67e5)
- Fix Browser Source ad-block tint resource (cf77f93)
- chore: update total downloads badge [skip ci] (de2a464)
- chore: archive alpha-latest downloads (+16) [skip ci] (0003636)
- Add Browser Source toolbar accessibility labels (d8827ea)
- Add responsive Browser Source toolbar behavior (7fb036b)
- Polish Browser Source toolbar layout (764c513)
- Avoid AdBlock rule failures when public suffix data is unavailable (f559437)
- Handle nullable WebView request paths in AdBlock detection (69052c1)
- Remove duplicated Browser Source activity implementation (cb00241)
- Fix Browser Source class structure (507fe64)
- Update Browser Source documentation for website-first reading (a0ca4e9)
- Document Browser Source reader and adblock architecture (4a49913)
- Use Kotlin character conversion for filter delimiters (5cf161f)
- Keep cosmetic filter cleanup compatible with older WebView engines (8ee05a1)
- Refresh cosmetic filtering when the ad blocker is toggled (9bf93ee)
- Prevent MyAnimeList progress from moving backwards (7e553c6)
- Expose current MyAnimeList chapter progress (bfc06e8)
- Style Browser Source address field as integrated search (7521040)
- Reload parsed ad filters when list files update (6c70e7e)
- Escape unsupported modifier in Kotlin test (38fc7e4)
- Test fail-open behavior for unsupported filter modifiers (95c1ccb)
- Fail open for unsupported network filter modifiers (a66da34)
- Add safe no-match rule for unsupported filter syntax (dcd3f7d)
- Make in-browser website reading the primary experience (421604a)
- Fix MangaFire polling loop control flow (032e917)
- Improve WebView resource type detection for filter rules (2e2eb04)
- Test domain-scoped cosmetic filter exceptions (417d106)
- Fix cosmetic filter JavaScript injection (fa4b4fe)
- Repair and complete cosmetic filter parser (42ac71a)
- Inject domain-scoped cosmetic ad filters in Browser Source (b46899b)
- Expose page-specific cosmetic filter styles (d9e4958)
- Add domain-aware cosmetic filter rules (4392aaa)
- Add MyAnimeList linking action to Browser Source (e8b59f4)
- Add MyAnimeList linking and chapter progress sync (3cd1e26)
- Add AniList linking to Browser Source menu (ad8a593)
- Connect Browser Source to AniList progress tracking (3a6ae4a)
- Polish Browser Source address and search experience (3453a50)
- Escape filter modifiers in Kotlin test strings (a4375da)
- Add tests for filter-list matching and exceptions (c008b48)
- Apply resource-aware filter rules in Browser Source (7148c9b)
- Fix URL parsing fallback in ad blocker (8668cb3)
- Add EasyPrivacy and resource-aware ad blocking (0df5d42)
- Support EasyList exceptions and request modifiers (33b3457)
- Improve adblock rule matching and modifiers (9eb89b7)
- Await MangaFire API extraction result in WebView (f290426)
- Make MangaFire API extraction compatible with WebView JavaScript callbacks (6572187)
- Fix MangaFire URL matching in page extraction script (d15f74f)
- Document MangaFire browser-session page extraction (27a1674)
- Correct MangaFire API matching regexes (e1297db)
- Use MangaFire's tokenized chapter API for reader handoff (80dc8da)
- Add MangaFire chapter API extraction using browser VRF session (685657a)
- Document non-scrolling browser reader handoff (1a93710)
- Clean up obsolete browser extraction helpers (5f0501c)
- Stop browser auto-scroll and preserve reader chapter handoff (ecfc4a7)
- Restore Browser Source chapter when reader reloads manga details (8ef9227)
- Preserve Browser Source chapter across reader parcel handoff (dd362ad)
- chore: refresh GitHub APK download counter [skip ci] (21b292d)
- Document bounded browser extraction safeguards (17bc904)
- Synchronize browser image detection state (7e5d84c)
- Bound progressive browser reader extraction (2120945)
- chore: update total downloads badge [skip ci] (f5b5d4d)
- chore: archive alpha-latest downloads (+10) [skip ci] (9d41412)
- Fix duplicate companion object in browser activity (f00fa64)
- chore: update total downloads badge [skip ci] (3ee5ed8)
- chore: archive alpha-latest downloads (+19) [skip ci] (0847dd3)
- Document progressive browser chapter extraction (31a0589)


## Alpha 1.1218 (Build [#437](https://github.com/TsukiAndroid/Tsuki/actions/runs/45924743030))

_2026-11-27 01:49 UTC_

- chore: refresh GitHub APK download counter [skip ci] (6a13815)
- chore: refresh GitHub APK download counter [skip ci] (1048641)
- Add reader visibility icon resource (28936dd)
- Use supported Material text button style (90a3e43)
- Remove duplicate textAppearance from transparent reader switch (e09b3c7)
- Fix reader overlay geometry and themed controls (243bd41)
- Fix reader overlay geometry and themed controls (c6f527b)
- Fix reader overlay geometry and themed controls (1e5c46d)
- Connect opacity slider to reader preferences (6b0b12a)
- Add adjustable reader controls opacity (f1443b4)
- Add adjustable reader controls opacity (739d5ad)
- Add adjustable reader controls opacity (4311a3e)
- Persist reader controls opacity (b234876)
- Match Usagi reader control background opacity (50%) (8ae6062)
- Fix reader controls compilation for docked toolbar (7b19aff)
- Complete conditional reader control insets (814104b)
- Apply reader control transparency on resume (455bfab)
- Add transparent reader controls preference (fabc4a9)
- Add transparent reader controls preference (8ae5875)
- Add transparent reader controls preference (bf9388d)
- Add reader transparency preference (6c6d8d9)
- Allow reader artwork beneath translucent controls (11dd60c)
- Prototype translucent reader dock (fd31e7c)
- chore: update total downloads badge [skip ci] (42042fe)
- chore: archive beta-latest downloads (+19) [skip ci] (9a15399)
- chore: refresh GitHub APK download counter [skip ci] (5ee9ace)
- chore: update total downloads badge [skip ci] (8e99ec9)
- chore: archive alpha-latest downloads (+15) [skip ci] (51ca210)
- chore: refresh GitHub APK download counter [skip ci] (dc250f4)
- Wire compact browser toolbar navigation menu (75cc309)
- Move secondary navigation actions into browser menu (27a6baa)
- Simplify Browser Source toolbar to one address row (d5b67e5)
- Fix Browser Source ad-block tint resource (cf77f93)
- chore: update total downloads badge [skip ci] (de2a464)
- Add Browser Source toolbar accessibility labels (d8827ea)
- Add responsive Browser Source toolbar behavior (7fb036b)
- Polish Browser Source toolbar layout (764c513)


## Beta 1.6.3 (Build [#20](https://github.com/TsukiAndroid/Tsuki/actions/runs/45724350449))

_2026-11-25 23:50 UTC_

- chore: refresh GitHub APK download counter [skip ci] (5ee9ace)
- chore: update total downloads badge [skip ci] (8e99ec9)
- chore: archive alpha-latest downloads (+15) [skip ci] (51ca210)
- chore: refresh GitHub APK download counter [skip ci] (dc250f4)
- Wire compact browser toolbar navigation menu (75cc309)
- Move secondary navigation actions into browser menu (27a6baa)
- Simplify Browser Source toolbar to one address row (d5b67e5)
- Fix Browser Source ad-block tint resource (cf77f93)
- chore: update total downloads badge [skip ci] (de2a464)
- chore: archive alpha-latest downloads (+16) [skip ci] (0003636)
- Add Browser Source toolbar accessibility labels (d8827ea)
- Add responsive Browser Source toolbar behavior (7fb036b)
- Polish Browser Source toolbar layout (764c513)
- Avoid AdBlock rule failures when public suffix data is unavailable (f559437)
- Handle nullable WebView request paths in AdBlock detection (69052c1)
- Remove duplicated Browser Source activity implementation (cb00241)
- Fix Browser Source class structure (507fe64)
- Update Browser Source documentation for website-first reading (a0ca4e9)
- Document Browser Source reader and adblock architecture (4a49913)
- Use Kotlin character conversion for filter delimiters (5cf161f)
- Keep cosmetic filter cleanup compatible with older WebView engines (8ee05a1)
- Refresh cosmetic filtering when the ad blocker is toggled (9bf93ee)
- Prevent MyAnimeList progress from moving backwards (7e553c6)
- Expose current MyAnimeList chapter progress (bfc06e8)
- Style Browser Source address field as integrated search (7521040)
- Reload parsed ad filters when list files update (6c70e7e)
- Escape unsupported modifier in Kotlin test (38fc7e4)
- Test fail-open behavior for unsupported filter modifiers (95c1ccb)
- Fail open for unsupported network filter modifiers (a66da34)
- Add safe no-match rule for unsupported filter syntax (dcd3f7d)
- Make in-browser website reading the primary experience (421604a)
- Fix MangaFire polling loop control flow (032e917)
- Improve WebView resource type detection for filter rules (2e2eb04)
- Test domain-scoped cosmetic filter exceptions (417d106)
- Fix cosmetic filter JavaScript injection (fa4b4fe)
- Repair and complete cosmetic filter parser (42ac71a)
- Inject domain-scoped cosmetic ad filters in Browser Source (b46899b)
- Expose page-specific cosmetic filter styles (d9e4958)
- Add domain-aware cosmetic filter rules (4392aaa)
- Add MyAnimeList linking action to Browser Source (e8b59f4)
- Add MyAnimeList linking and chapter progress sync (3cd1e26)
- Add AniList linking to Browser Source menu (ad8a593)
- Connect Browser Source to AniList progress tracking (3a6ae4a)
- Polish Browser Source address and search experience (3453a50)
- Escape filter modifiers in Kotlin test strings (a4375da)
- Add tests for filter-list matching and exceptions (c008b48)
- Apply resource-aware filter rules in Browser Source (7148c9b)
- Fix URL parsing fallback in ad blocker (8668cb3)
- Add EasyPrivacy and resource-aware ad blocking (0df5d42)
- Support EasyList exceptions and request modifiers (33b3457)
- Improve adblock rule matching and modifiers (9eb89b7)
- Await MangaFire API extraction result in WebView (f290426)
- Make MangaFire API extraction compatible with WebView JavaScript callbacks (6572187)
- Fix MangaFire URL matching in page extraction script (d15f74f)
- Document MangaFire browser-session page extraction (27a1674)
- Correct MangaFire API matching regexes (e1297db)
- Use MangaFire's tokenized chapter API for reader handoff (80dc8da)
- Add MangaFire chapter API extraction using browser VRF session (685657a)
- Document non-scrolling browser reader handoff (1a93710)
- Clean up obsolete browser extraction helpers (5f0501c)
- Stop browser auto-scroll and preserve reader chapter handoff (ecfc4a7)
- Restore Browser Source chapter when reader reloads manga details (8ef9227)
- Preserve Browser Source chapter across reader parcel handoff (dd362ad)
- chore: refresh GitHub APK download counter [skip ci] (21b292d)
- Document bounded browser extraction safeguards (17bc904)
- Synchronize browser image detection state (7e5d84c)
- Bound progressive browser reader extraction (2120945)
- chore: update total downloads badge [skip ci] (f5b5d4d)
- chore: archive alpha-latest downloads (+10) [skip ci] (9d41412)
- Fix duplicate companion object in browser activity (f00fa64)
- chore: update total downloads badge [skip ci] (3ee5ed8)
- chore: archive alpha-latest downloads (+19) [skip ci] (0847dd3)
- Document progressive browser chapter extraction (31a0589)
- Scan chapters from the top to include earlier lazy-loaded pages (1b1c0b6)
- Harden progressive extraction lifecycle and scan termination (e8f0e68)
- Add progressive lazy-image extraction to browser reader (001e323)
- chore(deps): bump kotatsu-parsers-redo 36f6285e87 → 8e4b04f3df [auto] (2b73c80)
- chore: refresh GitHub APK download counter [skip ci] (0b18158)
- Fix browser image asset filter pattern (7944ee9)
- Correct adblock domain rule Kotlin syntax (df7f59d)
- Remove unused browser detector import (c96e94c)
- Fix Kotlin formatting in adblock domain rule (63589fc)
- Update adblock matcher documentation (c51c508)
- Clean up domain rule matcher (b764377)
- Document browser adblock improvements (2cb207a)
- Fix subdomain matching in EasyList fast path (e8eab7d)
- Match adblock domain rules on subdomains (3757085)
- Document browser reader improvements (f5e4fd1)
- Carry browser session into native reader (c8b9d41)
- Apply browser session headers to extracted pages (bcd70de)
- Preserve browser page request context (e34abae)
- Improve browser chapter image extraction (b5a6ba1)
- chore: update total downloads badge [skip ci] (5c94241)
- chore: archive alpha-latest downloads (+11) [skip ci] (c98add6)
- Fix syntax error in plugin consent callback (20f8eb1)
- Fix remaining plugin consent callback compilation (ab0867b)
- Fix external code consent callback compilation (028753d)
- Fix external code consent callback compilation (8797fd4)
- Fix external code consent callback compilation (dfaba33)
- Fix positional placeholders in localized memory usage strings (8c06785)


## Alpha 1.1187 (Build [#436](https://github.com/TsukiAndroid/Tsuki/actions/runs/45601657307))

_2026-11-25 11:08 UTC_

- chore: refresh GitHub APK download counter [skip ci] (dc250f4)
- Wire compact browser toolbar navigation menu (75cc309)
- Move secondary navigation actions into browser menu (27a6baa)
- Simplify Browser Source toolbar to one address row (d5b67e5)
- Fix Browser Source ad-block tint resource (cf77f93)
- chore: update total downloads badge [skip ci] (de2a464)
- chore: archive alpha-latest downloads (+16) [skip ci] (0003636)
- Add Browser Source toolbar accessibility labels (d8827ea)
- Add responsive Browser Source toolbar behavior (7fb036b)
- Polish Browser Source toolbar layout (764c513)
- Avoid AdBlock rule failures when public suffix data is unavailable (f559437)
- Handle nullable WebView request paths in AdBlock detection (69052c1)
- Remove duplicated Browser Source activity implementation (cb00241)
- Fix Browser Source class structure (507fe64)
- Update Browser Source documentation for website-first reading (a0ca4e9)
- Document Browser Source reader and adblock architecture (4a49913)
- Use Kotlin character conversion for filter delimiters (5cf161f)
- Keep cosmetic filter cleanup compatible with older WebView engines (8ee05a1)
- Refresh cosmetic filtering when the ad blocker is toggled (9bf93ee)
- Prevent MyAnimeList progress from moving backwards (7e553c6)
- Expose current MyAnimeList chapter progress (bfc06e8)
- Style Browser Source address field as integrated search (7521040)
- Reload parsed ad filters when list files update (6c70e7e)
- Escape unsupported modifier in Kotlin test (38fc7e4)
- Test fail-open behavior for unsupported filter modifiers (95c1ccb)
- Fail open for unsupported network filter modifiers (a66da34)
- Add safe no-match rule for unsupported filter syntax (dcd3f7d)
- Make in-browser website reading the primary experience (421604a)
- Fix MangaFire polling loop control flow (032e917)
- Improve WebView resource type detection for filter rules (2e2eb04)
- Test domain-scoped cosmetic filter exceptions (417d106)
- Fix cosmetic filter JavaScript injection (fa4b4fe)
- Repair and complete cosmetic filter parser (42ac71a)
- Inject domain-scoped cosmetic ad filters in Browser Source (b46899b)
- Expose page-specific cosmetic filter styles (d9e4958)
- Add domain-aware cosmetic filter rules (4392aaa)
- Add MyAnimeList linking action to Browser Source (e8b59f4)
- Add MyAnimeList linking and chapter progress sync (3cd1e26)
- Add AniList linking to Browser Source menu (ad8a593)
- Connect Browser Source to AniList progress tracking (3a6ae4a)
- Polish Browser Source address and search experience (3453a50)
- Escape filter modifiers in Kotlin test strings (a4375da)
- Add tests for filter-list matching and exceptions (c008b48)
- Apply resource-aware filter rules in Browser Source (7148c9b)
- Fix URL parsing fallback in ad blocker (8668cb3)
- Add EasyPrivacy and resource-aware ad blocking (0df5d42)
- Support EasyList exceptions and request modifiers (33b3457)
- Improve adblock rule matching and modifiers (9eb89b7)
- Await MangaFire API extraction result in WebView (f290426)
- Make MangaFire API extraction compatible with WebView JavaScript callbacks (6572187)
- Fix MangaFire URL matching in page extraction script (d15f74f)
- Document MangaFire browser-session page extraction (27a1674)
- Correct MangaFire API matching regexes (e1297db)
- Use MangaFire's tokenized chapter API for reader handoff (80dc8da)
- Add MangaFire chapter API extraction using browser VRF session (685657a)
- Document non-scrolling browser reader handoff (1a93710)
- Clean up obsolete browser extraction helpers (5f0501c)
- Stop browser auto-scroll and preserve reader chapter handoff (ecfc4a7)
- Restore Browser Source chapter when reader reloads manga details (8ef9227)
- Preserve Browser Source chapter across reader parcel handoff (dd362ad)
- chore: refresh GitHub APK download counter [skip ci] (21b292d)
- Document bounded browser extraction safeguards (17bc904)
- Synchronize browser image detection state (7e5d84c)
- Bound progressive browser reader extraction (2120945)
- chore: update total downloads badge [skip ci] (f5b5d4d)
- Fix duplicate companion object in browser activity (f00fa64)
- Document progressive browser chapter extraction (31a0589)
- Scan chapters from the top to include earlier lazy-loaded pages (1b1c0b6)
- Harden progressive extraction lifecycle and scan termination (e8f0e68)
- Add progressive lazy-image extraction to browser reader (001e323)


## Alpha 1.1175 (Build [#435](https://github.com/TsukiAndroid/Tsuki/actions/runs/45540386237))

_2026-11-25 03:30 UTC_

- Avoid AdBlock rule failures when public suffix data is unavailable (f559437)
- Handle nullable WebView request paths in AdBlock detection (69052c1)
- Remove duplicated Browser Source activity implementation (cb00241)
- Fix Browser Source class structure (507fe64)
- Update Browser Source documentation for website-first reading (a0ca4e9)
- Document Browser Source reader and adblock architecture (4a49913)
- Use Kotlin character conversion for filter delimiters (5cf161f)
- Keep cosmetic filter cleanup compatible with older WebView engines (8ee05a1)
- Refresh cosmetic filtering when the ad blocker is toggled (9bf93ee)
- Prevent MyAnimeList progress from moving backwards (7e553c6)
- Expose current MyAnimeList chapter progress (bfc06e8)
- Style Browser Source address field as integrated search (7521040)
- Reload parsed ad filters when list files update (6c70e7e)
- Escape unsupported modifier in Kotlin test (38fc7e4)
- Test fail-open behavior for unsupported filter modifiers (95c1ccb)
- Fail open for unsupported network filter modifiers (a66da34)
- Add safe no-match rule for unsupported filter syntax (dcd3f7d)
- Make in-browser website reading the primary experience (421604a)
- Fix MangaFire polling loop control flow (032e917)
- Improve WebView resource type detection for filter rules (2e2eb04)
- Test domain-scoped cosmetic filter exceptions (417d106)
- Fix cosmetic filter JavaScript injection (fa4b4fe)
- Repair and complete cosmetic filter parser (42ac71a)
- Inject domain-scoped cosmetic ad filters in Browser Source (b46899b)
- Expose page-specific cosmetic filter styles (d9e4958)
- Add domain-aware cosmetic filter rules (4392aaa)
- Add MyAnimeList linking action to Browser Source (e8b59f4)
- Add MyAnimeList linking and chapter progress sync (3cd1e26)
- Add AniList linking to Browser Source menu (ad8a593)
- Connect Browser Source to AniList progress tracking (3a6ae4a)
- Polish Browser Source address and search experience (3453a50)
- Escape filter modifiers in Kotlin test strings (a4375da)
- Add tests for filter-list matching and exceptions (c008b48)
- Apply resource-aware filter rules in Browser Source (7148c9b)
- Fix URL parsing fallback in ad blocker (8668cb3)
- Add EasyPrivacy and resource-aware ad blocking (0df5d42)
- Support EasyList exceptions and request modifiers (33b3457)
- Improve adblock rule matching and modifiers (9eb89b7)
- Await MangaFire API extraction result in WebView (f290426)
- Make MangaFire API extraction compatible with WebView JavaScript callbacks (6572187)
- Fix MangaFire URL matching in page extraction script (d15f74f)
- Document MangaFire browser-session page extraction (27a1674)
- Correct MangaFire API matching regexes (e1297db)
- Use MangaFire's tokenized chapter API for reader handoff (80dc8da)
- Add MangaFire chapter API extraction using browser VRF session (685657a)
- Document non-scrolling browser reader handoff (1a93710)
- Clean up obsolete browser extraction helpers (5f0501c)
- Stop browser auto-scroll and preserve reader chapter handoff (ecfc4a7)
- Restore Browser Source chapter when reader reloads manga details (8ef9227)
- Preserve Browser Source chapter across reader parcel handoff (dd362ad)
- chore: refresh GitHub APK download counter [skip ci] (21b292d)
- Document bounded browser extraction safeguards (17bc904)
- Synchronize browser image detection state (7e5d84c)
- Bound progressive browser reader extraction (2120945)
- chore: update total downloads badge [skip ci] (f5b5d4d)
- chore: archive alpha-latest downloads (+10) [skip ci] (9d41412)
- Fix duplicate companion object in browser activity (f00fa64)
- chore: update total downloads badge [skip ci] (3ee5ed8)
- Document progressive browser chapter extraction (31a0589)
- Scan chapters from the top to include earlier lazy-loaded pages (1b1c0b6)
- Harden progressive extraction lifecycle and scan termination (e8f0e68)
- Add progressive lazy-image extraction to browser reader (001e323)
- chore(deps): bump kotatsu-parsers-redo 36f6285e87 → 8e4b04f3df [auto] (2b73c80)


## Alpha 1.1112 (Build [#434](https://github.com/TsukiAndroid/Tsuki/actions/runs/45433086679))

_2026-11-24 16:06 UTC_

- chore: update total downloads badge [skip ci] (3ee5ed8)
- chore: archive alpha-latest downloads (+19) [skip ci] (0847dd3)
- chore(deps): bump kotatsu-parsers-redo 36f6285e87 → 8e4b04f3df [auto] (2b73c80)
- chore: refresh GitHub APK download counter [skip ci] (0b18158)
- Fix browser image asset filter pattern (7944ee9)
- Correct adblock domain rule Kotlin syntax (df7f59d)
- Remove unused browser detector import (c96e94c)
- Fix Kotlin formatting in adblock domain rule (63589fc)
- Update adblock matcher documentation (c51c508)
- Clean up domain rule matcher (b764377)
- Document browser adblock improvements (2cb207a)
- Fix subdomain matching in EasyList fast path (e8eab7d)
- Match adblock domain rules on subdomains (3757085)
- Document browser reader improvements (f5e4fd1)
- Carry browser session into native reader (c8b9d41)
- Apply browser session headers to extracted pages (bcd70de)
- Preserve browser page request context (e34abae)
- Improve browser chapter image extraction (b5a6ba1)
- chore: update total downloads badge [skip ci] (5c94241)


## Alpha 1.1107 (Build [#433](https://github.com/TsukiAndroid/Tsuki/actions/runs/45413566541))

_2026-11-24 14:23 UTC_

- chore: refresh GitHub APK download counter [skip ci] (0b18158)
- Fix browser image asset filter pattern (7944ee9)
- Correct adblock domain rule Kotlin syntax (df7f59d)
- Remove unused browser detector import (c96e94c)
- Fix Kotlin formatting in adblock domain rule (63589fc)
- Update adblock matcher documentation (c51c508)
- Clean up domain rule matcher (b764377)
- Document browser adblock improvements (2cb207a)
- Fix subdomain matching in EasyList fast path (e8eab7d)
- Match adblock domain rules on subdomains (3757085)
- Document browser reader improvements (f5e4fd1)
- Carry browser session into native reader (c8b9d41)
- Apply browser session headers to extracted pages (bcd70de)
- Preserve browser page request context (e34abae)
- Improve browser chapter image extraction (b5a6ba1)
- chore: update total downloads badge [skip ci] (5c94241)
- chore: archive alpha-latest downloads (+11) [skip ci] (c98add6)
- Fix syntax error in plugin consent callback (20f8eb1)
- Fix remaining plugin consent callback compilation (ab0867b)
- Fix external code consent callback compilation (028753d)
- Fix external code consent callback compilation (8797fd4)
- Fix external code consent callback compilation (dfaba33)
- Fix positional placeholders in localized memory usage strings (8c06785)
- Fix positional placeholders in localized memory usage strings (a437eb0)
- Fix positional placeholders in localized memory usage strings (3c09fbf)
- Fix positional placeholders in localized memory usage strings (911720b)
- Fix positional placeholders in localized memory usage strings (f81fb7d)
- Fix positional placeholders in localized memory usage strings (dba5f33)
- Fix positional placeholders in localized memory usage strings (3600be7)
- Fix positional placeholders in localized memory usage strings (3ea1ecb)
- Fix positional placeholders in localized memory usage strings (cd7d9a9)
- Fix positional placeholders in localized memory usage strings (e2e89bf)
- Fix positional placeholders in localized memory usage strings (1be6255)
- Fix positional placeholders in localized memory usage strings (2516002)
- Fix Android string escaping in external code disclosures (5a7a763)
- Fix positional placeholders in localized memory usage strings (dbd59bc)
- Fix positional placeholders in localized memory usage strings (89f2cd5)
- Fix positional placeholders in localized memory usage strings (84b2195)
- Fix positional placeholders in localized memory usage strings (a28e87f)
- Fix positional placeholders in localized memory usage strings (cc7508d)
- Fix positional placeholders in localized memory usage strings (9c281bc)
- Fix Android string escaping in external code disclosures (ac95273)
- Fix Android string resource formatting (3d4fcc1)
- Fix Android string resource formatting (7f9a2c7)
- Fix Android string resource formatting (3f9b3e3)
- Fix Android string resource formatting (fe52f21)
- Fix Android string resource formatting (281a3a2)
- Fix Android string resource formatting (d76768b)
- Fix Android string resource formatting (20208e9)
- Fix Android string resource formatting (4960387)
- Fix Android string resource formatting (9f8adc7)
- Fix apostrophe escapes in external code strings (e0ec121)
- Fix apostrophe escaping in external code strings (b392953)
- Restore plugin toggle when consent is declined (9e5fddd)
- Restore extension toggle when consent is declined (22e160e)
- Support explicit cancellation in code consent dialog (1222d68)
- Clarify supported external add-on types (36ffb5e)
- Document external-code consent for F-Droid (8db763a)
- Document external-code consent for F-Droid (ef7555b)
- Require consent for external executable code (31d00ee)
- Require consent for external executable code (c631083)
- Require consent for external executable code (bc18a54)
- Require consent for external executable code (a2af1e7)
- Require consent for external executable code (4660fac)
- Require consent for external executable code (2d97812)
- Require consent for external executable code (ecd6763)
- Require consent for external executable code (2009d1a)
- Add reusable external-code consent disclosure (5280254)
- chore: update total downloads badge [skip ci] (0ddd893)


## Alpha 1.1088 (Build [#432](https://github.com/TsukiAndroid/Tsuki/actions/runs/45327787636))

_2026-11-24 04:38 UTC_

- Fix syntax error in plugin consent callback (20f8eb1)
- Fix remaining plugin consent callback compilation (ab0867b)
- Fix external code consent callback compilation (028753d)
- Fix external code consent callback compilation (8797fd4)
- Fix external code consent callback compilation (dfaba33)
- Fix positional placeholders in localized memory usage strings (8c06785)
- Fix positional placeholders in localized memory usage strings (a437eb0)
- Fix positional placeholders in localized memory usage strings (3c09fbf)
- Fix positional placeholders in localized memory usage strings (911720b)
- Fix positional placeholders in localized memory usage strings (f81fb7d)
- Fix positional placeholders in localized memory usage strings (dba5f33)
- Fix positional placeholders in localized memory usage strings (3600be7)
- Fix positional placeholders in localized memory usage strings (3ea1ecb)
- Fix positional placeholders in localized memory usage strings (cd7d9a9)
- Fix positional placeholders in localized memory usage strings (e2e89bf)
- Fix positional placeholders in localized memory usage strings (1be6255)
- Fix positional placeholders in localized memory usage strings (2516002)
- Fix Android string escaping in external code disclosures (5a7a763)
- Fix positional placeholders in localized memory usage strings (dbd59bc)
- Fix positional placeholders in localized memory usage strings (89f2cd5)
- Fix positional placeholders in localized memory usage strings (84b2195)
- Fix positional placeholders in localized memory usage strings (a28e87f)
- Fix positional placeholders in localized memory usage strings (cc7508d)
- Fix positional placeholders in localized memory usage strings (9c281bc)
- Fix Android string escaping in external code disclosures (ac95273)
- Fix Android string resource formatting (3d4fcc1)
- Fix Android string resource formatting (7f9a2c7)
- Fix Android string resource formatting (3f9b3e3)
- Fix Android string resource formatting (fe52f21)
- Fix Android string resource formatting (281a3a2)
- Fix Android string resource formatting (d76768b)
- Fix Android string resource formatting (20208e9)
- Fix Android string resource formatting (4960387)
- Fix Android string resource formatting (9f8adc7)
- Fix apostrophe escapes in external code strings (e0ec121)
- Fix apostrophe escaping in external code strings (b392953)
- Restore plugin toggle when consent is declined (9e5fddd)
- Restore extension toggle when consent is declined (22e160e)
- Support explicit cancellation in code consent dialog (1222d68)
- Clarify supported external add-on types (36ffb5e)
- Document external-code consent for F-Droid (8db763a)
- Document external-code consent for F-Droid (ef7555b)
- Require consent for external executable code (31d00ee)
- Require consent for external executable code (c631083)
- Require consent for external executable code (bc18a54)
- Require consent for external executable code (a2af1e7)
- Require consent for external executable code (4660fac)
- Require consent for external executable code (2d97812)
- Require consent for external executable code (ecd6763)
- Require consent for external executable code (2009d1a)
- Add reusable external-code consent disclosure (5280254)
- chore: update total downloads badge [skip ci] (0ddd893)
- chore: archive alpha-latest downloads (+28) [skip ci] (fddac26)
- chore: refresh GitHub APK download counter [skip ci] (3e7e767)
- chore(deps): bump kotatsu-parsers-redo b049587f96 → 36f6285e87 [auto] (8d836b7)
- chore: refresh GitHub APK download counter [skip ci] (c3d13e7)
- chore: refresh GitHub APK download counter [skip ci] (0a5418c)
- chore: update total downloads badge [skip ci] (4cf7e73)


## Alpha 1.1033 (Build [#431](https://github.com/TsukiAndroid/Tsuki/actions/runs/45310681757))

_2026-11-24 02:13 UTC_

- chore: refresh GitHub APK download counter [skip ci] (3e7e767)
- chore(deps): bump kotatsu-parsers-redo b049587f96 → 36f6285e87 [auto] (8d836b7)
- chore: refresh GitHub APK download counter [skip ci] (c3d13e7)
- chore: refresh GitHub APK download counter [skip ci] (0a5418c)
- chore: update total downloads badge [skip ci] (4cf7e73)
- chore: archive alpha-latest downloads (+10) [skip ci] (427c35e)
- Remove duplicate F-Droid smoke test step (ff669b8)
- Fix stale stable version unit test (714c853)
- ci: smoke-test unsigned F-Droid stable build (097a99c)
- ci: smoke-test unsigned F-Droid stable build (5d76c7c)
- fix: keep Gradle plugin block and F-Droid signing configuration valid (38b8432)
- build: prepare Android release for F-Droid distribution (e55b348)


## Alpha 1.1025 (Build [#430](https://github.com/TsukiAndroid/Tsuki/actions/runs/45049559733))

_2026-11-22 17:27 UTC_

- Remove duplicate F-Droid smoke test step (ff669b8)
- Fix stale stable version unit test (714c853)
- ci: smoke-test unsigned F-Droid stable build (097a99c)
- ci: smoke-test unsigned F-Droid stable build (5d76c7c)
- fix: keep Gradle plugin block and F-Droid signing configuration valid (38b8432)
- build: prepare Android release for F-Droid distribution (e55b348)
- chore: update total downloads badge [skip ci] (247170b)


## Alpha 1.1002 (Build [#416](https://github.com/TsukiAndroid/Tsuki/actions/runs/45041631812))

_2026-11-22 16:03 UTC_

- docs: publish Tsuki privacy policy (d08b759)
- chore: update total downloads badge [skip ci] (5cd2577)
- chore: archive alpha-latest downloads (+14) [skip ci] (46948d0)
- docs: link official Tsuki website in README (e62631f)


## Alpha 1.998 (Build [#415](https://github.com/TsukiAndroid/Tsuki/actions/runs/45039274433))

_2026-11-22 15:37 UTC_

- docs: link official Tsuki website in README (e62631f)
- chore: update total downloads badge [skip ci] (3346fa6)


## Alpha 1.988 (Build [#408](https://github.com/TsukiAndroid/Tsuki/actions/runs/45006149679))

_2026-11-22 09:09 UTC_

- Match SEO page design to Tsuki homepage (23678ae)
- chore: update total downloads badge [skip ci] (f6ee51c)
- chore: archive alpha-latest downloads (+10) [skip ci] (7a154e4)
- Move SEO page links into site navigation (cf54db3)


## Alpha 1.984 (Build [#407](https://github.com/TsukiAndroid/Tsuki/actions/runs/44983123208))

_2026-11-22 04:00 UTC_

- Move SEO page links into site navigation (cf54db3)
- chore: update total downloads badge [skip ci] (c7ff4ab)


## Alpha 1.974 (Build [#400](https://github.com/TsukiAndroid/Tsuki/actions/runs/44976372960))

_2026-11-22 02:30 UTC_

- Add SEO landing page: features (05ab455)
- chore: update total downloads badge [skip ci] (3b8a32a)


## Alpha 1.969 (Build [#398](https://github.com/TsukiAndroid/Tsuki/actions/runs/44966013330))

_2026-11-22 00:19 UTC_

- Add robots.txt with sitemap reference (38445e1)
- chore: update total downloads badge [skip ci] (7a51122)
- chore: archive alpha-latest downloads (+4) [skip ci] (e584665)
- Add Google Search Console verification meta tag (cef1852)
- chore: update total downloads badge [skip ci] (c26271f)


## Alpha 1.965 (Build [#397](https://github.com/TsukiAndroid/Tsuki/actions/runs/44937329057))

_2026-11-21 18:46 UTC_

- Add Google Search Console verification meta tag (cef1852)
- chore: update total downloads badge [skip ci] (c26271f)
- chore: archive alpha-latest downloads (+4) [skip ci] (fd4282f)
- chore(deps): bump kotatsu-parsers-redo 9f1b46a9e0 → b049587f96 [auto] (0dfa9be)


## Alpha 1.960 (Build [#396](https://github.com/TsukiAndroid/Tsuki/actions/runs/44930092317))

_2026-11-21 17:27 UTC_

- chore(deps): bump kotatsu-parsers-redo 9f1b46a9e0 → b049587f96 [auto] (0dfa9be)
- chore: archive alpha-latest downloads (+4) [skip ci] (59aa63b)
- Bump kotatsu-parsers-redo version in workflow (97cbafc)
- chore: update total downloads badge [skip ci] (926fcdd)
- chore: archive beta-latest downloads (+51) [skip ci] (71d058a)
- chore: update total downloads badge [skip ci] (8c0bf74)
- chore: archive alpha-latest downloads (+9) [skip ci] (fe9b2cb)
- Migrate to ParserMangaSource and ParsersBundle API (1d0add7)
- chore: update total downloads badge [skip ci] (7830de5)


## Alpha 1.956 (Build [#395](https://github.com/TsukiAndroid/Tsuki/actions/runs/44928205162))

_2026-11-21 17:06 UTC_

- Bump kotatsu-parsers-redo version in workflow (97cbafc)
- chore: update total downloads badge [skip ci] (926fcdd)
- chore: archive beta-latest downloads (+51) [skip ci] (71d058a)
- chore: update total downloads badge [skip ci] (8c0bf74)
- chore: archive alpha-latest downloads (+9) [skip ci] (fe9b2cb)
- Migrate to ParserMangaSource and ParsersBundle API (1d0add7)
- chore: update total downloads badge [skip ci] (7830de5)


## Beta 1.6.2 (Build [#19](https://github.com/TsukiAndroid/Tsuki/actions/runs/44927120352))

_2026-11-21 16:54 UTC_

- chore: update total downloads badge [skip ci] (8c0bf74)
- chore: archive alpha-latest downloads (+9) [skip ci] (fe9b2cb)
- Migrate to ParserMangaSource and ParsersBundle API (1d0add7)
- chore: update total downloads badge [skip ci] (7830de5)
- chore: archive alpha-latest downloads (+107) [skip ci] (a1d2a71)
- refactor: migrate to ParserMangaSource and ParsersBundle API of kotatsu-parsers-redo (1cff97f)
- Add files via upload (7653a91)
- chore(deps): bump kotatsu-parsers-redo 172b68d776 → 9f1b46a9e0 [auto] (273af3a)
- chore(deps): bump kotatsu-parsers-redo 3373d3a48f → 172b68d776 [auto] (c906dba)
- chore(deps): bump kotatsu-parsers-redo 74cd77a3ac → 3373d3a48f [auto] (90fa804)
- chore(deps): bump kotatsu-parsers-redo 9cfb2d7002 → 74cd77a3ac [auto] (aa9b690)
- chore(deps): bump kotatsu-parsers-redo c429dceb0a → 9cfb2d7002 [auto] (8be69e7)
- Update parsers version in libs.versions.toml (8ffa6a8)
- Update parsers version in libs.versions.toml (97a7f4c)
- chore(deps): bump kotatsu-parsers-redo d8589131c9 → cf385938f1 [auto] (7e4c5fc)
- chore(deps): bump kotatsu-parsers-redo c429dceb0a → d8589131c9 [auto] (f410269)
- chore(deps): bump kotatsu-parsers-redo 4a163d88c7 → c429dceb0a [auto] (912ef94)
- chore(deps): bump kotatsu-parsers-redo 68f3fed395 → 4a163d88c7 [auto] (17d2945)
- chore: update total downloads badge [skip ci] (264d7d6)
- chore: archive alpha-latest downloads (+32) [skip ci] (b6b34ae)
- Update README to include 'Vibe Coded' description (6c0c482)
- chore(deps): bump kotatsu-parsers-redo dc223c3d80 → 68f3fed395 [auto] (e024611)
- chore: update total downloads badge [skip ci] (549ef6e)
- chore: archive alpha-latest downloads (+8) [skip ci] (7f28b50)
- test: mock Android logging in extension tests (6e743f8)
- test: fix extension repository regression fixtures (3d69019)
- fix: honor extension repo deletion and avoid duplicate catalog fetch (cfda77d)
- chore: update total downloads badge [skip ci] (1734258)
- chore: archive alpha-latest downloads (+1) [skip ci] (f338835)
- docs: record Keiyoushi fix verification (de6dbb9)
- fix: restore Keiyoushi extension repository (#5) (f7c53f8)
- chore: update total downloads badge [skip ci] (7278e3c)
- chore: archive alpha-latest downloads (+21) [skip ci] (c0cb5cc)
- docs: record successful extension repository CI (53da2f9)
- fix: resolve extension manager resource references (2026e61)
- docs: record duplicate Russian resource CI fix (6124fb6)
- fix: remove duplicate Russian resource (4de66e3)
- Fix Keiyoushi extension repository support (7c9c169)
- chore(l10n): update Russian translation (1678a85)
- chore: update total downloads badge [skip ci] (a1507fc)
- chore: archive stable-latest downloads (+560) [skip ci] (bd0ccb5)
- chore: update total downloads badge [skip ci] (bd14aa7)
- chore: archive alpha-latest downloads (+1) [skip ci] (2f0a91c)
- Enhance README with novel reading feature (6909f9a)
- chore: update total downloads badge [skip ci] (e7043e5)
- chore: archive beta-latest downloads (+28) [skip ci] (d6d07f5)
- chore: update total downloads badge [skip ci] (7bdd134)
- chore: archive alpha-latest downloads (+52) [skip ci] (74005e7)
- test: skip release version guard for placeholder builds (5a3984b)
- fix: declare Mockito version in catalog (5a19b79)
- test: add Mockito dependency for novel reader tests (7cef9eb)
- fix novel search source filtering and nullable results (8f5bb56)
- fix: use Tsuki theme overlay in novel readers (f6bf2e4)
- fix: apply Tsuki theme to novel reader activities (7b8017d)
- ci: run debug tests for each product flavor (6688f00)
- ci: run unit tests and improve build diagnostics (2da7988)
- ci: update Android SDK setup action (9ad9242)
- feat: port novel reader from Futon (d77ac35)


## Alpha 1.949 (Build [#394](https://github.com/TsukiAndroid/Tsuki/actions/runs/44925721514))

_2026-11-21 16:39 UTC_

- Migrate to ParserMangaSource and ParsersBundle API (1d0add7)
- chore: update total downloads badge [skip ci] (7830de5)
- chore: archive alpha-latest downloads (+107) [skip ci] (a1d2a71)
- refactor: migrate to ParserMangaSource and ParsersBundle API of kotatsu-parsers-redo (1cff97f)
- Add files via upload (7653a91)
- chore(deps): bump kotatsu-parsers-redo 172b68d776 → 9f1b46a9e0 [auto] (273af3a)
- chore(deps): bump kotatsu-parsers-redo 3373d3a48f → 172b68d776 [auto] (c906dba)
- chore(deps): bump kotatsu-parsers-redo 74cd77a3ac → 3373d3a48f [auto] (90fa804)
- chore(deps): bump kotatsu-parsers-redo 9cfb2d7002 → 74cd77a3ac [auto] (aa9b690)
- chore(deps): bump kotatsu-parsers-redo c429dceb0a → 9cfb2d7002 [auto] (8be69e7)
- Update parsers version in libs.versions.toml (8ffa6a8)
- Update parsers version in libs.versions.toml (97a7f4c)
- chore(deps): bump kotatsu-parsers-redo d8589131c9 → cf385938f1 [auto] (7e4c5fc)
- chore(deps): bump kotatsu-parsers-redo c429dceb0a → d8589131c9 [auto] (f410269)
- chore(deps): bump kotatsu-parsers-redo 4a163d88c7 → c429dceb0a [auto] (912ef94)
- chore(deps): bump kotatsu-parsers-redo 68f3fed395 → 4a163d88c7 [auto] (17d2945)
- chore: update total downloads badge [skip ci] (264d7d6)


## Alpha 1.945 (Build [#393](https://github.com/TsukiAndroid/Tsuki/actions/runs/44921675088))

_2026-11-21 15:57 UTC_

- refactor: migrate to ParserMangaSource and ParsersBundle API of kotatsu-parsers-redo (1cff97f)
- Add files via upload (7653a91)
- chore(deps): bump kotatsu-parsers-redo 172b68d776 → 9f1b46a9e0 [auto] (273af3a)
- chore(deps): bump kotatsu-parsers-redo 3373d3a48f → 172b68d776 [auto] (c906dba)
- chore(deps): bump kotatsu-parsers-redo 74cd77a3ac → 3373d3a48f [auto] (90fa804)
- chore(deps): bump kotatsu-parsers-redo 9cfb2d7002 → 74cd77a3ac [auto] (aa9b690)
- chore(deps): bump kotatsu-parsers-redo c429dceb0a → 9cfb2d7002 [auto] (8be69e7)
- Update parsers version in libs.versions.toml (8ffa6a8)
- Update parsers version in libs.versions.toml (97a7f4c)
- chore(deps): bump kotatsu-parsers-redo d8589131c9 → cf385938f1 [auto] (7e4c5fc)
- chore(deps): bump kotatsu-parsers-redo c429dceb0a → d8589131c9 [auto] (f410269)
- chore(deps): bump kotatsu-parsers-redo 4a163d88c7 → c429dceb0a [auto] (912ef94)
- chore(deps): bump kotatsu-parsers-redo 68f3fed395 → 4a163d88c7 [auto] (17d2945)
- chore: update total downloads badge [skip ci] (264d7d6)
- chore: archive alpha-latest downloads (+32) [skip ci] (b6b34ae)
- Update README to include 'Vibe Coded' description (6c0c482)
- chore(deps): bump kotatsu-parsers-redo dc223c3d80 → 68f3fed395 [auto] (e024611)
- chore: update total downloads badge [skip ci] (549ef6e)


## Alpha 1.929 (Build [#387](https://github.com/TsukiAndroid/Tsuki/actions/runs/41478970875))

_2026-11-02 16:11 UTC_

- Update README to include 'Vibe Coded' description (6c0c482)
- chore(deps): bump kotatsu-parsers-redo dc223c3d80 → 68f3fed395 [auto] (e024611)
- chore: update total downloads badge [skip ci] (549ef6e)
- chore: archive alpha-latest downloads (+8) [skip ci] (7f28b50)
- test: mock Android logging in extension tests (6e743f8)
- test: fix extension repository regression fixtures (3d69019)
- fix: honor extension repo deletion and avoid duplicate catalog fetch (cfda77d)


## Alpha 1.924 (Build [#386](https://github.com/TsukiAndroid/Tsuki/actions/runs/40614402285))

_2026-10-28 01:20 UTC_

- test: mock Android logging in extension tests (6e743f8)
- test: fix extension repository regression fixtures (3d69019)
- fix: honor extension repo deletion and avoid duplicate catalog fetch (cfda77d)
- chore: update total downloads badge [skip ci] (1734258)


## Alpha 1.916 (Build [#384](https://github.com/TsukiAndroid/Tsuki/actions/runs/40448618681))

_2026-10-27 04:14 UTC_

- fix: restore Keiyoushi extension repository (#5) (f7c53f8)
- chore: update total downloads badge [skip ci] (7278e3c)


## Alpha 1.911 (Build [#382](https://github.com/TsukiAndroid/Tsuki/actions/runs/40433240173))

_2026-10-27 01:33 UTC_

- fix: resolve extension manager resource references (2026e61)
- docs: record duplicate Russian resource CI fix (6124fb6)
- fix: remove duplicate Russian resource (4de66e3)
- Fix Keiyoushi extension repository support (7c9c169)
- chore(l10n): update Russian translation (1678a85)
- chore: update total downloads badge [skip ci] (a1507fc)
- chore: archive stable-latest downloads (+560) [skip ci] (bd0ccb5)
- chore: update total downloads badge [skip ci] (bd14aa7)
- chore: archive alpha-latest downloads (+1) [skip ci] (2f0a91c)
- Enhance README with novel reading feature (6909f9a)
- chore: update total downloads badge [skip ci] (e7043e5)
- chore: archive beta-latest downloads (+28) [skip ci] (d6d07f5)
- chore: update total downloads badge [skip ci] (7bdd134)


## Stable 1.5.6 (Build [#15](https://github.com/TsukiAndroid/Tsuki/actions/runs/40273368297))

_2026-10-26 05:17 UTC_

- chore: update total downloads badge [skip ci] (bd14aa7)
- chore: archive alpha-latest downloads (+1) [skip ci] (2f0a91c)
- Enhance README with novel reading feature (6909f9a)
- chore: update total downloads badge [skip ci] (e7043e5)
- chore: archive beta-latest downloads (+28) [skip ci] (d6d07f5)
- chore: update total downloads badge [skip ci] (7bdd134)
- chore: archive alpha-latest downloads (+52) [skip ci] (74005e7)
- test: skip release version guard for placeholder builds (5a3984b)
- fix: declare Mockito version in catalog (5a19b79)
- test: add Mockito dependency for novel reader tests (7cef9eb)
- fix novel search source filtering and nullable results (8f5bb56)
- fix: use Tsuki theme overlay in novel readers (f6bf2e4)
- fix: apply Tsuki theme to novel reader activities (7b8017d)
- ci: run debug tests for each product flavor (6688f00)
- ci: run unit tests and improve build diagnostics (2da7988)
- ci: update Android SDK setup action (9ad9242)
- feat: port novel reader from Futon (d77ac35)
- chore: update total downloads badge [skip ci] (89b8d9c)
- chore: archive stable-latest downloads (+345) [skip ci] (daa1550)
- chore(deps): bump kotatsu-parsers-redo b3c0000245 → dc223c3d80 [auto] (aacb31b)


## Alpha 1.899 (Build [#380](https://github.com/TsukiAndroid/Tsuki/actions/runs/40097735658))

_2026-10-24 13:21 UTC_

- Enhance README with novel reading feature (6909f9a)
- chore: update total downloads badge [skip ci] (e7043e5)
- chore: archive beta-latest downloads (+28) [skip ci] (d6d07f5)
- chore: update total downloads badge [skip ci] (7bdd134)
- chore: archive alpha-latest downloads (+52) [skip ci] (74005e7)
- test: skip release version guard for placeholder builds (5a3984b)
- fix: declare Mockito version in catalog (5a19b79)
- test: add Mockito dependency for novel reader tests (7cef9eb)
- fix novel search source filtering and nullable results (8f5bb56)
- fix: use Tsuki theme overlay in novel readers (f6bf2e4)
- fix: apply Tsuki theme to novel reader activities (7b8017d)
- ci: run debug tests for each product flavor (6688f00)
- ci: run unit tests and improve build diagnostics (2da7988)
- ci: update Android SDK setup action (9ad9242)
- feat: port novel reader from Futon (d77ac35)


## Beta 1.6.1 (Build [#17](https://github.com/TsukiAndroid/Tsuki/actions/runs/40095101662))

_2026-10-24 12:43 UTC_

- chore: update total downloads badge [skip ci] (7bdd134)
- chore: archive alpha-latest downloads (+52) [skip ci] (74005e7)
- test: skip release version guard for placeholder builds (5a3984b)
- fix: declare Mockito version in catalog (5a19b79)
- test: add Mockito dependency for novel reader tests (7cef9eb)
- fix novel search source filtering and nullable results (8f5bb56)
- fix: use Tsuki theme overlay in novel readers (f6bf2e4)
- fix: apply Tsuki theme to novel reader activities (7b8017d)
- ci: run debug tests for each product flavor (6688f00)
- ci: run unit tests and improve build diagnostics (2da7988)
- ci: update Android SDK setup action (9ad9242)
- feat: port novel reader from Futon (d77ac35)
- chore: update total downloads badge [skip ci] (89b8d9c)
- chore: archive stable-latest downloads (+345) [skip ci] (daa1550)
- chore(deps): bump kotatsu-parsers-redo b3c0000245 → dc223c3d80 [auto] (aacb31b)


## Alpha 1.892 (Build [#379](https://github.com/TsukiAndroid/Tsuki/actions/runs/40093211286))

_2026-10-24 12:16 UTC_

- test: skip release version guard for placeholder builds (5a3984b)
- fix: declare Mockito version in catalog (5a19b79)
- test: add Mockito dependency for novel reader tests (7cef9eb)
- fix novel search source filtering and nullable results (8f5bb56)
- fix: use Tsuki theme overlay in novel readers (f6bf2e4)
- fix: apply Tsuki theme to novel reader activities (7b8017d)
- ci: run debug tests for each product flavor (6688f00)
- ci: run unit tests and improve build diagnostics (2da7988)
- ci: update Android SDK setup action (9ad9242)
- feat: port novel reader from Futon (d77ac35)
- chore: update total downloads badge [skip ci] (89b8d9c)
- chore: archive stable-latest downloads (+345) [skip ci] (daa1550)
- chore(deps): bump kotatsu-parsers-redo b3c0000245 → dc223c3d80 [auto] (aacb31b)
- chore: update total downloads badge [skip ci] (fd9b080)


## Stable 1.5.5 (Build [#14](https://github.com/TsukiAndroid/Tsuki/actions/runs/39101052900))

_2026-10-18 05:35 UTC_

- chore(deps): bump kotatsu-parsers-redo b3c0000245 → dc223c3d80 [auto] (aacb31b)
- chore: update total downloads badge [skip ci] (fd9b080)
- chore: archive alpha-latest downloads (+33) [skip ci] (8daa82b)
- chore(deps): bump kotatsu-parsers-redo 38cfb00b0a → b3c0000245 [auto] (79ab4a1)
- chore: update total downloads badge [skip ci] (9deb36d)
- chore: archive alpha-latest downloads (+12) [skip ci] (22df856)
- Update README with new features (56af37b)
- Update logo image source in README.md (8d9b9c0)
- Add files via upload (8891d71)
- chore: update total downloads badge [skip ci] (691af05)
- Delete fastlane/metadata/android/en-US/changelogs/10503.txt (be67f42)
- Add changelog for stable release 1.5.3 (a55fb1a)
- Delete metadata directory (9ce39d6)
- chore: update total downloads badge [skip ci] (4db1e96)
- Add changelog for stable release 1.5.3 (46e6004)
- Delete fastlane/metadata/android/en-US/metadata/android/en-US/changelogs directory (346f0da)
- Delete fastlane/fastlane/metadata/android/en-US/changelogs directory (4fa8a78)
- Add changelog for stable release 1.5.3 (9f56004)
- Add changelog for stable release 1.5.3 (be7eaff)
- Delete fastlane/metadata/android/en-US/changelogs (e64dfe9)
- Create changelogs (ca055d7)
- Add files via upload (9985e87)
- Add title for Android app in English (57394e2)
- chore: update total downloads badge [skip ci] (b4c3498)
- chore: archive alpha-latest downloads (+7) [skip ci] (308a1b2)
- Add files via upload (92fc8d8)
- chore: update total downloads badge [skip ci] (10e2d4f)
- chore: archive alpha-latest downloads (+4) [skip ci] (106e636)
- Add files via upload (1cd2b49)
- Add files via upload (f62b8b2)
- chore: update total downloads badge [skip ci] (3b94528)
- chore: archive alpha-latest downloads (+4) [skip ci] (4a3730e)
- Add files via upload (2d96105)
- Add files via upload (a9ae657)
- Add files via upload (d90097b)
- Add files via upload (d2372cb)
- chore: update total downloads badge [skip ci] (c5f31c4)
- chore: archive alpha-latest downloads (+10) [skip ci] (3e4f59d)
- Add files via upload (8406dfe)
- chore(deps): bump kotatsu-parsers-redo 2b25a6c861 → 38cfb00b0a [auto] (01bf291)
- chore: update total downloads badge [skip ci] (dc82a1a)
- chore: archive alpha-latest downloads (+10) [skip ci] (a9ec36e)
- Update downloads badge in README.md (71bc7ae)
- Add files via upload (f4d376e)
- Add downloads badge to README (5aefd79)


## Alpha 1.874 (Build [#377](https://github.com/TsukiAndroid/Tsuki/actions/runs/35407284522))

_2026-09-18 23:51 UTC_

- chore(deps): bump kotatsu-parsers-redo 38cfb00b0a → b3c0000245 [auto] (79ab4a1)
- chore: update total downloads badge [skip ci] (9deb36d)


## Alpha 1.868 (Build [#374](https://github.com/TsukiAndroid/Tsuki/actions/runs/34087203049))

_2026-09-07 05:32 UTC_

- Add files via upload (8891d71)
- chore: update total downloads badge [skip ci] (691af05)


## Alpha 1.865 (Build [#373](https://github.com/TsukiAndroid/Tsuki/actions/runs/34075912257))

_2026-09-07 02:20 UTC_

- Delete fastlane/metadata/android/en-US/changelogs/10503.txt (be67f42)
- Add changelog for stable release 1.5.3 (a55fb1a)
- Delete metadata directory (9ce39d6)
- chore: update total downloads badge [skip ci] (4db1e96)


## Alpha 1.852 (Build [#362](https://github.com/TsukiAndroid/Tsuki/actions/runs/34074886041))

_2026-09-07 02:01 UTC_

- Add title for Android app in English (57394e2)
- chore: update total downloads badge [skip ci] (b4c3498)
- chore: archive alpha-latest downloads (+7) [skip ci] (308a1b2)
- Add files via upload (92fc8d8)
- chore: update total downloads badge [skip ci] (10e2d4f)


## Alpha 1.848 (Build [#361](https://github.com/TsukiAndroid/Tsuki/actions/runs/34074229088))

_2026-09-07 01:49 UTC_

- Add files via upload (92fc8d8)
- chore: update total downloads badge [skip ci] (10e2d4f)
- chore: archive alpha-latest downloads (+4) [skip ci] (106e636)
- Add files via upload (1cd2b49)
- Add files via upload (f62b8b2)
- chore: update total downloads badge [skip ci] (3b94528)


## Alpha 1.844 (Build [#360](https://github.com/TsukiAndroid/Tsuki/actions/runs/34027303521))

_2026-09-06 10:24 UTC_

- Add files via upload (1cd2b49)
- Add files via upload (f62b8b2)
- chore: update total downloads badge [skip ci] (3b94528)
- chore: archive alpha-latest downloads (+4) [skip ci] (4a3730e)
- Add files via upload (2d96105)
- Add files via upload (a9ae657)
- Add files via upload (d90097b)
- Add files via upload (d2372cb)
- chore: update total downloads badge [skip ci] (c5f31c4)


## Alpha 1.836 (Build [#354](https://github.com/TsukiAndroid/Tsuki/actions/runs/34025035749))

_2026-09-06 09:34 UTC_

- Add files via upload (d2372cb)
- chore: update total downloads badge [skip ci] (c5f31c4)
- chore: archive alpha-latest downloads (+10) [skip ci] (3e4f59d)
- Add files via upload (8406dfe)
- chore(deps): bump kotatsu-parsers-redo 2b25a6c861 → 38cfb00b0a [auto] (01bf291)


## Alpha 1.832 (Build [#353](https://github.com/TsukiAndroid/Tsuki/actions/runs/34023494486))

_2026-09-06 09:02 UTC_

- Add files via upload (8406dfe)
- chore(deps): bump kotatsu-parsers-redo 2b25a6c861 → 38cfb00b0a [auto] (01bf291)


## Alpha 1.829 (Build [#352](https://github.com/Space4414/Tsuki/actions/runs/33997901759))

_2026-09-05 23:10 UTC_

- chore: update total downloads badge [skip ci] (dc82a1a)


## Alpha 1.825 (Build [#350](https://github.com/Space4414/Tsuki/actions/runs/33997106722))

_2026-09-05 22:52 UTC_

- Add files via upload (f4d376e)
- Add downloads badge to README (5aefd79)


## Alpha 1.823 (Build [#349](https://github.com/Space4414/Tsuki/actions/runs/33970919655))

_2026-09-05 14:09 UTC_

- Add downloads badge to README (5aefd79)
- chore(deps): bump kotatsu-parsers-redo 434030d481 → 2b25a6c861 [auto] (ea0719b)


## Stable 1.5.3 (Build [#12](https://github.com/Space4414/Tsuki/actions/runs/33957384688))

_2026-09-05 09:13 UTC_

- chore(deps): bump kotatsu-parsers-redo 434030d481 → 2b25a6c861 [auto] (ea0719b)
- Add files via upload (393503a)
- Delete index.html (caca044)
- Register organization Pages host for app links (15961a2)
- Support organization host for manga deep links (cd9120c)
- Fix generated manga share links for organization Pages (2d88847)


## Alpha 1.820 (Build [#348](https://github.com/Space4414/Tsuki/actions/runs/33954993669))

_2026-09-05 08:20 UTC_

- chore(deps): bump kotatsu-parsers-redo 434030d481 → 2b25a6c861 [auto] (ea0719b)


## Alpha 1.817 (Build [#346](https://github.com/Space4414/Tsuki/actions/runs/33236030672))

_2026-08-29 05:23 UTC_

- Delete index.html (caca044)


## Stable 1.5.2 (Build [#11](https://github.com/Space4414/Tsuki/actions/runs/33172371799))

_2026-08-28 12:45 UTC_

- Register organization Pages host for app links (15961a2)
- Support organization host for manga deep links (cd9120c)
- Fix generated manga share links for organization Pages (2d88847)
- Update user manual URL in constants.xml (60af518)
- fix: update release lookup repository (c8d3894)
- fix: point release checks to TsukiAndroid repository (eb87ca4)
- fix: update Tsuki About links (5bf7d41)
- chore(deps): bump kotatsu-parsers-redo 95454b1d61 → 434030d481 [auto] (863b03d)
- chore(deps): bump kotatsu-parsers-redo 204c9ee032 → 95454b1d61 [auto] (c81053a)


## Alpha 1.812 (Build [#343](https://github.com/Space4414/Tsuki/actions/runs/33170427983))

_2026-08-28 12:17 UTC_

- Fix generated manga share links for organization Pages (2d88847)
- Update user manual URL in constants.xml (60af518)


## Stable 1.5.1 (Build [#10](https://github.com/Space4414/Tsuki/actions/runs/33153698183))

_2026-08-28 08:02 UTC_

- Update user manual URL in constants.xml (60af518)
- fix: update release lookup repository (c8d3894)
- fix: point release checks to TsukiAndroid repository (eb87ca4)
- fix: update Tsuki About links (5bf7d41)
- chore(deps): bump kotatsu-parsers-redo 95454b1d61 → 434030d481 [auto] (863b03d)
- chore(deps): bump kotatsu-parsers-redo 204c9ee032 → 95454b1d61 [auto] (c81053a)
- chore(deps): bump kotatsu-parsers-redo bdd275e7b1 → 204c9ee032 [auto] (f13f153)
- chore(deps): bump kotatsu-parsers-redo dbd62fbd7c → bdd275e7b1 [auto] (a420064)
- Fix plugin sources: names, icons, navigation, explore tab section (18c5f0c)
- fix(plugins): support tsuki/UMA factory format in PluginLoader (cd97d47)


## Alpha 1.809 (Build [#342](https://github.com/Space4414/Tsuki/actions/runs/33150951857))

_2026-08-28 07:18 UTC_

- Update user manual URL in constants.xml (60af518)


## Alpha 1.805 (Build [#339](https://github.com/Space4414/Tsuki/actions/runs/33149425059))

_2026-08-28 06:53 UTC_

- fix: update Tsuki About links (5bf7d41)
- chore(deps): bump kotatsu-parsers-redo 95454b1d61 → 434030d481 [auto] (863b03d)
- chore(deps): bump kotatsu-parsers-redo 204c9ee032 → 95454b1d61 [auto] (c81053a)


## Alpha 1.803 (Build [#338](https://github.com/Space4414/Tsuki/actions/runs/32996707873))

_2026-08-26 17:54 UTC_

- chore(deps): bump kotatsu-parsers-redo 95454b1d61 → 434030d481 [auto] (863b03d)
- chore(deps): bump kotatsu-parsers-redo 204c9ee032 → 95454b1d61 [auto] (c81053a)
- chore(deps): bump kotatsu-parsers-redo bdd275e7b1 → 204c9ee032 [auto] (f13f153)
- chore(deps): bump kotatsu-parsers-redo dbd62fbd7c → bdd275e7b1 [auto] (a420064)


## Stable 1.5.0 (Build [#9](https://github.com/Space4414/Tsuki/actions/runs/30909351806))

_2026-08-04 12:30 UTC_

- chore(deps): bump kotatsu-parsers-redo bdd275e7b1 → 204c9ee032 [auto] (f13f153)
- chore(deps): bump kotatsu-parsers-redo dbd62fbd7c → bdd275e7b1 [auto] (a420064)
- Fix plugin sources: names, icons, navigation, explore tab section (18c5f0c)
- fix(plugins): support tsuki/UMA factory format in PluginLoader (cd97d47)
- fix: update Keiyoushi extension index to new v2 schema + fix dropdown menu (387c44d)
- chore(l10n): update Bengali translation (62e043c)
- remove: delete TapOrScrollOverlay and tap-zone chapter navigation (8a63873)
- chore(l10n): update Bengali translation (522852f)
- chore(l10n): update Chinese (Simplified Han script) translation (6d854bc)
- chore(l10n): update Bengali translation (270c9c9)
- fix: add @JvmOverloads constructors to TapOrScrollOverlay (74c8a3c)
- Fix: replace NULLS LAST with CASE WHEN for SQLite < 3.30 compatibility (e4aa75f)
- docs: document opt_reader.xml shared-menu rule in AGENTS.md (5b1ecc7)
- Fix: restore action_info in opt_reader.xml (referenced by ReaderMenuProvider) (039d6fd)
- Phase 7: Reader Polish — tap zones, CSS injection, fullscreen, brightness, volume scroll, custom CSS (24c8f0e)
- docs: document Phase 6 in AGENTS.md (d6978b7)
- Fix Phase 6: qualify OkHttpClient with @BaseHttpClient (24091b5)
- Phase 6: New chapter notifications (WorkManager) (45739d2)
- docs: document Phase 5 fix in AGENTS.md (c22b44e)
- Fix Phase 5: remove duplicate isLoading that hides BaseViewModel member (ce0d755)
- Phase 5: AniList search, link, and progress sync (d55c031)
- Fix Phase 4 CI: add onApplyWindowInsets to WebViewSourceListFragment (0fd723c)
- Phase 4: Library and Recent Tab integration (WebView source list) (188afda)
- Phase 3: WebView reader + JS progress tracking + resume (cdaa4d9)
- Phase 2: Add WebView Source UI (c8d229c)
- Phase 1: WebView-as-Source data foundation (c9a1852)
- Modify Weblate configuration for translations (795a188)
- Fix formatting issues in README.md (7198fb1)
- Update screenshot links to new repository (0a48051)
- Update GitHub links to new repository (de56c1a)
- docs: record Android plugin CI lessons (cda47cc)
- docs: record successful plugin CI repair (7abc82b)
- fix: qualify plugin notification context (3a35ca2)
- fix: handle plugin screen window insets (b32e1e1)
- fix: complete plugin screen compilation (68137b2)
- fix: remove non-existent ic_content_copy drawable reference (4a219e8)
- fix: remove core-exts compile dependency to resolve duplicate class conflict (feff01f)
- feat: implement JAR Plugin System (Usagi/UMA compatible) (629b9b3)
- fix: open-in-browser always uses Tsuki WebView (never Chrome) (6d9789d)
- Delete .github/workflows/update-parsers.yml (e992e8c)
- Delete .github/workflows/sync-parsers-version.yml (1886278)
- Add auto-update workflow for kotatsu-parsers-redo (605027e)
- fix: MangaFire 403, MangaReader.to UA, RavenScans domain + misdetection (7ff8255)
- Change repository references from Space4414 to TsukiAndroid (4f5a5a3)
- fix: remove non-public setNavigationBarBlurRadius API call (6732592)
- fix: blur compatibility for Android 8-10 (API 26-30) (81b3296)
- Fix: escape apostrophe in cloudflare_bypass_message string (1cf0ee3)
- Strict Cloudflare detection + Chrome Custom Tab bypass (fce2d56)
- Fix Discord RPC not showing for Browser/WebView/Custom sources (9bac022)
- Rebrand issue templates: Futon → Tsuki (0a5141a)
- Fix Cloudflare CAPTCHA loop and Google OAuth blocked in WebView (994f657)
- refactor: remove BrowserActivity, keep only BrowserSourceActivity (74772ae)
- fix: Universal Detection — source not appearing in Explore tab after being added (152abdb)
- fix: DiscordRpc.kt — safe-call nullable String? fields (chapter.title, manga.coverUrl) (fd10bfe)
- fix: BrowserClient.shouldOverrideUrlLoading — use nullable WebView? param to match Java platform type so RequestInterceptorWebViewClient subclass override still compiles (09e2dbb)
- fix: 4-bug batch (Explore source detection, Cloudflare bypass, AI WebView removal, Discord RPC) (d9f3383)
- fix: Android 16 library New Chapters filter + Feeds auto-refresh (f753c42)
- docs: record commit hash and CI success for universal manga-site detection [skip ci] (c727f66)
- Add universal manga-site detection (passive WebView pattern learning) (73de503)
- docs: record commit hash and CI success for WebView/Cloudflare fixes (b60b92f)
- Fix WebView performance and Cloudflare captcha never completing (b404c54)
- feat: opt-in Sentry crash reporting with first-launch consent dialog (de116b8)
- chore(deps): bump kotatsu-parsers-redo to dbd62fbd7c (c1dcbb5)
- Removed useless.md file (40a1e52)
- chore(deps): bump kotatsu-parsers-redo to d35a99c00c (0cbe50f)
- docs: add all screenshots to README (3-per-row grid) (f60c810)
- Add files via upload (baec6b8)
- Delete screenshots/screenshot_4.png (98c670a)
- Delete screenshots/screenshot_3.png (f071588)
- Delete screenshots/screenshot_2.png (66bf262)
- Delete screenshots/screenshot_1.png (1a8fdfb)


## Beta 1.5.5 (Build [#11](https://github.com/Space4414/Tsuki/actions/runs/30908685986))

_2026-08-04 12:21 UTC_

- chore(deps): bump kotatsu-parsers-redo bdd275e7b1 → 204c9ee032 [auto] (f13f153)
- chore(deps): bump kotatsu-parsers-redo dbd62fbd7c → bdd275e7b1 [auto] (a420064)
- Fix plugin sources: names, icons, navigation, explore tab section (18c5f0c)
- fix(plugins): support tsuki/UMA factory format in PluginLoader (cd97d47)
- fix: update Keiyoushi extension index to new v2 schema + fix dropdown menu (387c44d)
- chore(l10n): update Bengali translation (62e043c)


## Alpha 1.798 (Build [#337](https://github.com/Space4414/Tsuki/actions/runs/30904020376))

_2026-08-04 11:15 UTC_

- chore(deps): bump kotatsu-parsers-redo bdd275e7b1 → 204c9ee032 [auto] (f13f153)
- chore(deps): bump kotatsu-parsers-redo dbd62fbd7c → bdd275e7b1 [auto] (a420064)
- Fix plugin sources: names, icons, navigation, explore tab section (18c5f0c)


## Alpha 1.795 (Build [#336](https://github.com/Space4414/Tsuki/actions/runs/30745440964))

_2026-08-02 11:17 UTC_

- Fix plugin sources: names, icons, navigation, explore tab section (18c5f0c)
- fix(plugins): support tsuki/UMA factory format in PluginLoader (cd97d47)


## Alpha 1.793 (Build [#335](https://github.com/Space4414/Tsuki/actions/runs/30723530965))

_2026-08-01 23:32 UTC_

- fix(plugins): support tsuki/UMA factory format in PluginLoader (cd97d47)
- fix: update Keiyoushi extension index to new v2 schema + fix dropdown menu (387c44d)


## Beta 1.5.4 (Build [#10](https://github.com/Space4414/Tsuki/actions/runs/30722207317))

_2026-08-01 22:53 UTC_

- fix: update Keiyoushi extension index to new v2 schema + fix dropdown menu (387c44d)
- chore(l10n): update Bengali translation (62e043c)
- remove: delete TapOrScrollOverlay and tap-zone chapter navigation (8a63873)
- chore(l10n): update Bengali translation (522852f)
- chore(l10n): update Chinese (Simplified Han script) translation (6d854bc)
- chore(l10n): update Bengali translation (270c9c9)


## Alpha 1.790 (Build [#334](https://github.com/Space4414/Tsuki/actions/runs/30721513738))

_2026-08-01 22:33 UTC_

- fix: update Keiyoushi extension index to new v2 schema + fix dropdown menu (387c44d)
- chore(l10n): update Bengali translation (62e043c)


## Alpha 1.788 (Build [#333](https://github.com/Space4414/Tsuki/actions/runs/30686986275))

_2026-08-01 06:03 UTC_

- chore(l10n): update Bengali translation (62e043c)
- remove: delete TapOrScrollOverlay and tap-zone chapter navigation (8a63873)


## Beta 1.5.3 (Build [#8](https://github.com/Space4414/Tsuki/actions/runs/30595715126))

_2026-07-31 01:12 UTC_

- remove: delete TapOrScrollOverlay and tap-zone chapter navigation (8a63873)
- chore(l10n): update Bengali translation (522852f)
- chore(l10n): update Chinese (Simplified Han script) translation (6d854bc)
- chore(l10n): update Bengali translation (270c9c9)
- fix: add @JvmOverloads constructors to TapOrScrollOverlay (74c8a3c)
- Fix: replace NULLS LAST with CASE WHEN for SQLite < 3.30 compatibility (e4aa75f)
- docs: document opt_reader.xml shared-menu rule in AGENTS.md (5b1ecc7)
- Fix: restore action_info in opt_reader.xml (referenced by ReaderMenuProvider) (039d6fd)
- Phase 7: Reader Polish — tap zones, CSS injection, fullscreen, brightness, volume scroll, custom CSS (24c8f0e)
- docs: document Phase 6 in AGENTS.md (d6978b7)
- Fix Phase 6: qualify OkHttpClient with @BaseHttpClient (24091b5)
- Phase 6: New chapter notifications (WorkManager) (45739d2)
- docs: document Phase 5 fix in AGENTS.md (c22b44e)
- Fix Phase 5: remove duplicate isLoading that hides BaseViewModel member (ce0d755)
- Phase 5: AniList search, link, and progress sync (d55c031)
- Fix Phase 4 CI: add onApplyWindowInsets to WebViewSourceListFragment (0fd723c)
- Phase 4: Library and Recent Tab integration (WebView source list) (188afda)
- Phase 3: WebView reader + JS progress tracking + resume (cdaa4d9)
- Phase 2: Add WebView Source UI (c8d229c)
- Phase 1: WebView-as-Source data foundation (c9a1852)
- Modify Weblate configuration for translations (795a188)
- Fix formatting issues in README.md (7198fb1)
- Update screenshot links to new repository (0a48051)
- Update GitHub links to new repository (de56c1a)
- docs: record Android plugin CI lessons (cda47cc)
- docs: record successful plugin CI repair (7abc82b)
- fix: qualify plugin notification context (3a35ca2)
- fix: handle plugin screen window insets (b32e1e1)
- fix: complete plugin screen compilation (68137b2)
- fix: remove non-existent ic_content_copy drawable reference (4a219e8)
- fix: remove core-exts compile dependency to resolve duplicate class conflict (feff01f)
- feat: implement JAR Plugin System (Usagi/UMA compatible) (629b9b3)
- fix: open-in-browser always uses Tsuki WebView (never Chrome) (6d9789d)
- Delete .github/workflows/update-parsers.yml (e992e8c)
- Delete .github/workflows/sync-parsers-version.yml (1886278)
- Add auto-update workflow for kotatsu-parsers-redo (605027e)
- fix: MangaFire 403, MangaReader.to UA, RavenScans domain + misdetection (7ff8255)
- Change repository references from Space4414 to TsukiAndroid (4f5a5a3)
- fix: remove non-public setNavigationBarBlurRadius API call (6732592)
- fix: blur compatibility for Android 8-10 (API 26-30) (81b3296)
- Fix: escape apostrophe in cloudflare_bypass_message string (1cf0ee3)
- Strict Cloudflare detection + Chrome Custom Tab bypass (fce2d56)


## Alpha 1.785 (Build [#332](https://github.com/Space4414/Tsuki/actions/runs/30593809610))

_2026-07-31 00:32 UTC_

- remove: delete TapOrScrollOverlay and tap-zone chapter navigation (8a63873)
- chore(l10n): update Bengali translation (522852f)


## Alpha 1.783 (Build [#331](https://github.com/Space4414/Tsuki/actions/runs/30557450720))

_2026-07-30 15:36 UTC_

- chore(l10n): update Bengali translation (522852f)
- chore(l10n): update Chinese (Simplified Han script) translation (6d854bc)
- chore(l10n): update Bengali translation (270c9c9)


## Alpha 1.781 (Build [#330](https://github.com/Space4414/Tsuki/actions/runs/30555689818))

_2026-07-30 15:14 UTC_

- chore(l10n): update Chinese (Simplified Han script) translation (6d854bc)
- chore(l10n): update Bengali translation (270c9c9)
- fix: add @JvmOverloads constructors to TapOrScrollOverlay (74c8a3c)


## Beta 1.5.2 (Build [#7](https://github.com/Space4414/Tsuki/actions/runs/30522578700))

_2026-07-30 07:20 UTC_

- fix: add @JvmOverloads constructors to TapOrScrollOverlay (74c8a3c)
- Fix: replace NULLS LAST with CASE WHEN for SQLite < 3.30 compatibility (e4aa75f)
- docs: document opt_reader.xml shared-menu rule in AGENTS.md (5b1ecc7)
- Fix: restore action_info in opt_reader.xml (referenced by ReaderMenuProvider) (039d6fd)
- Phase 7: Reader Polish — tap zones, CSS injection, fullscreen, brightness, volume scroll, custom CSS (24c8f0e)
- docs: document Phase 6 in AGENTS.md (d6978b7)
- Fix Phase 6: qualify OkHttpClient with @BaseHttpClient (24091b5)
- Phase 6: New chapter notifications (WorkManager) (45739d2)
- docs: document Phase 5 fix in AGENTS.md (c22b44e)
- Fix Phase 5: remove duplicate isLoading that hides BaseViewModel member (ce0d755)
- Phase 5: AniList search, link, and progress sync (d55c031)
- Fix Phase 4 CI: add onApplyWindowInsets to WebViewSourceListFragment (0fd723c)
- Phase 4: Library and Recent Tab integration (WebView source list) (188afda)
- Phase 3: WebView reader + JS progress tracking + resume (cdaa4d9)
- Phase 2: Add WebView Source UI (c8d229c)
- Phase 1: WebView-as-Source data foundation (c9a1852)
- Modify Weblate configuration for translations (795a188)
- Fix formatting issues in README.md (7198fb1)
- Update screenshot links to new repository (0a48051)
- Update GitHub links to new repository (de56c1a)
- docs: record Android plugin CI lessons (cda47cc)
- docs: record successful plugin CI repair (7abc82b)
- fix: qualify plugin notification context (3a35ca2)
- fix: handle plugin screen window insets (b32e1e1)
- fix: complete plugin screen compilation (68137b2)
- fix: remove non-existent ic_content_copy drawable reference (4a219e8)
- fix: remove core-exts compile dependency to resolve duplicate class conflict (feff01f)
- feat: implement JAR Plugin System (Usagi/UMA compatible) (629b9b3)
- fix: open-in-browser always uses Tsuki WebView (never Chrome) (6d9789d)
- Delete .github/workflows/update-parsers.yml (e992e8c)
- Delete .github/workflows/sync-parsers-version.yml (1886278)
- Add auto-update workflow for kotatsu-parsers-redo (605027e)
- fix: MangaFire 403, MangaReader.to UA, RavenScans domain + misdetection (7ff8255)
- Change repository references from Space4414 to TsukiAndroid (4f5a5a3)
- fix: remove non-public setNavigationBarBlurRadius API call (6732592)
- fix: blur compatibility for Android 8-10 (API 26-30) (81b3296)
- Fix: escape apostrophe in cloudflare_bypass_message string (1cf0ee3)
- Strict Cloudflare detection + Chrome Custom Tab bypass (fce2d56)
- Fix Discord RPC not showing for Browser/WebView/Custom sources (9bac022)
- Rebrand issue templates: Futon → Tsuki (0a5141a)
- Fix Cloudflare CAPTCHA loop and Google OAuth blocked in WebView (994f657)
- refactor: remove BrowserActivity, keep only BrowserSourceActivity (74772ae)
- fix: Universal Detection — source not appearing in Explore tab after being added (152abdb)
- fix: DiscordRpc.kt — safe-call nullable String? fields (chapter.title, manga.coverUrl) (fd10bfe)
- fix: BrowserClient.shouldOverrideUrlLoading — use nullable WebView? param to match Java platform type so RequestInterceptorWebViewClient subclass override still compiles (09e2dbb)
- fix: 4-bug batch (Explore source detection, Cloudflare bypass, AI WebView removal, Discord RPC) (d9f3383)
- fix: Android 16 library New Chapters filter + Feeds auto-refresh (f753c42)


## Alpha 1.777 (Build [#329](https://github.com/Space4414/Tsuki/actions/runs/30516627201))

_2026-07-30 05:26 UTC_

- fix: add @JvmOverloads constructors to TapOrScrollOverlay (74c8a3c)
- Fix: replace NULLS LAST with CASE WHEN for SQLite < 3.30 compatibility (e4aa75f)


## Alpha 1.775 (Build [#328](https://github.com/Space4414/Tsuki/actions/runs/30514757189))

_2026-07-30 04:46 UTC_

- Fix: replace NULLS LAST with CASE WHEN for SQLite < 3.30 compatibility (e4aa75f)
- docs: document opt_reader.xml shared-menu rule in AGENTS.md (5b1ecc7)


## Alpha 1.773 (Build [#327](https://github.com/Space4414/Tsuki/actions/runs/30513856646))

_2026-07-30 04:26 UTC_

- docs: document opt_reader.xml shared-menu rule in AGENTS.md (5b1ecc7)
- Fix: restore action_info in opt_reader.xml (referenced by ReaderMenuProvider) (039d6fd)
- Phase 7: Reader Polish — tap zones, CSS injection, fullscreen, brightness, volume scroll, custom CSS (24c8f0e)


## Alpha 1.771 (Build [#326](https://github.com/Space4414/Tsuki/actions/runs/30513407989))

_2026-07-30 04:16 UTC_

- Fix: restore action_info in opt_reader.xml (referenced by ReaderMenuProvider) (039d6fd)
- Phase 7: Reader Polish — tap zones, CSS injection, fullscreen, brightness, volume scroll, custom CSS (24c8f0e)
- docs: document Phase 6 in AGENTS.md (d6978b7)


## Alpha 1.768 (Build [#324](https://github.com/Space4414/Tsuki/actions/runs/30512115902))

_2026-07-30 03:47 UTC_

- docs: document Phase 6 in AGENTS.md (d6978b7)
- Fix Phase 6: qualify OkHttpClient with @BaseHttpClient (24091b5)


## Alpha 1.766 (Build [#323](https://github.com/Space4414/Tsuki/actions/runs/30511647036))

_2026-07-30 03:37 UTC_

- Fix Phase 6: qualify OkHttpClient with @BaseHttpClient (24091b5)
- Phase 6: New chapter notifications (WorkManager) (45739d2)
- docs: document Phase 5 fix in AGENTS.md (c22b44e)


## Alpha 1.763 (Build [#321](https://github.com/Space4414/Tsuki/actions/runs/30511100241))

_2026-07-30 03:24 UTC_

- docs: document Phase 5 fix in AGENTS.md (c22b44e)
- Fix Phase 5: remove duplicate isLoading that hides BaseViewModel member (ce0d755)
- Phase 5: AniList search, link, and progress sync (d55c031)


## Alpha 1.761 (Build [#320](https://github.com/Space4414/Tsuki/actions/runs/30510654751))

_2026-07-30 03:15 UTC_

- Fix Phase 5: remove duplicate isLoading that hides BaseViewModel member (ce0d755)
- Phase 5: AniList search, link, and progress sync (d55c031)
- Fix Phase 4 CI: add onApplyWindowInsets to WebViewSourceListFragment (0fd723c)
- Phase 4: Library and Recent Tab integration (WebView source list) (188afda)


## Alpha 1.758 (Build [#318](https://github.com/Space4414/Tsuki/actions/runs/30509152971))

_2026-07-30 02:42 UTC_

- Fix Phase 4 CI: add onApplyWindowInsets to WebViewSourceListFragment (0fd723c)
- Phase 4: Library and Recent Tab integration (WebView source list) (188afda)
- Phase 3: WebView reader + JS progress tracking + resume (cdaa4d9)


## Alpha 1.755 (Build [#316](https://github.com/Space4414/Tsuki/actions/runs/30507839727))

_2026-07-30 02:13 UTC_

- Phase 3: WebView reader + JS progress tracking + resume (cdaa4d9)
- Phase 2: Add WebView Source UI (c8d229c)


## Alpha 1.753 (Build [#315](https://github.com/Space4414/Tsuki/actions/runs/30506578069))

_2026-07-30 01:46 UTC_

- Phase 2: Add WebView Source UI (c8d229c)
- Phase 1: WebView-as-Source data foundation (c9a1852)


## Alpha 1.751 (Build [#314](https://github.com/Space4414/Tsuki/actions/runs/30505787368))

_2026-07-30 01:29 UTC_

- Phase 1: WebView-as-Source data foundation (c9a1852)


## Alpha 1.748 (Build [#312](https://github.com/Space4414/Tsuki/actions/runs/30433841295))

_2026-07-29 08:01 UTC_

- Fix formatting issues in README.md (7198fb1)
- Update screenshot links to new repository (0a48051)


## Alpha 1.746 (Build [#311](https://github.com/Space4414/Tsuki/actions/runs/30318492318))

_2026-07-28 00:50 UTC_

- Update screenshot links to new repository (0a48051)
- Update GitHub links to new repository (de56c1a)


## Alpha 1.744 (Build [#310](https://github.com/Space4414/Tsuki/actions/runs/30287828925))

_2026-07-27 17:07 UTC_

- Update GitHub links to new repository (de56c1a)


## Alpha 1.741 (Build [#308](https://github.com/Space4414/Tsuki/actions/runs/30260982045))

_2026-07-27 11:11 UTC_

- docs: record successful plugin CI repair (7abc82b)
- fix: qualify plugin notification context (3a35ca2)
- fix: handle plugin screen window insets (b32e1e1)
- fix: complete plugin screen compilation (68137b2)
- fix: remove non-existent ic_content_copy drawable reference (4a219e8)
- fix: remove core-exts compile dependency to resolve duplicate class conflict (feff01f)
- feat: implement JAR Plugin System (Usagi/UMA compatible) (629b9b3)


## Alpha 1.738 (Build [#307](https://github.com/Space4414/Tsuki/actions/runs/30260273395))

_2026-07-27 11:01 UTC_

- fix: qualify plugin notification context (3a35ca2)
- fix: handle plugin screen window insets (b32e1e1)
- fix: complete plugin screen compilation (68137b2)
- fix: remove non-existent ic_content_copy drawable reference (4a219e8)
- fix: remove core-exts compile dependency to resolve duplicate class conflict (feff01f)
- feat: implement JAR Plugin System (Usagi/UMA compatible) (629b9b3)
- fix: open-in-browser always uses Tsuki WebView (never Chrome) (6d9789d)


## Alpha 1.731 (Build [#301](https://github.com/Space4414/Tsuki/actions/runs/30204923046))

_2026-07-26 13:52 UTC_

- fix: open-in-browser always uses Tsuki WebView (never Chrome) (6d9789d)


## Alpha 1.728 (Build [#299](https://github.com/Space4414/Tsuki/actions/runs/30192581562))

_2026-07-26 07:19 UTC_

- Delete .github/workflows/sync-parsers-version.yml (1886278)
- Add auto-update workflow for kotatsu-parsers-redo (605027e)


## Alpha 1.726 (Build [#298](https://github.com/Space4414/Tsuki/actions/runs/30192328865))

_2026-07-26 07:10 UTC_

- Add auto-update workflow for kotatsu-parsers-redo (605027e)
- fix: MangaFire 403, MangaReader.to UA, RavenScans domain + misdetection (7ff8255)


## Alpha 1.724 (Build [#297](https://github.com/Space4414/Tsuki/actions/runs/30057847240))

_2026-07-24 01:02 UTC_

- fix: MangaFire 403, MangaReader.to UA, RavenScans domain + misdetection (7ff8255)
- Change repository references from Space4414 to TsukiAndroid (4f5a5a3)


## Alpha 1.722 (Build [#296](https://github.com/Space4414/Tsuki/actions/runs/29956097764))

_2026-07-22 20:40 UTC_

- Change repository references from Space4414 to TsukiAndroid (4f5a5a3)
- fix: remove non-public setNavigationBarBlurRadius API call (6732592)
- fix: blur compatibility for Android 8-10 (API 26-30) (81b3296)


## Alpha 1.720 (Build [#295](https://github.com/Space4414/Tsuki/actions/runs/29808145760))

_2026-07-21 06:47 UTC_

- fix: remove non-public setNavigationBarBlurRadius API call (6732592)
- fix: blur compatibility for Android 8-10 (API 26-30) (81b3296)
- Fix: escape apostrophe in cloudflare_bypass_message string (1cf0ee3)
- Strict Cloudflare detection + Chrome Custom Tab bypass (fce2d56)


## Alpha 1.717 (Build [#293](https://github.com/Space4414/Tsuki/actions/runs/29684182407))

_2026-07-19 10:55 UTC_

- Fix: escape apostrophe in cloudflare_bypass_message string (1cf0ee3)
- Strict Cloudflare detection + Chrome Custom Tab bypass (fce2d56)
- Fix Discord RPC not showing for Browser/WebView/Custom sources (9bac022)


## Beta 1.5.1 (Build [#6](https://github.com/Space4414/Tsuki/actions/runs/29652121674))

_2026-07-18 16:31 UTC_

- Fix Discord RPC not showing for Browser/WebView/Custom sources (9bac022)
- Rebrand issue templates: Futon → Tsuki (0a5141a)
- Fix Cloudflare CAPTCHA loop and Google OAuth blocked in WebView (994f657)
- refactor: remove BrowserActivity, keep only BrowserSourceActivity (74772ae)
- fix: Universal Detection — source not appearing in Explore tab after being added (152abdb)
- fix: DiscordRpc.kt — safe-call nullable String? fields (chapter.title, manga.coverUrl) (fd10bfe)
- fix: BrowserClient.shouldOverrideUrlLoading — use nullable WebView? param to match Java platform type so RequestInterceptorWebViewClient subclass override still compiles (09e2dbb)
- fix: 4-bug batch (Explore source detection, Cloudflare bypass, AI WebView removal, Discord RPC) (d9f3383)
- fix: Android 16 library New Chapters filter + Feeds auto-refresh (f753c42)
- docs: record commit hash and CI success for universal manga-site detection [skip ci] (c727f66)
- Add universal manga-site detection (passive WebView pattern learning) (73de503)
- docs: record commit hash and CI success for WebView/Cloudflare fixes (b60b92f)
- Fix WebView performance and Cloudflare captcha never completing (b404c54)
- feat: opt-in Sentry crash reporting with first-launch consent dialog (de116b8)
- chore(deps): bump kotatsu-parsers-redo to dbd62fbd7c (c1dcbb5)
- Removed useless.md file (40a1e52)
- chore(deps): bump kotatsu-parsers-redo to d35a99c00c (0cbe50f)
- docs: add all screenshots to README (3-per-row grid) (f60c810)
- Add files via upload (baec6b8)
- Delete screenshots/screenshot_4.png (98c670a)
- Delete screenshots/screenshot_3.png (f071588)
- Delete screenshots/screenshot_2.png (66bf262)
- Delete screenshots/screenshot_1.png (1a8fdfb)
- chore(deps): bump kotatsu-parsers-redo to f287c414a6 (882d007)
- docs: add screenshots to README (380e0a6)
- fix: prevent RuntimeException in BrowserSourceActivity.shouldInterceptRequest (16d9125)
- chore(deps): bump kotatsu-parsers-redo to c11c524f1a (fdd0df5)
- chore(deps): bump kotatsu-parsers-redo to 0aa0c13f5b (4680fbe)
- chore(deps): bump kotatsu-parsers-redo to 01e9a75a0c (d8b1b7e)
- fix: use ImageViewTarget for Coil 3 ImageRequest in AddBrowserSourceSheet (96f1f28)
- fix: add missing Coil 3 extension imports for placeholder/error/transformations (5e50bb7)
- fix: resolve three pre-existing build errors introduced by dependency bump (6f95155)
- chore(deps): bump kotatsu-parsers-redo 454a8cb35d → c2dc896890 [auto] (1981825)
- fix: escape apostrophes in browser_source strings to fix AAPT2 build error (98b001e)
- fix: replace invalid \u escape sequences in strings.xml with UTF-8 chars (5c3d7b2)
- feat: Visual Point-and-Click Rule Builder (79344c1)
- feat: Wire "Open in Tsuki Reader" FAB to native ReaderActivity (4146b8f)
- feat: Add BROWSER_SOURCE custom source type (eec9e6e)
- chore(deps): bump kotatsu-parsers-redo to 454a8cb35d (e91d352)
- chore(deps): bump kotatsu-parsers-redo to 4c59835026 (d1f8934)
- chore(deps): bump kotatsu-parsers-redo to f3f7c6d3c6 (5a8d3d4)
- chore(deps): bump kotatsu-parsers-redo to d39a3eb61b (f19f6a7)
- chore(deps): bump kotatsu-parsers-redo to 280f1d027e (5cb9d75)
- chore(deps): bump kotatsu-parsers-redo to 9d0524777b (1621737)
- chore(deps): bump kotatsu-parsers-redo to 50173c2545 (32c0fac)
- fix(usb): Part 4 -- TsukiDebug logging + eager init + synchronous writes (17cd2e3)
- fix(usb): Part 3 fix2 -- correct Kotlin string interpolation in USB-Template log (4b9265c)
- fix(usb): Part 3 -- fix persistence bug causing "Nothing Found" after restart (af0edcf)
- feat(usb): Part 2 — Gemini prompt, real-time progress, 4-layer fallback (a4ba7bf)
- fix(usb): correct JsRenderFetcher + SmartPageFetcher string literals (1159e6f)
- fix(usb): fix JsRenderFetcher + SmartPageFetcher compile errors (29e80e2)
- feat(usb): HtmlCleaner + SmartPageFetcher + JsRenderFetcher (0d76071)
- docs: update AGENTS.md with Session 3 — proven-parser routing (2b6cbd7)
- feat(universal-source): route to proven CMS parser instead of generic template (9eb9006)
- docs: update AGENTS.md with Session 2 — site-logo cover & reader fixes (a4b74bf)
- fix(reader): fix site-logo showing as cover/pages for custom Madara sources (8ca6fd3)
- docs: add Kotlin dollar-sign escape lesson to AGENTS.md [skip ci] (678a150)
- fix(universal-source): fix Kotlin dollar-sign escape in maDaraTemplate JS (3c65420)
- fix(universal-source): fix Nothing Found bug + multi-selector support + Madara path detection (3be6e82)
- fix(template-parser): fix type mismatch String? vs String in extractDetailTitle/Cover params (520b565)
- fix(universal-source): include coverSelector in mangaDetail JSON so detail page cover resolves correctly (4868c29)
- fix(template-parser): resolve relative image URLs, fix title extraction (skip "Read" buttons), og:title/og:image fallbacks, WordPress AJAX chapter fallback, auto-detect genres (539d6bf)
- feat(universal-parser): complete rewrite of SiteAutoDetector — structural DOM analysis, WordPress archive discovery from nav menu, search form detection, Tailwind-aware semantic selector builder, multi-CMS pattern library (49cedb9)
- fix(universal-parser): replace invalid progressBarStyleHorizontal attr with android widget style (05c6a39)
- fix(universal-parser): remove duplicate section_chapter_reader string causing merge resource failure (9180ffe)
- feat(universal-parser): add confidence hint string resources (e9366e8)
- feat(universal-parser): show per-field confidence indicators after auto-detection (be9096d)
- feat(universal-parser): add Confidence enum and per-field confidence scoring to SiteAutoDetector (fff1fca)
- feat(universal-parser): add strings for auto-detect button and status (9fd4e30)
- feat(universal-parser): add auto-detect wand icon drawable (3d7e88f)
- feat(universal-parser): add auto-detect button, progress bar, and status card to Universal Source layout (f5729e3)
- feat(universal-parser): wire auto-detect UI in UniversalSourceActivity (203789d)
- feat(universal-parser): add auto-detect coroutine to UniversalSourceViewModel (03583e1)
- feat(universal-parser): add SiteAutoDetector — auto-detects CSS selectors from a pasted URL (ebe9379)
- feat(universal-parser): wire Universal Source button click in AddCustomSourceSheet (ebf03f7)
- feat(universal-parser): wire Universal Source button in AddCustomSourceSheet (231c3db)
- feat(universal-parser): add 'Universal Source (Beta)' button in Add Source sheet (e26c3f1)
- feat(universal-parser): register UniversalSourceActivity in manifest (aeb734e)
- feat(universal-parser): add all string resources for Universal Source wizard (8a68509)
- feat(universal-parser): add UniversalSourceViewModel (5288dfa)
- feat(universal-parser): add form layout for Universal Source wizard (1f603da)
- feat(universal-parser): add UniversalSourceActivity — form-based parser creator (5e54bc5)
- feat: add BuiltinExtensionSeeder — re-seeds bundled JS extensions on every APK version update (276ddae)
- feat: expand JS extension guide with full 4-function contract, QuickJS tips, and tutorial text (2a8b80e)
- feat: call BuiltinExtensionSeeder.seedIfNeeded() on app startup to fix stale cached extension code (e97232b)
- fix: remove manual Accept-Encoding header so OkHttp auto-decompresses gzip responses (518a458)
- fix: remove manual Accept-Encoding — OkHttp only auto-decompresses when it sets the header itself (107318e)
- fix: rewrite manhwaread.js with pure ASCII comments + safe QuickJS regex patterns (2259a07)
- fix(compile): handle nullable coverUrl String? in resolveImageUrl call (1775dce)
- fix: correct multiline string syntax in buildGeminiPrompt appendLine calls (9ab0d7f)
- fix: rewrite manhwaread.js with multi-strategy parsing — strategy A (chapterData), B (preloaded), C (img tags) (2c6b38f)
- perf: enable GZipInterceptor for all HTTP requests to reduce data transfer latency (0e0b1ab)
- fix: map manhwaread.com/net to WEBVIEW — site WAF blocks OkHttp-based MADARA requests (875edce)
- perf: reduce WebView content polling interval from 1000ms to 300ms (dade2e5)
- fix: add full browser headers to ComixToHtmlParser to prevent WAF blocking (38c5a9b)
- feat: dramatically improve Gemini prompt with CMS identification + precise selector extraction (039316b)
- fix(browser): addCurrentSiteToLibrary now runs CMS auto-detection (dacc0a2)
- fix(browser): resolve overload ambiguity in IntelligentBrowserClient.shouldInterceptRequest (e10ff74)
- fix(resources): replace ?attr/progressBarStyleSmall with ?android:attr/progressBarStyleSmall (3776581)
- feat(browser): Intelligent WebView — AI parser learning, ad-blocker, privacy, QoL & settings (4d2e8ce)


## Alpha 1.713 (Build [#291](https://github.com/Space4414/Tsuki/actions/runs/29641705370))

_2026-07-18 10:57 UTC_

- Fix Discord RPC not showing for Browser/WebView/Custom sources (9bac022)
- Rebrand issue templates: Futon → Tsuki (0a5141a)


## Alpha 1.711 (Build [#290](https://github.com/Space4414/Tsuki/actions/runs/29641204286))

_2026-07-18 10:39 UTC_

- Rebrand issue templates: Futon → Tsuki (0a5141a)
- Fix Cloudflare CAPTCHA loop and Google OAuth blocked in WebView (994f657)


## Alpha 1.709 (Build [#289](https://github.com/Space4414/Tsuki/actions/runs/29640901292))

_2026-07-18 10:28 UTC_

- Fix Cloudflare CAPTCHA loop and Google OAuth blocked in WebView (994f657)
- refactor: remove BrowserActivity, keep only BrowserSourceActivity (74772ae)


## Alpha 1.707 (Build [#288](https://github.com/Space4414/Tsuki/actions/runs/29630387050))

_2026-07-18 04:20 UTC_

- refactor: remove BrowserActivity, keep only BrowserSourceActivity (74772ae)
- fix: Universal Detection — source not appearing in Explore tab after being added (152abdb)


## Alpha 1.705 (Build [#287](https://github.com/Space4414/Tsuki/actions/runs/29627846151))

_2026-07-18 02:53 UTC_

- fix: Universal Detection — source not appearing in Explore tab after being added (152abdb)
- fix: DiscordRpc.kt — safe-call nullable String? fields (chapter.title, manga.coverUrl) (fd10bfe)
- fix: BrowserClient.shouldOverrideUrlLoading — use nullable WebView? param to match Java platform type so RequestInterceptorWebViewClient subclass override still compiles (09e2dbb)
- fix: 4-bug batch (Explore source detection, Cloudflare bypass, AI WebView removal, Discord RPC) (d9f3383)


## Alpha 1.703 (Build [#286](https://github.com/Space4414/Tsuki/actions/runs/29545067804))

_2026-07-17 00:32 UTC_

- fix: DiscordRpc.kt — safe-call nullable String? fields (chapter.title, manga.coverUrl) (fd10bfe)
- fix: BrowserClient.shouldOverrideUrlLoading — use nullable WebView? param to match Java platform type so RequestInterceptorWebViewClient subclass override still compiles (09e2dbb)
- fix: 4-bug batch (Explore source detection, Cloudflare bypass, AI WebView removal, Discord RPC) (d9f3383)
- fix: Android 16 library New Chapters filter + Feeds auto-refresh (f753c42)
- docs: record commit hash and CI success for universal manga-site detection [skip ci] (c727f66)


## Alpha 1.699 (Build [#283](https://github.com/Space4414/Tsuki/actions/runs/29542622603))

_2026-07-16 23:38 UTC_

- fix: Android 16 library New Chapters filter + Feeds auto-refresh (f753c42)
- docs: record commit hash and CI success for universal manga-site detection [skip ci] (c727f66)
- Add universal manga-site detection (passive WebView pattern learning) (73de503)


## Beta 1.5.0 (Build [#5](https://github.com/Space4414/Tsuki/actions/runs/29298148287))

_2026-07-14 01:16 UTC_

- docs: record commit hash and CI success for universal manga-site detection [skip ci] (c727f66)
- Add universal manga-site detection (passive WebView pattern learning) (73de503)
- docs: record commit hash and CI success for WebView/Cloudflare fixes (b60b92f)
- Fix WebView performance and Cloudflare captcha never completing (b404c54)
- feat: opt-in Sentry crash reporting with first-launch consent dialog (de116b8)
- chore(deps): bump kotatsu-parsers-redo to dbd62fbd7c (c1dcbb5)
- Removed useless.md file (40a1e52)
- chore(deps): bump kotatsu-parsers-redo to d35a99c00c (0cbe50f)
- docs: add all screenshots to README (3-per-row grid) (f60c810)
- Add files via upload (baec6b8)
- Delete screenshots/screenshot_4.png (98c670a)
- Delete screenshots/screenshot_3.png (f071588)
- Delete screenshots/screenshot_2.png (66bf262)
- Delete screenshots/screenshot_1.png (1a8fdfb)
- chore(deps): bump kotatsu-parsers-redo to f287c414a6 (882d007)
- docs: add screenshots to README (380e0a6)
- fix: prevent RuntimeException in BrowserSourceActivity.shouldInterceptRequest (16d9125)
- chore(deps): bump kotatsu-parsers-redo to c11c524f1a (fdd0df5)
- chore(deps): bump kotatsu-parsers-redo to 0aa0c13f5b (4680fbe)
- chore(deps): bump kotatsu-parsers-redo to 01e9a75a0c (d8b1b7e)
- fix: use ImageViewTarget for Coil 3 ImageRequest in AddBrowserSourceSheet (96f1f28)
- fix: add missing Coil 3 extension imports for placeholder/error/transformations (5e50bb7)
- fix: resolve three pre-existing build errors introduced by dependency bump (6f95155)
- chore(deps): bump kotatsu-parsers-redo 454a8cb35d → c2dc896890 [auto] (1981825)
- fix: escape apostrophes in browser_source strings to fix AAPT2 build error (98b001e)
- fix: replace invalid \u escape sequences in strings.xml with UTF-8 chars (5c3d7b2)
- feat: Visual Point-and-Click Rule Builder (79344c1)
- feat: Wire "Open in Tsuki Reader" FAB to native ReaderActivity (4146b8f)
- feat: Add BROWSER_SOURCE custom source type (eec9e6e)
- chore(deps): bump kotatsu-parsers-redo to 454a8cb35d (e91d352)
- chore(deps): bump kotatsu-parsers-redo to 4c59835026 (d1f8934)
- chore(deps): bump kotatsu-parsers-redo to f3f7c6d3c6 (5a8d3d4)
- chore(deps): bump kotatsu-parsers-redo to d39a3eb61b (f19f6a7)
- chore(deps): bump kotatsu-parsers-redo to 280f1d027e (5cb9d75)
- chore(deps): bump kotatsu-parsers-redo to 9d0524777b (1621737)
- chore(deps): bump kotatsu-parsers-redo to 50173c2545 (32c0fac)
- fix(usb): Part 4 -- TsukiDebug logging + eager init + synchronous writes (17cd2e3)
- fix(usb): Part 3 fix2 -- correct Kotlin string interpolation in USB-Template log (4b9265c)
- fix(usb): Part 3 -- fix persistence bug causing "Nothing Found" after restart (af0edcf)
- feat(usb): Part 2 — Gemini prompt, real-time progress, 4-layer fallback (a4ba7bf)
- fix(usb): correct JsRenderFetcher + SmartPageFetcher string literals (1159e6f)
- fix(usb): fix JsRenderFetcher + SmartPageFetcher compile errors (29e80e2)
- feat(usb): HtmlCleaner + SmartPageFetcher + JsRenderFetcher (0d76071)
- docs: update AGENTS.md with Session 3 — proven-parser routing (2b6cbd7)
- feat(universal-source): route to proven CMS parser instead of generic template (9eb9006)
- docs: update AGENTS.md with Session 2 — site-logo cover & reader fixes (a4b74bf)
- fix(reader): fix site-logo showing as cover/pages for custom Madara sources (8ca6fd3)
- docs: add Kotlin dollar-sign escape lesson to AGENTS.md [skip ci] (678a150)
- fix(universal-source): fix Kotlin dollar-sign escape in maDaraTemplate JS (3c65420)
- fix(universal-source): fix Nothing Found bug + multi-selector support + Madara path detection (3be6e82)
- fix(template-parser): fix type mismatch String? vs String in extractDetailTitle/Cover params (520b565)
- fix(universal-source): include coverSelector in mangaDetail JSON so detail page cover resolves correctly (4868c29)
- fix(template-parser): resolve relative image URLs, fix title extraction (skip "Read" buttons), og:title/og:image fallbacks, WordPress AJAX chapter fallback, auto-detect genres (539d6bf)
- feat(universal-parser): complete rewrite of SiteAutoDetector — structural DOM analysis, WordPress archive discovery from nav menu, search form detection, Tailwind-aware semantic selector builder, multi-CMS pattern library (49cedb9)
- fix(universal-parser): replace invalid progressBarStyleHorizontal attr with android widget style (05c6a39)
- fix(universal-parser): remove duplicate section_chapter_reader string causing merge resource failure (9180ffe)
- feat(universal-parser): add confidence hint string resources (e9366e8)
- feat(universal-parser): show per-field confidence indicators after auto-detection (be9096d)
- feat(universal-parser): add Confidence enum and per-field confidence scoring to SiteAutoDetector (fff1fca)
- feat(universal-parser): add strings for auto-detect button and status (9fd4e30)
- feat(universal-parser): add auto-detect wand icon drawable (3d7e88f)
- feat(universal-parser): add auto-detect button, progress bar, and status card to Universal Source layout (f5729e3)
- feat(universal-parser): wire auto-detect UI in UniversalSourceActivity (203789d)
- feat(universal-parser): add auto-detect coroutine to UniversalSourceViewModel (03583e1)
- feat(universal-parser): add SiteAutoDetector — auto-detects CSS selectors from a pasted URL (ebe9379)
- feat(universal-parser): wire Universal Source button click in AddCustomSourceSheet (ebf03f7)
- feat(universal-parser): wire Universal Source button in AddCustomSourceSheet (231c3db)
- feat(universal-parser): add 'Universal Source (Beta)' button in Add Source sheet (e26c3f1)
- feat(universal-parser): register UniversalSourceActivity in manifest (aeb734e)
- feat(universal-parser): add all string resources for Universal Source wizard (8a68509)
- feat(universal-parser): add UniversalSourceViewModel (5288dfa)
- feat(universal-parser): add form layout for Universal Source wizard (1f603da)
- feat(universal-parser): add UniversalSourceActivity — form-based parser creator (5e54bc5)
- feat: add BuiltinExtensionSeeder — re-seeds bundled JS extensions on every APK version update (276ddae)
- feat: expand JS extension guide with full 4-function contract, QuickJS tips, and tutorial text (2a8b80e)
- feat: call BuiltinExtensionSeeder.seedIfNeeded() on app startup to fix stale cached extension code (e97232b)
- fix: remove manual Accept-Encoding header so OkHttp auto-decompresses gzip responses (518a458)
- fix: remove manual Accept-Encoding — OkHttp only auto-decompresses when it sets the header itself (107318e)
- fix: rewrite manhwaread.js with pure ASCII comments + safe QuickJS regex patterns (2259a07)
- fix(compile): handle nullable coverUrl String? in resolveImageUrl call (1775dce)
- fix: correct multiline string syntax in buildGeminiPrompt appendLine calls (9ab0d7f)
- fix: rewrite manhwaread.js with multi-strategy parsing — strategy A (chapterData), B (preloaded), C (img tags) (2c6b38f)
- perf: enable GZipInterceptor for all HTTP requests to reduce data transfer latency (0e0b1ab)
- fix: map manhwaread.com/net to WEBVIEW — site WAF blocks OkHttp-based MADARA requests (875edce)
- perf: reduce WebView content polling interval from 1000ms to 300ms (dade2e5)
- fix: add full browser headers to ComixToHtmlParser to prevent WAF blocking (38c5a9b)
- feat: dramatically improve Gemini prompt with CMS identification + precise selector extraction (039316b)
- fix(browser): addCurrentSiteToLibrary now runs CMS auto-detection (dacc0a2)
- fix(browser): resolve overload ambiguity in IntelligentBrowserClient.shouldInterceptRequest (e10ff74)
- fix(resources): replace ?attr/progressBarStyleSmall with ?android:attr/progressBarStyleSmall (3776581)
- feat(browser): Intelligent WebView — AI parser learning, ad-blocker, privacy, QoL & settings (4d2e8ce)
- feat: auto-detect parser button on Create Extension screen (e2277f3)
- fix: make resolveListUrl a suspend fun (QuickJs.evaluate is suspend) (4aeee18)
- feat: JS extension v2 (HTML-first) + manhwaread.com parser (f59482a)
- fix(editor): remove unresolved Material R.attr.colorError reference (8fe2395)
- feat(editor): add Test Console + Guide to extension code editor (8682934)
- fix(extensions): resolve ExtensionMangaSource deserialization + improve .js import (0ef6cc8)
- feat(extensions): add in-app code editor (fb35249)
- feat(extensions): implement Create Extension screen (70b4806)
- fix: qualify OkHttpClient injection in ExtensionRepoService with @BaseHttpClient (8f05352)


## Alpha 1.695 (Build [#282](https://github.com/Space4414/Tsuki/actions/runs/29295688769))

_2026-07-14 00:21 UTC_

- Add universal manga-site detection (passive WebView pattern learning) (73de503)
- docs: record commit hash and CI success for WebView/Cloudflare fixes (b60b92f)


## Alpha 1.693 (Build [#281](https://github.com/Space4414/Tsuki/actions/runs/29294461462))

_2026-07-13 23:55 UTC_

- docs: record commit hash and CI success for WebView/Cloudflare fixes (b60b92f)
- Fix WebView performance and Cloudflare captcha never completing (b404c54)


## Alpha 1.691 (Build [#280](https://github.com/Space4414/Tsuki/actions/runs/29293973528))

_2026-07-13 23:45 UTC_

- Fix WebView performance and Cloudflare captcha never completing (b404c54)
- feat: opt-in Sentry crash reporting with first-launch consent dialog (de116b8)
- chore(deps): bump kotatsu-parsers-redo to dbd62fbd7c (c1dcbb5)


## Alpha 1.689 (Build [#279](https://github.com/Space4414/Tsuki/actions/runs/29290186194))

_2026-07-13 22:32 UTC_

- feat: opt-in Sentry crash reporting with first-launch consent dialog (de116b8)
- chore(deps): bump kotatsu-parsers-redo to dbd62fbd7c (c1dcbb5)
- Removed useless.md file (40a1e52)
- chore(deps): bump kotatsu-parsers-redo to d35a99c00c (0cbe50f)


## Alpha 1.686 (Build [#278](https://github.com/Space4414/Tsuki/actions/runs/29210950728))

_2026-07-12 22:08 UTC_

- Removed useless.md file (40a1e52)
- chore(deps): bump kotatsu-parsers-redo to d35a99c00c (0cbe50f)
- docs: add all screenshots to README (3-per-row grid) (f60c810)


## Alpha 1.683 (Build [#277](https://github.com/Space4414/Tsuki/actions/runs/29173470801))

_2026-07-12 00:17 UTC_

- docs: add all screenshots to README (3-per-row grid) (f60c810)


## Alpha 1.677 (Build [#272](https://github.com/Space4414/Tsuki/actions/runs/29172860650))

_2026-07-11 23:54 UTC_

- Delete screenshots/screenshot_1.png (1a8fdfb)
- chore(deps): bump kotatsu-parsers-redo to f287c414a6 (882d007)
- docs: add screenshots to README (380e0a6)


## Stable 1.4.8 (Build [#7](https://github.com/Space4414/Tsuki/actions/runs/29165893378))

_2026-07-11 19:48 UTC_

- chore(deps): bump kotatsu-parsers-redo to f287c414a6 (882d007)
- docs: add screenshots to README (380e0a6)
- fix: prevent RuntimeException in BrowserSourceActivity.shouldInterceptRequest (16d9125)
- chore(deps): bump kotatsu-parsers-redo to c11c524f1a (fdd0df5)
- chore(deps): bump kotatsu-parsers-redo to 0aa0c13f5b (4680fbe)
- chore(deps): bump kotatsu-parsers-redo to 01e9a75a0c (d8b1b7e)
- fix: use ImageViewTarget for Coil 3 ImageRequest in AddBrowserSourceSheet (96f1f28)
- fix: add missing Coil 3 extension imports for placeholder/error/transformations (5e50bb7)
- fix: resolve three pre-existing build errors introduced by dependency bump (6f95155)
- chore(deps): bump kotatsu-parsers-redo 454a8cb35d → c2dc896890 [auto] (1981825)
- fix: escape apostrophes in browser_source strings to fix AAPT2 build error (98b001e)
- fix: replace invalid \u escape sequences in strings.xml with UTF-8 chars (5c3d7b2)
- feat: Visual Point-and-Click Rule Builder (79344c1)
- feat: Wire "Open in Tsuki Reader" FAB to native ReaderActivity (4146b8f)
- feat: Add BROWSER_SOURCE custom source type (eec9e6e)
- chore(deps): bump kotatsu-parsers-redo to 454a8cb35d (e91d352)
- chore(deps): bump kotatsu-parsers-redo to 4c59835026 (d1f8934)
- chore(deps): bump kotatsu-parsers-redo to f3f7c6d3c6 (5a8d3d4)
- chore(deps): bump kotatsu-parsers-redo to d39a3eb61b (f19f6a7)
- chore(deps): bump kotatsu-parsers-redo to 280f1d027e (5cb9d75)
- chore(deps): bump kotatsu-parsers-redo to 9d0524777b (1621737)
- chore(deps): bump kotatsu-parsers-redo to 50173c2545 (32c0fac)
- fix(usb): Part 4 -- TsukiDebug logging + eager init + synchronous writes (17cd2e3)
- fix(usb): Part 3 fix2 -- correct Kotlin string interpolation in USB-Template log (4b9265c)
- fix(usb): Part 3 -- fix persistence bug causing "Nothing Found" after restart (af0edcf)
- feat(usb): Part 2 — Gemini prompt, real-time progress, 4-layer fallback (a4ba7bf)
- fix(usb): correct JsRenderFetcher + SmartPageFetcher string literals (1159e6f)
- fix(usb): fix JsRenderFetcher + SmartPageFetcher compile errors (29e80e2)
- feat(usb): HtmlCleaner + SmartPageFetcher + JsRenderFetcher (0d76071)
- docs: update AGENTS.md with Session 3 — proven-parser routing (2b6cbd7)
- feat(universal-source): route to proven CMS parser instead of generic template (9eb9006)
- docs: update AGENTS.md with Session 2 — site-logo cover & reader fixes (a4b74bf)
- fix(reader): fix site-logo showing as cover/pages for custom Madara sources (8ca6fd3)
- docs: add Kotlin dollar-sign escape lesson to AGENTS.md [skip ci] (678a150)
- fix(universal-source): fix Kotlin dollar-sign escape in maDaraTemplate JS (3c65420)
- fix(universal-source): fix Nothing Found bug + multi-selector support + Madara path detection (3be6e82)
- fix(template-parser): fix type mismatch String? vs String in extractDetailTitle/Cover params (520b565)
- fix(universal-source): include coverSelector in mangaDetail JSON so detail page cover resolves correctly (4868c29)
- fix(template-parser): resolve relative image URLs, fix title extraction (skip "Read" buttons), og:title/og:image fallbacks, WordPress AJAX chapter fallback, auto-detect genres (539d6bf)
- feat(universal-parser): complete rewrite of SiteAutoDetector — structural DOM analysis, WordPress archive discovery from nav menu, search form detection, Tailwind-aware semantic selector builder, multi-CMS pattern library (49cedb9)
- fix(universal-parser): replace invalid progressBarStyleHorizontal attr with android widget style (05c6a39)
- fix(universal-parser): remove duplicate section_chapter_reader string causing merge resource failure (9180ffe)
- feat(universal-parser): add confidence hint string resources (e9366e8)
- feat(universal-parser): show per-field confidence indicators after auto-detection (be9096d)
- feat(universal-parser): add Confidence enum and per-field confidence scoring to SiteAutoDetector (fff1fca)
- feat(universal-parser): add strings for auto-detect button and status (9fd4e30)
- feat(universal-parser): add auto-detect wand icon drawable (3d7e88f)
- feat(universal-parser): add auto-detect button, progress bar, and status card to Universal Source layout (f5729e3)
- feat(universal-parser): wire auto-detect UI in UniversalSourceActivity (203789d)
- feat(universal-parser): add auto-detect coroutine to UniversalSourceViewModel (03583e1)
- feat(universal-parser): add SiteAutoDetector — auto-detects CSS selectors from a pasted URL (ebe9379)
- feat(universal-parser): wire Universal Source button click in AddCustomSourceSheet (ebf03f7)
- feat(universal-parser): wire Universal Source button in AddCustomSourceSheet (231c3db)
- feat(universal-parser): add 'Universal Source (Beta)' button in Add Source sheet (e26c3f1)
- feat(universal-parser): register UniversalSourceActivity in manifest (aeb734e)
- feat(universal-parser): add all string resources for Universal Source wizard (8a68509)
- feat(universal-parser): add UniversalSourceViewModel (5288dfa)
- feat(universal-parser): add form layout for Universal Source wizard (1f603da)
- feat(universal-parser): add UniversalSourceActivity — form-based parser creator (5e54bc5)
- feat: add BuiltinExtensionSeeder — re-seeds bundled JS extensions on every APK version update (276ddae)
- feat: expand JS extension guide with full 4-function contract, QuickJS tips, and tutorial text (2a8b80e)
- feat: call BuiltinExtensionSeeder.seedIfNeeded() on app startup to fix stale cached extension code (e97232b)
- fix: remove manual Accept-Encoding header so OkHttp auto-decompresses gzip responses (518a458)
- fix: remove manual Accept-Encoding — OkHttp only auto-decompresses when it sets the header itself (107318e)
- fix: rewrite manhwaread.js with pure ASCII comments + safe QuickJS regex patterns (2259a07)
- fix(compile): handle nullable coverUrl String? in resolveImageUrl call (1775dce)
- fix: correct multiline string syntax in buildGeminiPrompt appendLine calls (9ab0d7f)
- fix: rewrite manhwaread.js with multi-strategy parsing — strategy A (chapterData), B (preloaded), C (img tags) (2c6b38f)
- perf: enable GZipInterceptor for all HTTP requests to reduce data transfer latency (0e0b1ab)
- fix: map manhwaread.com/net to WEBVIEW — site WAF blocks OkHttp-based MADARA requests (875edce)
- perf: reduce WebView content polling interval from 1000ms to 300ms (dade2e5)
- fix: add full browser headers to ComixToHtmlParser to prevent WAF blocking (38c5a9b)
- feat: dramatically improve Gemini prompt with CMS identification + precise selector extraction (039316b)
- fix(browser): addCurrentSiteToLibrary now runs CMS auto-detection (dacc0a2)
- fix(browser): resolve overload ambiguity in IntelligentBrowserClient.shouldInterceptRequest (e10ff74)
- fix(resources): replace ?attr/progressBarStyleSmall with ?android:attr/progressBarStyleSmall (3776581)
- feat(browser): Intelligent WebView — AI parser learning, ad-blocker, privacy, QoL & settings (4d2e8ce)
- feat: auto-detect parser button on Create Extension screen (e2277f3)
- fix: make resolveListUrl a suspend fun (QuickJs.evaluate is suspend) (4aeee18)
- feat: JS extension v2 (HTML-first) + manhwaread.com parser (f59482a)
- fix(editor): remove unresolved Material R.attr.colorError reference (8fe2395)
- feat(editor): add Test Console + Guide to extension code editor (8682934)
- fix(extensions): resolve ExtensionMangaSource deserialization + improve .js import (0ef6cc8)
- feat(extensions): add in-app code editor (fb35249)
- feat(extensions): implement Create Extension screen (70b4806)
- fix: qualify OkHttpClient injection in ExtensionRepoService with @BaseHttpClient (8f05352)
- fix: remove deprecated isNsfw param from Manga constructor calls (b4ce000)
- fix: resolve all Kotlin compile errors (1134d17)
- fix: add missing ext_* strings referenced by layouts (3e2dc3e)
- fix: remove d4rt compile dep (loaded via reflection; not on maven central) (554c23f)
- feat: add multi-language extension system (abe25dc)
- docs: update replit.md with project overview and manhwaread fixes (19e9db0)
- fix(madara): parse chapterData JS variable for manhwaread page images (0adc1ad)
- fix(madara): parse chapterData JS for manhwaread page images; add manga-item__link selector (2b84a22)
- feat(crash): register CrashReportActivity in AndroidManifest (21cf1d2)
- feat(crash): add string resources for CrashReportActivity (b7d5071)
- feat(crash): install CrashHandler in BaseApp.onCreate() (90b939c)
- feat(crash): add global CrashHandler (1ff381e)
- feat(crash): add CrashReportActivity with Copy + Close buttons (42462ef)
- feat(crash): add layout for CrashReportActivity (9f4acd7)


## Alpha 1.673 (Build [#271](https://github.com/Space4414/Tsuki/actions/runs/28139933614))

_2026-06-25 01:05 UTC_

- docs: add screenshots to README (380e0a6)
- fix: prevent RuntimeException in BrowserSourceActivity.shouldInterceptRequest (16d9125)
- chore(deps): bump kotatsu-parsers-redo to c11c524f1a (fdd0df5)
- chore(deps): bump kotatsu-parsers-redo to 0aa0c13f5b (4680fbe)
- chore(deps): bump kotatsu-parsers-redo to 01e9a75a0c (d8b1b7e)


## Alpha 1.671 (Build [#270](https://github.com/Space4414/Tsuki/actions/runs/28137681622))

_2026-06-25 00:04 UTC_

- fix: prevent RuntimeException in BrowserSourceActivity.shouldInterceptRequest (16d9125)
- chore(deps): bump kotatsu-parsers-redo to c11c524f1a (fdd0df5)
- chore(deps): bump kotatsu-parsers-redo to 0aa0c13f5b (4680fbe)
- chore(deps): bump kotatsu-parsers-redo to 01e9a75a0c (d8b1b7e)
- fix: use ImageViewTarget for Coil 3 ImageRequest in AddBrowserSourceSheet (96f1f28)
- fix: add missing Coil 3 extension imports for placeholder/error/transformations (5e50bb7)
- fix: resolve three pre-existing build errors introduced by dependency bump (6f95155)
- chore(deps): bump kotatsu-parsers-redo 454a8cb35d → c2dc896890 [auto] (1981825)
- fix: escape apostrophes in browser_source strings to fix AAPT2 build error (98b001e)
- fix: replace invalid \u escape sequences in strings.xml with UTF-8 chars (5c3d7b2)
- feat: Visual Point-and-Click Rule Builder (79344c1)
- feat: Wire "Open in Tsuki Reader" FAB to native ReaderActivity (4146b8f)
- feat: Add BROWSER_SOURCE custom source type (eec9e6e)
- chore(deps): bump kotatsu-parsers-redo to 454a8cb35d (e91d352)
- chore(deps): bump kotatsu-parsers-redo to 4c59835026 (d1f8934)
- chore(deps): bump kotatsu-parsers-redo to f3f7c6d3c6 (5a8d3d4)
- chore(deps): bump kotatsu-parsers-redo to d39a3eb61b (f19f6a7)
- chore(deps): bump kotatsu-parsers-redo to 280f1d027e (5cb9d75)
- chore(deps): bump kotatsu-parsers-redo to 9d0524777b (1621737)
- chore(deps): bump kotatsu-parsers-redo to 50173c2545 (32c0fac)


## Alpha 1.666 (Build [#269](https://github.com/Space4414/Tsuki/actions/runs/28081292660))

_2026-06-24 07:03 UTC_

- fix: use ImageViewTarget for Coil 3 ImageRequest in AddBrowserSourceSheet (96f1f28)
- fix: add missing Coil 3 extension imports for placeholder/error/transformations (5e50bb7)
- fix: resolve three pre-existing build errors introduced by dependency bump (6f95155)
- chore(deps): bump kotatsu-parsers-redo 454a8cb35d → c2dc896890 [auto] (1981825)
- fix: escape apostrophes in browser_source strings to fix AAPT2 build error (98b001e)
- fix: replace invalid \u escape sequences in strings.xml with UTF-8 chars (5c3d7b2)
- feat: Visual Point-and-Click Rule Builder (79344c1)
- feat: Wire "Open in Tsuki Reader" FAB to native ReaderActivity (4146b8f)
- feat: Add BROWSER_SOURCE custom source type (eec9e6e)
- chore(deps): bump kotatsu-parsers-redo to 454a8cb35d (e91d352)
- chore(deps): bump kotatsu-parsers-redo to 4c59835026 (d1f8934)
- chore(deps): bump kotatsu-parsers-redo to f3f7c6d3c6 (5a8d3d4)
- chore(deps): bump kotatsu-parsers-redo to d39a3eb61b (f19f6a7)
- chore(deps): bump kotatsu-parsers-redo to 280f1d027e (5cb9d75)
- chore(deps): bump kotatsu-parsers-redo to 9d0524777b (1621737)
- chore(deps): bump kotatsu-parsers-redo to 50173c2545 (32c0fac)
- fix(usb): Part 4 -- TsukiDebug logging + eager init + synchronous writes (17cd2e3)


## Stable 1.4.7 (Build [#6](https://github.com/Space4414/Tsuki/actions/runs/26379124573))

_2026-05-25 01:51 UTC_

- chore(deps): bump kotatsu-parsers-redo to 9d0524777b (1621737)
- chore(deps): bump kotatsu-parsers-redo to 50173c2545 (32c0fac)
- fix(usb): Part 4 -- TsukiDebug logging + eager init + synchronous writes (17cd2e3)
- fix(usb): Part 3 fix2 -- correct Kotlin string interpolation in USB-Template log (4b9265c)
- fix(usb): Part 3 -- fix persistence bug causing "Nothing Found" after restart (af0edcf)
- feat(usb): Part 2 — Gemini prompt, real-time progress, 4-layer fallback (a4ba7bf)
- fix(usb): correct JsRenderFetcher + SmartPageFetcher string literals (1159e6f)
- fix(usb): fix JsRenderFetcher + SmartPageFetcher compile errors (29e80e2)
- feat(usb): HtmlCleaner + SmartPageFetcher + JsRenderFetcher (0d76071)
- docs: update AGENTS.md with Session 3 — proven-parser routing (2b6cbd7)
- feat(universal-source): route to proven CMS parser instead of generic template (9eb9006)
- docs: update AGENTS.md with Session 2 — site-logo cover & reader fixes (a4b74bf)
- fix(reader): fix site-logo showing as cover/pages for custom Madara sources (8ca6fd3)
- docs: add Kotlin dollar-sign escape lesson to AGENTS.md [skip ci] (678a150)
- fix(universal-source): fix Kotlin dollar-sign escape in maDaraTemplate JS (3c65420)
- fix(universal-source): fix Nothing Found bug + multi-selector support + Madara path detection (3be6e82)
- fix(template-parser): fix type mismatch String? vs String in extractDetailTitle/Cover params (520b565)
- fix(universal-source): include coverSelector in mangaDetail JSON so detail page cover resolves correctly (4868c29)
- fix(template-parser): resolve relative image URLs, fix title extraction (skip "Read" buttons), og:title/og:image fallbacks, WordPress AJAX chapter fallback, auto-detect genres (539d6bf)
- feat(universal-parser): complete rewrite of SiteAutoDetector — structural DOM analysis, WordPress archive discovery from nav menu, search form detection, Tailwind-aware semantic selector builder, multi-CMS pattern library (49cedb9)
- fix(universal-parser): replace invalid progressBarStyleHorizontal attr with android widget style (05c6a39)
- fix(universal-parser): remove duplicate section_chapter_reader string causing merge resource failure (9180ffe)
- feat(universal-parser): add confidence hint string resources (e9366e8)
- feat(universal-parser): show per-field confidence indicators after auto-detection (be9096d)
- feat(universal-parser): add Confidence enum and per-field confidence scoring to SiteAutoDetector (fff1fca)
- feat(universal-parser): add strings for auto-detect button and status (9fd4e30)
- feat(universal-parser): add auto-detect wand icon drawable (3d7e88f)
- feat(universal-parser): add auto-detect button, progress bar, and status card to Universal Source layout (f5729e3)
- feat(universal-parser): wire auto-detect UI in UniversalSourceActivity (203789d)
- feat(universal-parser): add auto-detect coroutine to UniversalSourceViewModel (03583e1)
- feat(universal-parser): add SiteAutoDetector — auto-detects CSS selectors from a pasted URL (ebe9379)
- feat(universal-parser): wire Universal Source button click in AddCustomSourceSheet (ebf03f7)
- feat(universal-parser): wire Universal Source button in AddCustomSourceSheet (231c3db)
- feat(universal-parser): add 'Universal Source (Beta)' button in Add Source sheet (e26c3f1)
- feat(universal-parser): register UniversalSourceActivity in manifest (aeb734e)
- feat(universal-parser): add all string resources for Universal Source wizard (8a68509)
- feat(universal-parser): add UniversalSourceViewModel (5288dfa)
- feat(universal-parser): add form layout for Universal Source wizard (1f603da)
- feat(universal-parser): add UniversalSourceActivity — form-based parser creator (5e54bc5)
- feat: add BuiltinExtensionSeeder — re-seeds bundled JS extensions on every APK version update (276ddae)
- feat: expand JS extension guide with full 4-function contract, QuickJS tips, and tutorial text (2a8b80e)
- feat: call BuiltinExtensionSeeder.seedIfNeeded() on app startup to fix stale cached extension code (e97232b)
- fix: remove manual Accept-Encoding header so OkHttp auto-decompresses gzip responses (518a458)
- fix: remove manual Accept-Encoding — OkHttp only auto-decompresses when it sets the header itself (107318e)
- fix: rewrite manhwaread.js with pure ASCII comments + safe QuickJS regex patterns (2259a07)
- fix(compile): handle nullable coverUrl String? in resolveImageUrl call (1775dce)
- fix: correct multiline string syntax in buildGeminiPrompt appendLine calls (9ab0d7f)
- fix: rewrite manhwaread.js with multi-strategy parsing — strategy A (chapterData), B (preloaded), C (img tags) (2c6b38f)
- perf: enable GZipInterceptor for all HTTP requests to reduce data transfer latency (0e0b1ab)
- fix: map manhwaread.com/net to WEBVIEW — site WAF blocks OkHttp-based MADARA requests (875edce)
- perf: reduce WebView content polling interval from 1000ms to 300ms (dade2e5)
- fix: add full browser headers to ComixToHtmlParser to prevent WAF blocking (38c5a9b)
- feat: dramatically improve Gemini prompt with CMS identification + precise selector extraction (039316b)
- fix(browser): addCurrentSiteToLibrary now runs CMS auto-detection (dacc0a2)
- fix(browser): resolve overload ambiguity in IntelligentBrowserClient.shouldInterceptRequest (e10ff74)
- fix(resources): replace ?attr/progressBarStyleSmall with ?android:attr/progressBarStyleSmall (3776581)
- feat(browser): Intelligent WebView — AI parser learning, ad-blocker, privacy, QoL & settings (4d2e8ce)
- feat: auto-detect parser button on Create Extension screen (e2277f3)
- fix: make resolveListUrl a suspend fun (QuickJs.evaluate is suspend) (4aeee18)
- feat: JS extension v2 (HTML-first) + manhwaread.com parser (f59482a)
- fix(editor): remove unresolved Material R.attr.colorError reference (8fe2395)
- feat(editor): add Test Console + Guide to extension code editor (8682934)
- fix(extensions): resolve ExtensionMangaSource deserialization + improve .js import (0ef6cc8)
- feat(extensions): add in-app code editor (fb35249)
- feat(extensions): implement Create Extension screen (70b4806)
- fix: qualify OkHttpClient injection in ExtensionRepoService with @BaseHttpClient (8f05352)
- fix: remove deprecated isNsfw param from Manga constructor calls (b4ce000)
- fix: resolve all Kotlin compile errors (1134d17)
- fix: add missing ext_* strings referenced by layouts (3e2dc3e)
- fix: remove d4rt compile dep (loaded via reflection; not on maven central) (554c23f)
- feat: add multi-language extension system (abe25dc)
- docs: update replit.md with project overview and manhwaread fixes (19e9db0)
- fix(madara): parse chapterData JS variable for manhwaread page images (0adc1ad)
- fix(madara): parse chapterData JS for manhwaread page images; add manga-item__link selector (2b84a22)
- feat(crash): register CrashReportActivity in AndroidManifest (21cf1d2)
- feat(crash): add string resources for CrashReportActivity (b7d5071)
- feat(crash): install CrashHandler in BaseApp.onCreate() (90b939c)
- feat(crash): add global CrashHandler (1ff381e)
- feat(crash): add CrashReportActivity with Copy + Close buttons (42462ef)
- feat(crash): add layout for CrashReportActivity (9f4acd7)
- fix(madara): add Strategy 0 for inline chapters, fix genre browse URL, add #reader img (3f9e44f)
- fix(madara): add /ajax/chapters/ endpoint + broader description selectors (7b9babd)
- test: add BuiltinParserSanityTest for parser registry integrity (bbee071)
- ci: add daily parser-version-bump workflow for kotatsu-parsers-redo (4d5f69e)
- fix(madara): add /ajax/chapters/ endpoint, wider description+genre selectors (864439c)
- chore: ignore gradle/gradle-daemon-jvm.properties (728f088)
- ci: add org.gradle.java.installations.fromEnv=JAVA_HOME to gradle.properties (5453da0)
- ci: regenerate gradle-daemon-jvm.properties via updateDaemonJvm before every build (3b92ab3)
- fix(ci): revert accidental auto-download=false in gradle.properties (bba9949)
- fix(ci): remove gradle-daemon-jvm.properties with stale Oracle foojay.io URLs (3d8410d)
- fix(ci): disable Gradle JDK auto-provisioning via foojay.io (use pre-installed JAVA_HOME) (11ee905)
- fix(parsers): remove broken BATO/MangaPark from built-in picker; update CmsTypeDetector (efd2d82)
- fix(parsers): remove broken BATO/MangaPark from built-in picker; update CmsTypeDetector (c1ce598)
- fix(parsers): remove broken BATO/MangaPark from built-in picker; update CmsTypeDetector (494423d)
- fix(parsers): remove broken BATO/MangaPark from built-in picker; add universal parsers to library browser (65b6637)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (6aa3c8c)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (f058455)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (375184f)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (c49bee5)
- fix(compile): nullable String? fallback in resolveImageUrl (15439d4)


## Alpha 1.648 (Build [#261](https://github.com/Space4414/Tsuki/actions/runs/26348996819))

_2026-05-24 01:52 UTC_

- fix(usb): Part 4 -- TsukiDebug logging + eager init + synchronous writes (17cd2e3)
- fix(usb): Part 3 fix2 -- correct Kotlin string interpolation in USB-Template log (4b9265c)
- fix(usb): Part 3 -- fix persistence bug causing "Nothing Found" after restart (af0edcf)


## Alpha 1.646 (Build [#260](https://github.com/Space4414/Tsuki/actions/runs/26336938110))

_2026-05-23 15:46 UTC_

- fix(usb): Part 3 fix2 -- correct Kotlin string interpolation in USB-Template log (4b9265c)
- fix(usb): Part 3 -- fix persistence bug causing "Nothing Found" after restart (af0edcf)
- feat(usb): Part 2 — Gemini prompt, real-time progress, 4-layer fallback (a4ba7bf)
- fix(usb): correct JsRenderFetcher + SmartPageFetcher string literals (1159e6f)
- fix(usb): fix JsRenderFetcher + SmartPageFetcher compile errors (29e80e2)
- feat(usb): HtmlCleaner + SmartPageFetcher + JsRenderFetcher (0d76071)


## Alpha 1.643 (Build [#258](https://github.com/Space4414/Tsuki/actions/runs/26327917831))

_2026-05-23 08:18 UTC_

- feat(usb): Part 2 — Gemini prompt, real-time progress, 4-layer fallback (a4ba7bf)
- fix(usb): correct JsRenderFetcher + SmartPageFetcher string literals (1159e6f)
- fix(usb): fix JsRenderFetcher + SmartPageFetcher compile errors (29e80e2)
- feat(usb): HtmlCleaner + SmartPageFetcher + JsRenderFetcher (0d76071)


## Alpha 1.638 (Build [#254](https://github.com/Space4414/Tsuki/actions/runs/26325347666))

_2026-05-23 06:06 UTC_

- docs: update AGENTS.md with Session 3 — proven-parser routing (2b6cbd7)
- feat(universal-source): route to proven CMS parser instead of generic template (9eb9006)


## Alpha 1.636 (Build [#253](https://github.com/Space4414/Tsuki/actions/runs/26325139741))

_2026-05-23 05:55 UTC_

- feat(universal-source): route to proven CMS parser instead of generic template (9eb9006)
- docs: update AGENTS.md with Session 2 — site-logo cover & reader fixes (a4b74bf)


## Alpha 1.634 (Build [#252](https://github.com/Space4414/Tsuki/actions/runs/26324934358))

_2026-05-23 05:44 UTC_

- docs: update AGENTS.md with Session 2 — site-logo cover & reader fixes (a4b74bf)
- fix(reader): fix site-logo showing as cover/pages for custom Madara sources (8ca6fd3)
- docs: add Kotlin dollar-sign escape lesson to AGENTS.md [skip ci] (678a150)


## Alpha 1.632 (Build [#251](https://github.com/Space4414/Tsuki/actions/runs/26324729494))

_2026-05-23 05:34 UTC_

- fix(reader): fix site-logo showing as cover/pages for custom Madara sources (8ca6fd3)
- docs: add Kotlin dollar-sign escape lesson to AGENTS.md [skip ci] (678a150)
- fix(universal-source): fix Kotlin dollar-sign escape in maDaraTemplate JS (3c65420)
- fix(universal-source): fix Nothing Found bug + multi-selector support + Madara path detection (3be6e82)


## Alpha 1.629 (Build [#250](https://github.com/Space4414/Tsuki/actions/runs/26319211741))

_2026-05-23 01:02 UTC_

- fix(universal-source): fix Kotlin dollar-sign escape in maDaraTemplate JS (3c65420)
- fix(universal-source): fix Nothing Found bug + multi-selector support + Madara path detection (3be6e82)
- fix(template-parser): fix type mismatch String? vs String in extractDetailTitle/Cover params (520b565)
- fix(universal-source): include coverSelector in mangaDetail JSON so detail page cover resolves correctly (4868c29)
- fix(template-parser): resolve relative image URLs, fix title extraction (skip "Read" buttons), og:title/og:image fallbacks, WordPress AJAX chapter fallback, auto-detect genres (539d6bf)


## Alpha 1.626 (Build [#248](https://github.com/Space4414/Tsuki/actions/runs/26302628258))

_2026-05-22 17:34 UTC_

- fix(template-parser): fix type mismatch String? vs String in extractDetailTitle/Cover params (520b565)
- fix(universal-source): include coverSelector in mangaDetail JSON so detail page cover resolves correctly (4868c29)
- fix(template-parser): resolve relative image URLs, fix title extraction (skip "Read" buttons), og:title/og:image fallbacks, WordPress AJAX chapter fallback, auto-detect genres (539d6bf)
- feat(universal-parser): complete rewrite of SiteAutoDetector — structural DOM analysis, WordPress archive discovery from nav menu, search form detection, Tailwind-aware semantic selector builder, multi-CMS pattern library (49cedb9)


## Alpha 1.622 (Build [#245](https://github.com/Space4414/Tsuki/actions/runs/26287284566))

_2026-05-22 12:18 UTC_

- feat(universal-parser): complete rewrite of SiteAutoDetector — structural DOM analysis, WordPress archive discovery from nav menu, search form detection, Tailwind-aware semantic selector builder, multi-CMS pattern library (49cedb9)
- fix(universal-parser): replace invalid progressBarStyleHorizontal attr with android widget style (05c6a39)
- fix(universal-parser): remove duplicate section_chapter_reader string causing merge resource failure (9180ffe)
- feat(universal-parser): add confidence hint string resources (e9366e8)
- feat(universal-parser): show per-field confidence indicators after auto-detection (be9096d)
- feat(universal-parser): add Confidence enum and per-field confidence scoring to SiteAutoDetector (fff1fca)


## Alpha 1.620 (Build [#244](https://github.com/Space4414/Tsuki/actions/runs/26273137442))

_2026-05-22 06:53 UTC_

- fix(universal-parser): replace invalid progressBarStyleHorizontal attr with android widget style (05c6a39)
- fix(universal-parser): remove duplicate section_chapter_reader string causing merge resource failure (9180ffe)
- feat(universal-parser): add confidence hint string resources (e9366e8)
- feat(universal-parser): show per-field confidence indicators after auto-detection (be9096d)
- feat(universal-parser): add Confidence enum and per-field confidence scoring to SiteAutoDetector (fff1fca)
- feat(universal-parser): add strings for auto-detect button and status (9fd4e30)
- feat(universal-parser): add auto-detect wand icon drawable (3d7e88f)
- feat(universal-parser): add auto-detect button, progress bar, and status card to Universal Source layout (f5729e3)
- feat(universal-parser): wire auto-detect UI in UniversalSourceActivity (203789d)
- feat(universal-parser): add auto-detect coroutine to UniversalSourceViewModel (03583e1)
- feat(universal-parser): add SiteAutoDetector — auto-detects CSS selectors from a pasted URL (ebe9379)


## Alpha 1.609 (Build [#234](https://github.com/Space4414/Tsuki/actions/runs/26272248498))

_2026-05-22 06:30 UTC_

- feat(universal-parser): add SiteAutoDetector — auto-detects CSS selectors from a pasted URL (ebe9379)


## Alpha 1.605 (Build [#231](https://github.com/Space4414/Tsuki/actions/runs/26235981575))

_2026-05-21 15:33 UTC_

- feat(universal-parser): add 'Universal Source (Beta)' button in Add Source sheet (e26c3f1)
- feat(universal-parser): register UniversalSourceActivity in manifest (aeb734e)
- feat(universal-parser): add all string resources for Universal Source wizard (8a68509)
- feat(universal-parser): add UniversalSourceViewModel (5288dfa)
- feat(universal-parser): add form layout for Universal Source wizard (1f603da)
- feat(universal-parser): add UniversalSourceActivity — form-based parser creator (5e54bc5)
- feat: add BuiltinExtensionSeeder — re-seeds bundled JS extensions on every APK version update (276ddae)
- feat: expand JS extension guide with full 4-function contract, QuickJS tips, and tutorial text (2a8b80e)
- feat: call BuiltinExtensionSeeder.seedIfNeeded() on app startup to fix stale cached extension code (e97232b)


## Alpha 1.598 (Build [#225](https://github.com/Space4414/Tsuki/actions/runs/25966612134))

_2026-05-16 16:10 UTC_

- feat: add BuiltinExtensionSeeder — re-seeds bundled JS extensions on every APK version update (276ddae)
- feat: expand JS extension guide with full 4-function contract, QuickJS tips, and tutorial text (2a8b80e)
- feat: call BuiltinExtensionSeeder.seedIfNeeded() on app startup to fix stale cached extension code (e97232b)


## Alpha 1.592 (Build [#220](https://github.com/Space4414/Tsuki/actions/runs/25954689204))

_2026-05-16 06:12 UTC_

- fix: rewrite manhwaread.js with pure ASCII comments + safe QuickJS regex patterns (2259a07)
- fix(compile): handle nullable coverUrl String? in resolveImageUrl call (1775dce)
- fix: correct multiline string syntax in buildGeminiPrompt appendLine calls (9ab0d7f)
- fix: rewrite manhwaread.js with multi-strategy parsing — strategy A (chapterData), B (preloaded), C (img tags) (2c6b38f)
- perf: enable GZipInterceptor for all HTTP requests to reduce data transfer latency (0e0b1ab)
- fix: map manhwaread.com/net to WEBVIEW — site WAF blocks OkHttp-based MADARA requests (875edce)
- perf: reduce WebView content polling interval from 1000ms to 300ms (dade2e5)
- fix: add full browser headers to ComixToHtmlParser to prevent WAF blocking (38c5a9b)
- feat: dramatically improve Gemini prompt with CMS identification + precise selector extraction (039316b)


## Alpha 1.590 (Build [#219](https://github.com/Space4414/Tsuki/actions/runs/25954093763))

_2026-05-16 05:40 UTC_

- fix(compile): handle nullable coverUrl String? in resolveImageUrl call (1775dce)
- fix: correct multiline string syntax in buildGeminiPrompt appendLine calls (9ab0d7f)
- fix: rewrite manhwaread.js with multi-strategy parsing — strategy A (chapterData), B (preloaded), C (img tags) (2c6b38f)
- perf: enable GZipInterceptor for all HTTP requests to reduce data transfer latency (0e0b1ab)
- fix: map manhwaread.com/net to WEBVIEW — site WAF blocks OkHttp-based MADARA requests (875edce)
- perf: reduce WebView content polling interval from 1000ms to 300ms (dade2e5)
- fix: add full browser headers to ComixToHtmlParser to prevent WAF blocking (38c5a9b)
- feat: dramatically improve Gemini prompt with CMS identification + precise selector extraction (039316b)
- fix(browser): addCurrentSiteToLibrary now runs CMS auto-detection (dacc0a2)


## Alpha 1.581 (Build [#211](https://github.com/Space4414/Tsuki/actions/runs/25952752526))

_2026-05-16 04:29 UTC_

- fix(browser): addCurrentSiteToLibrary now runs CMS auto-detection (dacc0a2)
- fix(browser): resolve overload ambiguity in IntelligentBrowserClient.shouldInterceptRequest (e10ff74)
- fix(resources): replace ?attr/progressBarStyleSmall with ?android:attr/progressBarStyleSmall (3776581)
- feat(browser): Intelligent WebView — AI parser learning, ad-blocker, privacy, QoL & settings (4d2e8ce)
- feat: auto-detect parser button on Create Extension screen (e2277f3)


## Alpha 1.579 (Build [#210](https://github.com/Space4414/Tsuki/actions/runs/25948073229))

_2026-05-16 00:38 UTC_

- fix(browser): resolve overload ambiguity in IntelligentBrowserClient.shouldInterceptRequest (e10ff74)
- fix(resources): replace ?attr/progressBarStyleSmall with ?android:attr/progressBarStyleSmall (3776581)
- feat(browser): Intelligent WebView — AI parser learning, ad-blocker, privacy, QoL & settings (4d2e8ce)
- feat: auto-detect parser button on Create Extension screen (e2277f3)
- fix: make resolveListUrl a suspend fun (QuickJs.evaluate is suspend) (4aeee18)
- feat: JS extension v2 (HTML-first) + manhwaread.com parser (f59482a)


## Alpha 1.574 (Build [#206](https://github.com/Space4414/Tsuki/actions/runs/25930912439))

_2026-05-15 17:08 UTC_

- fix: make resolveListUrl a suspend fun (QuickJs.evaluate is suspend) (4aeee18)
- feat: JS extension v2 (HTML-first) + manhwaread.com parser (f59482a)
- fix(editor): remove unresolved Material R.attr.colorError reference (8fe2395)
- feat(editor): add Test Console + Guide to extension code editor (8682934)


## Alpha 1.571 (Build [#204](https://github.com/Space4414/Tsuki/actions/runs/25929621322))

_2026-05-15 16:40 UTC_

- fix(editor): remove unresolved Material R.attr.colorError reference (8fe2395)
- feat(editor): add Test Console + Guide to extension code editor (8682934)
- fix(extensions): resolve ExtensionMangaSource deserialization + improve .js import (0ef6cc8)


## Alpha 1.568 (Build [#202](https://github.com/Space4414/Tsuki/actions/runs/25924673836))

_2026-05-15 14:56 UTC_

- fix(extensions): resolve ExtensionMangaSource deserialization + improve .js import (0ef6cc8)
- feat(extensions): add in-app code editor (fb35249)


## Alpha 1.566 (Build [#201](https://github.com/Space4414/Tsuki/actions/runs/25919401398))

_2026-05-15 13:06 UTC_

- feat(extensions): add in-app code editor (fb35249)
- feat(extensions): implement Create Extension screen (70b4806)


## Alpha 1.564 (Build [#200](https://github.com/Space4414/Tsuki/actions/runs/25913528615))

_2026-05-15 10:40 UTC_

- feat(extensions): implement Create Extension screen (70b4806)
- fix: qualify OkHttpClient injection in ExtensionRepoService with @BaseHttpClient (8f05352)
- fix: remove deprecated isNsfw param from Manga constructor calls (b4ce000)
- fix: resolve all Kotlin compile errors (1134d17)
- fix: add missing ext_* strings referenced by layouts (3e2dc3e)
- fix: remove d4rt compile dep (loaded via reflection; not on maven central) (554c23f)
- feat: add multi-language extension system (abe25dc)


## Alpha 1.562 (Build [#199](https://github.com/Space4414/Tsuki/actions/runs/25904827592))

_2026-05-15 06:55 UTC_

- fix: qualify OkHttpClient injection in ExtensionRepoService with @BaseHttpClient (8f05352)
- fix: remove deprecated isNsfw param from Manga constructor calls (b4ce000)
- fix: resolve all Kotlin compile errors (1134d17)
- fix: add missing ext_* strings referenced by layouts (3e2dc3e)
- fix: remove d4rt compile dep (loaded via reflection; not on maven central) (554c23f)
- feat: add multi-language extension system (abe25dc)


## Alpha 1.553 (Build [#191](https://github.com/Space4414/Tsuki/actions/runs/25901403323))

_2026-05-15 05:08 UTC_

- fix(madara): parse chapterData JS for manhwaread page images; add manga-item__link selector (2b84a22)


## Alpha 1.545 (Build [#184](https://github.com/Space4414/Tsuki/actions/runs/25896139154))

_2026-05-15 02:00 UTC_

- fix(madara): add Strategy 0 for inline chapters, fix genre browse URL, add #reader img (3f9e44f)


## Alpha 1.540 (Build [#180](https://github.com/Space4414/Tsuki/actions/runs/25893757138))

_2026-05-15 00:39 UTC_

- fix(madara): add /ajax/chapters/ endpoint, wider description+genre selectors (864439c)
- chore: ignore gradle/gradle-daemon-jvm.properties (728f088)


## Alpha 1.538 (Build [#179](https://github.com/Space4414/Tsuki/actions/runs/25877035495))

_2026-05-14 18:11 UTC_

- chore: ignore gradle/gradle-daemon-jvm.properties (728f088)
- ci: add org.gradle.java.installations.fromEnv=JAVA_HOME to gradle.properties (5453da0)
- ci: regenerate gradle-daemon-jvm.properties via updateDaemonJvm before every build (3b92ab3)


## Alpha 1.536 (Build [#178](https://github.com/Space4414/Tsuki/actions/runs/25876069805))

_2026-05-14 17:52 UTC_

- ci: add org.gradle.java.installations.fromEnv=JAVA_HOME to gradle.properties (5453da0)
- ci: regenerate gradle-daemon-jvm.properties via updateDaemonJvm before every build (3b92ab3)


## Alpha 1.532 (Build [#176](https://github.com/Space4414/Tsuki/actions/runs/25874914749))

_2026-05-14 17:28 UTC_

- fix(ci): remove gradle-daemon-jvm.properties with stale Oracle foojay.io URLs (3d8410d)
- fix(ci): disable Gradle JDK auto-provisioning via foojay.io (use pre-installed JAVA_HOME) (11ee905)
- fix(parsers): remove broken BATO/MangaPark from built-in picker; update CmsTypeDetector (efd2d82)
- fix(parsers): remove broken BATO/MangaPark from built-in picker; update CmsTypeDetector (c1ce598)
- fix(parsers): remove broken BATO/MangaPark from built-in picker; update CmsTypeDetector (494423d)
- fix(parsers): remove broken BATO/MangaPark from built-in picker; add universal parsers to library browser (65b6637)


## Alpha 1.526 (Build [#171](https://github.com/Space4414/Tsuki/actions/runs/25874067670))

_2026-05-14 17:11 UTC_

- fix(parsers): remove broken BATO/MangaPark from built-in picker; add universal parsers to library browser (65b6637)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (6aa3c8c)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (f058455)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (375184f)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (c49bee5)
- fix(compile): nullable String? fallback in resolveImageUrl (15439d4)
- fix(compile): nullable String? fallback in resolveImageUrl (528dca9)
- fix(compile): nullable String? fallback in resolveImageUrl (0928c25)
- fix(compile): nullable String? fallback in resolveImageUrl (322f889)


## Alpha 1.524 (Build [#170](https://github.com/Space4414/Tsuki/actions/runs/25858262893))

_2026-05-14 11:49 UTC_

- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (6aa3c8c)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (f058455)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (375184f)
- fix(compile): 3 String? compile errors in resolveImageUrl/fixProtocol (c49bee5)
- fix(compile): nullable String? fallback in resolveImageUrl (15439d4)
- fix(compile): nullable String? fallback in resolveImageUrl (528dca9)
- fix(compile): nullable String? fallback in resolveImageUrl (0928c25)
- fix(compile): nullable String? fallback in resolveImageUrl (322f889)
- docs: comprehensive agent handoff summary in replit.md (19b1f98)
- fix(mangastream): browser UA + full lazy-img attr cascade (2443787)
- fix(themesia): browser UA + full lazy-img attr cascade (319e41b)
- fix(madara): resolve cover images through all WP lazy-load attributes (4ad7124)
- fix(images): force browser UA for custom source cover images (5dbb11f)
- fix(comixto): foolproof selector cascade + nuclear fallback (bdf74a0)
- fix(detector): structure-based detection for all API parsers (8c2a528)


## Alpha 1.509 (Build [#156](https://github.com/Space4414/Tsuki/actions/runs/25857266237))

_2026-05-14 11:21 UTC_

- fix(detector): structure-based detection for all API parsers (8c2a528)
- fix: use appcompatR alias for colorPrimary in ChangeParserSheet (269ca5d)
- fix: resolve 4 Kotlin compile errors in Session 2 UI files (f3ccb57)
- fix: use materialR alias instead of FQCN for colorPrimary in ChangeParserSheet (6909e6a)
- feat: live URL detection, language filter, parser management & bulk enable/disable (8ad70aa)
- feat: Kotatsu library browser, mirror support & health check (95b5ba2)


## Alpha 1.507 (Build [#155](https://github.com/Space4414/Tsuki/actions/runs/25854666866))

_2026-05-14 10:19 UTC_

- fix: use appcompatR alias for colorPrimary in ChangeParserSheet (269ca5d)
- fix: resolve 4 Kotlin compile errors in Session 2 UI files (f3ccb57)
- fix: use materialR alias instead of FQCN for colorPrimary in ChangeParserSheet (6909e6a)
- feat: live URL detection, language filter, parser management & bulk enable/disable (8ad70aa)
- feat: Kotatsu library browser, mirror support & health check (95b5ba2)
- Delete parser-template directory (a548c99)


## Alpha 1.501 (Build [#150](https://github.com/Space4414/Tsuki/actions/runs/25847761671))

_2026-05-14 07:28 UTC_

- Delete parser-template directory (a548c99)
- feat: template fallback fires only when CmsTypeDetector returns WEBVIEW (8fc3c07)


## Alpha 1.499 (Build [#149](https://github.com/Space4414/Tsuki/actions/runs/25845705844))

_2026-05-14 06:32 UTC_

- feat: template fallback fires only when CmsTypeDetector returns WEBVIEW (8fc3c07)


## Alpha 1.495 (Build [#147](https://github.com/Space4414/Tsuki/actions/runs/25843953905))

_2026-05-14 05:41 UTC_

- ci: add scheduled kotatsu-parsers-redo auto-bump workflow (97301a8)
- feat(customsource): remote template sync from Space4414/tsuki-parsers (bb7a800)


## Alpha 1.493 (Build [#146](https://github.com/Space4414/Tsuki/actions/runs/25837996569))

_2026-05-14 02:26 UTC_

- feat(customsource): remote template sync from Space4414/tsuki-parsers (bb7a800)
- fix: root-cause all custom-parser "Nothing found" failures (df12a49)


## Alpha 1.491 (Build [#145](https://github.com/Space4414/Tsuki/actions/runs/25835779560))

_2026-05-14 01:14 UTC_

- fix: root-cause all custom-parser "Nothing found" failures (df12a49)
- Update generate-parser.js (1565d4f)


## Alpha 1.489 (Build [#144](https://github.com/Space4414/Tsuki/actions/runs/25834937086))

_2026-05-14 00:47 UTC_

- Update generate-parser.js (1565d4f)
- fix: flawless parser system — 4 bugs resolved (6c12b7c)


## Alpha 1.487 (Build [#143](https://github.com/Space4414/Tsuki/actions/runs/25797813493))

_2026-05-13 12:02 UTC_

- fix: flawless parser system — 4 bugs resolved (6c12b7c)
- feat: add domain-based auto-detection (Strategy 0) for CUSTOM_TEMPLATE sources (1267a4b)


## Alpha 1.485 (Build [#142](https://github.com/Space4414/Tsuki/actions/runs/25796703038))

_2026-05-13 11:38 UTC_

- feat: add domain-based auto-detection (Strategy 0) for CUSTOM_TEMPLATE sources (1267a4b)
- Add KotatsuParserFallbackRepository for stale upstream-parser safety net (34e8fc3)


## Alpha 1.483 (Build [#141](https://github.com/Space4414/Tsuki/actions/runs/25795132385))

_2026-05-13 11:05 UTC_

- Add KotatsuParserFallbackRepository for stale upstream-parser safety net (34e8fc3)
- fix(custom-sources): fix Madara detection for renamed themes and comix.to parser routing (9511b6c)


## Alpha 1.481 (Build [#140](https://github.com/Space4414/Tsuki/actions/runs/25794288818))

_2026-05-13 10:47 UTC_

- fix(custom-sources): fix Madara detection for renamed themes and comix.to parser routing (9511b6c)
- fix: use appcompatR.attr.colorPrimary and getThemeColor extension (4e57810)
- fix: use materialR import alias for non-transitive R class compatibility (6fd4620)
- fix: resolve colorPrimary/colorOnSurface via MaterialColors.getColor() (e0f187a)
- feat: add enable/disable toggles to Parsers settings screen (52a0c96)
- fix: remove toggles from ChangeParserSheet; fix Parsers screen scroll (91788b6)


## Alpha 1.479 (Build [#139](https://github.com/Space4414/Tsuki/actions/runs/25783085266))

_2026-05-13 06:45 UTC_

- fix: use appcompatR.attr.colorPrimary and getThemeColor extension (4e57810)
- fix: use materialR import alias for non-transitive R class compatibility (6fd4620)
- fix: resolve colorPrimary/colorOnSurface via MaterialColors.getColor() (e0f187a)
- feat: add enable/disable toggles to Parsers settings screen (52a0c96)
- fix: remove toggles from ChangeParserSheet; fix Parsers screen scroll (91788b6)
- Update generate-parser.js (ca55c0d)


## Alpha 1.473 (Build [#134](https://github.com/Space4414/Tsuki/actions/runs/25781067772))

_2026-05-13 05:51 UTC_

- Update generate-parser.js (ca55c0d)
- feat: Change Parser sheet + sectioned parser picker in Add/Edit sheets (b9c2802)


## Alpha 1.471 (Build [#133](https://github.com/Space4414/Tsuki/actions/runs/25776318372))

_2026-05-13 03:24 UTC_

- feat: Change Parser sheet + sectioned parser picker in Add/Edit sheets (b9c2802)
- Update generate-parser.js (bca7f1e)


## Alpha 1.469 (Build [#132](https://github.com/Space4414/Tsuki/actions/runs/25774595469))

_2026-05-13 02:31 UTC_

- Update generate-parser.js (bca7f1e)
- Update generate-parser.js (400f6de)


## Alpha 1.467 (Build [#131](https://github.com/Space4414/Tsuki/actions/runs/25774018339))

_2026-05-13 02:13 UTC_

- Update generate-parser.js (400f6de)
- Update generate-parser.js (ee4fc76)


## Alpha 1.465 (Build [#130](https://github.com/Space4414/Tsuki/actions/runs/25773288908))

_2026-05-13 01:52 UTC_

- Update generate-parser.js (ee4fc76)
- feat: Export Template button on ParserTemplatesFragment (806aa43)


## Alpha 1.463 (Build [#129](https://github.com/Space4414/Tsuki/actions/runs/25772582575))

_2026-05-13 01:31 UTC_

- feat: Export Template button on ParserTemplatesFragment (806aa43)
- feat: endpoint probe fallback in template auto-detect (faea5cd)


## Alpha 1.461 (Build [#128](https://github.com/Space4414/Tsuki/actions/runs/25771700647))

_2026-05-13 01:05 UTC_

- feat: endpoint probe fallback in template auto-detect (faea5cd)


## Alpha 1.458 (Build [#126](https://github.com/Space4414/Tsuki/actions/runs/25769197680))

_2026-05-12 23:54 UTC_

- Update generate-parser.js (4a9c6ce)
- Update generate-parser.js (0e71514)


## Alpha 1.456 (Build [#125](https://github.com/Space4414/Tsuki/actions/runs/25768786243))

_2026-05-12 23:42 UTC_

- Update generate-parser.js (0e71514)
- Update parser-gen.html (9dfa9f6)


## Alpha 1.454 (Build [#124](https://github.com/Space4414/Tsuki/actions/runs/25749849167))

_2026-05-12 17:06 UTC_

- Update parser-gen.html (9dfa9f6)
- Update generate-parser.js (0bee726)


## Alpha 1.452 (Build [#123](https://github.com/Space4414/Tsuki/actions/runs/25748387562))

_2026-05-12 16:38 UTC_

- Update generate-parser.js (0bee726)


## Alpha 1.449 (Build [#121](https://github.com/Space4414/Tsuki/actions/runs/25746516940))

_2026-05-12 16:03 UTC_

- Update package.json (6099ad8)
- Add files via upload (498d9ce)


## Alpha 1.447 (Build [#120](https://github.com/Space4414/Tsuki/actions/runs/25745458801))

_2026-05-12 15:45 UTC_

- Add files via upload (498d9ce)


## Alpha 1.445 (Build [#119](https://github.com/Space4414/Tsuki/actions/runs/25743023624))

_2026-05-12 15:02 UTC_

- Update index.html (28f6d8a)


## Alpha 1.444 (Build [#118](https://github.com/Space4414/Tsuki/actions/runs/25742219717))

_2026-05-12 14:48 UTC_

- Update index.html (28f6d8a)
- Update index.html (9030165)


## Alpha 1.442 (Build [#117](https://github.com/Space4414/Tsuki/actions/runs/25724640288))

_2026-05-12 09:05 UTC_

- Update index.html (9030165)


## Alpha 1.438 (Build [#114](https://github.com/Space4414/Tsuki/actions/runs/25723131294))

_2026-05-12 08:35 UTC_

- Add files via upload (1412ebf)


## Alpha 1.432 (Build [#109](https://github.com/Space4414/Tsuki/actions/runs/25721685058))

_2026-05-12 08:04 UTC_

- Create api (218f788)
- Add files via upload (031eb63)
- Delete docs/parser-gen.html (5385496)


## Alpha 1.429 (Build [#107](https://github.com/Space4414/Tsuki/actions/runs/25721078154))

_2026-05-12 07:51 UTC_

- Delete docs/parser-gen.html (5385496)
- Update index.html (e9e351e)


## Alpha 1.427 (Build [#106](https://github.com/Space4414/Tsuki/actions/runs/25719882359))

_2026-05-12 07:24 UTC_

- Update index.html (e9e351e)
- Update index.html (ec675e9)


## Alpha 1.425 (Build [#105](https://github.com/Space4414/Tsuki/actions/runs/25718085998))

_2026-05-12 06:42 UTC_

- Update index.html (ec675e9)
- Add files via upload (28da118)


## Alpha 1.423 (Build [#104](https://github.com/Space4414/Tsuki/actions/runs/25717718216))

_2026-05-12 06:33 UTC_

- Add files via upload (28da118)
- Create index.html (2293b7e)


## Alpha 1.421 (Build [#103](https://github.com/Space4414/Tsuki/actions/runs/25714204860))

_2026-05-12 04:54 UTC_

- Create index.html (2293b7e)
- ci: upgrade all workflows from JDK 17 to JDK 21 (aceac5b)


## Alpha 1.419 (Build [#102](https://github.com/Space4414/Tsuki/actions/runs/25707286963))

_2026-05-12 01:19 UTC_

- ci: upgrade all workflows from JDK 17 to JDK 21 (aceac5b)
- fix: dialog_add_template_site hint + template fingerprint auto-detect (eb320cd)
- feat(parser-templates): Phase 2 — TemplateHtmlParser runtime engine + full CUSTOM_TEMPLATE wiring (3b31854)
- feat: user-importable parser templates (3a97b7a)


## Alpha 1.417 (Build [#101](https://github.com/Space4414/Tsuki/actions/runs/25706303907))

_2026-05-12 00:50 UTC_

- fix: dialog_add_template_site hint + template fingerprint auto-detect (eb320cd)
- feat(parser-templates): Phase 2 — TemplateHtmlParser runtime engine + full CUSTOM_TEMPLATE wiring (3b31854)
- feat: user-importable parser templates (3a97b7a)


## Beta 1.4.8 (Build [#2](https://github.com/Space4414/Tsuki/actions/runs/25650421750))

_2026-05-11 04:32 UTC_

- feat: persistent language filter for sources (strings.xml) (e21e2eb)
- feat: persistent language filter for sources (opt_sources.xml) (d2e6223)
- feat: persistent language filter for sources (opt_explore.xml) (e0ce7fa)
- feat: persistent language filter for sources (SourcesManageFragment.kt) (8ce3ba6)
- feat: persistent language filter for sources (SourcesListProducer.kt) (5b55a9d)
- feat: persistent language filter for sources (ExploreMenuProvider.kt) (39c03e7)
- feat: persistent language filter for sources (ExploreFragment.kt) (557a5d2)
- feat: persistent language filter for sources (MangaSourcesRepository.kt) (a382d03)
- feat: persistent language filter for sources (AppSettings.kt) (384c1bb)
- fix(detector): tighten Zeroscans check to avoid false-positive on PizzaReader sites (bd5c0f9)
- ci: trigger clean build after fixing release conflict (4b630c8)
- fix(customsource): replace selectLast with select().last() in KeyoappHtmlParser (fb89410)
- fix(customsource): remove SortOrder.ALPHABETICAL_DESC and fix IkenApiParser authors (6d41475)
- feat(customsource): add 14 new CMS parser types (batch 3) (4ff6a6f)
- fix: workflow concurrency + dropdown non-filtering adapter (ae15d1b)
- feat: wire 10 new parsers into CustomMangaRepository (0532661)
- feat: add 10 new CMS fingerprint detection blocks (c90ce38)
- feat: add 10 new CustomSourceType enum values (56f5ec9)
- feat: add MangaKatana parser (1255fa6)
- feat: add TruyenQQ parser (Vietnamese) (65d4c28)
- feat: add NetTruyen parser (Vietnamese) (6205a3f)
- feat: add MangaOwl parser (6995e67)
- feat: add MangaFreak parser (e3dd71d)
- feat: add Mangago HTML parser (33bed86)
- feat: add MangaLib REST API parser (Russian) (76c8fc8)
- feat: add MangaHere/Foxaholic CMS parser (ba45b01)
- feat: add MangaHub parser (Bootstrap/PHP) (0eae04c)
- feat: add MangaPill parser (img.js-page reader) (1c7cc33)
- feat: wire 12 new parsers into CustomMangaRepository (5698f4e)
- feat: extend CmsTypeDetector with 12 new site fingerprints (b08a762)
- feat: add 12 new CustomSourceType enum entries (c62ece5)
- feat: add Cubari.moe JSON API parser (f46952f)
- feat: add KissManga style parser (025eda4)
- feat: add ReaderFront GraphQL parser (5942a14)
- feat: add MangaNato / MangaBat parser (9b921b4)
- feat: add TCBScans static site parser (f8b24fb)
- feat: add FanFox / MangaFox parser (3455aef)
- feat: add MangaReader.to style parser (c98ceb0)
- feat: add MangaHost / Leitor.net parser (PT-BR) (df2d29c)
- feat: add NineManga PHP CMS parser (c176e03)
- feat: add Bato.to HTML parser (bc173cd)
- feat: add ComicK REST API parser (comick.io) (bccfe4a)
- feat: add ComixTo parser for comix.to and clones (dae13e3)
- remove: dead KEY_LINK_GITHUB handler (Our Story section removed) (69dd9cf)
- remove: "Our Story" section from About settings (d477748)
- Update README.md (a5a672b)
- Update README.md (3397f13)
- feat: add space4414.github.io intent-filter for Tsuki share links (45c6c77)
- fix: resolve space4414.github.io/Tsuki/open share links in MangaLinkResolver (17ca831)
- fix: share URL → https://space4414.github.io/Tsuki/open (clickable in all apps) (5e1ed99)
- fix: resolve tsuki://manga deep links (host-based path check + isValidLink) (da7bf5c)
- feat: interval settings, notifications fix, download fix (AppUpdateActivity.kt) (3e2f680)
- feat: interval settings, notifications fix, download fix (pref_about.xml) (4c0f637)
- feat: interval settings, notifications fix, download fix (pref_tracker.xml) (f8e4ce1)
- feat: interval settings, notifications fix, download fix (WorkScheduleManager.kt) (b534743)
- feat: interval settings, notifications fix, download fix (AppUpdateWorker.kt) (91fdbf1)
- feat: interval settings, notifications fix, download fix (TrackWorker.kt) (4a9568d)
- feat: interval settings, notifications fix, download fix (AppSettings.kt) (3c312bd)
- feat: interval settings, notifications fix, download fix (constants.xml) (49afe79)
- feat: interval settings, notifications fix, download fix (arrays.xml) (5b2f4a0)
- feat: interval settings, notifications fix, download fix (strings.xml) (a9a3928)
- feat: resolve tsuki:// scheme deep links in MangaLinkResolver (ccf7f94)
- feat: use tsuki:// scheme for manga share links (69230bd)
- ci: add Discord role mentions to build-stable webhook notification (5f2571f)
- ci: add Discord role mentions to build-alpha webhook notification (bc9ee19)
- ci: add Discord role mentions to build-beta webhook notification (3d06372)
- feat(ci): add Discord webhook notifications to all release workflows (95dadc2)
- feat: app-wide immersive mode for Android 6+ (API 23+) (78e53dc)
- feat: smooth IME animation + haptic feedback for API 23+ devices (5fb9d89)
- fix: IME keyboard overlap on password screens and predictive-back double animation (b66bdd7)
- fix: reader cutout mode on Android 12+ and action mode status bar on Android 15+ (262b959)
- fix: nav bar blur on Android 12+ and toggleable performance mode (48ef288)
- Update CONTRIBUTING.md (121e0df)
- ci: support manual [Unreleased] release notes in CHANGELOG.md (654aa2f)
- brand: add Tsuki Project badge to README and release footers (e8d9c6e)
- ci: replace bare #N build refs with Tsuki CI run links (487dee5)
- fix: correct 3 remaining update-checker bugs for stable APK (861743b)
- fix: stable channel now matches stable-latest CI tag (07b77d6)
- fix: add LEGACY_SYNC_ACCOUNT_TYPE BuildConfig field to all flavors (f6130b8)
- feat: sync health worker + in-app update banner (6ecbabe)
- feat: fallback migration banner detection via had_sync_account flag (57a3f45)
- feat: write had_sync_account flag in SyncController for migration fallback detection (a770326)
- feat: call removeLegacySyncAccount before firing migration banner (ea24cf0)
- feat: show sync migration Snackbar in MainActivity (a8e2a12)
- feat: fire onShowSyncMigrationBanner event in MainViewModel init (456e135)
- fix: migrate Stable flavor authorities to com.space4414.tsuki branding (c9c14d7)
- fix: give Beta flavor unique ContentProvider authorities and account type (98550b9)
- fix: give Alpha flavor unique ContentProvider authorities and account type (8c28af5)
- ci: add draft mode input to Stable workflow (2166317)
- ci: add draft mode input to Beta workflow (95b6c91)
- ci: add release_notes input to Beta workflow (cff53c4)
- ci: add release_notes input to Stable workflow (87ab119)


## Alpha 1.404 (Build [#90](https://github.com/Space4414/Tsuki/actions/runs/25648850432))

_2026-05-11 03:33 UTC_

- feat: persistent language filter for sources (AppSettings.kt) (384c1bb)


## Beta 1.4.7 (Build [#1](https://github.com/Space4414/Tsuki/actions/runs/25635971999))

_2026-05-10 18:08 UTC_

- fix(detector): tighten Zeroscans check to avoid false-positive on PizzaReader sites (bd5c0f9)
- ci: trigger clean build after fixing release conflict (4b630c8)
- fix(customsource): replace selectLast with select().last() in KeyoappHtmlParser (fb89410)
- fix(customsource): remove SortOrder.ALPHABETICAL_DESC and fix IkenApiParser authors (6d41475)
- feat(customsource): add 14 new CMS parser types (batch 3) (4ff6a6f)
- fix: workflow concurrency + dropdown non-filtering adapter (ae15d1b)
- feat: wire 10 new parsers into CustomMangaRepository (0532661)
- feat: add 10 new CMS fingerprint detection blocks (c90ce38)
- feat: add 10 new CustomSourceType enum values (56f5ec9)
- feat: add MangaKatana parser (1255fa6)
- feat: add TruyenQQ parser (Vietnamese) (65d4c28)
- feat: add NetTruyen parser (Vietnamese) (6205a3f)
- feat: add MangaOwl parser (6995e67)
- feat: add MangaFreak parser (e3dd71d)
- feat: add Mangago HTML parser (33bed86)
- feat: add MangaLib REST API parser (Russian) (76c8fc8)
- feat: add MangaHere/Foxaholic CMS parser (ba45b01)
- feat: add MangaHub parser (Bootstrap/PHP) (0eae04c)
- feat: add MangaPill parser (img.js-page reader) (1c7cc33)
- feat: wire 12 new parsers into CustomMangaRepository (5698f4e)
- feat: extend CmsTypeDetector with 12 new site fingerprints (b08a762)
- feat: add 12 new CustomSourceType enum entries (c62ece5)
- feat: add Cubari.moe JSON API parser (f46952f)
- feat: add KissManga style parser (025eda4)
- feat: add ReaderFront GraphQL parser (5942a14)
- feat: add MangaNato / MangaBat parser (9b921b4)
- feat: add TCBScans static site parser (f8b24fb)
- feat: add FanFox / MangaFox parser (3455aef)
- feat: add MangaReader.to style parser (c98ceb0)
- feat: add MangaHost / Leitor.net parser (PT-BR) (df2d29c)
- feat: add NineManga PHP CMS parser (c176e03)
- feat: add Bato.to HTML parser (bc173cd)
- feat: add ComicK REST API parser (comick.io) (bccfe4a)
- feat: add ComixTo parser for comix.to and clones (dae13e3)
- remove: dead KEY_LINK_GITHUB handler (Our Story section removed) (69dd9cf)
- remove: "Our Story" section from About settings (d477748)
- Update README.md (a5a672b)
- Update README.md (3397f13)
- feat: add space4414.github.io intent-filter for Tsuki share links (45c6c77)
- fix: resolve space4414.github.io/Tsuki/open share links in MangaLinkResolver (17ca831)
- fix: share URL → https://space4414.github.io/Tsuki/open (clickable in all apps) (5e1ed99)
- fix: resolve tsuki://manga deep links (host-based path check + isValidLink) (da7bf5c)
- feat: interval settings, notifications fix, download fix (AppUpdateActivity.kt) (3e2f680)
- feat: interval settings, notifications fix, download fix (pref_about.xml) (4c0f637)
- feat: interval settings, notifications fix, download fix (pref_tracker.xml) (f8e4ce1)
- feat: interval settings, notifications fix, download fix (WorkScheduleManager.kt) (b534743)
- feat: interval settings, notifications fix, download fix (AppUpdateWorker.kt) (91fdbf1)
- feat: interval settings, notifications fix, download fix (TrackWorker.kt) (4a9568d)
- feat: interval settings, notifications fix, download fix (AppSettings.kt) (3c312bd)
- feat: interval settings, notifications fix, download fix (constants.xml) (49afe79)
- feat: interval settings, notifications fix, download fix (arrays.xml) (5b2f4a0)
- feat: interval settings, notifications fix, download fix (strings.xml) (a9a3928)
- feat: resolve tsuki:// scheme deep links in MangaLinkResolver (ccf7f94)
- feat: use tsuki:// scheme for manga share links (69230bd)
- ci: add Discord role mentions to build-stable webhook notification (5f2571f)
- ci: add Discord role mentions to build-alpha webhook notification (bc9ee19)
- ci: add Discord role mentions to build-beta webhook notification (3d06372)
- feat(ci): add Discord webhook notifications to all release workflows (95dadc2)
- feat: app-wide immersive mode for Android 6+ (API 23+) (78e53dc)
- feat: smooth IME animation + haptic feedback for API 23+ devices (5fb9d89)
- fix: IME keyboard overlap on password screens and predictive-back double animation (b66bdd7)
- fix: reader cutout mode on Android 12+ and action mode status bar on Android 15+ (262b959)
- fix: nav bar blur on Android 12+ and toggleable performance mode (48ef288)
- Update CONTRIBUTING.md (121e0df)
- ci: support manual [Unreleased] release notes in CHANGELOG.md (654aa2f)
- brand: add Tsuki Project badge to README and release footers (e8d9c6e)
- ci: replace bare #N build refs with Tsuki CI run links (487dee5)
- fix: correct 3 remaining update-checker bugs for stable APK (861743b)
- fix: stable channel now matches stable-latest CI tag (07b77d6)
- fix: add LEGACY_SYNC_ACCOUNT_TYPE BuildConfig field to all flavors (f6130b8)
- feat: sync health worker + in-app update banner (6ecbabe)
- feat: fallback migration banner detection via had_sync_account flag (57a3f45)
- feat: write had_sync_account flag in SyncController for migration fallback detection (a770326)
- feat: call removeLegacySyncAccount before firing migration banner (ea24cf0)
- feat: show sync migration Snackbar in MainActivity (a8e2a12)
- feat: fire onShowSyncMigrationBanner event in MainViewModel init (456e135)
- fix: migrate Stable flavor authorities to com.space4414.tsuki branding (c9c14d7)
- fix: give Beta flavor unique ContentProvider authorities and account type (98550b9)
- fix: give Alpha flavor unique ContentProvider authorities and account type (8c28af5)
- ci: add draft mode input to Stable workflow (2166317)
- ci: add draft mode input to Beta workflow (95b6c91)
- ci: add release_notes input to Beta workflow (cff53c4)
- ci: add release_notes input to Stable workflow (87ab119)


## Alpha 1.401 (Build [#88](https://github.com/Space4414/Tsuki/actions/runs/25635319045))

_2026-05-10 17:38 UTC_

- fix(detector): tighten Zeroscans check to avoid false-positive on PizzaReader sites (bd5c0f9)
- ci: trigger clean build after fixing release conflict (4b630c8)


## Alpha 1.399 (Build [#87](https://github.com/Space4414/Tsuki/actions/runs/25635014567))

_2026-05-10 17:23 UTC_

- ci: trigger clean build after fixing release conflict (4b630c8)
- fix(customsource): replace selectLast with select().last() in KeyoappHtmlParser (fb89410)
- fix(customsource): remove SortOrder.ALPHABETICAL_DESC and fix IkenApiParser authors (6d41475)
- feat(customsource): add 14 new CMS parser types (batch 3) (4ff6a6f)


## Alpha 1.397 (Build [#86](https://github.com/Space4414/Tsuki/actions/runs/25634532452))

_2026-05-10 17:00 UTC_

- fix(customsource): replace selectLast with select().last() in KeyoappHtmlParser (fb89410)
- fix(customsource): remove SortOrder.ALPHABETICAL_DESC and fix IkenApiParser authors (6d41475)
- feat(customsource): add 14 new CMS parser types (batch 3) (4ff6a6f)
- fix: workflow concurrency + dropdown non-filtering adapter (ae15d1b)


## Alpha 1.393 (Build [#83](https://github.com/Space4414/Tsuki/actions/runs/25631295973))

_2026-05-10 14:30 UTC_

- fix: workflow concurrency + dropdown non-filtering adapter (ae15d1b)


## Alpha 1.379 (Build [#70](https://github.com/Space4414/Tsuki/actions/runs/25630236487))

_2026-05-10 13:41 UTC_

- feat: add MangaPill parser (img.js-page reader) (1c7cc33)


## Alpha 1.364 (Build [#56](https://github.com/Space4414/Tsuki/actions/runs/25629719567))

_2026-05-10 13:16 UTC_

- feat: add ComicK REST API parser (comick.io) (bccfe4a)
- feat: add ComixTo parser for comix.to and clones (dae13e3)


## Stable 1.4.6 (Build [#5](https://github.com/Space4414/Tsuki/actions/runs/25599286527))

_2026-05-09 10:50 UTC_

- remove: dead KEY_LINK_GITHUB handler (Our Story section removed) (69dd9cf)
- remove: "Our Story" section from About settings (d477748)
- Update README.md (a5a672b)
- Update README.md (3397f13)
- feat: add space4414.github.io intent-filter for Tsuki share links (45c6c77)
- fix: resolve space4414.github.io/Tsuki/open share links in MangaLinkResolver (17ca831)
- fix: share URL → https://space4414.github.io/Tsuki/open (clickable in all apps) (5e1ed99)
- fix: resolve tsuki://manga deep links (host-based path check + isValidLink) (da7bf5c)
- feat: interval settings, notifications fix, download fix (AppUpdateActivity.kt) (3e2f680)
- feat: interval settings, notifications fix, download fix (pref_about.xml) (4c0f637)
- feat: interval settings, notifications fix, download fix (pref_tracker.xml) (f8e4ce1)
- feat: interval settings, notifications fix, download fix (WorkScheduleManager.kt) (b534743)
- feat: interval settings, notifications fix, download fix (AppUpdateWorker.kt) (91fdbf1)
- feat: interval settings, notifications fix, download fix (TrackWorker.kt) (4a9568d)
- feat: interval settings, notifications fix, download fix (AppSettings.kt) (3c312bd)
- feat: interval settings, notifications fix, download fix (constants.xml) (49afe79)
- feat: interval settings, notifications fix, download fix (arrays.xml) (5b2f4a0)
- feat: interval settings, notifications fix, download fix (strings.xml) (a9a3928)
- feat: resolve tsuki:// scheme deep links in MangaLinkResolver (ccf7f94)
- feat: use tsuki:// scheme for manga share links (69230bd)
- ci: add Discord role mentions to build-stable webhook notification (5f2571f)
- ci: add Discord role mentions to build-alpha webhook notification (bc9ee19)
- ci: add Discord role mentions to build-beta webhook notification (3d06372)
- feat(ci): add Discord webhook notifications to all release workflows (95dadc2)
- feat: app-wide immersive mode for Android 6+ (API 23+) (78e53dc)
- feat: smooth IME animation + haptic feedback for API 23+ devices (5fb9d89)
- fix: IME keyboard overlap on password screens and predictive-back double animation (b66bdd7)
- fix: reader cutout mode on Android 12+ and action mode status bar on Android 15+ (262b959)
- fix: nav bar blur on Android 12+ and toggleable performance mode (48ef288)
- Update CONTRIBUTING.md (121e0df)
- ci: support manual [Unreleased] release notes in CHANGELOG.md (654aa2f)
- brand: add Tsuki Project badge to README and release footers (e8d9c6e)
- ci: replace bare #N build refs with Tsuki CI run links (487dee5)
- fix: correct 3 remaining update-checker bugs for stable APK (861743b)
- fix: stable channel now matches stable-latest CI tag (07b77d6)


## Alpha 1.360 (Build [#54](https://github.com/Space4414/Tsuki/actions/runs/25588051696))

_2026-05-09 01:40 UTC_

- remove: dead KEY_LINK_GITHUB handler (Our Story section removed) (69dd9cf)
- remove: "Our Story" section from About settings (d477748)


## Alpha 1.356 (Build [#51](https://github.com/Space4414/Tsuki/actions/runs/25587102444))

_2026-05-09 01:02 UTC_

- Update README.md (3397f13)


## Alpha 1.354 (Build [#50](https://github.com/Space4414/Tsuki/actions/runs/25557489581))

_2026-05-08 13:12 UTC_

- feat: add space4414.github.io intent-filter for Tsuki share links (45c6c77)
- fix: resolve space4414.github.io/Tsuki/open share links in MangaLinkResolver (17ca831)
- fix: share URL → https://space4414.github.io/Tsuki/open (clickable in all apps) (5e1ed99)
- fix: resolve tsuki://manga deep links (host-based path check + isValidLink) (da7bf5c)


## Alpha 1.350 (Build [#47](https://github.com/Space4414/Tsuki/actions/runs/25555493331))

_2026-05-08 12:27 UTC_

- fix: resolve tsuki://manga deep links (host-based path check + isValidLink) (da7bf5c)


## Alpha 1.342 (Build [#40](https://github.com/Space4414/Tsuki/actions/runs/25554072992))

_2026-05-08 11:52 UTC_

- feat: interval settings, notifications fix, download fix (AppSettings.kt) (3c312bd)
- feat: interval settings, notifications fix, download fix (constants.xml) (49afe79)
- feat: interval settings, notifications fix, download fix (arrays.xml) (5b2f4a0)
- feat: interval settings, notifications fix, download fix (strings.xml) (a9a3928)


## Alpha 1.336 (Build [#35](https://github.com/Space4414/Tsuki/actions/runs/25553542677))

_2026-05-08 11:39 UTC_

- feat: use tsuki:// scheme for manga share links (69230bd)


## Alpha 1.333 (Build [#33](https://github.com/Space4414/Tsuki/actions/runs/25551716628))

_2026-05-08 10:55 UTC_

- ci: add Discord role mentions to build-alpha webhook notification (bc9ee19)
- ci: add Discord role mentions to build-beta webhook notification (3d06372)
- feat(ci): add Discord webhook notifications to all release workflows (95dadc2)


## Stable 1.4.5 (Build [#4](https://github.com/Space4414/Tsuki/actions/runs/25550193582))

_2026-05-08 10:18 UTC_

- feat(ci): add Discord webhook notifications to all release workflows (95dadc2)
- feat: app-wide immersive mode for Android 6+ (API 23+) (78e53dc)
- feat: smooth IME animation + haptic feedback for API 23+ devices (5fb9d89)
- fix: IME keyboard overlap on password screens and predictive-back double animation (b66bdd7)
- fix: reader cutout mode on Android 12+ and action mode status bar on Android 15+ (262b959)
- fix: nav bar blur on Android 12+ and toggleable performance mode (48ef288)
- Update CONTRIBUTING.md (121e0df)
- ci: support manual [Unreleased] release notes in CHANGELOG.md (654aa2f)
- brand: add Tsuki Project badge to README and release footers (e8d9c6e)
- ci: replace bare #N build refs with Tsuki CI run links (487dee5)
- fix: correct 3 remaining update-checker bugs for stable APK (861743b)
- fix: stable channel now matches stable-latest CI tag (07b77d6)


## Alpha 1.329 (Build [#31](https://github.com/Space4414/Tsuki/actions/runs/25549449569))

_2026-05-08 10:01 UTC_

- feat(ci): add Discord webhook notifications to all release workflows (95dadc2)
- feat: app-wide immersive mode for Android 6+ (API 23+) (78e53dc)


## Alpha 1.327 (Build [#30](https://github.com/Space4414/Tsuki/actions/runs/25541104547))

_2026-05-08 06:39 UTC_

- feat: app-wide immersive mode for Android 6+ (API 23+) (78e53dc)
- feat: smooth IME animation + haptic feedback for API 23+ devices (5fb9d89)


## Alpha 1.325 (Build [#29](https://github.com/Space4414/Tsuki/actions/runs/25539992197))

_2026-05-08 06:09 UTC_

- feat: smooth IME animation + haptic feedback for API 23+ devices (5fb9d89)
- fix: IME keyboard overlap on password screens and predictive-back double animation (b66bdd7)


## Alpha 1.323 (Build [#28](https://github.com/Space4414/Tsuki/actions/runs/25539639814))

_2026-05-08 05:58 UTC_

- fix: IME keyboard overlap on password screens and predictive-back double animation (b66bdd7)
- fix: reader cutout mode on Android 12+ and action mode status bar on Android 15+ (262b959)


## Alpha 1.321 (Build [#27](https://github.com/Space4414/Tsuki/actions/runs/25539226137))

_2026-05-08 05:46 UTC_

- fix: reader cutout mode on Android 12+ and action mode status bar on Android 15+ (262b959)
- fix: nav bar blur on Android 12+ and toggleable performance mode (48ef288)


## Alpha 1.319 (Build [#26](https://github.com/Space4414/Tsuki/actions/runs/25538946372))

_2026-05-08 05:37 UTC_

- fix: nav bar blur on Android 12+ and toggleable performance mode (48ef288)
- Update CONTRIBUTING.md (121e0df)


## Alpha 1.317 (Build [#25](https://github.com/Space4414/Tsuki/actions/runs/25531665198))

_2026-05-08 01:36 UTC_

- Update CONTRIBUTING.md (121e0df)
- ci: support manual [Unreleased] release notes in CHANGELOG.md (654aa2f)
- brand: add Tsuki Project badge to README and release footers (e8d9c6e)


## Stable 1.4.4 (Build [#3](https://github.com/Space4414/Tsuki/actions/runs/25501741547))

_2026-05-07 14:22 UTC_

- ci: support manual [Unreleased] release notes in CHANGELOG.md (654aa2f)
- brand: add Tsuki Project badge to README and release footers (e8d9c6e)
- ci: replace bare #N build refs with Tsuki CI run links (487dee5)
- fix: correct 3 remaining update-checker bugs for stable APK (861743b)
- fix: stable channel now matches stable-latest CI tag (07b77d6)
- fix: add LEGACY_SYNC_ACCOUNT_TYPE BuildConfig field to all flavors (f6130b8)
- feat: sync health worker + in-app update banner (6ecbabe)
- feat: fallback migration banner detection via had_sync_account flag (57a3f45)
- feat: write had_sync_account flag in SyncController for migration fallback detection (a770326)
- feat: call removeLegacySyncAccount before firing migration banner (ea24cf0)
- feat: show sync migration Snackbar in MainActivity (a8e2a12)
- feat: fire onShowSyncMigrationBanner event in MainViewModel init (456e135)
- fix: migrate Stable flavor authorities to com.space4414.tsuki branding (c9c14d7)
- fix: give Beta flavor unique ContentProvider authorities and account type (98550b9)
- fix: give Alpha flavor unique ContentProvider authorities and account type (8c28af5)


## Alpha 1.314 (Build [#24](https://github.com/Space4414/Tsuki/actions/runs/25485244590))

_2026-05-07 08:38 UTC_

- ci: support manual [Unreleased] release notes in CHANGELOG.md (654aa2f)
- brand: add Tsuki Project badge to README and release footers (e8d9c6e)


## Alpha 1.312 (Build [#23](https://github.com/Space4414/Tsuki/actions/runs/25484797825))

_2026-05-07 08:28 UTC_

- brand: add Tsuki Project badge to README and release footers (e8d9c6e)


## Alpha 1.309 (Build #21)

_2026-05-07 08:11 UTC_

- fix: correct 3 remaining update-checker bugs for stable APK (861743b)
- fix: stable channel now matches stable-latest CI tag (07b77d6)


## Alpha 1.307 (Build #20)

_2026-05-07 03:31 UTC_

- fix: stable channel now matches stable-latest CI tag (07b77d6)
- fix: add LEGACY_SYNC_ACCOUNT_TYPE BuildConfig field to all flavors (f6130b8)
- feat: sync health worker + in-app update banner (6ecbabe)
- feat: fallback migration banner detection via had_sync_account flag (57a3f45)
- feat: write had_sync_account flag in SyncController for migration fallback detection (a770326)
- feat: call removeLegacySyncAccount before firing migration banner (ea24cf0)


## Stable v1.4.3 (Build #2)

_2026-05-07 02:10 UTC_

- fix: add LEGACY_SYNC_ACCOUNT_TYPE BuildConfig field to all flavors (f6130b8)
- feat: sync health worker + in-app update banner (6ecbabe)
- feat: fallback migration banner detection via had_sync_account flag (57a3f45)
- feat: write had_sync_account flag in SyncController for migration fallback detection (a770326)
- feat: call removeLegacySyncAccount before firing migration banner (ea24cf0)
- feat: show sync migration Snackbar in MainActivity (a8e2a12)
- feat: fire onShowSyncMigrationBanner event in MainViewModel init (456e135)
- fix: migrate Stable flavor authorities to com.space4414.tsuki branding (c9c14d7)
- fix: give Beta flavor unique ContentProvider authorities and account type (98550b9)
- fix: give Alpha flavor unique ContentProvider authorities and account type (8c28af5)
- ci: add draft mode input to Stable workflow (2166317)
- ci: add draft mode input to Beta workflow (95b6c91)
- ci: add release_notes input to Beta workflow (cff53c4)
- ci: add release_notes input to Stable workflow (87ab119)


## Alpha 1.304 (Build #19)

_2026-05-07 01:33 UTC_

- fix: add LEGACY_SYNC_ACCOUNT_TYPE BuildConfig field to all flavors (f6130b8)
- feat: sync health worker + in-app update banner (6ecbabe)
- feat: fallback migration banner detection via had_sync_account flag (57a3f45)
- feat: write had_sync_account flag in SyncController for migration fallback detection (a770326)
- feat: call removeLegacySyncAccount before firing migration banner (ea24cf0)
- feat: show sync migration Snackbar in MainActivity (a8e2a12)
- feat: fire onShowSyncMigrationBanner event in MainViewModel init (456e135)


## Alpha 1.294 (Build #11)

_2026-05-07 00:54 UTC_

- fix: give Beta flavor unique ContentProvider authorities and account type (98550b9)
- fix: give Alpha flavor unique ContentProvider authorities and account type (8c28af5)


## Stable 1.4.2 (Build #1)

_2026-05-07 00:29 UTC_

- ci: add draft mode input to Stable workflow (2166317)
- ci: add draft mode input to Beta workflow (95b6c91)
- ci: add release_notes input to Beta workflow (cff53c4)
- ci: add release_notes input to Stable workflow (87ab119)


## Alpha 1.289 (Build #8)

_2026-05-06 18:43 UTC_

- ci: add draft mode input to Beta workflow (95b6c91)


## Alpha 1.286 (Build #6)

_2026-05-06 18:30 UTC_

- ci: add release_notes input to Stable workflow (87ab119)


## Alpha 1.281 (Build #2)

_2026-05-06 18:05 UTC_

- ci: add build-beta.yml — manual-only Beta builds (5556b38)
- ci: add build-alpha.yml — auto-builds Alpha on every push (4e7d2d6)
- fix: restore com.space4414.tsuki base ID for alpha and beta flavors (e46978f)


## Stable 1.278 (Build #228)

_2026-05-06 17:55 UTC_

- fix: restore com.space4414.tsuki base ID for alpha and beta flavors (e46978f)
- fix: update notifications + faster chapter checks (7d09391)


## Beta 1.276 (Build #227)

_2026-05-06 16:02 UTC_

- fix: update notifications + faster chapter checks (7d09391)


## Alpha 1.273 (Build #225)

_2026-05-06 13:37 UTC_

- Update build.yml (ed24307)
- fix: stable signing key + arm32 APK naming for Huawei P9 Lite (4e5a894)


## Alpha 1.271 (Build #224)

_2026-05-06 09:04 UTC_

- fix: stable signing key + arm32 APK naming for Huawei P9 Lite (4e5a894)


## Beta 1.267 (Build #221)

_2026-05-06 08:23 UTC_

- fix(flavors): change alpha/beta applicationIds to avoid MIUI install conflict (f2bc817)
- fix(ci): fix release.yml top-level YAML indentation; exclude floating tags from trigger (71c88b0)


## Beta 1.265 (Build #220)

_2026-05-06 07:50 UTC_

- fix(ci): fix release.yml top-level YAML indentation; exclude floating tags from trigger (71c88b0)
- fix(strings): escape apostrophe in whats_new_in (What\'s new in %s) (43196da)
- fix(whats-new): remove conflicting onCreateView; onCreateDialog+setView() is sufficient (dc701f1)
- fix(update): strip accidental 2-space over-indentation from entire file (71ffbd7)
- fix(strings): escape apostrophe in whats_new_in; fix indentation of new strings (82667ea)


## Beta 1.263 (Build #219)

_2026-05-06 07:20 UTC_

- fix(strings): escape apostrophe in whats_new_in (What\'s new in %s) (43196da)
- fix(whats-new): remove conflicting onCreateView; onCreateDialog+setView() is sufficient (dc701f1)
- fix(update): strip accidental 2-space over-indentation from entire file (71ffbd7)
- fix(strings): escape apostrophe in whats_new_in; fix indentation of new strings (82667ea)


## Stable 1.248 (Build #206)

_2026-05-06 07:01 UTC_

- build: add UPDATE_CHANNEL and RELEASES_URL buildConfigFields per productFlavor (41fb80b)


## Alpha 1.241 (Build #200)

_2026-05-06 06:47 UTC_

- feat(icons): alpha flavor uses amber background to distinguish from stable (32a5d1f)
- fix(notifications): BigPictureStyle with cover image; InboxStyle kept for group summary (1e5109e)


## Stable 1.233 (Build #193)

_2026-05-06 06:24 UTC_

- ci: release all three flavor variants in matrix (1cdb30a)
- ci: build all three flavor variants separately in matrix (2cf71fe)
- build: add alpha/beta/stable productFlavors; remove alpha buildType (2421d47)
- feat(customsource): comprehensive custom source improvements (4ae720d)
- refactor: rename applicationId from space4414.tsuki to com.space4414.tsuki (7d03294)
- fix: resolve 7 compile errors + expand fingerprint probes to 17 CMS families (f1efbc0)
- fix: source name always from user input; add Madara fingerprint probe (1c810e6)
- feat: API fingerprinting + domain override for truly new Kotatsu-compatible sites (c91b7d4)
- feat: Kotatsu parser auto-match + genre filters for Madara/Themesia/MangaStream (4722e7c)
- feat(custom-sources): Edit Source screen (997a0c0)
- fix(cms-detector): remove escaped quotes that broke Kotlin syntax (2cd3645)
- feat(custom-sources): 4 new parsers, label consistency, detected-as toast (ef1e913)
- fix(custom-sources): exhaustive when + add CMS auto-detect feature (d1041a3)
- feat(custom-sources): add 5 new CMS parsers for custom sources (98bbc16)
- feat(import-export): add import/export string resources (67f02be)
- feat(import-export): add import/export UI (file picker + menu) to CustomSourcesSettingsFragment (a3b4fb4)
- feat(import-export): add opt_custom_sources menu with import/export actions (6f7f2ec)
- feat(import-export): expose exportSourcesJson() and importSourcesJson() in CustomSourceViewModel (b73e9ec)
- feat(import-export): add exportJson() and importJson() to CustomSourcesRepository (61114d7)
- fix: guard viewBinding in BrowserActivity.onStop to prevent crash when WebView unavailable (56c85a1)
- fix: fixProtocol on String? receiver in GenkanHtmlParser (a8258a8)
- fix: fixProtocol on String? receiver in MadaraHtmlParser (973cf99)
- feat: open GENKAN sources as list view in CustomSourcesSettingsFragment (c51341c)
- feat: add GENKAN URL hint in AddCustomSourceSheet (7549988)
- feat: dispatch GENKAN type to GenkanHtmlParser in CustomMangaRepository (f274b80)
- feat: add GENKAN enum to CustomSourceType (c5e2c7e)
- feat: add Genkan scanlation CMS auto-parser (GenkanHtmlParser) (200b829)
- feat: open MADARA sources as list view in CustomSourcesSettingsFragment (0f87d18)
- feat: add MADARA URL hint in AddCustomSourceSheet (8b78d46)
- feat: dispatch MADARA type to MadaraHtmlParser in CustomMangaRepository (f6a9ab4)
- feat: add MADARA enum to CustomSourceType (f48ec7f)
- feat: add WordPress Madara auto-parser (MadaraHtmlParser) (9ec6fb3)
- feat(customsource): add saveLastUrl/getLastUrl to CustomSourcesRepository (6802d52)
- feat(browser): remember last visited URL per WebView custom source (5806e9c)
- fix(explore): WebView custom sources now open BrowserActivity on tap (c77afa8)
- remove: search bar blur effect only (keep transparent search bar toggle) (e90e4ff)
- fix: glassy explore buttons, search bar blur fix, transparent search bar toggle (aa6f428)


## Alpha-1.229 (Build #190)

_2026-05-06 00:35 UTC_

- feat(customsource): comprehensive custom source improvements (4ae720d)
- refactor: rename applicationId from space4414.tsuki to com.space4414.tsuki (7d03294)


## Alpha-1.227 (Build #189)

_2026-05-06 00:17 UTC_

- refactor: rename applicationId from space4414.tsuki to com.space4414.tsuki (7d03294)
- fix: resolve 7 compile errors + expand fingerprint probes to 17 CMS families (f1efbc0)
- fix: source name always from user input; add Madara fingerprint probe (1c810e6)
- feat: API fingerprinting + domain override for truly new Kotatsu-compatible sites (c91b7d4)
- feat: Kotatsu parser auto-match + genre filters for Madara/Themesia/MangaStream (4722e7c)


## Alpha-1.225 (Build #188)

_2026-05-05 17:24 UTC_

- fix: resolve 7 compile errors + expand fingerprint probes to 17 CMS families (f1efbc0)
- fix: source name always from user input; add Madara fingerprint probe (1c810e6)
- feat: API fingerprinting + domain override for truly new Kotatsu-compatible sites (c91b7d4)
- feat: Kotatsu parser auto-match + genre filters for Madara/Themesia/MangaStream (4722e7c)
- feat(custom-sources): Edit Source screen (997a0c0)


## Alpha-1.220 (Build #184)

_2026-05-05 12:34 UTC_

- feat(custom-sources): Edit Source screen (997a0c0)
- fix(cms-detector): remove escaped quotes that broke Kotlin syntax (2cd3645)
- feat(custom-sources): 4 new parsers, label consistency, detected-as toast (ef1e913)


## Alpha-1.218 (Build #183)

_2026-05-05 12:18 UTC_

- fix(cms-detector): remove escaped quotes that broke Kotlin syntax (2cd3645)
- feat(custom-sources): 4 new parsers, label consistency, detected-as toast (ef1e913)
- fix(custom-sources): exhaustive when + add CMS auto-detect feature (d1041a3)
- feat(custom-sources): add 5 new CMS parsers for custom sources (98bbc16)


## Alpha-1.215 (Build #181)

_2026-05-05 11:35 UTC_

- fix(custom-sources): exhaustive when + add CMS auto-detect feature (d1041a3)
- feat(custom-sources): add 5 new CMS parsers for custom sources (98bbc16)


## Alpha-1.208 (Build #175)

_2026-05-05 07:36 UTC_

- feat(import-export): add exportJson() and importJson() to CustomSourcesRepository (61114d7)
- fix: guard viewBinding in BrowserActivity.onStop to prevent crash when WebView unavailable (56c85a1)
- fix: fixProtocol on String? receiver in GenkanHtmlParser (a8258a8)
- fix: fixProtocol on String? receiver in MadaraHtmlParser (973cf99)
- feat: open GENKAN sources as list view in CustomSourcesSettingsFragment (c51341c)
- feat: add GENKAN URL hint in AddCustomSourceSheet (7549988)
- feat: dispatch GENKAN type to GenkanHtmlParser in CustomMangaRepository (f274b80)
- feat: add GENKAN enum to CustomSourceType (c5e2c7e)
- feat: add Genkan scanlation CMS auto-parser (GenkanHtmlParser) (200b829)
- feat: open MADARA sources as list view in CustomSourcesSettingsFragment (0f87d18)
- feat: add MADARA URL hint in AddCustomSourceSheet (8b78d46)
- feat: dispatch MADARA type to MadaraHtmlParser in CustomMangaRepository (f6a9ab4)
- feat: add MADARA enum to CustomSourceType (f48ec7f)
- feat: add WordPress Madara auto-parser (MadaraHtmlParser) (9ec6fb3)


## Alpha-1.205 (Build #173)

_2026-05-05 07:12 UTC_

- fix: fixProtocol on String? receiver in GenkanHtmlParser (a8258a8)
- fix: fixProtocol on String? receiver in MadaraHtmlParser (973cf99)
- feat: open GENKAN sources as list view in CustomSourcesSettingsFragment (c51341c)
- feat: add GENKAN URL hint in AddCustomSourceSheet (7549988)
- feat: dispatch GENKAN type to GenkanHtmlParser in CustomMangaRepository (f274b80)
- feat: add GENKAN enum to CustomSourceType (c5e2c7e)
- feat: add Genkan scanlation CMS auto-parser (GenkanHtmlParser) (200b829)
- feat: open MADARA sources as list view in CustomSourcesSettingsFragment (0f87d18)
- feat: add MADARA URL hint in AddCustomSourceSheet (8b78d46)
- feat: dispatch MADARA type to MadaraHtmlParser in CustomMangaRepository (f6a9ab4)
- feat: add MADARA enum to CustomSourceType (f48ec7f)
- feat: add WordPress Madara auto-parser (MadaraHtmlParser) (9ec6fb3)
- feat(customsource): add saveLastUrl/getLastUrl to CustomSourcesRepository (6802d52)
- feat(browser): remember last visited URL per WebView custom source (5806e9c)


## Alpha-1.192 (Build #161)

_2026-05-05 05:52 UTC_

- feat(customsource): add saveLastUrl/getLastUrl to CustomSourcesRepository (6802d52)
- feat(browser): remember last visited URL per WebView custom source (5806e9c)
- fix(explore): WebView custom sources now open BrowserActivity on tap (c77afa8)


## Alpha-1.189 (Build #159)

_2026-05-05 05:31 UTC_

- fix(explore): WebView custom sources now open BrowserActivity on tap (c77afa8)
- remove: search bar blur effect only (keep transparent search bar toggle) (e90e4ff)


## Alpha-1.187 (Build #158)

_2026-05-05 04:26 UTC_

- remove: search bar blur effect only (keep transparent search bar toggle) (e90e4ff)
- fix: glassy explore buttons, search bar blur fix, transparent search bar toggle (aa6f428)


## Alpha-1.185 (Build #157)

_2026-05-05 00:11 UTC_

- fix: glassy explore buttons, search bar blur fix, transparent search bar toggle (aa6f428)


## Alpha-1.183 (Build #156)

_2026-05-04 10:54 UTC_



## Alpha-1.181 (Build #154)

_2026-05-04 10:37 UTC_

- feat(perf): add pref_performance.xml with blur fps/quality/idle-skip settings (f5fc96c)
- feat(perf): add Performance entry to root settings menu (5a08a12)
- feat(perf): add Performance settings string resources (2a78ef8)
- feat(perf): wire blur performance settings (fps, quality, idle-skip) in applyBarBlur (4503ac8)
- feat(perf): add blurFps, blurCaptureQuality, isBlurIdleSkipEnabled prefs (a4b1e3b)
- feat(perf): add setFrameRate/setCaptureQuality/setIdleSkip to BlurBehindView (f290ca6)
- feat: apply blur tint in applyBarBlur() — frosted-glass white overlay with per-bar opacity setting (6638c57)
- feat: add PercentSummaryProvider for blur tint sliders in AppearanceSettingsFragment (662a8eb)
- feat: add tint opacity sliders for nav/search blur in Appearance settings (7394f52)
- feat: add nav_bar_blur_tint + search_bar_blur_tint string resources (dc8e97f)
- feat: add navBarBlurTintAlpha + searchBarBlurTintAlpha prefs (default 30%) (1ac7f83)
- feat: add white frosted-glass tint overlay to BlurBehindView (setBlurTint 0-100) (356a16d)


## Alpha-1.170 (Build #144)

_2026-05-04 10:18 UTC_

- feat: add navBarBlurTintAlpha + searchBarBlurTintAlpha prefs (default 30%) (1ac7f83)
- feat: add white frosted-glass tint overlay to BlurBehindView (setBlurTint 0-100) (356a16d)
- fix: use root CoordinatorLayout as blur source so background image is captured (fixes invisible blur) (9f939eb)
- fix: hide self during source.draw() so blur captures full background without recursion (22322bd)


## Alpha-1.166 (Build #141)

_2026-05-04 10:05 UTC_

- fix: hide self during source.draw() so blur captures full background without recursion (22322bd)


## Alpha-1.159 (Build #135)

_2026-05-04 09:46 UTC_

- fix: transparent background + invisible-by-default on BlurBehindViews (fixes black shadow) (552b927)
- fix: move applyBarBlur() inside MainActivity class (was prepended before package declaration causing KSP build failure) (654b307)


## Alpha-1.157 (Build #134)

_2026-05-04 07:59 UTC_

- fix: move applyBarBlur() inside MainActivity class (was prepended before package declaration causing KSP build failure) (654b307)


## Alpha-1.150 (Build #127)

_2026-05-04 06:59 UTC_

- feat: add searchBlurView and navBlurView to activity_main layout (f3d2ce8)
- feat: add BlurBehindView for real-time frosted-glass blur effect (f6f3238)
- Update constants.xml (7900d7a)


## Alpha-1.147 (Build #125)

_2026-05-04 06:18 UTC_

- Update constants.xml (7900d7a)


## Alpha-1.138 (Build #118)

_2026-05-04 03:34 UTC_

- feat: add transparent_nav_bar string resources (a67e941)
- feat: add Transparent Navigation Bar toggle to Appearance settings (15c4d1b)


## Alpha-1.135 (Build #116)

_2026-05-04 00:36 UTC_



## Alpha-1.132 (Build #113)

_2026-05-04 00:00 UTC_

- fix: change AniList OAuth redirect URI from futon:// to tsuki:// (7704959)
- Update README.md (9e36e24)


## Alpha-1.130 (Build #112)

_2026-05-03 17:58 UTC_

- Update README.md (9e36e24)
- Update constants.xml (277f278)


## Alpha-1.128 (Build #111)

_2026-05-03 17:46 UTC_

- Update constants.xml (277f278)
- fix: add glass_search_fill_amoled base declaration to values/colors.xml (41176ed)
- fix: restore glass SearchBar transparency; fix AMOLED black-box (f5ec7c1)
- fix: restore glass SearchBar; fix AMOLED black-box via theme style (0fcc5b1)


## Alpha-1.126 (Build #110)

_2026-05-03 12:06 UTC_

- fix: add glass_search_fill_amoled base declaration to values/colors.xml (41176ed)
- fix: restore glass SearchBar transparency; fix AMOLED black-box (f5ec7c1)
- fix: restore glass SearchBar; fix AMOLED black-box via theme style (0fcc5b1)
- fix: AMOLED SearchBar black rectangle — pill drawable instead of backgroundTint (7426d50)


## Alpha-1.122 (Build #107)

_2026-05-03 11:18 UTC_

- fix: AMOLED SearchBar black rectangle — pill drawable instead of backgroundTint (7426d50)
- fix: revert menuIconEnabled (unsupported attr), fix 3-dot via MainMenuProvider (2942daa)
- fix: 5 bugs — alpha-only pre-releases, Tsuki α name, book icon notification, no overflow 3-dot in SearchBar, explicit alpha/nightly sourceSets (d5b68f0)


## Alpha-1.120 (Build #106)

_2026-05-03 10:52 UTC_

- fix: revert menuIconEnabled (unsupported attr), fix 3-dot via MainMenuProvider (2942daa)
- fix: 5 bugs — alpha-only pre-releases, Tsuki α name, book icon notification, no overflow 3-dot in SearchBar, explicit alpha/nightly sourceSets (d5b68f0)
- feat: fix notifications, OAuth, update alerts, alpha build (f96ffb9)


## Alpha-1.117 (Build #104)

_2026-05-03 10:18 UTC_

- feat: fix notifications, OAuth, update alerts, alpha build (f96ffb9)
- fix: Explore tab background not showing (1495611)


## Alpha-1.115 (Build #103)

_2026-05-03 08:30 UTC_

- fix: Explore tab background not showing (1495611)
- feat: random bg rotation for Favourites, latest cover for Feed, suggestion cover for Explore (32402b0)


## Alpha-1.113 (Build #102)

_2026-05-03 08:02 UTC_

- feat: random bg rotation for Favourites, latest cover for Feed, suggestion cover for Explore (32402b0)
- fix: smooth RS blur, remove double-dim, glass chapter sheet, slider % (48dca80)


## Alpha-1.111 (Build #101)

_2026-05-03 06:52 UTC_

- fix: smooth RS blur, remove double-dim, glass chapter sheet, slider % (48dca80)
- fix: remove stale action_downloads/incognito/settings refs from MainMenuProvider (cf9f6c9)
- fix: 6 UI bugs — seamless bg, heavy blur on API24, no 3-dot overflow, floating SearchBar, incognito btn, blur slider value (b56bcd9)


## Alpha-1.109 (Build #100)

_2026-05-03 06:05 UTC_

- fix: remove stale action_downloads/incognito/settings refs from MainMenuProvider (cf9f6c9)
- fix: 6 UI bugs — seamless bg, heavy blur on API24, no 3-dot overflow, floating SearchBar, incognito btn, blur slider value (b56bcd9)
- feat: Dantotsu-style full-screen bg, blur slider, glass icon buttons, activity-level backdrop (3116d43)


## Alpha-1.106 (Build #98)

_2026-05-03 04:24 UTC_

- feat: Dantotsu-style full-screen bg, blur slider, glass icon buttons, activity-level backdrop (3116d43)
- feat: Tsuki title, adaptive glass search bar, fix nav pill height (af0bf92)


## Alpha-1.104 (Build #97)

_2026-05-03 00:22 UTC_

- feat: Tsuki title, adaptive glass search bar, fix nav pill height (af0bf92)
- fix: remove invalid indicatorHeight/indicatorColor attrs from BottomNav style\n\nMaterial3Expressive NavigationBarView does not expose indicatorHeight or\nindicatorColor as style attributes (they are not declared in the library's\nattrs.xml under those names). Removing them fixes the processReleaseResources\nAAP2 link failure. The pill outline-clip (ViewOutlineProvider) already prevents\nthe active indicator from overflowing the pill boundary. (6ad0b75)
- fix: glass nav centering, indicator clip, glass search bar, consistent glass\n\n  - SearchBar: permanent glass dark tint (@color/glass_nav_fill) + white stroke\n    foreground (fg_glass_stroke_pill.xml) — matches pill nav on ALL tabs\n  - BottomNav: android:clipToOutline + programmatic pill-shaped ViewOutlineProvider\n    so the Material active indicator is clipped inside the pill boundary (no\n    more indicator bleeding over the pill edge)\n  - BottomNav: android:paddingTop=6dp — pushes items/indicator into the pill's\n    safe zone away from the rounded caps\n  - Widget.Tsuki.BottomNav style: indicatorHeight=36dp, itemPadding 6dp top/bottom,\n    minHeight=64dp, indicatorColor=chip_teal_fill — items stay centered in pill\n  - themes.xml: bottomNavigationStyle → Widget.Tsuki.BottomNav (was Material3Expressive\n    base which had no padding/size constraints for our pill shape)\n  - updateBarsForBackground: removed backgroundTintList overrides that were\n    setting nav/search to solid black (#B4000000) on bg-image tabs (killed\n    the glass shimmer) and to null on other tabs (reverted to surface color);\n    now both bars keep their drawable look at all times — only alpha changes\n  - Remove unused ColorStateList + Color imports (523a0bf)


## Alpha-1.102 (Build #96)

_2026-05-02 23:40 UTC_

- fix: remove invalid indicatorHeight/indicatorColor attrs from BottomNav style\n\nMaterial3Expressive NavigationBarView does not expose indicatorHeight or\nindicatorColor as style attributes (they are not declared in the library's\nattrs.xml under those names). Removing them fixes the processReleaseResources\nAAP2 link failure. The pill outline-clip (ViewOutlineProvider) already prevents\nthe active indicator from overflowing the pill boundary. (6ad0b75)
- fix: glass nav centering, indicator clip, glass search bar, consistent glass\n\n  - SearchBar: permanent glass dark tint (@color/glass_nav_fill) + white stroke\n    foreground (fg_glass_stroke_pill.xml) — matches pill nav on ALL tabs\n  - BottomNav: android:clipToOutline + programmatic pill-shaped ViewOutlineProvider\n    so the Material active indicator is clipped inside the pill boundary (no\n    more indicator bleeding over the pill edge)\n  - BottomNav: android:paddingTop=6dp — pushes items/indicator into the pill's\n    safe zone away from the rounded caps\n  - Widget.Tsuki.BottomNav style: indicatorHeight=36dp, itemPadding 6dp top/bottom,\n    minHeight=64dp, indicatorColor=chip_teal_fill — items stay centered in pill\n  - themes.xml: bottomNavigationStyle → Widget.Tsuki.BottomNav (was Material3Expressive\n    base which had no padding/size constraints for our pill shape)\n  - updateBarsForBackground: removed backgroundTintList overrides that were\n    setting nav/search to solid black (#B4000000) on bg-image tabs (killed\n    the glass shimmer) and to null on other tabs (reverted to surface color);\n    now both bars keep their drawable look at all times — only alpha changes\n  - Remove unused ColorStateList + Color imports (523a0bf)
- fix: glass UI visibility and API 23 compat for Android 7+\n\n  - glass_panel_fill: #14000000 (8% black, invisible) → #33FFFFFF (20% white,\n    visible frosted panel on any background colour)\n  - glass_panel_gradient_start/end: black-tinted → white-based (#4DFFFFFF/#1AFFFFFF)\n  - night overrides: same fix — white-based so panels show on dark artwork\n  - glass_stroke: #26FFFFFF (15%) → #66FFFFFF (40%) — brighter rim highlight\n  - glass_nav_fill: near-opaque teal-white → #D9000000 (85% dark pill)\n  - chip_teal_fill: darkened to #332DD4BF (20% teal) for legibility\n  - bg_glass_panel.xml: add solid white base layer + top-gloss gradient\n  - bg_bottom_nav_pill.xml: add top shimmer gradient for glass depth\n  - New bg_teal_glow.xml: concentric teal rings to simulate FAB glow halo\n  - activity_main: layout_marginHorizontal → marginStart + marginEnd\n    (marginHorizontal is API 26+, minSdk is 23 — fixes pill nav on Android 7)\n  - activity_main: FAB elevation 10dp for shadow depth + marginHorizontal fix\n  - GlassEffectHelper: add blurImageView() — fast downscale-upscale blur for\n    API 23-30 (API 31+ still uses hardware RenderEffect)\n  - DetailsActivity: call blurImageView via view.post{} after loadCover() (5b92f4d)


## Alpha-1.99 (Build #94)

_2026-05-02 18:48 UTC_

- fix: glass UI visibility and API 23 compat for Android 7+\n\n  - glass_panel_fill: #14000000 (8% black, invisible) → #33FFFFFF (20% white,\n    visible frosted panel on any background colour)\n  - glass_panel_gradient_start/end: black-tinted → white-based (#4DFFFFFF/#1AFFFFFF)\n  - night overrides: same fix — white-based so panels show on dark artwork\n  - glass_stroke: #26FFFFFF (15%) → #66FFFFFF (40%) — brighter rim highlight\n  - glass_nav_fill: near-opaque teal-white → #D9000000 (85% dark pill)\n  - chip_teal_fill: darkened to #332DD4BF (20% teal) for legibility\n  - bg_glass_panel.xml: add solid white base layer + top-gloss gradient\n  - bg_bottom_nav_pill.xml: add top shimmer gradient for glass depth\n  - New bg_teal_glow.xml: concentric teal rings to simulate FAB glow halo\n  - activity_main: layout_marginHorizontal → marginStart + marginEnd\n    (marginHorizontal is API 26+, minSdk is 23 — fixes pill nav on Android 7)\n  - activity_main: FAB elevation 10dp for shadow depth + marginHorizontal fix\n  - GlassEffectHelper: add blurImageView() — fast downscale-upscale blur for\n    API 23-30 (API 31+ still uses hardware RenderEffect)\n  - DetailsActivity: call blurImageView via view.post{} after loadCover() (5b92f4d)
- feat: Structured Glass UI overhaul\n\n  - Add GlassEffectHelper.kt (API 31+ RenderEffect blur)\n  - Add drawable: bg_glass_panel, bg_bottom_nav_pill, bg_chip_teal, bg_scrim_dark\n  - Add glass color tokens: glass_teal #2DD4BF, glass_coral_red #FF6B6B,\n    glass_stroke #26FFFFFF, glass_panel_fill/gradient, glass_nav_fill,\n    chip_teal_fill, glass_scrim; night overrides in values-night/colors.xml\n  - Add Widget.Tsuki.GlassPanel, Chip.TealGlass, Button.ContinueTeal styles\n  - activity_main: floating pill BottomNav (12dp margins, glass pill bg),\n    FAB backgroundTint=glass_teal\n  - activity_details: alpha 0.4→0.5 on blur bg, add 40% black scrim layer\n  - layout_details_table: card_details → GlassPanel, progress tint=glass_teal\n  - item_scrobbling_info: GlassPanel card, teal icon bg/on_glass_teal tint\n  - DetailsActivity: import & call GlassEffectHelper.applyBlurBackground (122ab35)


## Alpha-1.97 (Build #93)

_2026-05-02 17:51 UTC_

- feat: Structured Glass UI overhaul\n\n  - Add GlassEffectHelper.kt (API 31+ RenderEffect blur)\n  - Add drawable: bg_glass_panel, bg_bottom_nav_pill, bg_chip_teal, bg_scrim_dark\n  - Add glass color tokens: glass_teal #2DD4BF, glass_coral_red #FF6B6B,\n    glass_stroke #26FFFFFF, glass_panel_fill/gradient, glass_nav_fill,\n    chip_teal_fill, glass_scrim; night overrides in values-night/colors.xml\n  - Add Widget.Tsuki.GlassPanel, Chip.TealGlass, Button.ContinueTeal styles\n  - activity_main: floating pill BottomNav (12dp margins, glass pill bg),\n    FAB backgroundTint=glass_teal\n  - activity_details: alpha 0.4→0.5 on blur bg, add 40% black scrim layer\n  - layout_details_table: card_details → GlassPanel, progress tint=glass_teal\n  - item_scrobbling_info: GlassPanel card, teal icon bg/on_glass_teal tint\n  - DetailsActivity: import & call GlassEffectHelper.applyBlurBackground (122ab35)
- fix: cover photo, adaptive bars, and tsuki:// OAuth scheme\n\n  - Add coverImage to ScrobblerUser; AniList fetches bannerImage,\n    Kitsu fetches coverImage; MAL/Shikimori fall back to avatar\n  - ScrobblerStorage updated to 5-line format (backward compatible)\n  - HistoryListViewModel, FavouritesListFragment, FeedFragment\n    use coverImage with avatar fallback for backgrounds\n  - MainActivity: adaptive transparent tint on SearchBar and\n    BottomNav when background image tab is active\n  - Redirect URIs updated futon:// -> tsuki://; tsuki:// scheme\n    handlers added to AndroidManifest alongside futon:// (cd7c97c)


## Alpha-1.95 (Build #92)

_2026-05-02 07:07 UTC_

- fix: cover photo, adaptive bars, and tsuki:// OAuth scheme\n\n  - Add coverImage to ScrobblerUser; AniList fetches bannerImage,\n    Kitsu fetches coverImage; MAL/Shikimori fall back to avatar\n  - ScrobblerStorage updated to 5-line format (backward compatible)\n  - HistoryListViewModel, FavouritesListFragment, FeedFragment\n    use coverImage with avatar fallback for backgrounds\n  - MainActivity: adaptive transparent tint on SearchBar and\n    BottomNav when background image tab is active\n  - Redirect URIs updated futon:// -> tsuki://; tsuki:// scheme\n    handlers added to AndroidManifest alongside futon:// (cd7c97c)
- fix: replace Futon splash logo with Tsuki crescent moon (Android 12+) (7064e1f)


## Alpha-1.93 (Build #91)

_2026-05-02 05:35 UTC_

- fix: replace Futon splash logo with Tsuki crescent moon (Android 12+) (7064e1f)
- chore: trigger clean post-refactor build [skip ci] (9dc492d)


## Alpha-1.91 (Build #90)

_2026-05-01 23:55 UTC_

- chore: trigger clean post-refactor build [skip ci] (9dc492d)


## Alpha-1.80 (Build #80)

_2026-05-01 23:44 UTC_

- fix: apply improvements to fragment_custom_sources.xml (16e6826)
- fix: apply improvements to AppearanceSettingsFragment.kt (cc22856)
- fix: apply improvements to SliderPreference.kt (88bfb0c)
- fix: remove .build() before .enqueueWith() in HistoryListFragment (308f221)
- fix: correct Coil3 API usage in HistoryListFragment (0be28d2)
- fix: decode keystore to app/ directory for Gradle signing config (1026200)
- fix: use GenericViewTarget + listener for Coil3 history background loading (e2a82b1)
- feat: custom sources instant refresh, badge fix, UI transparency, history background (1bee3b5)
- Update build.yml (7ede92d)
- UI overhaul (Dantotsu-style) + fix CI changelog push + auto-keystore in release.yml\n\nUI changes:\n- Deep violet/indigo accent color palette (dark theme now near-black with #0E0E13 bg)\n- Manga grid cards: title overlaid on cover art with gradient, MaterialCardView with 16dp corners\n- Cover corner radius increased to 16dp (large), 10dp (medium), 8dp (small)\n- Bottom sheets: 24dp corner radius\n- Navigation bar: transparent (true edge-to-edge)\n- Activity transitions: snappier fade+slide\n\nCI fix:\n- build.yml: git pull --rebase before changelog push to fix non-fast-forward rejection\n\nRelease workflow:\n- release.yml: auto-generates keystore with keytool if KEYSTORE_FILE secret not set\n- Supports both push-to-tag and workflow_dispatch triggers (ef7cec6)
- Rewrite release.yml: fix env var passing, per-ABI APKs, workflow_dispatch support (cc14739)
- Fix Discord RPC icon URL, update detection (prerelease->release), and WEBVIEW source browser launch\n\n- Fix app_icon_url path (was 404, now points to images/icon.png)\n- Set prerelease: false so updater detects new builds by default\n- Open in-app browser when tapping a WEBVIEW custom source instead of empty list (7bbeb24)


## Alpha-1.76 (Build #77)

_2026-05-01 11:28 UTC_

- fix: remove .build() before .enqueueWith() in HistoryListFragment (308f221)
- fix: correct Coil3 API usage in HistoryListFragment (0be28d2)
- fix: decode keystore to app/ directory for Gradle signing config (1026200)
- fix: use GenericViewTarget + listener for Coil3 history background loading (e2a82b1)
- feat: custom sources instant refresh, badge fix, UI transparency, history background (1bee3b5)
- Update build.yml (7ede92d)
- UI overhaul (Dantotsu-style) + fix CI changelog push + auto-keystore in release.yml\n\nUI changes:\n- Deep violet/indigo accent color palette (dark theme now near-black with #0E0E13 bg)\n- Manga grid cards: title overlaid on cover art with gradient, MaterialCardView with 16dp corners\n- Cover corner radius increased to 16dp (large), 10dp (medium), 8dp (small)\n- Bottom sheets: 24dp corner radius\n- Navigation bar: transparent (true edge-to-edge)\n- Activity transitions: snappier fade+slide\n\nCI fix:\n- build.yml: git pull --rebase before changelog push to fix non-fast-forward rejection\n\nRelease workflow:\n- release.yml: auto-generates keystore with keytool if KEYSTORE_FILE secret not set\n- Supports both push-to-tag and workflow_dispatch triggers (ef7cec6)
- Rewrite release.yml: fix env var passing, per-ABI APKs, workflow_dispatch support (cc14739)
- Fix Discord RPC icon URL, update detection (prerelease->release), and WEBVIEW source browser launch\n\n- Fix app_icon_url path (was 404, now points to images/icon.png)\n- Set prerelease: false so updater detects new builds by default\n- Open in-app browser when tapping a WEBVIEW custom source instead of empty list (7bbeb24)


## Alpha-1.69 (Build #71)

_2026-05-01 00:53 UTC_

- UI overhaul (Dantotsu-style) + fix CI changelog push + auto-keystore in release.yml\n\nUI changes:\n- Deep violet/indigo accent color palette (dark theme now near-black with #0E0E13 bg)\n- Manga grid cards: title overlaid on cover art with gradient, MaterialCardView with 16dp corners\n- Cover corner radius increased to 16dp (large), 10dp (medium), 8dp (small)\n- Bottom sheets: 24dp corner radius\n- Navigation bar: transparent (true edge-to-edge)\n- Activity transitions: snappier fade+slide\n\nCI fix:\n- build.yml: git pull --rebase before changelog push to fix non-fast-forward rejection\n\nRelease workflow:\n- release.yml: auto-generates keystore with keytool if KEYSTORE_FILE secret not set\n- Supports both push-to-tag and workflow_dispatch triggers (ef7cec6)
- Rewrite release.yml: fix env var passing, per-ABI APKs, workflow_dispatch support (cc14739)
- Fix Discord RPC icon URL, update detection (prerelease->release), and WEBVIEW source browser launch\n\n- Fix app_icon_url path (was 404, now points to images/icon.png)\n- Set prerelease: false so updater detects new builds by default\n- Open in-app browser when tapping a WEBVIEW custom source instead of empty list (7bbeb24)


## Alpha-1.67 (Build #68)

_2026-05-01 00:43 UTC_

- Rewrite release.yml: fix env var passing, per-ABI APKs, workflow_dispatch support (cc14739)
- Fix Discord RPC icon URL, update detection (prerelease->release), and WEBVIEW source browser launch\n\n- Fix app_icon_url path (was 404, now points to images/icon.png)\n- Set prerelease: false so updater detects new builds by default\n- Open in-app browser when tapping a WEBVIEW custom source instead of empty list (7bbeb24)
- Update README.md (a933454)
- Add files via upload (1976a4d)
- Delete metadata/en-US/images/icon.png (de8922e)


## Alpha-1.64 (Build #67)

_2026-04-30 23:48 UTC_

- Update README.md (a933454)
- Add files via upload (1976a4d)
- Delete metadata/en-US/images/icon.png (de8922e)


## Alpha-1.60 (Build #64)

_2026-04-30 17:03 UTC_

- Auto-generate CHANGELOG.md and use it as the release body (3276c27)
- Create the new-chapters notification channel at app start (1250373)
- Improve custom-source onboarding (2e8b062)
- Detect prereleases when checking for updates (ce9aa21)
- Add in-app Developer Mode toggle (cb3c223)
- Make debug builds appear as the real Tsuki app (1d85bad)
- Delete app/src/main/res/drawable/ic_launcher_moon_foreground.xml (911729d)
- Update ic_launcher_round.xml (1fb3fc2)
- Delete app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp (a9118ba)
- Delete app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp (159dab1)
- Add files via upload (ded6960)
- Add files via upload (1ebd846)
- Delete app/src/main/res/mipmap-xxhdpi/ic_launcher_round.webp (66dbb01)
- Delete app/src/main/res/mipmap-xxhdpi/ic_launcher.webp (5864093)
- Delete app/src/main/res/mipmap-xhdpi/ic_launcher_round.webp (547f5ec)
- Delete app/src/main/res/mipmap-xhdpi/ic_launcher.webp (2c2f2ea)
- Delete app/src/main/res/mipmap-mdpi/ic_launcher_round.webp (e4dfdcf)
- Delete app/src/main/res/mipmap-mdpi/ic_launcher.webp (1422263)
- Delete app/src/main/res/mipmap-hdpi/ic_launcher_round.webp (6ffb166)
- Delete app/src/main/res/mipmap-hdpi/ic_launcher.webp (31178f4)
- Add files via upload (278e4b6)
- Add files via upload (c2190ae)
- Add files via upload (7d110fd)
- Add files via upload (7070051)
- Add files via upload (c83d792)
- Add files via upload (39c49ab)
- Update constants.xml (fe97c7f)
- Update strings.xml (02158ff)
- Update AppUpdateActivity.kt (073bd84)
- Update strings.xml (abba09e)
- Update strings.xml (09be2cb)
- Update AppUpdateRepository.kt (a49dd8a)
- Update README.md (3787212)
- Update build.gradle (3694d35)
- Update build.yml (55272ac)
- Update build.yml (8c40938)
- Update CONTRIBUTING.md (cbdfa4b)
- Update README.md (c6b41cb)
- Inject CustomSourcesRepository in AppBackupAgent (9716b5a)
- Fix liftOnScroll attribute namespace in fragment_custom_sources (27633d8)
- Update AndroidManifest theme reference to Theme.Tsuki (665140f)
- Rename Futon -> Tsuki in style/theme identifiers (3820b7a)
- Rename futon_* color resources to tsuki_* (175e9b4)
- Make custom sources first-class in-app sources (930a80f)
- Rebrand Futon to Tsuki: silver crescent-moon icon, custom-source manager, ABI splits, Material animations, Arsveiled credit (c6ad0ea)
- Update themes.xml (067e094)
- Update build.gradle (ec97ee0)
- Update full_description.txt (5f974c6)
- Fix Kotlin compile errors: restore coverBackgroundAlpha, fix theme_name string refs (0328614)


# Changelog

All notable changes to this project are documented in this file.

The format is based on "Keep a Changelog" and follows semantic versioning where possible.

## [Unreleased]

### Tsuki rebrand & polish
- Renamed app to **Tsuki** with a new silver crescent‑moon adaptive icon
- New About section: rewritten copy, Space4414 source-code link.
- Discord Rich Presence text changed to "Watching Tsuki"
- Custom Sources: added a full management screen (list, open in WebView, delete) so user-added sources are now usable end-to-end
- Smooth fade & slide transitions added across activities and fragments
- All in-app icons normalized to Material 3 vector drawables
- APK size trimmed via per-ABI splits and tighter resource shrinking
- Removed unused agent / docs files left over from earlier Claude-AI iterations.

<!-- trigger-clean-build -->
