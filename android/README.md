# Blaze Client Android APK

This branch contains the Android starter application and the GitHub Actions workflow that builds a debug APK.

To build: run `gradle assembleDebug` from this directory. The APK is produced at `app/build/outputs/apk/debug/app-debug.apk` and uploaded by the Android APK workflow as the `BlazeClient-Android-debug` artifact.

This is an Android starter build; it is not yet the full desktop Minecraft launcher port.
