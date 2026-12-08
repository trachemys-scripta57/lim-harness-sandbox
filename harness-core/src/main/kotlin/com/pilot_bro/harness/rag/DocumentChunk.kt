package com.pilot_bro.harness.rag

/**
 * Фрагмент заметки Obsidian с метаданными.
 */
data class DocumentChunk(
    val id: String,
    val sourcePath: String,
    val noteTitle: String,
    val content: String,
    val metadata: Map<String, String> = emptyMap()
)
