package com.pilot_bro.harness.config

data class HarnessSettings(
    val ollama: OllamaConfig = OllamaConfig(),
    val gemini: GeminiConfig = GeminiConfig(),
    val judge: JudgeConfig = JudgeConfig()
)
