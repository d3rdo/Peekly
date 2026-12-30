# Spyglass Prettified

Spyglass Prettified — неофициальный свободный Android-форк [TG Spyglass](https://github.com/Denis201-Git/TGSpyglass) для просмотра публичных Telegram-каналов через веб-превью `t.me/s/<channel>`. Сообщения и настройки хранятся локально, аккаунт Telegram и API-ключ не нужны.

> Это независимый форк. Он не связан с Telegram, не одобрен Telegram и не аффилирован с автором оригинального TG Spyglass.

- Исходный проект: https://github.com/Denis201-Git/TGSpyglass
- Лицензия: **GPL-3.0-only** (см. [LICENSE](LICENSE))
- Пакет: `io.github.denis201git.tgspyglass.fork` (debug: `1.3.0-fork`, release: `1.3.0`, versionCode 5)
- Языки интерфейса: English, Русский, 日本語

## Возможности

### Базовые возможности
- Добавление каналов по `t.me/...` или username (с `@` и без), пакетный импорт до 30 каналов с реальным прогрессом, редактируемой очередью и статусами.
- Локальная история сообщений с версиями, изменениями и удалёнными постами.
- Медиа: адаптивная сетка, просмотр фото (полноэкранный, pinch-zoom, двойной тап, свайп вверх/вниз для закрытия), видео, документы и превью ссылок.
- Копирование текста и ссылок сообщения долгим нажатием.
- Экспорт истории канала в HTML и Markdown.
- Стили сообщений Classic и Borderless (по умолчанию Borderless), разделители с настройкой прозрачности/ширины/формы.

### Темы и оформление
- Темы: System, Light, Dark, AMOLED, Solarized Light/Dark, Gruvbox Light/Dark.
- Акценты: System (dynamic color на Android 12+), Blue, Teal, Green, Yellow, Orange, Red, Magenta, Violet, Gray, White.
- Уровни контраста текста, выравнивание текста, формат времени 12/24ч.
- Плавная синхронная смена темы всей сцены (шапка, контент, системные бары) без белых вспышек в AMOLED.
- Шрифты: системный, Inter, Google Sans, PT Mono, Droid Sans Mono и библиотека кастомных `.ttf/.otf`.
- Настройка размера шрифта (75–150%).

### Главный экран и папки
- Карточки каналов: `Название (@username)` одной строкой, аватар (можно отключить), превью, дата публикации и `Updated: ...`.
- Компактный вид каналов (по умолчанию включён) и обычный вид.
- Пользовательский глобальный порядок каналов (drag-and-drop в настройках, порядок применяется к папке «Все»).
- Папки: один канал — одна папка; вкладки «Все» + папки; «Все» тоже можно перемещать, первая вкладка открывается по умолчанию; состав папки настраивается в настройках.
- Новая версия БД: Room **v10** (миграция v9 → v10 добавляет `channels.sortOrder` с сохранением алфавитного порядка).

## Приватность и безопасность
- Каналы и сообщения хранятся только на устройстве.
- Приложение запрашивает только `INTERNET` для чтения публичных превью и медиа.
- Нет рекламы, аналитики, Google Play Services и трекинга.
- Внешние ссылки открываются только для схем `http/https/tg/mailto`; загрузки медиа — только `http/https`; cleartext HTTP отключён.

## Ограничения
- Публичные превью Telegram не содержат комментариев.
- Большие видео в превью недоступны (помечаются «Media is too big»).
- Документы не скачиваются внутри приложения — карточка файла открывает сообщение.
- Фото в просмотрщике используются из того же URL превью Telegram (качество ограничено источником).

## Сборка

### Требования
- JDK 17+ (используется `JAVA_HOME`).
- Android SDK (compileSdk/targetSdk 36, build-tools 36.0.0).
- Go и Android NDK — **не нужны** для обычной сборки: готовый `app/libs/mobile.aar` лежит в репозитории. Go/NDK нужны только для пересборки AAR при изменении `go-tdlib/`.

### Debug / тесты
```bash
JAVA_HOME=/path/to/jdk \
ANDROID_HOME=/path/to/android-sdk \
./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon --console=plain
```
Debug APK (ABI split): `app/build/outputs/apk/debug/app-arm64-v8a-debug.apk`.

### Release-сборка и подпись
Release-сборка подписывается только через переменные окружения (keystore в git не коммитить):
```bash
TGSPYGLASS_KEYSTORE_FILE=/path/to/release.keystore \
TGSPYGLASS_KEYSTORE_PASSWORD=... \
TGSPYGLASS_KEY_ALIAS=... \
TGSPYGLASS_KEY_PASSWORD=... \
JAVA_HOME=/path/to/jdk ANDROID_HOME=/path/to/android-sdk \
./gradlew :app:assembleRelease --no-daemon --console=plain
```
Release APK: `app/build/outputs/apk/release/app-arm64-v8a-release.apk`. Как создать keystore — см. [docs/PUBLICATION.md](docs/PUBLICATION.md).

### Пересборка Go AAR (только если менялся `go-tdlib/`)
Нужны Go (версия из `go-tdlib/go.mod`), Android SDK/NDK и `gomobile` (скрипт сам соберёт закреплённую версию):
```bash
./build-aar.sh
```

## Документация
- [PROJECT_STATUS.md](docs/PROJECT_STATUS.md) — текущее состояние, архитектура, тесты.
- [ANIMATIONS.md](docs/ANIMATIONS.md) — все анимации: где крутить, что ломалось.
- [ROADMAP.md](docs/ROADMAP.md) — приоритеты и backlog.
- [CODE_REVIEW.md](docs/CODE_REVIEW.md) — ревью производительности/безопасности.
- [PUBLICATION.md](docs/PUBLICATION.md) — как публиковать и обновлять форк.
- [RELEASE_NOTES_1.3.0.md](docs/RELEASE_NOTES_1.3.0.md) — что вошло в релиз.
- [CREDITS.md](CREDITS.md) — сторонние компоненты и лицензии.
- [PROMPT_PERFORMANCE_CHAT.md](docs/PROMPT_PERFORMANCE_CHAT.md) — промпт для чата по производительности/ревью.
- [PROMPT_PUBLICATION_CHAT.md](docs/PROMPT_PUBLICATION_CHAT.md) — промпт для чата по публикации.

## Лицензия
GPL-3.0-only. См. [LICENSE](LICENSE) и [CREDITS.md](CREDITS.md).
