# Keep screen on

A tiny Android app (about 30 KB) with a quick settings tile that keeps the screen on, for a chosen time or until you switch it off.

<img src="docs/menu.png" width="376" alt="The menu: keep the screen on for 30 minutes, and the usual screen timeout with a dot under the default">

I wrote it for a Xiaomi phone with HyperOS, where the usual trick (a wake lock held by a background app) is silently ignored. It should work on any phone with Android 11 or newer, but it has only been tested on a **Xiaomi 17 Ultra with HyperOS 4 (Android 17)**.

## What it does

- **Tap the tile:** keep the screen on until you tap again.
- **Hold the tile, or open the app:** a menu with
  - how long to stay on: 15 or 30 minutes, 1, 2 or 4 hours, or until you switch it off,
  - your usual screen timeout. Choosing one takes effect at once and also ends keeping the screen on. A dot marks your default, and one tap brings it back. Hold a time to make it the new default,
  - shortcuts to the system's screen timeout page and to the app's own settings (battery and autostart).
- **Widget:** a 1×1 widget that looks like an app icon, lights up while the screen is kept on and shows the time left. It is there because Android does not let an app change its real icon that way.
- **Power button:** switches the screen off as always, and also ends keeping it on, so the phone does not stay lit in your pocket.

English and Polish. Light and dark theme.

## Install

1. Download `KeepScreenOn.apk` from the [latest release](https://github.com/kamilbaranskicom/keep-screen-on/releases/latest) and open it on the phone.
2. Open the app and allow it to modify system settings.
3. Edit your quick settings and drag the "Keep screen on" tile where you want it.

Needs Android 11 or newer.

## How it works

The app sets a very long system screen timeout and puts yours back when it is done. Your own value is saved first and restored even if the system kills the app, the phone restarts or the app is updated.

| Permission | Why |
|---|---|
| Modify system settings | to change the screen timeout; you allow it once, the app opens the right page |
| Foreground service, notifications | to stay alive while the screen is kept on, and to show until when |
| Run at startup | only to restore your timeout if the phone was restarted in the meantime |

There is no internet permission, so the app cannot send anything anywhere. No ads, no tracking, no libraries.

If the phone ends it too early, open the app info with the "i" in the menu, allow autostart and turn off battery restrictions.

## Build

You need JDK 21 and the Android SDK with `platforms/android-36` and `build-tools/36.0.0`. No Gradle. The default paths fit Homebrew on an Apple Silicon Mac; elsewhere set `JAVA_HOME` and `ANDROID_HOME`.

```bash
./build.sh
```

```bash
adb install KeepScreenOn.apk
```

The first build creates `key.jks`. Keep it: updates must be signed with the same key.

## Similar apps

[Caff](https://f-droid.org/repository/browse/?fdid=cc.goll.caff), [Keep Screen On](https://f-droid.org/en/packages/com.elasticrock.keepscreenon) and [KeepOn](https://f-droid.org/en/packages/fr.twentynine.keepon/) do much the same and are more mature.

## License

[MIT](LICENSE)
