package com.example.data.model

import com.squareup.moshi.JsonClass

enum class QuizCategory(
    val id: String,
    val titlePersian: String,
    val titleEnglish: String,
    val iconName: String, // Material Icon name
    val colorHex: String
) {
    GENERAL("general", "اطلاعات عمومی", "General Info", "Info", "#FF9F43"),
    SCIENCE("science", "علم و فناوری", "Science & Tech", "Settings", "#00D2D3"),
    ART("art", "هنر و سینما", "Art & Cinema", "Star", "#9F5AFD"),
    SPORTS("sports", "ورزش", "Sports", "Play", "#10AC84"),
    HISTORY("history", "تاریخ و جغرافیا", "History & Geo", "Place", "#FF6B6B"),
    LITERATURE("literature", "زبان و ادبیات", "Literature", "Edit", "#54A0FF")
}

@JsonClass(generateAdapter = true)
data class Question(
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val category: String,
    val difficulty: String = "medium",
    val fact: String? = null // Post-question educational fact
)

data class PlayerProfile(
    val name: String,
    val avatarId: String,
    val level: Int,
    val xp: Int,
    val rating: Int,
    val coins: Int,
    val wins: Int,
    val losses: Int,
    val draws: Int
)

enum class MatchResult {
    WIN, LOSS, DRAW, ONGOING
}

data class LiveMatchState(
    val matchId: String,
    val category: QuizCategory,
    val questions: List<Question>,
    val currentQuestionIndex: Int,
    val playerAnswers: List<Boolean?>, // null means not answered yet, true = correct, false = incorrect
    val opponentAnswers: List<Boolean?>, // simulated real-time choices
    val opponentName: String,
    val opponentAvatar: String,
    val opponentRating: Int,
    val opponentLevel: Int,
    val coinsWagered: Int = 50,
    val isFinished: Boolean = false,
    val result: MatchResult = MatchResult.ONGOING
)

data class LeaderboardEntry(
    val name: String,
    val rating: Int,
    val level: Int,
    val avatar: String,
    val isCurrentUser: Boolean = false
)
