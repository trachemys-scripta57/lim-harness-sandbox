package com.pilot_bro.harness

import com.pilot_bro.com.pilot_bro.harness.analyzer.ReviewAnalyzer
import com.pilot_bro.com.pilot_bro.harness.dataset.DatasetLoader
import com.pilot_bro.com.pilot_bro.harness.judge.CachedSummaryJudge
import com.pilot_bro.com.pilot_bro.harness.judge.SummaryJudge
import com.pilot_bro.com.pilot_bro.harness.model.HarnessModelFactory
import com.pilot_bro.com.pilot_bro.harness.report.ReportPrinter
import com.pilot_bro.com.pilot_bro.harness.report.TestResult
import dev.langchain4j.service.AiServices
import org.junit.jupiter.api.Test

class SentimentHarnessTest {

    private val localModel = HarnessModelFactory.createLocalOllamaModel()
    private val analyzer: ReviewAnalyzer = AiServices.create(ReviewAnalyzer::class.java, localModel)

    // Если флаг выключен (по умолчанию) — judge будет null, вызовов внешнего API не произойдет
    private val judge: CachedSummaryJudge? = HarnessModelFactory.createGeminiJudgeModel()?.let { model ->
        val rawJudge = AiServices.create(SummaryJudge::class.java, model)
        CachedSummaryJudge(rawJudge)
    }

    @Test
    fun `run full sentiment evaluation harness`() {
        val testCases = DatasetLoader.loadSentimentDataset("datasets/sentiment_dataset.json")
        val results = mutableListOf<TestResult>()

        testCases.forEach { case ->
            val startTime = System.currentTimeMillis()
            val analysis = runCatching { analyzer.analyze(case.text) }.getOrNull()
            val latency = System.currentTimeMillis() - startTime

            val actualSentiment = analysis?.sentiment ?: "ERROR"
            val summary = analysis?.summary ?: "N/A"
            val passed = actualSentiment.equals(case.expectedSentiment, ignoreCase = true)

            // Вызов судьи только если он включен и доступен
            val judgeEval = if (summary != "N/A") {
                judge?.let { j ->
                    runCatching { j.evaluate(case.text, summary) }
                        .onFailure { error ->
                            // Печатаем точный класс и сообщение ошибки в консоль
                            println("⚠️ Ошибка вызова LLM-судьи на кейсе #${case.id}: ${error.javaClass.simpleName} — ${error.message}")
                        }
                        .getOrNull()
                }
            } else null

            results.add(
                TestResult(
                    testCase = case,
                    actualSentiment = actualSentiment,
                    confidence = analysis?.confidence ?: 0.0,
                    summary = summary,
                    latencyMs = latency,
                    isPassed = passed,
                    judgeScore = judgeEval?.score
                )
            )
        }

        ReportPrinter.printSummaryTable(results)
    }
}
