<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" alt="peekly logo" width="128" height="128">
</p>

# peekly

peekly is an unofficial, free and open-source android app for browsing public telegram channels. it reads public `t.me/s/<channel>` previews and stores messages locally. no telegram account or api key is required.

> peekly is an independent fork of [tg spyglass](https://github.com/Denis201-Git/TGSpyglass). it is not affiliated with telegram, not endorsed by telegram, and not affiliated with the original tg spyglass author.

- original project: https://github.com/Denis201-Git/TGSpyglass
- this fork: https://github.com/d3rdo/Peekly
- license: **gpl-3.0-only** (see [LICENSE](LICENSE))
- package: `haruki.peekly` (debug: `haruki.peekly.fork`, version `1.3.0`, versioncode `5`)
- interface languages: english, russian, japanese

## download

ready-to-install apk files are published on the [releases page](https://github.com/d3rdo/Peekly/releases/latest).

for most modern phones (64-bit arm) download [peekly-1.3.0-arm64-v8a.apk](https://github.com/d3rdo/Peekly/releases/download/v1.3.0/peekly-1.3.0-arm64-v8a.apk).

other abi builds are attached to the same release: `armeabi-v7a`, `x86`, `x86_64`. android 8.0 or newer is required.

## features

### reading channels
- add channels by `t.me/...` link or username, with or without `@`
- batch import up to 30 channels with real progress, editable queue and per-channel status
- local message history with versions, edits and deleted markers
- media previews for photos, videos, documents and link previews
- full-screen photo viewer with pinch zoom, double-tap zoom, pan and swipe-to-dismiss
- media visibility toggles for photos, videos and files
- export channel history to html and markdown
- clickable links in message text and long-press copy for message text and media links
- message styles: classic and borderless (borderless by default)
- configurable dividers between channels and messages

### appearance and themes
- themes: system, light, dark, amoled, solarized light/dark, gruvbox light/dark
- accent colors: system dynamic color, blue, teal, green, yellow, orange, red, magenta, violet, gray, white
- text contrast levels, text alignment, 12/24-hour time format
- smooth synchronized theme transitions without white flashes in amoled
- built-in fonts: inter, google sans, pt mono, droid sans mono
- custom `.ttf` / `.otf` font library
- font size setting (75–150%)

### main screen and folders
- channel cards with `name (@username)` on one line, optional avatar, preview and last publication / updated metadata
- compact channel view (default) and regular view
- custom global channel order with drag-and-drop in settings
- folders: one channel per folder, movable "all" tab, main tab opens by default, folder contents editor in settings
- room database v11 with exported schemas and migrations

## privacy and security
- channels, messages and settings are stored only on your device
- the app only requests the `internet` permission to read public previews and media
- no ads, analytics, google play services or tracking
- external links are opened only for `http/https/tg/mailto` schemes
- media downloads use only `http/https` urls with a host; cleartext http is disabled

## limitations
- public telegram previews do not provide comments
- large videos are unavailable in public previews and are shown as "media is too big"
- direct in-app download of document files is not implemented; file cards open the related post
- photos in the viewer use the same telegram preview url, so their quality is limited by the source

## build

### requirements
- jdk 17+ (`JAVA_HOME`)
- android sdk with compile/target sdk 36 and build-tools 36.0.0 (`ANDROID_HOME`)
- go and android ndk are **not** required for a normal build: a prebuilt `app/libs/mobile.aar` is included in the repository. go/ndk are only needed to rebuild the aar after changing `go-tdlib/`

### debug and tests
```bash
JAVA_HOME=/path/to/jdk \
ANDROID_HOME=/path/to/android-sdk \
./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain
```

debug apk (abi split): `app/build/outputs/apk/debug/app-arm64-v8a-debug.apk`.

### release build and signing
release builds are signed only through environment variables; never commit a keystore or passwords to git:

```bash
peekly_keystore_file=/path/to/release.keystore \
peekly_keystore_password=... \
peekly_key_alias=... \
peekly_key_password=... \
JAVA_HOME=/path/to/jdk \
ANDROID_HOME=/path/to/android-sdk \
./gradlew :app:assembleRelease --no-daemon --console=plain
```

release apk: `app/build/outputs/apk/release/app-arm64-v8a-release.apk`.

create your own keystore once with `keytool` (rsa 4096, keep the file and passwords outside the repository):

```bash
keytool -genkeypair -v -keystore ~/keys/peekly-release.keystore \
  -alias peekly -keyalg RSA -keysize 4096 -validity 10000
```

### rebuilding the go aar (only if `go-tdlib/` changed)
go (version from `go-tdlib/go.mod`), android sdk/ndk and gomobile are required; the script installs the pinned gomobile version automatically:

```bash
./build-aar.sh
```

## documentation
- [changelog.md](CHANGELOG.md) — release history.
- [credits.md](CREDITS.md) — third-party components and licenses.

## license
gpl-3.0-only. see [LICENSE](LICENSE) and [CREDITS.md](CREDITS.md).
