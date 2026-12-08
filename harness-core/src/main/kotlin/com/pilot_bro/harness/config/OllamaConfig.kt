package com.pilot_bro.harness.config

data class OllamaConfig(
    val baseUrl: String = "http://localhost:11434",
    val modelName: String = "qwen2.5:3b",
    val timeoutSeconds: Long = 60
)
