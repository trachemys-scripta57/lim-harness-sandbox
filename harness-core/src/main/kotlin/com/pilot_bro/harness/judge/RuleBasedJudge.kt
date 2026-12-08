package com.pilot_bro.harness.judge

import com.pilot_bro.harness.rag.DocumentChunk

/**
 * Локальный детерминированный валидатор ответа модели.
 */
class RuleBasedJudge {

    private val wikiLinkRegex = """\[\[(.*?)\]\]""".toRegex()

    /**
     * Проверяет ответ модели на корректность и выявляет выдуманные [[Wiki-links]].
     */
    fun validate(
        response: String,
        providedChunks: List<DocumentChunk>,
        existingNotes: Set<String>
    ): ValidationResult {
        // 1. Извлекаем все названия из [[Wiki-links]] в ответе
        val foundLinks = wikiLinkRegex.findAll(response)
            .map { match -> match.groupValues[1].trim() }
            .distinct()
            .toList()

        // 2. Находим ссылки, которых нет в существующей базе заметок Obsidian
        val hallucinated = foundLinks.filter { link -> link !in existingNotes }

        // 3. Формируем список ошибок при наличии галлюцинаций
        val errors = mutableListOf<String>()
        if (hallucinated.isNotEmpty()) {
            errors.add("Обнаружены галлюцинированные Wiki-ссылки: ${hallucinated.joinToString { "[[$it]]" }}")
        }

        return ValidationResult(
            isValid = hallucinated.isEmpty(),
            errors = errors,
            hallucinatedLinks = hallucinated
        )
    }
}
