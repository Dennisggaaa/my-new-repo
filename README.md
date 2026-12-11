# NEON RUSH — Android port

This Android application packages the supplied original NEON RUSH game HTML without replacing its renderer or game logic.

## What is packaged
- The original 9 MB game source, including its WebGL2 city renderer.
- Original animated intro/loading screen and intro video.
- Original NEON RUSH title menu, settings, HUD, city selection, and touch controls.
- Embedded audio/video data and the original game systems.

The source is stored in nine ordered text chunks under `android/game-source/`. The Gradle task `assembleOriginalGame` concatenates them byte-for-byte into the Android asset `index.html` at build time. The APK is fully offline; no network permission is requested.

## Build
- JDK 17
- Gradle 8.14.8
- Android Gradle Plugin 8.13.2
- Android SDK 36

```bash
gradle --no-daemon :android:assembleDebug
```

Output: `android/build/outputs/apk/debug/android-debug.apk`.

## Android runtime
The app runs the original HTML game in an accelerated Android WebView with JavaScript, WebGL2, local storage, embedded media playback, landscape orientation, and immersive full-screen mode enabled. Android Back is forwarded to the game's Escape/pause handler.

## Verification
CI checks that the APK contains the full original HTML asset and the intro, WebGL canvas, menu, and embedded video markers. A physical-device launch test is still required to verify GPU/WebView compatibility on a particular phone.
