# LIM Harness Sandbox

Тестовый стенд (**LLM Evaluation Harness**) на **Kotlin / LangChain4j** для автоматического тестирования, бенчмаркинга и качественной оценки локальных языковых моделей (LLM) через Ollama, с опциональной валидацией внешним LLM-судьей (Gemini API).

---

## 🚀 Предварительные требования

1. **Запустите локальный Ollama:**
   ```bash
   ollama serve
   ```
2. **Загрузите целевую модель (qwen2.5:3b):**
   ```bash
   ollama run qwen2.5:3b
   ```
3. **(Опционально) Настройка Gemini API Key:**
   Для включения внешнего LLM-судьи задайте переменную окружения `GEMINI_API_KEY`:
   ```bash
   export GEMINI_API_KEY="your_gemini_api_key"
   ```

---

## ✨ Ключевые возможности

- ⚡ **100% Автономный / Локальный режим по умолчанию:** Быстрый прогон тестов без обязательного подключения к внешним API (настраивается флагом `harness.judge.enabled: false`).
- 🛠️ **Модульная архитектура:** Выделенные пакеты для анализаторов, датасетов, фабрик моделей, арбитра и репортера.
- ⚙️ **Централизованная конфигурация (`application.yml`):** Вынос параметров моделей, таймаутов и API-ключей в YAML с поддержкой подстановки переменных окружения (`${GEMINI_API_KEY:}`).
- ⚖️ **Умный LLM-Judge (Gemini API):**
  - **Кэширование:** Сохранение ответов арбитра в `build/judge_cache.json` для мгновенных повторных прогонов.
  - **Троттлинг & Retry:** Соблюдение лимитов Gemini Free Tier (5 RPM) с паузным интервалом 12.5с и автоматическими повторами при 429/503.
- 📊 **Метрики и консольный отчёт:** Расчёт точности (**Accuracy**), средней задержки (**Avg Latency**) и средней оценки качества резюме (**Avg LLM Judge Score**).
- 🔤 **Полная поддержка UTF-8:** Гарантированное сохранение и отображение кириллицы в консоли и датасетах.

---

## 📁 Структура проекта

```text
lim-harness-sandbox/
├── harness-core/
│   ├── build.gradle.kts            # Спецификация сборки и зависимостей (UTF-8, LangChain4j, Jackson)
│   └── src/
│       ├── main/
│       │   ├── kotlin/com/pilot_bro/harness/
│       │   │   ├── analyzer/       # Интерфейс ReviewAnalyzer и DTO ответа
│       │   │   ├── config/         # ConfigLoader и структуры данных HarnessConfig
│       │   │   ├── dataset/        # DatasetLoader для парсинга JSON-тестов
│       │   │   ├── judge/          # SummaryJudge, CachedSummaryJudge и JudgeEvaluation
│       │   │   ├── model/          # HarnessModelFactory (создание Ollama & Gemini моделей)
│       │   │   └── report/         # ReportPrinter и DTO результатов
│       │   └── resources/
│       │       └── application.yml  # Основной файл конфигурации
│       └── test/
│           ├── kotlin/com/pilot_bro/harness/
│           │   └── SentimentHarnessTest.kt # Главный тестовый сценарий
│           └── resources/
│               ├── datasets/       # Тестовые наборы данных (sentiment_dataset.json)
│               └── prompts/        # Системные промпты (sentiment_system.txt)
└── README.md
```

---

## ⚙️ Конфигурация (`application.yml`)

Все основные параметры системы настраиваются в `harness-core/src/main/resources/application.yml`:

```yaml
harness:
  ollama:
    base-url: "http://localhost:11434"
    model-name: "qwen2.5:3b"
    timeout-seconds: 60
  gemini:
    api-key: "${GEMINI_API_KEY:}"
    model-name: "gemini-3.8-flash"
  judge:
    enabled: false # Переключите на true для активации LLM-судьи
```

---

## 🏃 Запуск тестов

Выполните команду сборки и запуска тестов:

```bash
./gradlew test
```

Для единовременного включения LLM-судьи через системное свойство:
```bash
./gradlew test -Djudge.enabled=true
```

### Пример консольного отчёта:

```text
==========================================================================================
                      HARNESS EVALUATION REPORT
==========================================================================================
ID   | Expected   | Actual     | Latency  | Judge  | Summary
------------------------------------------------------------------------------------------
1    | POSITIVE   | POSITIVE   | 2.15s    | N/A    | Быстрая доставка и отличный товар.
2    | NEGATIVE   | NEGATIVE   | 1.84s    | N/A    | Долгая доставка и поврежденная упаковка.
3    | NEUTRAL    | NEUTRAL    | 2.01s    | N/A    | Стандартный товар без дефектов.
4    | NEGATIVE   | NEGATIVE   | 2.30s    | N/A    | Неработающий экран и задержка возврата.
5    | POSITIVE   | POSITIVE   | 2.10s    | N/A    | Быстрый отклик службы поддержки.
------------------------------------------------------------------------------------------
Accuracy: 100.0%  (5/5 passed)
Avg Latency: 2.08s
==========================================================================================
```
