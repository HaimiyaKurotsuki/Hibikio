# Hibikio project handoff

This file is the short, current entry point for continuing work. See [`docs/README.md`](docs/README.md) for the documentation map, [`docs/TODO.md`](docs/TODO.md) for the active contributor checklist, and [`docs/PRODUCTION_READINESS_REVIEW.md`](docs/PRODUCTION_READINESS_REVIEW.md) for detailed reliability and release context.

## Current source snapshot — 2 December 2026

- Source version: **0.17.2**, version code **53** (`app/build.gradle.kts`). This identifies the source configuration only; it does not mean a release has been built, installed, or published.
- Production application ID: `com.haimiyakurotsuki.hibikio`.
- Debug application ID: `com.haimiyakurotsuki.hibikio.stage0`. Debug and production installs have separate app data.
- License: GPL-3.0-or-later. See [`LICENSE`](LICENSE) and [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

Check `git status` before editing so existing work is not overwritten. Historical stage, UI-refresh, and desktop-reference documents were removed to keep the repository's documentation focused on current development and maintenance.

## Product and architecture

Hibikio is an Android music player with YouTube discovery and playback, local audio, downloads, playlists, listening history, lyrics, and settings. It can also import Spotify saved tracks and playlists by matching them to playable YouTube Music catalog entries; it does not import Spotify audio. The Android app is the maintained project.

The modules separate provider-neutral models, YouTube access, persistence, playback, shared Compose design, and app features. The app is the composition root; the playback service owns the live player. See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) before moving code between modules.


## Set up and build

Follow [`README.md`](README.md) for SDK setup and build commands, and [`CONTRIBUTE.md`](CONTRIBUTE.md) for coding and review expectations. Android SDK platform 37 and Build Tools 36.0.0 are used by the current CI workflow. Keep `local.properties` and signing files outside version control.

The production signing configuration is expected at `~/.android/hibikio-release/signing.properties`. Keep the properties file and private key backed up securely and out of the repository. Production releases must preserve the production app ID and signing key, and use a version code greater than every production APK already distributed. See [`docs/updates/VERSIONING_AND_RELEASES.md`](docs/updates/VERSIONING_AND_RELEASES.md).

## Open work

The current review tracks device checks for interrupted downloads and release flows, performance profiling, an accessibility audit, lint-warning cleanup, and a gradual split of complex app wiring. The previous instrumentation install was blocked with `INSTALL_FAILED_USER_RESTRICTED`; no phone acceptance should be inferred from host tests or lint. See the [readiness review](docs/PRODUCTION_READINESS_REVIEW.md) and [TODO list](docs/TODO.md) for current status.

## Playlist sharing progress — 2 December 2026

- A versioned, self-contained `hibikio://playlist/v1/...` format now preserves a playlist name, every online song's YouTube identity and display metadata, and its order. Encoding and decoding enforce the same 512 KiB decoded and 262,144-character link bounds, and oversized playlists are rejected instead of producing a link that cannot be read.
- The Library now exposes **Share** in each ordinary playlist's overflow menu and detail header, and **Scan** beside **New playlist**. The share dialog shows a QR code when it fits, supports sharing that QR image, and includes copy and system-share link actions. The scanner uses Google Code Scanner, so Hibikio does not request camera permission. Incoming `hibikio://playlist/v1/...` links open an import confirmation before a new local playlist is created.
- Verification: after configuring the local Android SDK through the git-ignored `local.properties`, `:app:compileDebugKotlin`, the full host test suite, `:app:lintDebug`, and `:app:assembleDebug` pass, and a debug APK is produced. New unit tests cover link round-trips, embedded links, malformed and truncated input, oversized/hostile payloads, track-limit boundaries, and share preparation/import.
- No debug or release APK has been installed or exercised on a device in this pass; no release build was run. Remaining milestone: complete debug/device checks for generated/scanned QR codes, copied links, and a fresh-install deep-link launch. A verified `https` App Link still needs a domain controlled by Hibikio and a matching `assetlinks.json`; no domain is configured in this repository.

## Material 3 UI and UX refresh — 2 December 2026

