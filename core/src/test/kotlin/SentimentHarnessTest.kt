import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import dev.langchain4j.model.ollama.OllamaChatModel
import dev.langchain4j.service.AiServices
import dev.langchain4j.service.SystemMessage
import dev.langchain4j.service.UserMessage
import org.junit.jupiter.api.Test
import java.io.File
import java.time.Duration

data class TestCase(
    val id: Int,
    val text: String,
    val expectedSentiment: String
)

data class ReviewAnalysis(
    val sentiment: String,
    val confidence: Double,
    val summary: String
)

data class TestResult(
    val testCase: TestCase,
    val actualSentiment: String,
    val confidence: Double,
    val summary: String,
    val latencyMs: Long,
    val isPassed: Boolean
)

interface ReviewAnalyzer {
    @SystemMessage(fromResource = "prompts/sentiment_system.txt")
    fun analyze(@UserMessage text: String): ReviewAnalysis
}

class SentimentHarnessTest {

    private val model = OllamaChatModel.builder()
        .baseUrl("http://localhost:11434")
        .modelName("qwen2.5:3b")
        .temperature(0.0)
        .format("json")
        .timeout(Duration.ofSeconds(60))
        .build()

    private val analyzer: ReviewAnalyzer = AiServices.create(ReviewAnalyzer::class.java, model)
    private val mapper = jacksonObjectMapper()

    @Test
    fun `run full sentiment evaluation harness`() {
        // 1. Чтение JSON-датасета из resources
        val datasetUrl = javaClass.classLoader.getResource("datasets/sentiment_dataset.json")
            ?: throw IllegalStateException("Файл датасета не найден в resources!")
        val testCases: List<TestCase> = mapper.readValue(File(datasetUrl.toURI()))

        val results = mutableListOf<TestResult>()

        // 2. Безопасный прогон 100% кейсов
        testCases.forEach { case ->
            val startTime = System.currentTimeMillis()
            val analysis = runCatching { analyzer.analyze(case.text) }.getOrNull()
            val latency = System.currentTimeMillis() - startTime

            val actualSentiment = analysis?.sentiment ?: "ERROR"
            val confidence = analysis?.confidence ?: 0.0
            val summary = analysis?.summary ?: "N/A"
            val passed = actualSentiment.equals(case.expectedSentiment, ignoreCase = true)

            results.add(
                TestResult(
                    testCase = case,
                    actualSentiment = actualSentiment,
                    confidence = confidence,
                    summary = summary,
                    latencyMs = latency,
                    isPassed = passed
                )
            )
        }

        // 3. Расчет агрегированных метрик
        val totalCases = results.size
        val passedCases = results.count { it.isPassed }
        val accuracy = (passedCases.toDouble() / totalCases) * 100
        val avgLatencySec = results.map { it.latencyMs }.average() / 1000.0

        // 4. Печать текстовой таблицы
        println("\n" + "=".repeat(85))
        println("                      HARNESS EVALUATION REPORT")
        println("=".repeat(85))
        println(String.format("%-4s | %-10s | %-10s | %-8s | %-8s | %s", "ID", "Expected", "Actual", "Latency", "Status", "Summary"))
        println("-".repeat(85))
        results.forEach { r ->
            val statusStr = if (r.isPassed) "PASS" else "FAIL"
            println(
                String.format(
                    "%-4d | %-10s | %-10s | %-6.2fs | %-8s | %s",
                    r.testCase.id,
                    r.testCase.expectedSentiment,
                    r.actualSentiment,
                    r.latencyMs / 1000.0,
                    statusStr,
                    r.summary
                )
            )
        }
        println("-".repeat(85))
        println(String.format("Accuracy: %.1f%%  (%d/%d passed)", accuracy, passedCases, totalCases))
        println(String.format("Avg Latency: %.2fs", avgLatencySec))
        println("=".repeat(85) + "\n")
    }
}
