package com.journal.app.domain.model

data class Journal(
    val id: Long = 0,
    val title: String,
    val content: String,
    val mood: Mood = Mood.NEUTRAL,
    val weather: Weather = Weather.SUNNY,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val imagePaths: List<String> = emptyList(),
    val audioPath: String? = null,
    val tags: List<String> = emptyList(),
    val wordCount: Int = 0,
    val isAiDraft: Boolean = false
)

enum class Mood(val label: String, val emoji: String) {
    HAPPY("행복", "😊"),
    EXCITED("신남", "🤩"),
    GRATEFUL("감사", "🙏"),
    NEUTRAL("보통", "😐"),
    ANXIOUS("불안", "😰"),
    SAD("슬픔", "😢"),
    ANGRY("화남", "😤")
}

enum class Weather(val label: String, val emoji: String) {
    SUNNY("맑음", "☀️"),
    CLOUDY("흐림", "☁️"),
    RAINY("비", "🌧️"),
    SNOWY("눈", "❄️"),
    WINDY("바람", "💨"),
    FOGGY("안개", "🌫️")
}

data class Statistics(
    val totalCount: Int,
    val averageWordCount: Int,
    val moodDistribution: Map<Mood, Int>,
    val dailyActivity: Map<String, Int>,
    val maxWordCount: Int,
    val totalWordCount: Int,
    val currentStreakDays: Int
)
