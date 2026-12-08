package com.pilot_bro.harness.rag

import java.io.File

/**
 * Загрузчик и парсер хранилища Obsidian Vault.
 */
interface ObsidianVaultLoader {
    fun loadVault(vaultDir: File): List<DocumentChunk>
}