# changelog

## peekly 1.3.0 (versioncode 5)

major fork update: improved channel list, added themes and settings, reworked animations and photo viewer.

## highlights
- channel cards: `name (@username)` on one line, avatar aligned to the top of the title, reduced spacing between cards and messages.
- compact channel view (enabled by default) and regular view; avatar visibility setting.
- custom channel order (drag-and-drop in settings, smooth drag animations, autoscroll) and a "channel order" setting explaining that it applies to the "all" folder.
- folders: the "all" tab can also be moved; the first tab opens by default; folder contents management moved to settings; folder icon removed from the home channel card.
- new themes: gruvbox light/dark; new accents: gray and white.
- fully reworked theme transition: synchronized smooth animation of the whole scene (including top bar and system bars), no white flashes in amoled.
- `AddChannelDialog`: true black background in amoled and smooth appearance.
- notices/menus: fixed settings sheet closing on a sharp swipe up; sheet gestures restored.
- dates: `updated` / localized variants, compact line without the `·` separator.
- font size setting (75–150%).
- photo viewer: full-screen edge-to-edge, pinch zoom, pan, double tap (2.5× and back).
- import summary with commas: `added: 3, skipped: 0, errors: 0`.
- cold start opens the main tab immediately without flashing "all".

## technical
- room v11 with exported schemas in `app/schemas`: v9 → v10 (`channels.sortOrder`), v10 → v11 (indexes).
- performance improvements: scheme/typography/date caching, a single room flow for channels, `linkify` optimization, baseline profile.
- security: external link and media url scheme validation, `usesCleartextTraffic=false`, font parser limits.
- app renamed to **peekly**; package/applicationid: `haruki.peekly` (debug `haruki.peekly.fork`).
- kotlin unit tests and go tests pass.
- `app/libs/mobile.aar` is included in the repository for building without go/ndk.
