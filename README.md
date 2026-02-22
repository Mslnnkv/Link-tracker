# LinkTracker

LinkTracker — Telegram-бот, который отслеживает изменения на веб-страницах и уведомляет пользователя.

## Инструкция по запуску

Токен не хранится в репозитории. Используется переменная окружения:

```yaml
app:
  telegram:
    token: ${TELEGRAM_TOKEN}
````

### 1) Укажите TELEGRAM_TOKEN

**PowerShell (Windows):**

```powershell
$env:TELEGRAM_TOKEN="YOUR_TELEGRAM_BOT_TOKEN"
```

**Через IntelliJ IDEA:**
`Run | Edit Configurations...` -> `Environment variables` ->
`TELEGRAM_TOKEN=YOUR_TELEGRAM_BOT_TOKEN`

### 2) Соберите bot

Из корня репозитория:

```powershell
.\mvnw -pl bot -am clean package
```

### 3) Запустите bot

Из корня репозитория:

```powershell
.\mvnw -f .\bot\pom.xml spring-boot:run
```

После запуска бот начнет получать обновления из Telegram.

## Проверка

В Telegram отправьте боту:

* `/start` — приветствие
* `/help` — список команд
* любая другая команда — сообщение об ошибке

## Логи

Логи пишутся в файл `bot.log` (настройка: `logging.file.name: bot.log`).

