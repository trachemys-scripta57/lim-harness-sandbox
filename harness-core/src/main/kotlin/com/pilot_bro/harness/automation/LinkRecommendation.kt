package com.pilot_bro.harness.automation

data class LinkRecommendation(
    val targetNote: String,
    val reason: String,
    val similarityScore: Double
)
