# SAM Edition 5.0

An unofficial modified Android launcher by SAM, built on Zalith Launcher 2 at commit 96d726a05d38dfb4d9e3e2811a6d203510c48482. This repository includes the Android application, native launcher code, bundled ARM64 Java runtimes, control layouts and the build workflow. The Minecraft game itself is obtained separately.

## Install and play

1. Open this repository’s Releases page on an ARM64 Android 8 or newer device. Download SAM-Edition-V5.apk and open it with the Android package installer. Allow installation from the browser or file manager if Android asks.
2. Open SAM Edition and choose **Add player**. A local profile works with legitimately obtained game files for single-player and servers that accept offline profiles. Microsoft accounts use the engine’s device sign-in and Minecraft ownership checks. Microsoft authentication requires a build configured with the publisher’s approved OAUTH_CLIENT_ID.
3. Use **Get a version** or **Downloads** to select the game and loader, or select an existing authorized game directory in the version manager. Choose the instance and press **Play**. Use **Servers** to manage the selected instance’s server list.
4. Tap the profile on Home to change render scale, distance, particles and frame limit. The engine applies options when starting a game. Choose **Custom** to manage them manually. The first profile application copies options.txt to options.before-sam.txt beside the original. Game versions can ignore unsupported options.
5. Open **Touch layouts** to choose SAM Touch, its mirrored left-handed preset, or SAM D-pad. Edit a copy for custom positions and sizes. Use Jump and Sneak to ascend and descend where the game supports it. HUD toggles the control layers.

## Build

GitHub Actions uses the checked-in Gradle wrapper (9.5.0), JDK 21, the Android SDK, NDK 25.2.9519653 and cargo-ndk. The SDK levels are declared in each module. The Rust library currently needs all four Android Rust targets, even for a single-ABI APK. With those installed, run:

    bash gradlew :ZalithLauncher:assembleDebug -Darch=arm64

The **SAM Edition ARM64** workflow runs on main and by manual dispatch. It checks the package, minimum SDK, native ABI, signature and four Java runtime payloads before publishing a downloadable preview APK with a SHA-256 digest. Test builds use the Android debug signing identity of the builder. Preserve game data externally before switching to builds with a different signer. A stable production signing key is required for long-term in-place updates. Supply OAUTH_CLIENT_ID for Microsoft sign-in and CURSEFORGE_API_KEY for CurseForge access. Modrinth is an alternative built into the launcher.

## Verification and limitations

The upstream ARM64 CI succeeded for the pinned revision (run 46283011670). Fork build results are recorded separately under Actions. A package passing these checks still needs a physical-device test for game startup, touch, graphics, thermal behavior and performance. No device benchmark has been recorded. This is a development preview. Per-mod mobile-renderer certification, unattended crash recovery, byte-range download pause/resume, and full coverage of all requested game versions remain unverified. Never assume a desktop graphics mod works on a mobile renderer. No optimization mod bundle is installed automatically.

## License and credits

SAM Edition modifications by SAM. The upstream program is copyright MovTery and contributors. Native launch code derives from PojavLauncher. The repository retains its GPL license, source headers, upstream notices and the in-app credits. The English upstream README contains the component attribution table and additional distribution terms. The official project's proprietary agreements are excluded from this build.

[License](LICENSE) · [Upstream notices and dependencies](README_EN_US.md) · [Upstream project](https://github.com/ZalithLauncher/ZalithLauncher2)
