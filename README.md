# LinkTracker

LinkTracker — Telegram-бот и сервис Scrapper для отслеживания обновлений в GitHub-репозиториях и вопросах StackOverflow.

Проект состоит из двух основных приложений:

- `bot` — принимает команды из Telegram и отправляет сообщения пользователям.
- `scrapper` — хранит отслеживаемые ссылки, по расписанию проверяет внешние API и отправляет обновления в `bot`.

## Переменные окружения

Обязательная переменная для `bot`:

```bash
TELEGRAM_TOKEN=your_telegram_bot_token
```

Опциональные переменные для `scrapper`:

```bash
GITHUB_TOKEN=your_github_token
STACKOVERFLOW_KEY=your_stackoverflow_key
STACKOVERFLOW_ACCESS_KEY=your_stackoverflow_access_key
BOT_BASE_URL=http://localhost:8080
SCRAPPER_DB_URL=jdbc:postgresql://localhost:5432/link_tracker
SCRAPPER_DB_USERNAME=postgres
SCRAPPER_DB_PASSWORD=postgres
ACCESS_TYPE=SQL
SCRAPPER_SCHEDULER_INTERVAL_MS=60000
SCRAPPER_CHECK_DELAY=10m
SCRAPPER_BATCH_SIZE=100
SCRAPPER_THREADS=4
```

`ACCESS_TYPE` может принимать значения `SQL` или `ORM`.

## Запуск

Перед запуском приложений нужно поднять PostgreSQL и выполнить миграции:

```bash
docker compose up -d
```

Если нужно пересоздать базу данных с нуля:

```bash
docker compose down -v
docker compose up -d
```

## Запуск из IDE

Запустите классы:

- `backend.academy.linktracker.bot.BotApplication`
- `backend.academy.linktracker.scrapper.ScrapperApplication`

## Команды бота

- `/start` — зарегистрировать чат
- `/help` — показать список команд
- `/track` — начать отслеживание ссылки
- `/untrack` — прекратить отслеживание ссылки
- `/list` — показать список отслеживаемых ссылок
- `/cancel` — отменить текущий диалог

## Поддерживаемые ссылки

GitHub-репозиторий:

```text
https://github.com/{owner}/{repo}
```

Вопрос StackOverflow:

```text
https://stackoverflow.com/questions/{questionId}/{slug}
```

