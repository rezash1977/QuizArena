package com.example.ui

import android.app.Application
import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiQuizService
import com.example.data.database.QuizDatabase
import com.example.data.model.*
import com.example.data.repository.QuizRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

enum class ScreenState {
    DASHBOARD,
    MATCHMAKING,
    PLAYING,
    ROUND_RESULT,
    LEADERBOARD,
    EDIT_PROFILE
}

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: QuizRepository
    private val TAG = "QuizViewModel"

    // UI state flows
    private val _screenState = MutableStateFlow(ScreenState.DASHBOARD)
    val screenState: StateFlow<ScreenState> = _screenState.asStateFlow()

    private val _playerProfile = MutableStateFlow<PlayerProfile?>(null)
    val playerProfile: StateFlow<PlayerProfile?> = _playerProfile.asStateFlow()

    private val _matchHistory = MutableStateFlow<List<com.example.data.database.MatchHistoryEntity>>(emptyList())
    val matchHistory: StateFlow<List<com.example.data.database.MatchHistoryEntity>> = _matchHistory.asStateFlow()

    // Game Session states
    private val _activeMatch = MutableStateFlow<LiveMatchState?>(null)
    val activeMatch: StateFlow<LiveMatchState?> = _activeMatch.asStateFlow()

    private val _selectedCategory = MutableStateFlow<QuizCategory?>(null)
    val selectedCategory: StateFlow<QuizCategory?> = _selectedCategory.asStateFlow()

    // Matchmaking State: "searching", "matched", "idle"
    private val _matchmakingStatus = MutableStateFlow("idle")
    val matchmakingStatus: StateFlow<String> = _matchmakingStatus.asStateFlow()

    // Live Play States
    private val _currentQuestionTimer = MutableStateFlow(150) // 15.0 seconds (expressed in tenths of a second)
    val currentQuestionTimer: StateFlow<Int> = _currentQuestionTimer.asStateFlow()

    private val _selectedAnswerIndex = MutableStateFlow<Int?>(null) // index selected by player, null if thinking
    val selectedAnswerIndex: StateFlow<Int?> = _selectedAnswerIndex.asStateFlow()

    private val _opponentAnswerIndex = MutableStateFlow<Int?>(null) // simulated index selected by opponent, null if thinking
    val opponentAnswerIndex: StateFlow<Int?> = _opponentAnswerIndex.asStateFlow()

    private val _opponentIsThinking = MutableStateFlow(true)
    val opponentIsThinking: StateFlow<Boolean> = _opponentIsThinking.asStateFlow()

    private val _currentQuestionRevealed = MutableStateFlow(false) // whether answer validation/facts are displayed
    val currentQuestionRevealed: StateFlow<Boolean> = _currentQuestionRevealed.asStateFlow()

    private val _isLoadingQuestions = MutableStateFlow(false)
    val isLoadingQuestions: StateFlow<Boolean> = _isLoadingQuestions.asStateFlow()

    // Round stats of the last finished game
    private val _lastGameStats = MutableStateFlow<Triple<Int, Int, Int>?>(null) // CorrectAnswers, XPEarned, CoinsEarned
    val lastGameStats: StateFlow<Triple<Int, Int, Int>?> = _lastGameStats.asStateFlow()

    // Simulated opponents pool representing authentic online players
    private val simulatedOpponents = listOf(
        Pair("آرش_آریایی", Pair("avatar_orange", Pair(1120, 8))),
        Pair("بردیا_کوییزباز", Pair("avatar_purple", Pair(1280, 12))),
        Pair("سارا_تیزبین", Pair("avatar_cyan", Pair(1590, 18))),
        Pair("الناز_دانشمند", Pair("avatar_red", Pair(1980, 24))),
        Pair("مهران_شطرنجی", Pair("avatar_green", Pair(1350, 11))),
        Pair("سولماز_نخبه", Pair("avatar_gold", Pair(2350, 32))),
        Pair("فریبرز_کبیر", Pair("avatar_red", Pair(1420, 14))),
        Pair("دنا_رئال", Pair("avatar_purple", Pair(1185, 9))),
        Pair("کیان_تاجدار", Pair("avatar_gold", Pair(1870, 21))),
        Pair("نیلوفر_دانش", Pair("avatar_cyan", Pair(1660, 19)))
    )

    private var countdownJob: CountDownTimer? = null

    init {
        val database = QuizDatabase.getDatabase(application)
        repository = QuizRepository(database.quizDao())

        // Load profile and match history streams
        viewModelScope.launch {
            val initialProfile = repository.getOrInitializeProfile()
            _playerProfile.value = initialProfile

            repository.userProfileFlow.filterNotNull().collect { profile ->
                _playerProfile.value = profile
            }
        }

        viewModelScope.launch {
            repository.matchHistoryFlow.collect { list ->
                _matchHistory.value = list
            }
        }
    }

    fun setScreen(state: ScreenState) {
        _screenState.value = state
    }

    fun selectCategory(category: QuizCategory) {
        _selectedCategory.value = category
    }

    /**
     * Start the real-time matchmaking process and simulated opponent binding
     */
    fun startMatchmaking(category: QuizCategory) {
        _selectedCategory.value = category
        _screenState.value = ScreenState.MATCHMAKING
        _matchmakingStatus.value = "searching"

        viewModelScope.launch {
            _isLoadingQuestions.value = true
            // Load questions in the background (Gemini with fallback)
            val questions = withContext(Dispatchers.IO) {
                GeminiQuizService.generateCategoryQuestions(category)
            }
            _isLoadingQuestions.value = false

            // Delay for simulated radar pulse (3 seconds)
            delay(3000)

            // Select random simulated opponent
            val opp = simulatedOpponents.random()
            val opponentName = opp.first
            val opponentAvatar = opp.second.first
            val opponentRating = opp.second.second.first
            val opponentLevel = opp.second.second.second

            _matchmakingStatus.value = "matched"
            delay(1500) // Visual confirmation delay

            // Establish the live match room
            _activeMatch.value = LiveMatchState(
                matchId = "match_" + System.currentTimeMillis() % 100000,
                category = category,
                questions = questions,
                currentQuestionIndex = 0,
                playerAnswers = List(questions.size) { null },
                opponentAnswers = List(questions.size) { null },
                opponentName = opponentName,
                opponentAvatar = opponentAvatar,
                opponentRating = opponentRating,
                opponentLevel = opponentLevel
            )

            // Transition to Arena
            _screenState.value = ScreenState.PLAYING
            startQuestionTurn()
        }
    }

    /**
     * Start a 15-second countdown turn for the active question
     */
    private fun startQuestionTurn() {
        val match = _activeMatch.value ?: return
        val currentQ = match.questions.getOrNull(match.currentQuestionIndex) ?: return

        _selectedAnswerIndex.value = null
        _opponentAnswerIndex.value = null
        _opponentIsThinking.value = true
        _currentQuestionRevealed.value = false
        _currentQuestionTimer.value = 150 // 15.0 seconds

        // Start Simulated Opponent Answer calculation
        simulateOpponentAnswer(currentQ)

        // CountDownTimer ticking every 100ms
        countdownJob?.cancel()
        countdownJob = object : CountDownTimer(15000, 100) {
            override fun onTick(millisUntilFinished: Long) {
                _currentQuestionTimer.value = (millisUntilFinished / 100).toInt()
            }

            override fun onFinish() {
                _currentQuestionTimer.value = 0
                revealAnswer()
            }
        }.start()
    }

    /**
     * Simulate opponent answering after a random, realistic delay
     */
    private fun simulateOpponentAnswer(question: Question) {
        viewModelScope.launch {
            // Simulated player delays 2 to 7 seconds
            val delayMs = Random.nextLong(2200, 6800)
            delay(delayMs)

            if (_activeMatch.value != null && !_currentQuestionRevealed.value) {
                // Determine accuracy based on opponent's rating tier
                val isCorrect = Random.nextFloat() < 0.72f // 72% success rate
                val optionIndex = if (isCorrect) {
                    question.correctAnswerIndex
                } else {
                    // Random incorrect choice
                    val incorrectIndexes = (0..3).filter { it != question.correctAnswerIndex }
                    incorrectIndexes.random()
                }

                _opponentAnswerIndex.value = optionIndex
                _opponentIsThinking.value = false

                // If player has already answered, auto-reveal after a small buffer
                if (_selectedAnswerIndex.value != null) {
                    delay(1000)
                    revealAnswer()
                }
            }
        }
    }

    /**
     * Set selection for player
     */
    fun selectPlayerAnswer(index: Int) {
        if (_selectedAnswerIndex.value != null || _currentQuestionRevealed.value) return // already selected

        _selectedAnswerIndex.value = index

        // If opponent has already made their move, we can reveal the results
        if (!_opponentIsThinking.value) {
            viewModelScope.launch {
                delay(800)
                revealAnswer()
            }
        }
    }

    /**
     * Stop timer and reveal visual answers/lessons for both parties
     */
    fun revealAnswer() {
        if (_currentQuestionRevealed.value) return
        countdownJob?.cancel()
        _currentQuestionRevealed.value = true

        val match = _activeMatch.value ?: return
        val currentQIndex = match.currentQuestionIndex
        val currentQ = match.questions.getOrNull(currentQIndex) ?: return

        // Set timed out options if empty
        val playerChoice = _selectedAnswerIndex.value
        val opponentChoice = _opponentAnswerIndex.value ?: -1 // -1 means timed out

        val isPlayerCorrect = playerChoice == currentQ.correctAnswerIndex
        val isOpponentCorrect = opponentChoice == currentQ.correctAnswerIndex

        // Update active match record array
        val updatedPlayerAnswers = match.playerAnswers.toMutableList()
        updatedPlayerAnswers[currentQIndex] = isPlayerCorrect

        val updatedOpponentAnswers = match.opponentAnswers.toMutableList()
        updatedOpponentAnswers[currentQIndex] = isOpponentCorrect

        _activeMatch.value = match.copy(
            playerAnswers = updatedPlayerAnswers,
            opponentAnswers = updatedOpponentAnswers
        )

        // Make opponent stop "thinking" if they timed out
        if (_opponentIsThinking.value) {
            _opponentIsThinking.value = false
            _opponentAnswerIndex.value = -1
        }
    }

    /**
     * Proceed to the next question turn or finalize game scorecard
     */
    fun nextQuestion() {
        val match = _activeMatch.value ?: return
        val nextIdx = match.currentQuestionIndex + 1

        if (nextIdx < match.questions.size) {
            _activeMatch.value = match.copy(currentQuestionIndex = nextIdx)
            startQuestionTurn()
        } else {
            finalizeMatch()
        }
    }

    /**
     * Compute statistics, payouts, XP levels, and serialize results in Room DBS
     */
    private fun finalizeMatch() {
        val match = _activeMatch.value ?: return
        val profile = _playerProfile.value ?: return

        val playerCorrect = match.playerAnswers.count { it == true }
        val opponentCorrect = match.opponentAnswers.count { it == true }

        val res = when {
            playerCorrect > opponentCorrect -> MatchResult.WIN
            playerCorrect < opponentCorrect -> MatchResult.LOSS
            else -> MatchResult.DRAW
        }

        // Calculations for Level-Ups and Coin distributions
        var ratingDelta = 0
        var coinsEarned = 0
        var xpEarned = playerCorrect * 20 // 20 XP per right trivia

        var newWins = profile.wins
        var newLosses = profile.losses
        var newDraws = profile.draws

        when (res) {
            MatchResult.WIN -> {
                ratingDelta = 25
                coinsEarned = 100 // Double back wagered coins
                xpEarned += 50    // Win bonus
                newWins++
            }
            MatchResult.LOSS -> {
                ratingDelta = -15
                coinsEarned = 10  // Consolidation prize
                newLosses++
            }
            MatchResult.DRAW -> {
                ratingDelta = 5
                coinsEarned = 40  // Split pot
                xpEarned += 20    // Draw bonus
                newDraws++
            }
            else -> {}
        }

        val finalRating = (profile.rating + ratingDelta).coerceAtLeast(100)
        val finalCoins = (profile.coins - 50 + coinsEarned).coerceAtLeast(0) // subtract wager, add earnings

        // Handle XP Leveling (100 standard XP per level benchmark)
        var totalXp = profile.xp + xpEarned
        var finalLevel = profile.level
        while (totalXp >= finalLevel * 100) {
            totalXp -= (finalLevel * 100)
            finalLevel++
        }

        val updatedProfile = profile.copy(
            level = finalLevel,
            xp = totalXp,
            rating = finalRating,
            coins = finalCoins,
            wins = newWins,
            losses = newLosses,
            draws = newDraws
        )

        _lastGameStats.value = Triple(playerCorrect, xpEarned, coinsEarned)

        _activeMatch.value = match.copy(
            isFinished = true,
            result = res,
            playerAnswers = match.playerAnswers,
            opponentAnswers = match.opponentAnswers
        )

        // Save progress persistently to Room Database
        viewModelScope.launch {
            repository.updateProfile(updatedProfile)
            repository.saveMatchResult(
                opponentName = match.opponentName,
                opponentAvatar = match.opponentAvatar,
                categoryId = match.category.id,
                playerCorrectCount = playerCorrect,
                opponentCorrectCount = opponentCorrect,
                result = res.name
            )
            // Reload local profile representation
            _playerProfile.value = updatedProfile
        }

        _screenState.value = ScreenState.ROUND_RESULT
    }

    /**
     * Update user profile edit parameters
     */
    fun saveEditedProfile(newName: String, newAvatarId: String) {
        val profile = _playerProfile.value ?: return
        val updated = profile.copy(name = newName.trim(), avatarId = newAvatarId)

        viewModelScope.launch {
            repository.updateProfile(updated)
            _playerProfile.value = updated
            _screenState.value = ScreenState.DASHBOARD
        }
    }

    /**
     * Clear statistics to restart
     */
    fun resetAllGameStats() {
        viewModelScope.launch {
            repository.clearAllHistory()
            val resetProfile = PlayerProfile(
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
            repository.updateProfile(resetProfile)
            _playerProfile.value = resetProfile
        }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
    }
}
