package com.pilot_bro.com.pilot_bro.harness.report

import com.pilot_bro.com.pilot_bro.harness.dataset.TestCase

data class TestResult(
    val testCase: TestCase,
    val actualSentiment: String,
    val confidence: Double,
    val summary: String,
    val latencyMs: Long,
    val isPassed: Boolean,
    val judgeScore: Int? = null
)
