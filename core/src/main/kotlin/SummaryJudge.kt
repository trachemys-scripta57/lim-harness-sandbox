package com.pilot_bro

import dev.langchain4j.model.chat.request.ResponseFormat
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel
import dev.langchain4j.service.AiServices
import dev.langchain4j.service.SystemMessage
import dev.langchain4j.service.UserMessage

data class JudgeEvaluation(
    val score: Int,       // Оценка от 1 до 5
    val reasoning: String // Пояснение оценки
)

interface SummaryJudge {
    @SystemMessage("""
        Ты — объективный эксперт по оценке качества суммаризации текста (LLM-судья).
        Оцени краткое резюме (Summary), сгенерированное по исходному тексту отзыва (Source Text).
        
        Критерии:
        - 5: Отличное резюме без лишних деталей и галлюцинаций.
        - 3-4: Хорошее резюме, но присутствуют незначительные неточности.
        - 1-2: Резюме противоречит тексту отзыва или скопировано из шаблона.
        
        Ответь строго в формате JSON: {"score": 5, "reasoning": "Причина..."}
    """)
    fun evaluate(
        @UserMessage("Source Text: {text}\nGenerated Summary: {summary}") text: String,
        summary: String
    ): JudgeEvaluation
}

// Инициализация Gemini арбитра в коде теста:
val judgeModel = GoogleAiGeminiChatModel.builder()
    .apiKey(System.getenv("GEMINI_API_KEY") ?: "YOUR_GEMINI_API_KEY")
    .modelName("gemini-1.5-flash")
    .temperature(0.0)
    .responseFormat(ResponseFormat.JSON) // <-- Передаем ResponseFormat.JSON вместо "json"
    .build()

val judge: SummaryJudge = AiServices.create(SummaryJudge::class.java, judgeModel)
