package com.pilot_bro.harness

import com.pilot_bro.harness.rag.ObsidianVaultLoaderImpl
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ObsidianVaultLoaderTest {

    private val loader = ObsidianVaultLoaderImpl()

    @Test
    fun `loadVault should strip YAML frontmatter and extract note title`(@TempDir tempDir: File) {
        val noteFile = File(tempDir, "Архитектура.md")
        noteFile.writeText(
            """
            ---
            tags: [architecture, rag]
            author: pilot_bro
            ---
            # Архитектура RAG
            
            Локальная база знаний на базе [[Obsidian]].
            """.trimIndent()
        )

        val chunks = loader.loadVault(tempDir)

        assertEquals(1, chunks.size)
        val chunk = chunks.first()

        assertEquals("Архитектура", chunk.noteTitle)
        assertFalse(chunk.content.contains("tags: [architecture, rag]"))
        assertFalse(chunk.content.contains("---"))
        assertEquals("architecture, rag", chunk.metadata["tags"])
    }
}
