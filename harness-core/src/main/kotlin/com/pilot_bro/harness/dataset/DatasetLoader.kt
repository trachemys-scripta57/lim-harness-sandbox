package com.pilot_bro.com.pilot_bro.harness.dataset

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue

object DatasetLoader {

    private val mapper = jacksonObjectMapper()

    /**
     * «агружает список тестовых кейсов из JSON-файла в директории resources.
     *
     * @param resourcePath путь к файлу относительно resources (например, "datasets/sentiment_dataset.json")
     */
    fun loadSentimentDataset(resourcePath: String): List<TestCase> {
        val stream = javaClass.classLoader.getResourceAsStream(resourcePath)
            ?: throw IllegalStateException("‘айл датасета не найден в resources: $resourcePath")

        // явное декодирование в UTF-8 дл€ предотвращени€ ошибок кодировки
        val jsonContent = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }

        return mapper.readValue(jsonContent)
    }
}
