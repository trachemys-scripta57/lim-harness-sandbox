package com.pilot_bro.com.pilot_bro.harness.judge

import dev.langchain4j.service.SystemMessage
import dev.langchain4j.service.UserMessage
import dev.langchain4j.service.V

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
    @UserMessage("Source Text: {text}\nGenerated Summary: {summary}")
    fun evaluate(
        @V("text") text: String,
        @V("summary") summary: String
    ): JudgeEvaluation
}
