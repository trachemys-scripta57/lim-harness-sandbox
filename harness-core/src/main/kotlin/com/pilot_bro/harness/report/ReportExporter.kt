package com.pilot_bro.harness.report

import java.io.File

/**
 * Экспортер отчетов в CSV и HTML.
 */
object ReportExporter {

    fun exportToCsv(results: List<RAGTestResult>, outputFile: File = File("build/reports/rag_report.csv")) {
        // Заглушка для компиляции TDD-тестов
    }

    fun exportToHtml(results: List<RAGTestResult>, outputFile: File = File("build/reports/rag_report.html")) {
        // Заглушка для компиляции TDD-тестов
    }
}
