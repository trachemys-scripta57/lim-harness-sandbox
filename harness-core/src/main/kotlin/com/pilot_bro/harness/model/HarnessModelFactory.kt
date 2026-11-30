package com.pilot_bro.com.pilot_bro.harness.model

import com.pilot_bro.com.pilot_bro.harness.config.ConfigLoader
import dev.langchain4j.model.chat.request.ResponseFormat
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel
import dev.langchain4j.model.ollama.OllamaChatModel
import java.time.Duration

object HarnessModelFactory {

    private const val DEFAULT_TEMPERATURE = 0.0

    fun createLocalOllamaModel(): OllamaChatModel {
        val cfg = ConfigLoader.settings.ollama
        return OllamaChatModel.builder()
            .baseUrl(cfg.baseUrl)
            .modelName(cfg.modelName)
            .temperature(DEFAULT_TEMPERATURE)
            .format("json")
            .timeout(Duration.ofSeconds(cfg.timeoutSeconds))
            .build()
    }

    fun createGeminiJudgeModel(): GoogleAiGeminiChatModel? {
        val judgeCfg = ConfigLoader.settings.judge
        val geminiCfg = ConfigLoader.settings.gemini

        // Флаг можно переопределить через CLI (-Djudge.enabled=true) или переключать в application.yml
        val isEnabled = System.getProperty("judge.enabled")?.toBoolean()
            ?: System.getenv("ENABLE_JUDGE")?.toBoolean()
            ?: judgeCfg.enabled

        if (!isEnabled) {
            println("ℹ️ LLM-судья отключен в конфигурации. Запуск в 100% локальном режиме.")
            return null
        }

        val apiKey = geminiCfg.apiKey.ifBlank { System.getenv("GEMINI_API_KEY") ?: "" }
        if (apiKey.isBlank()) {
            println("⚠️ Ключ GEMINI_API_KEY не задан. LLM-судья отключен.")
            return null
        }

        return GoogleAiGeminiChatModel.builder()
            .apiKey(apiKey)
            .modelName(geminiCfg.modelName)
            .temperature(DEFAULT_TEMPERATURE)
            .responseFormat(ResponseFormat.JSON)
            .build()
    }
}
