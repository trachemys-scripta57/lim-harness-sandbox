package com.pilot_bro.harness.rag

import java.io.File

class ObsidianVaultLoaderImpl : ObsidianVaultLoader {

    override fun loadVault(vaultDir: File): List<DocumentChunk> {
        if (!vaultDir.exists() || !vaultDir.isDirectory) return emptyList()

        return vaultDir.walkTopDown()
            .filter { it.isFile && it.extension.equals("md", ignoreCase = true) }
            .map { parseMarkdownFile(it) }
            .toList()
    }

    private fun parseMarkdownFile(file: File): DocumentChunk {
        val rawText = file.readText(Charsets.UTF_8)
        val noteTitle = file.nameWithoutExtension

        val (cleanContent, metadata) = extractFrontmatterAndContent(rawText)

        return DocumentChunk(
            id = file.path,
            sourcePath = file.path,
            noteTitle = noteTitle,
            content = cleanContent,
            metadata = metadata
        )
    }

    private fun extractFrontmatterAndContent(rawText: String): Pair<String, Map<String, String>> {
        val lines = rawText.lines()

        // Проверяем наличие открывающего блока ---
        if (lines.firstOrNull()?.trim() != "---") {
            return Pair(rawText.trim(), emptyMap())
        }

        // Ищем закрывающий маркер ---
        val closingIndex = lines.drop(1).indexOfFirst { it.trim() == "---" }
        if (closingIndex == -1) {
            return Pair(rawText.trim(), emptyMap())
        }

        val frontmatterLines = lines.subList(1, closingIndex + 1)
        val contentLines = lines.subList(closingIndex + 2, lines.size)

        // Извлекаем пар ключевых значений metadata (например, tags: [architecture, rag])
        val metadata = mutableMapOf<String, String>()
        frontmatterLines.forEach { line ->
            val colonIndex = line.indexOf(':')
            if (colonIndex != -1) {
                val key = line.substring(0, colonIndex).trim()
                var value = line.substring(colonIndex + 1).trim()

                // Очищаем квадратные скобки списков [val1, val2]
                if (value.startsWith("[") && value.endsWith("]")) {
                    value = value.removeSurrounding("[", "]").trim()
                }
                metadata[key] = value
            }
        }

        val cleanContent = contentLines.joinToString("\n").trim()
        return Pair(cleanContent, metadata)
    }
}
