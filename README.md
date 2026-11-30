# TetraMode 2.0 — Sharp Android TV home screen + iPhone mirroring entry point

TetraMode is a custom Android TV home-screen application for Sharp Android TV. Version 2.0 adds a **Connect & Cast** section that detects and opens the companion AirPlay receiver for iPhone/iPad/Mac screen mirroring.

## AirPlay receiver integration

TetraMode does not implement Apple's AirPlay protocol itself. The Connect & Cast screen integrates with the open-source **AirPlay Server for Android** companion app (`io.github.jqssun.airplay`). Install the receiver separately:

- F-Droid: https://f-droid.org/packages/io.github.jqssun.airplay/
- Source: https://github.com/jqssun/android-airplay-server

After installing the receiver, open it once and start its receiver service. In its settings, set the advertised receiver name to **TetraMode – Sharp TV** if the installed version exposes a server-name setting. Return to TetraMode > Connect & Cast > Start iPhone Mirroring. On the iPhone, connect to the same Wi-Fi network, open Control Centre > Screen Mirroring, and select the receiver name.

The Connect & Cast button checks whether the companion package is installed. If present, it opens the receiver. If absent, it opens the F-Droid listing. This is an integration/launcher entry point; the AirPlay protocol runs in the companion app, not inside TetraMode.

### Compatibility and limitations
- Android TV 7.0+ is the receiver project's stated baseline; actual Sharp firmware, CPU ABI, Wi-Fi multicast and decoder support must be tested on the exact TV.
- iPhone and TV must be on the same local network. Guest Wi-Fi/AP isolation or multicast filtering can prevent discovery.
- DRM-protected services (for example, Apple TV app protected video) may not mirror. Use native TV apps for protected streaming.
- This project is not affiliated with or endorsed by Apple.
- The receiver is GPL-3.0. It is a separate companion app, not bundled into TetraMode. If distributing a combined/modified receiver build, comply with its GPL notices and source obligations.

## Build TetraMode APK
1. Install Android Studio (current stable) with Android SDK 35.
2. Open this folder as an existing Gradle project.
3. Allow Gradle to sync and download dependencies.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

This workspace does not include the Android SDK/Gradle build environment, so this source archive has not been compiled into an APK here.

## Install on Sharp Android TV
1. Copy the APK to USB or transfer it over your local network.
2. Allow installation from the file manager you use, if Android asks.
3. Install TetraMode and open it.
4. Install the AirPlay Server companion separately from F-Droid or its official source, then open it once.
5. Test Connect & Cast and iPhone discovery before setting TetraMode as the permanent Home app.
6. Both devices must be on the same Wi-Fi network.

## Version 2.0 changes
- Added **Connect & Cast** home-screen tab.
- Added receiver-installed detection for `io.github.jqssun.airplay`.
- Added Start iPhone Mirroring action that opens the companion receiver.
- Added fallback link to the receiver's F-Droid listing when it is not installed.
- Added on-screen iPhone setup steps and DRM/network caveats.
- Bumped Android app version to 2.0 (versionCode 2).

## Build without installing Android Studio (GitHub Actions)

This project includes `.github/workflows/build-apk.yml` for a cloud build.

1. Create a GitHub account if you do not already have one.
2. Create a new repository named `TetraMode` (a private repository is fine).
3. Upload the **contents** of this `TetraMode` folder to the repository, keeping the `.github/workflows/build-apk.yml` path intact.
4. Open the repository's **Actions** tab and select **Build TetraMode APK**.
5. Choose **Run workflow** and confirm.
6. When the run completes successfully, open the run and download the `TetraMode-2.0-debug-apk` artifact.
7. Extract the downloaded artifact; it contains `app-debug.apk`. Copy that APK to a USB drive and install it on the TV.

The workflow compiles the debug APK in GitHub's hosted Ubuntu environment. A successful workflow run is required before an APK exists. The source has not been compiled or device-tested in this workspace.
