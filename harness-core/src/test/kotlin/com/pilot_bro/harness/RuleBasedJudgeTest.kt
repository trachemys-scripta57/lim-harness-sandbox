package com.pilot_bro.harness

import com.pilot_bro.harness.judge.RuleBasedJudge
import com.pilot_bro.harness.rag.DocumentChunk
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RuleBasedJudgeTest {

    private val judge = RuleBasedJudge()

    @Test
    fun `validate should pass when all wiki links exist in vault`() {
        val response = "Согласно заметке [[Архитектура]], RAG работает локально."
        val chunks = listOf(DocumentChunk("1", "Notes/Архитектура.md", "Архитектура", "Текст"))
        val existingNotes = setOf("Архитектура", "Обзор")

        val result = judge.validate(response, chunks, existingNotes)

        assertTrue(result.isValid)
        assertTrue(result.hallucinatedLinks.isEmpty())
    }

    @Test
    fun `validate should catch hallucinated wiki links`() {
        val response = "Подробнее см. [[ВыдуманнаяЗаметка]] и [[Архитектура]]."
        val chunks = listOf(DocumentChunk("1", "Notes/Архитектура.md", "Архитектура", "Текст"))
        val existingNotes = setOf("Архитектура")

        val result = judge.validate(response, chunks, existingNotes)

        assertFalse(result.isValid)
        assertEquals(listOf("ВыдуманнаяЗаметка"), result.hallucinatedLinks)
    }
}
