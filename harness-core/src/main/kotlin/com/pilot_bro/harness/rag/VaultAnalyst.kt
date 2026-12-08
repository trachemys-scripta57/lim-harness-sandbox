package com.pilot_bro.harness.rag

/**
 * Сервис-аналитик хранилища (LangChain4j @AiServices).
 */
interface VaultAnalyst {
    fun analyzeVault(query: String): VaultAnalysisResponse
}
