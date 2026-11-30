package com.pilot_bro.com.pilot_bro.harness.report

object ReportPrinter {

    private const val SEPARATOR_LINE_LENGTH = 90
    private const val NOT_AVAILABLE_LABEL = "N/A"
    private const val PASS_STATUS = "PASS"
    private const val FAIL_STATUS = "FAIL"

    fun printSummaryTable(results: List<TestResult>) {
        val totalCases = results.size
        if (totalCases == 0) return

        val passedCases = results.count { it.isPassed }
        val accuracy = (passedCases.toDouble() / totalCases) * 100
        val avgLatencySec = results.map { it.latencyMs }.average() / 1000.0
        val avgJudgeScore = results.mapNotNull { it.judgeScore }.average()

        val separator = "=".repeat(SEPARATOR_LINE_LENGTH)
        val thinSeparator = "-".repeat(SEPARATOR_LINE_LENGTH)

        println("\n$separator")
        println("                      HARNESS EVALUATION REPORT")
        println(separator)
        println(String.format("%-4s | %-10s | %-10s | %-8s | %-6s | %s", "ID", "Expected", "Actual", "Latency", "Judge", "Summary"))
        println(thinSeparator)

        results.forEach { r ->
            if (r.isPassed) PASS_STATUS else FAIL_STATUS
            val judgeStr = r.judgeScore?.let { "$it/5" } ?: NOT_AVAILABLE_LABEL
            println(
                String.format(
                    "%-4d | %-10s | %-10s | %-6.2fs | %-6s | %s",
                    r.testCase.id,
                    r.testCase.expectedSentiment,
                    r.actualSentiment,
                    r.latencyMs / 1000.0,
                    judgeStr,
                    r.summary
                )
            )
        }

        println(thinSeparator)
        println(String.format("Accuracy: %.1f%%  (%d/%d passed)", accuracy, passedCases, totalCases))
        println(String.format("Avg Latency: %.2fs", avgLatencySec))
        if (!avgJudgeScore.isNaN()) {
            println(String.format("Avg LLM Judge Score: %.1f / 5.0", avgJudgeScore))
        }
        println("$separator\n")
    }
}
