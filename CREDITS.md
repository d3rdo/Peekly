# Credits и сторонние компоненты

Peekly — неофициальный форк [TG Spyglass](https://github.com/Denis201-Git/TGSpyglass). Спасибо автору оригинала и всем, кто делал исходный проект.

## Проект и лицензия
- **TG Spyglass** (original project): https://github.com/Denis201-Git/TGSpyglass — лицензия **GPL-3.0-only**.
- **Peekly** (этот форк): распространяется под **GPL-3.0-only**, см. [LICENSE](LICENSE). Проект не связан с Telegram, не аффилирован с Telegram и не одобрен автором оригинала.

## Библиотеки Android / Kotlin
- AndroidX / Jetpack Compose, Material3, Activity Compose, Navigation Compose, Lifecycle, Core KTX, Room, Paging, DataStore — **Apache License 2.0**.
- Kotlin, kotlinx.coroutines, kotlinx.serialization — **Apache License 2.0**.
- Coil (загрузка изображений) — **Apache License 2.0**.
- JUnit (только тесты) — **Eclipse Public License 1.0**.

## Go / gomobile
- Go standard library — **BSD-3-Clause**.
- `golang.org/x/net` (HTML-парсинг) — **BSD-3-Clause**.
- `golang.org/x/mobile` (gomobile bind), `golang.org/x/mod`, `golang.org/x/sync`, `golang.org/x/tools` — **BSD-3-Clause**.
- Предсобранный `app/libs/mobile.aar` собран из исходников `go-tdlib/` в этом же репозитории через `build-aar.sh` (GPL-3.0-only).

## Шрифты
Шрифты лежат в `app/src/main/res/font/`, тексты лицензий — в `app/src/main/assets/font_licenses/`:
- **Inter** — SIL Open Font License 1.1 (`OFL_Inter.txt`).
- **PT Mono** — SIL Open Font License 1.1, ParaType Ltd. (`OFL_PT_Mono.txt`).
- **Google Sans** — SIL Open Font License 1.1 (`OFL_Google_Sans.txt`, `TRADEMARKS_Google_Sans.md`).
- **Droid Sans Mono** — Apache License 2.0 / AOSP (`AOSP_NOTICE.txt`, `Apache-2.0.txt`).

## Иконки и графика
- Векторные иконки интерфейса основаны на Material Design Icons — **Apache License 2.0**.
- Иконка приложения Peekly (белый призрак выглядывает из-за лупы) — оригинальная векторная adaptive-иконка этого форка; splash-цвета — из палитры форка.

## Инструменты сборки
- Android Gradle Plugin, Gradle, Kotlin Compose Compiler, KSP — **Apache License 2.0**.
- Go toolchain, gomobile — **BSD-3-Clause**.
