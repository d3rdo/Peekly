# credits and third-party components

peekly is an unofficial fork of [tg spyglass](https://github.com/Denis201-Git/TGSpyglass). thanks to the original author and everyone who built the original project.

## project and license
- **tg spyglass** (original project): https://github.com/Denis201-Git/TGSpyglass — **gpl-3.0-only** license.
- **peekly** (this fork): distributed under **gpl-3.0-only**, see [LICENSE](LICENSE). not affiliated with telegram, not endorsed by telegram, and not endorsed by the original author.

## android / kotlin libraries
- androidx / jetpack compose, material3, activity compose, navigation compose, lifecycle, core ktx, room, paging, datastore — **apache license 2.0**.
- kotlin, kotlinx.coroutines, kotlinx.serialization — **apache license 2.0**.
- coil (image loading) — **apache license 2.0**.
- junit (tests only) — **eclipse public license 1.0**.

## go / gomobile
- go standard library — **bsd-3-clause**.
- `golang.org/x/net` (html parsing) — **bsd-3-clause**.
- `golang.org/x/mobile` (gomobile bind), `golang.org/x/mod`, `golang.org/x/sync`, `golang.org/x/tools` — **bsd-3-clause**.
- the prebuilt `app/libs/mobile.aar` is built from `go-tdlib/` sources in this repository via `build-aar.sh` (gpl-3.0-only).

## fonts
fonts are in `app/src/main/res/font/`, license texts are in `app/src/main/assets/font_licenses/`:
- **inter** — sil open font license 1.1 (`OFL_Inter.txt`).
- **pt mono** — sil open font license 1.1, paratype ltd. (`OFL_PT_Mono.txt`).
- **google sans** — sil open font license 1.1 (`OFL_Google_Sans.txt`, `TRADEMARKS_Google_Sans.md`).
- **droid sans mono** — apache license 2.0 / aosp (`AOSP_NOTICE.txt`, `Apache-2.0.txt`).

## icons and graphics
- vector ui icons are based on material design icons — **apache license 2.0**.
- the peekly app icon (a white ghost peeking out from behind a magnifying glass) is an original vector adaptive icon of this fork; splash colors come from the fork palette.

## build tools
- android gradle plugin, gradle, kotlin compose compiler, ksp — **apache license 2.0**.
- go toolchain, gomobile — **bsd-3-clause**.
