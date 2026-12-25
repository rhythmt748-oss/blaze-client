# Blaze Client Android

The Android target is intended to run the **existing Rust Blaze Client launcher**, not a separate Kotlin reimplementation.

## Current status

The current `app-debug.apk` workflow still builds the old Kotlin starter screen. It is not the Rust launcher and must not be presented as a finished Minecraft launcher.

The existing launcher UI and application state live in the Rust workspace, primarily:

- `packages/oneclient_app` — Freya UI, routes, components, launcher state and event handling.
- `packages/oneclient_core` and the other `oneclient_*` crates — launcher, account, install, content and Minecraft logic.

## Rust Android port

The Android target should reuse those crates and add an Android-specific Rust bootstrap. The desktop `packages/oneclient_app/src/main.rs` is not directly reusable as the Android entry point: it currently performs desktop CLI parsing, single-instance IPC, desktop window setup, and desktop process startup.

The port therefore needs to:

1. Add an Android Rust entry point using the Android activity integration supported by the selected Freya/winit version.
2. Extract shared launcher initialization from the desktop-only `main.rs` path so Android can initialize the same `AppState`, launcher services, event pump and router.
3. Add Android implementations or feature-gated replacements for desktop-only platform services (window lifecycle, file access, URL opening, dialogs, tray, IPC and updater behavior).
4. Build the Rust native library for Android ABIs with the Android NDK and package it into the APK.
5. Implement and test Android-compatible Java runtime management, Minecraft file installation, account flow, controls and game launching before calling the APK a functional Minecraft launcher.

Freya's Android support is experimental, so each integration step must be built and tested on an Android device or emulator. Do not advertise Minecraft launching as supported until that path has actually been verified.

## Build

The existing Gradle workflow currently builds only the Kotlin starter. A Rust-native APK workflow will replace it once the Rust Android entry point and native library packaging are implemented.
