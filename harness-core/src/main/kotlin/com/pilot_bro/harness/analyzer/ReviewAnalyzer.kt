package com.pilot_bro.com.pilot_bro.harness.analyzer

import dev.langchain4j.service.SystemMessage
import dev.langchain4j.service.UserMessage

interface ReviewAnalyzer {
    @SystemMessage(fromResource = "prompts/sentiment_system.txt")
    fun analyze(@UserMessage text: String): ReviewAnalysis
}
