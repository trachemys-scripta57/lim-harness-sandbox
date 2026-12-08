package com.pilot_bro.harness.rag

/**
 * Абстракция источника знаний для RAG.
 */
interface KnowledgeBaseProvider {
    fun search(query: String, maxResults: Int = 3): List<DocumentChunk>
}