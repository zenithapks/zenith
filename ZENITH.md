# Zenith — by rev

A multi **music + video** Android app forked from **PikaMusic 1.10.4** (GPLv3).

- **App name:** Zenith
- **Owner:** rev
- **Package:** `com.rev.zenith` (dev flavor: `com.rev.zenith.dev`, "Zenith Dev")
- The Kotlin package stays `com.music.pikamusic` internally — renaming it would
  mean moving ~1,000 files for no user-visible gain. The installed app name,
  package id, update-APK prefix and Settings colophon ("Zenith by rev") are
  all Zenith's.

## The Music ⇄ YouTube switch

1. **Music system (unchanged, inherited):** Home / Explore / Radio / Library /
   Search, audio playback, downloads, lyrics, local library, accounts and
   sources — everything PikaMusic shipped.
2. **Video mode (new):** a **Videos** tab was added to the bottom bar, just
   before Search (Search stays last — the glass tab bar treats its last tab
   specially). Tapping it enters video mode:
   - music playback is paused so music and video never overlap;
   - the mode is remembered (`ZenithMode`, SharedPreferences `zenith_prefs`);
   - **TAB_VIDEO = 4, TAB_SEARCH moves 4 → 5** (all call sites use constants).
3. **Video screen** (`ui/screens/ZenithVideoScreen.kt`): the mobile YouTube web
   app in a WebView — search box, back/forward/reload/home, loading bar, and
   YouTube's own fullscreen (custom-view) playback. A **Music | YouTube**
   segmented switch sits at the top: "Music" returns to the music tabs.
   Leaving the tab pauses and destroys the WebView.
4. **Icons:** `BitChordIcons.TabVideo` added beside the other tab icons.

Files touched for the feature: `MainActivity.kt` (tab, branch, pause-on-switch),
`ui/screens/ZenithVideoScreen.kt` (new), `zenith/ZenithMode.kt` (new),
`sharedUi/.../BitChordIcons.kt`, `res/values/strings.xml`.

## Build

This is a standard Android Studio / Gradle project (AGP + Kotlin/Jetpack
Compose, minSdk 26, targetSdk 36, compileSdk 37, JDK 17). It was prepared on a
phone without the Android SDK, so **build it in Android Studio or GitHub
Actions** (`.github/workflows/android.yml` is inherited):

```bash
./gradlew :app:assembleProdDebug      # Zenith (com.rev.zenith)
./gradlew :app:installProdDebug       # install on a connected phone
```

The debug APK lands in `app/build/outputs/apk/prod/debug/`. Native code
(`src/main/cpp`, CMake 3.22.1) and the ONNX automix assets build as before;
a release build without `keystore.properties` produces an unsigned APK.

## Notes / honest limits

- Video mode is a WebView YouTube surface, not a native ExoPlayer feed: it
  inherits YouTube web ads and behaviour, and needs no API key. A native
  video list/player (e.g. via the existing InnerTube stack) is the natural
  next step if wanted.
- Old PikaMusic installs are untouched: Zenith has a different package id, so
  both can sit side by side; their download folder changes to `Music/Zenith`.
- In-app update checks now look for `Zenith-*.apk` release assets
  (`UPDATE_APK_PREFIX`) — point them at your own releases before publishing.
- GPLv3: keep the licence and upstream attribution when redistributing.
