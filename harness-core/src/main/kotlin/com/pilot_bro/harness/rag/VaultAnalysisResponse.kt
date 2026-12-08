package com.pilot_bro.harness.rag

/**
* Ответ RAG-аналитика с указанием источников.
*/
data class VaultAnalysisResponse(
    val answer: String,
    val usedSources: List<String> = emptyList(),
    val confidence: Double = 1.0
)
