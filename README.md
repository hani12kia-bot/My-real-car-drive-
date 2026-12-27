# REAL DRIVE — Android Java 3D driving prototype

A playable LibGDX Android starter project with a procedural 3D district, road, buildings, hills, a player car, chase camera, speed readout, and touch controls.

## Open and run
1. Install **Android Studio** and a JDK 17.
2. Extract this ZIP.
3. In Android Studio choose **Open** and select the `RealDriveAndroid` folder.
4. Allow Gradle sync. If prompted, install Android SDK Platform 35 and Build Tools.
5. Connect an Android phone with USB debugging enabled, or create an emulator.
6. Press **Run** for the `android` configuration.

## Controls
- Left side lower area: steer left / right (tap and hold).
- Lower middle: brake.
- Lower right: accelerate.
- Keyboard arrows or WASD also work when running on desktop.

## Notes
This is a playable first prototype, not a finished AAA game. It uses generated geometric assets so it needs no paid art packs. The next production steps are textured car models, a larger streamed map, proper wheel/suspension physics, traffic AI, audio, missions, and optimized mobile shaders. A real AAA-quality open world requires substantial art, testing, and performance work.


## Build an APK using only your Android phone
This project includes `.github/workflows/android.yml` for a cloud build.
1. Extract this ZIP on your phone.
2. Sign in at https://github.com and create a new **public or private** repository named `RealDrive`.
3. In the repository choose **Add file → Upload files** and upload the extracted project contents, including the hidden `.github` folder. The `.github/workflows/android.yml` file must be present in the repository.
4. Commit the upload to the `main` branch.
5. Open the repository's **Actions** tab and select **Build REAL DRIVE APK**.
6. When the workflow finishes successfully, open its run, scroll to **Artifacts**, and download `real-drive-debug-apk`.
7. Extract the artifact ZIP and tap `android-debug.apk` to install. If Android asks, allow your browser or file manager to install unknown apps.

The debug APK is for testing. It is not Play Store signed. Keep Play Protect enabled and only install the APK you built from your own repository.
