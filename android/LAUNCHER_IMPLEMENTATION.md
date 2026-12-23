# Blaze Client Android launcher implementation

## Goal

Turn the Android preview into a real Minecraft: Java Edition launcher for ordinary ARM64 Android phones. Keep the Blaze Client launcher interface simple; do not add extra in-game controls.

## Current state

The Android app is currently a Kotlin preview. It can save a local offline display profile and read Mojang's public version manifest. It does not authenticate a Microsoft account, install game files, install an Android Java runtime, or launch Minecraft. An offline display profile is not a Minecraft account and must never be presented as authenticated.

The desktop Rust workspace contains reusable launcher-domain code for authentication, Java runtime management, and Minecraft metadata, but the Android app is not currently wired to that workspace. The desktop Freya UI is not an Android UI and cannot simply be copied into the APK.

## Android runtime strategy

A normal desktop JVM is not sufficient on Android. Minecraft Java Edition requires an Android-compatible ARM64 runtime and an Android-compatible graphics/windowing and native-library layer. The Android implementation must use a maintained Android launcher runtime rather than attempting to run the desktop launcher binary as an Android app.

The original PojavLauncher repository is archived. Its README points to Amethyst-Android as its successor. Amethyst is an Android/iOS Minecraft Java launcher based on PojavLauncher and is licensed LGPL-3.0. Before integrating any source or binary, review the exact upstream revision, its license notices, third-party licenses, build requirements, and compatibility with Blaze Client's GPL-3.0-only license. Do not copy source files without preserving required notices.

## Required milestones

### 1. Android foundation
- Keep the existing Kotlin app as the Blaze-branded entry point.
- Add a dedicated Android launcher-engine integration boundary; keep UI code separate from runtime operations.
- Add structured operation states (idle, downloading, ready, failed) and user-readable errors.
- Keep all game data inside app-managed storage unless the user explicitly chooses another supported location.
- Confirm ARM64 ABI and Android API compatibility in CI.

### 2. Runtime and graphics
- Integrate a maintained Android-compatible ARM64 Java runtime and native graphics/windowing layer.
- Verify runtime integrity and architecture before use.
- Handle runtime installation, updates, cancellation, and insufficient-storage errors.
- Do not expose a Launch button until a compatible runtime is installed.

### 3. Minecraft installation
- Read Mojang version metadata and resolve the selected version's complete dependency graph.
- Download the client, libraries, assets, and required metadata with size/hash verification.
- Support resumable downloads and safe cleanup of incomplete files.
- Respect Mojang/Microsoft distribution terms; do not bundle proprietary game files in the APK.

### 4. Account authentication
- Implement Microsoft OAuth using the supported public-client flow and system browser.
- Exchange and validate Xbox Live, XSTS, and Minecraft services credentials through documented endpoints.
- Store refresh credentials only in Android Keystore-backed secure storage.
- Provide sign-out and clear account state. Never collect or ask users to paste passwords into Blaze Client.
- Do not treat an offline profile as an online account.

### 5. Launch and verification
- Build the correct JVM arguments, classpath, game arguments, environment, and native library paths for the chosen version.
- Start the game process through the Android runtime integration and surface logs/errors safely.
- Test on a physical ARM64 Android device across at least one supported release version.
- Verify Microsoft sign-in, clean install, relaunch, storage recovery, and failure handling before calling the APK complete.

## Definition of done

Blaze Client is not complete merely because Gradle produces an APK. Completion requires a successful end-to-end run on a physical ARM64 Android device: account sign-in, installation of a selected Minecraft version, runtime setup, game launch, and a documented test result. Until then, the app must clearly identify itself as a development preview and list unfinished capabilities.

## Immediate next engineering task

Audit the current Amethyst-Android upstream build and runtime integration points, then make a small proof-of-integration branch/build before replacing Blaze Client's current Android UI. Keep the upstream attribution and license compliance review in that change.
