package com.pilot_bro.harness.report

/**
 * Расширенная метрика RAG-прогона.
 */
data class RAGTestResult(
    val testId: Int,
    val query: String,
    val answer: String,
    val usedSources: List<String>,
    val retrievalTimeMs: Long,
    val generationTimeMs: Long,
    val isPassedValidation: Boolean,
    val passedOnFirstTry: Boolean,
    val modelName: String = "qwen2.5:3b"
)
