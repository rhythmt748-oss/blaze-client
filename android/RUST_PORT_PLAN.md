# Rust-native Android port plan

## Goal

Run the same Blaze Client Rust application on Android by reusing the existing Freya UI, routes, state and launcher crates. Do not create a parallel Kotlin launcher UI.

## Architecture

- Keep `oneclient_app` as the shared launcher UI and application layer.
- Extract the reusable startup sequence currently embedded in `packages/oneclient_app/src/main.rs` into a library-level bootstrap that can be called by both desktop and Android entry points.
- Add an Android-specific Rust entry point and target configuration.
- Keep Android platform behavior behind target-specific implementations or traits rather than pretending desktop services exist on Android.
- Package the resulting native Rust library and assets into the Android APK.

## Required port work

1. **Startup separation:** move shared settings, data-directory, launcher-state, event-pump and Freya app initialization out of the desktop-only CLI/IPC startup path.
2. **Platform layer:** provide Android behavior for app-private storage, activity/window lifecycle, external URL opening, file selection/import, permissions, backgrounding and process shutdown. Disable or replace desktop tray, desktop IPC and desktop-only dialogs.
3. **Dependency audit:** gate or replace crates and features that assume desktop operating systems, including desktop file dialogs, clipboard integration, system portals, process inspection and updater/packager behavior.
4. **Freya integration:** wire the Android activity to the Rust/Freya entry point supported by the pinned Freya/winit versions; verify touch input, keyboard/IME, scaling, rendering and lifecycle.
5. **Minecraft runtime:** implement Android-compatible ARM64 Java runtime provisioning, game asset/library installation, authentication callback handling, filesystem layout, graphics backend and touch controls.
6. **CI:** install Android SDK/NDK and cargo-ndk, compile the Rust target(s), package the shared library into the APK, then run Gradle packaging and upload the artifact.
7. **Validation:** test install, first-run onboarding, sign-in, instance creation, version installation and game launch on supported Android hardware before claiming those features work.

## Current blockers

- The existing Android activity is a Kotlin starter that independently fetches the Mojang version manifest; it does not call Rust.
- The current desktop `main.rs` owns CLI parsing, single-instance IPC and desktop startup. It cannot simply be renamed to an Android entry point.
- `oneclient_app` depends on desktop-specific platform behavior that must be isolated or replaced.
- Freya Android support is experimental, so a successful native build alone will not prove the complete Minecraft launch path works.

## Completion rule

Do not label the APK a full Blaze Client Android launcher until the shared Rust UI and launcher services are running in the APK and the supported Minecraft installation/launch path has been verified.
