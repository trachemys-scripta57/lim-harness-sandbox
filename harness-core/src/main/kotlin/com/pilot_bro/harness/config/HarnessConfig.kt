package com.pilot_bro.com.pilot_bro.harness.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.registerKotlinModule

data class HarnessConfig(
    val harness: HarnessSettings = HarnessSettings()
)

data class HarnessSettings(
    val ollama: OllamaConfig = OllamaConfig(),
    val gemini: GeminiConfig = GeminiConfig(),
    val judge: JudgeConfig = JudgeConfig()
)

data class OllamaConfig(
    val baseUrl: String = "http://localhost:11434",
    val modelName: String = "qwen2.5:3b",
    val timeoutSeconds: Long = 60
)

data class GeminiConfig(
    val apiKey: String = "",
    val modelName: String = "gemini-3.8-flash"
)

data class JudgeConfig(
    val enabled: Boolean = false
)

object ConfigLoader {

    private const val CONFIG_FILE = "application.yml"

    val settings: HarnessSettings by lazy {
        val stream = javaClass.classLoader.getResourceAsStream(CONFIG_FILE)
            ?: return@lazy HarnessSettings()

        val mapper = ObjectMapper(YAMLFactory()).registerKotlinModule()
        val rawYaml = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val resolvedYaml = resolveEnvVariables(rawYaml)

        runCatching {
            mapper.readValue(resolvedYaml, HarnessConfig::class.java).harness
        }.getOrElse { error ->
            println("⚠️ Не удалось прочитать $CONFIG_FILE: ${error.message}. Используются значения по умолчанию.")
            HarnessSettings()
        }
    }

    /**
     * Подставляет значение переменных окружения вида ${VAR_NAME:default_value}
     */
    private fun resolveEnvVariables(input: String): String {
        val envRegex = """\$\{([A-Za-z0-9_]+)(?::([^}]*))?}""".toRegex()
        return envRegex.replace(input) { match ->
            val envVarName = match.groupValues[1]
            val defaultValue = match.groupValues[2]
            System.getenv(envVarName) ?: defaultValue
        }
    }
}
