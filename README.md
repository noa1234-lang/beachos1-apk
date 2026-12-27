# BeachOS1

BeachOS1 is an Android WebView app wrapping the supplied Turkish launcher screen. It lists installed launcher apps, opens supported dock apps and system actions, and keeps theme preferences locally.

## Download

Get the latest APK from the [GitHub Releases page](https://github.com/noa1234-lang/beachos1-apk/releases/latest). Direct download: [BeachOS1.apk](https://github.com/noa1234-lang/beachos1-apk/releases/latest/download/app-debug.apk).

The APK is a debug-signed build intended for direct installation. Android may ask you to allow installation from your browser or file manager.

## Build

Requires JDK 17, Gradle 8.9, and Android SDK Platform 35:

```sh
gradle --no-daemon assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Pushing a `v*` tag builds the APK and publishes it as a public GitHub Release.
