package com.pilot_bro.com.pilot_bro.harness.judge

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import java.io.File

class CachedSummaryJudge(
    private val delegate: SummaryJudge,
    private val cacheFile: File = File(DEFAULT_CACHE_PATH)
) {
    private val mapper = jacksonObjectMapper()
    private val cache: MutableMap<String, JudgeEvaluation> = mutableMapOf()
    private var lastApiCallTime = 0L

    companion object {
        private const val DEFAULT_CACHE_PATH = "build/judge_cache.json"
        private const val CACHE_KEY_DELIMITER = "|||"

        // Лимиты и задержки для Gemini Free Tier (5 RPM)
        private const val FREE_TIER_MIN_INTERVAL_MS = 12_500L
        private const val RETRY_DELAY_MS = 13_000L
        private const val MAX_RETRY_ATTEMPTS = 3
    }

    init {
        if (cacheFile.exists()) {
            runCatching {
                val loaded: Map<String, JudgeEvaluation> = mapper.readValue(cacheFile)
                cache.putAll(loaded)
            }.onFailure { error ->
                println("⚠️ Не удалось загрузить кэш судьи: ${error.message}")
            }
        }
    }

    fun evaluate(text: String, summary: String): JudgeEvaluation {
        val cacheKey = "$text$CACHE_KEY_DELIMITER$summary"

        // 1. Из кэша отдаем мгновенно
        cache[cacheKey]?.let { return it }

        // 2. Соблюдаем лимит 5 RPM (12.5 сек между вызовами)
        val now = System.currentTimeMillis()
        val elapsed = now - lastApiCallTime

        if (lastApiCallTime > 0L && elapsed < FREE_TIER_MIN_INTERVAL_MS) {
            val waitMs = FREE_TIER_MIN_INTERVAL_MS - elapsed
            println("⏳ Кэш пуст. Соблюдаем лимит Gemini Free Tier (5 RPM). Пауза ${waitMs / 1000} сек...")
            Thread.sleep(waitMs)
        }

        // 3. Повторы при вызове API
        var lastException: Throwable? = null
        for (attempt in 1..MAX_RETRY_ATTEMPTS) {
            try {
                lastApiCallTime = System.currentTimeMillis()
                val evaluation = delegate.evaluate(text, summary)
                cache[cacheKey] = evaluation
                saveCache()
                return evaluation
            } catch (e: Exception) {
                lastException = e
                println("⚠️ Попытка $attempt/$MAX_RETRY_ATTEMPTS вызова судьи не удалась: ${e.message}")
                if (attempt < MAX_RETRY_ATTEMPTS) {
                    Thread.sleep(RETRY_DELAY_MS)
                }
            }
        }

        throw lastException ?: RuntimeException("Не удалось получить оценку от LLM-судьи")
    }

    private fun saveCache() {
        runCatching {
            cacheFile.parentFile?.mkdirs()
            mapper.writerWithDefaultPrettyPrinter().writeValue(cacheFile, cache)
        }
    }
}
