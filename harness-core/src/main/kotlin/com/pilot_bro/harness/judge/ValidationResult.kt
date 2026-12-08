package com.pilot_bro.harness.judge

/**
 * Результат локальной проверки ответа моделью.
 */
data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList(),
    val hallucinatedLinks: List<String> = emptyList()
)