- Milestone 1 complete: shared status surfaces now provide a title, explanation, recovery action, and polite accessibility announcement across discovery, search, and collection flows. Large windows can use a bounded 1120dp content region while compact and medium layouts retain the established 840dp reading width.
- Milestone 2 complete: Library and Settings share a calmer app-bar hierarchy; playlist and mix rows use the project shape and surface tokens; routine Library actions use a non-blocking snackbar; and Now Playing changes to an artwork-and-controls layout from 720dp wide while retaining the compact vertical experience on phones.
- Milestone 3 complete: the UI refresh has passed source-level checks for semantic headings, 48dp primary controls, polite status announcements, readable compact/expanded layouts, semantic color containers, and reduced-motion compatibility. `git diff --check` passes, and the debug build, host tests, and debug lint verification are recorded in the playlist sharing section above.
- The current UI direction, theme tokens, artwork accents, reduced-motion behavior, and navigation model remain the baseline for consistency. Device review should cover compact and wide windows, large text, TalkBack traversal, system bars, and both light and dark palettes before release.
- UI upgrade milestone 4 complete: Home now has a discovery-led title, supporting copy, and unified shelf headings; Search has a dedicated destination header, clear task guidance, and shared shape tokens for the query field and category filters. These changes retain the existing discovery data and navigation behavior.
- UI upgrade milestone 5 complete: Now Playing presents resolving and failure state in a readable semantic badge, while playlist details have a contextual header with back, share, visible song count, and a clearly named maintenance action.
- UI upgrade milestone 6 complete: Infinite Radio is now Home's primary discovery hero. It uses a responsive editorial arrangement, semantic surface roles, a recognisable station mark, and a single clear start action rather than a compact utility panel.
- UI upgrade milestone 7 complete: playlist browsing now stays as a one-column list on compact windows and becomes a balanced two-column browser from 640dp of available content width. Playlist opening and sharing behaviour are unchanged.
- UI upgrade milestone 8 complete: Home is rebuilt as a discovery feed. The Infinite Radio hero is now a tonal station card with a static waveform mark, concentric-ring decoration, compact and expanded layouts, a radio dial, and one clear **Start listening** action. The header uses a `DISCOVER` eyebrow, a bold page title, plain top actions, and a flame streak pill that fills with the tertiary container when active. Shelves adapt from two to five columns with captions under every card, personalised cards keep their feedback menu, and moods and genres moved below the shelves so artwork stays above the fold. Search entry is now a large circular surface with a labelled chevron. Verified in light, dark, 320dp, expanded, and 2× large-text Roborazzi renders; `HomeUiTest` passes.
- UI upgrade milestone 9 complete: Search keeps its title and guidance in the scroll, then pins the query field and category filters with sticky headers so results stay reachable. The category row uses 40dp check-marked filter chips. The empty state now explains what can be searched, offers four starting-point chips, and the recent-search list uses a lighter, named row with a clear remove action. Verified with the empty, results, and dark large-text renders; `SearchHostTest` passes.
- UI upgrade milestone 10 complete: Library separates its title from a pinned tab row, keeps the collection actions below the tabs, and replaces bare empty text with titled notices that offer **Find music** or **Clear filter**. The selected tab uses a quiet underline that does not compete with artwork. Now Playing simplifies its top bar to plain icons, reserves a stable track-details block, shows duration state in a semantic status badge, uses a straight high-contrast seek rail with a tall handle, and enlarges the transport targets while keeping every existing test tag. Verified in light, dark, large-text, and options-sheet renders; `LibraryUiTest`, `QueueScreenTest`, and `DesignFoundationTest` pass.
- The redesigned screens were inspected through rendered Compose output, not a physical device. TalkBack traversal, system bars, and real touch targets remain part of the device accessibility pass.

## Suggested reading order

1. [`README.md`](README.md) — app, setup, and modules.
2. [`CONTRIBUTE.md`](CONTRIBUTE.md) — local workflow and change expectations.
3. [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — dependency direction and runtime ownership.
4. [`docs/PRODUCTION_READINESS_REVIEW.md`](docs/PRODUCTION_READINESS_REVIEW.md) — current open work and known limits.
5. [`docs/TODO.md`](docs/TODO.md) — active follow-up checklist.
6. [`docs/PLAYBACK_GUIDE.md`](docs/PLAYBACK_GUIDE.md) — playback ownership and behavior.
