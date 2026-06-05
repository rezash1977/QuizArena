package com.example.data.repository

import com.example.data.database.QuizDao
import com.example.data.database.MatchHistoryEntity
import com.example.data.database.UserStatsEntity
import com.example.data.model.PlayerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuizRepository(private val quizDao: QuizDao) {

    // Retrieve user stats and map to domain model
    val userProfileFlow: Flow<PlayerProfile?> = quizDao.getUserStatsFlow().map { entity ->
        entity?.let {
            PlayerProfile(
                name = it.name,
                avatarId = it.avatarId,
                level = it.level,
                xp = it.xp,
                rating = it.rating,
                coins = it.coins,
                wins = it.wins,
                losses = it.losses,
                draws = it.draws
            )
        }
    }

    // Retrieve match history flow
    val matchHistoryFlow: Flow<List<MatchHistoryEntity>> = quizDao.getMatchHistoryFlow()

    suspend fun getOrInitializeProfile(): PlayerProfile {
        val existing = quizDao.getUserStats()
        if (existing != null) {
            return PlayerProfile(
                name = existing.name,
                avatarId = existing.avatarId,
                level = existing.level,
                xp = existing.xp,
                rating = existing.rating,
                coins = existing.coins,
                wins = existing.wins,
                losses = existing.losses,
                draws = existing.draws
            )
        } else {
            // First time loading - initialize with 1000 rating, 500 coins, default Farsi name
            val defaultStats = UserStatsEntity(
                id = 1,
                name = "کوییز باز قهرمان",
                avatarId = "avatar_orange",
                level = 1,
                xp = 0,
                rating = 1000,
                coins = 500,
                wins = 0,
                losses = 0,
                draws = 0
            )
            quizDao.saveUserStats(defaultStats)
            return PlayerProfile(
                name = defaultStats.name,
                avatarId = defaultStats.avatarId,
                level = defaultStats.level,
                xp = defaultStats.xp,
                rating = defaultStats.rating,
                coins = defaultStats.coins,
                wins = defaultStats.wins,
                losses = defaultStats.losses,
                draws = defaultStats.draws
            )
        }
    }

    suspend fun updateProfile(profile: PlayerProfile) {
        val entity = UserStatsEntity(
            id = 1,
            name = profile.name,
            avatarId = profile.avatarId,
            level = profile.level,
            xp = profile.xp,
            rating = profile.rating,
            coins = profile.coins,
            wins = profile.wins,
            losses = profile.losses,
            draws = profile.draws
        )
        quizDao.saveUserStats(entity)
    }

    suspend fun saveMatchResult(
        opponentName: String,
        opponentAvatar: String,
        categoryId: String,
        playerCorrectCount: Int,
        opponentCorrectCount: Int,
        result: String
    ) {
        val matchResult = MatchHistoryEntity(
            opponentName = opponentName,
            opponentAvatar = opponentAvatar,
            categoryId = categoryId,
            playerCorrectCount = playerCorrectCount,
            opponentCorrectCount = opponentCorrectCount,
            result = result
        )
        quizDao.insertMatchHistory(matchResult)
    }

    suspend fun clearAllHistory() {
        quizDao.clearHistory()
    }
}
