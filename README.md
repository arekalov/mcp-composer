# MCP Composer Server

MCP Composer - это оркестратор для двух MCP серверов: `jobapimcp` (анекдоты) и `simpletodoistmcp` (задачи из Todoist).

## Описание

Композитор объединяет функциональность двух MCP серверов и предоставляет единый endpoint для получения дневной сводки, которая включает:
- Задачи на сегодня из Todoist
- Случайный анекдот из JokeAPI

## Архитектура

```
mcpcomposer (порт 8081)
    ↓
    ├── jobapimcp (порт 8080) - анекдоты из JokeAPI
    └── simpletodoistmcp (порт 1234) - задачи из Todoist
```

## Требования

- Kotlin 1.9+
- Ktor 2.3+
- Запущенные серверы:
  - `jobapimcp` на порту 8080
  - `simpletodoistmcp` на порту 1234

## Установка и запуск

### 1. Запуск зависимых серверов

Сначала запустите оба MCP сервера:

```bash
# Запуск jobapimcp (терминал 1)
cd ../jobapimcp
./gradlew run

# Запуск simpletodoistmcp (терминал 2)
cd ../simpletodoistmcp
./gradlew run
```

### 2. Запуск композитора

```bash
# Из директории mcpcomposer (терминал 3)
./gradlew run
```

Сервер запустится на порту 8081.

## API Endpoints

### Получить список инструментов

```bash
GET http://localhost:8081/mcp/tools/list
```

Ответ:
```json
{
  "tools": [
    {
      "name": "get_daily_summary",
      "description": "Получить дневную сводку: задачи на сегодня из Todoist + случайный анекдот из JokeAPI",
      "inputSchema": {
        "type": "object",
        "properties": {},
        "required": {}
      }
    }
  ]
}
```

### Вызвать инструмент

```bash
POST http://localhost:8081/mcp/tools/call
Content-Type: application/json

{
  "name": "get_daily_summary",
  "arguments": {}
}
```

Ответ:
```json
{
  "result": "🎯 ДНЕВНАЯ СВОДКА\n\n😄 АНЕКДОТ ДНЯ:\n{анекдот}\n\n📋 ЗАДАЧИ НА СЕГОДНЯ:\n{задачи}",
  "error": null
}
```

## Структура проекта

```
mcpcomposer/
├── src/main/kotlin/
│   ├── Application.kt          # Главный файл приложения
│   ├── Routing.kt              # Роутинг
│   ├── clients/                # HTTP клиенты для других MCP серверов
│   │   ├── JobApiMcpClient.kt
│   │   └── TodoistMcpClient.kt
│   ├── mcp/                    # MCP протокол
│   │   └── MCPProtocol.kt
│   ├── models/                 # Модели данных
│   │   └── MCPModels.kt
│   └── service/                # Бизнес-логика
│       └── ComposerService.kt
└── src/main/resources/
    └── application.yaml        # Конфигурация (порт 8081)
```

## Интеграция с Android приложением

Для использования композитора в Android приложении `todoistreminder`:

1. Убедитесь, что в `build.gradle.kts` указан правильный URL:
   ```kotlin
   buildConfigField("String", "MCP_SERVER_URL", "\"http://10.0.2.2:8081\"")
   ```

2. Используйте метод `mcpApi.getDailySummary()` для получения данных

3. Приложение автоматически отобразит:
   - Карточку с анекдотом вверху
   - Список задач ниже
   - Оба текста форматируются через Yandex GPT

## Разработка

### Сборка проекта

```bash
./gradlew build
```

### Запуск в режиме разработки

```bash
./gradlew run
```

### Проверка работы

```bash
# Проверка статуса
curl http://localhost:8081/

# Получить список инструментов
curl http://localhost:8081/mcp/tools/list

# Вызвать get_daily_summary
curl -X POST http://localhost:8081/mcp/tools/call \
  -H "Content-Type: application/json" \
  -d '{"name": "get_daily_summary"}'
```

## Troubleshooting

### Ошибка "Connection refused"

Убедитесь, что оба зависимых сервера запущены:
- `jobapimcp` на порту 8080
- `simpletodoistmcp` на порту 1234

### Ошибка "Unknown tool"

Проверьте, что в запросе используется правильное имя инструмента: `get_daily_summary`

### Ошибка формата JSON

Убедитесь, что отправляете JSON с полем `name` и опциональным полем `arguments`

## Лицензия

MIT
