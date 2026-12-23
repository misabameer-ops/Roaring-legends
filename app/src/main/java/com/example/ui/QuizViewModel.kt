package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampaignStoryBank
import com.example.data.CrisisQuestionBank
import com.example.data.LocalMissionRecord
import com.example.data.LocalProgressRepository
import com.example.model.AppTab
import com.example.model.BranchChoice
import com.example.model.CampaignResult
import com.example.model.CategoryStats
import com.example.model.CrisisCampaign
import com.example.model.CrisisCategory
import com.example.model.CrisisQuestion
import com.example.model.DecisionRecord
import com.example.model.EndingTone
import com.example.model.GameMode
import com.example.model.GameScreen
import com.example.model.LifelineType
import com.example.model.MeterDelta
import com.example.model.NarrativeNode
import com.example.model.QuestionDifficulty
import com.example.model.QuizResult
import com.example.model.UserProgress
import com.example.model.WorldMeters
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizSessionState(
    val mode: GameMode = GameMode.QUICK_BRIEFING,
    val category: CrisisCategory? = null,
    val queue: List<CrisisQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val correctCount: Int = 0,
    val answeredCount: Int = 0,
    val stability: Int = 72,
    val livesRemaining: Int = 3,
    val selectedOptionIndex: Int? = null,
    val timedOut: Boolean = false,
    val secondsRemaining: Int = 24,
    val totalSeconds: Int = 24,
    val eliminatedIndices: Set<Int> = emptySet(),
    val hintVisible: Boolean = false,
    val usedLifelines: Set<LifelineType> = emptySet(),
    val sessionCategoryStats: Map<CrisisCategory, CategoryStats> = emptyMap(),
) {
    val currentQuestion: CrisisQuestion?
        get() = queue.getOrNull(currentIndex)

    val isAnswered: Boolean
        get() = selectedOptionIndex != null || timedOut

    val totalPlannedQuestions: Int
        get() = if (mode == GameMode.ESCALATION) -1 else queue.size

    val isLastQuestion: Boolean
        get() = when (mode) {
            GameMode.ESCALATION -> livesRemaining <= 0 || stability <= 0
            else -> currentIndex >= queue.lastIndex
        }
}

data class CampaignSessionState(
    val campaign: CrisisCampaign = CampaignStoryBank.operationChokepoint,
    val currentNode: NarrativeNode = CampaignStoryBank.operationChokepoint.nodes.getValue(
        CampaignStoryBank.operationChokepoint.startNodeId
    ),
    val meters: WorldMeters = WorldMeters(),
    val selectedChoice: BranchChoice? = null,
    val decisions: List<DecisionRecord> = emptyList(),
    val tags: List<String> = emptyList(),
    val optimalInsights: Int = 0,
    val score: Int = 0,
    val pendingMeterDelta: MeterDelta? = null,
) {
    val hasChosen: Boolean get() = selectedChoice != null
}

data class WorldPulseUiState(
    val activeTab: AppTab = AppTab.HOME,
    val currentScreen: GameScreen = GameScreen.MAIN,
    val progress: UserProgress = UserProgress(),
    val missionHistory: List<LocalMissionRecord> = emptyList(),
    val selectedDifficultyFilter: QuestionDifficulty? = null,
    val quiz: QuizSessionState = QuizSessionState(),
    val quizResult: QuizResult? = null,
    val campaignSession: CampaignSessionState = CampaignSessionState(),
    val campaignResult: CampaignResult? = null,
    val feedbackPulseTrigger: Int = 0,
    val lastAnswerWasPositive: Boolean = true,
)

class QuizViewModel(
    private val repository: LocalProgressRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorldPulseUiState())
    val uiState: StateFlow<WorldPulseUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.progressFlow.collect { progress ->
                _uiState.update { it.copy(progress = progress) }
            }
        }
        viewModelScope.launch {
            repository.historyFlow.collect { items ->
                _uiState.update { it.copy(missionHistory = items) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab, currentScreen = GameScreen.MAIN) }
    }

    fun setDifficultyFilter(difficulty: QuestionDifficulty?) {
        _uiState.update { it.copy(selectedDifficultyFilter = difficulty) }
    }

    // ====================================================
    // STANDARD & ESCALATION QUIZ ENGINE
    // ====================================================

    fun startQuiz(
        mode: GameMode,
        category: CrisisCategory? = null,
        difficultyFilter: QuestionDifficulty? = _uiState.value.selectedDifficultyFilter,
    ) {
        timerJob?.cancel()

        val rawPool = CrisisQuestionBank.questionsForMode(category = category, shuffle = true)
            .let { list ->
                if (difficultyFilter != null && mode == GameMode.THEATER_FOCUS) {
                    val filtered = list.filter { it.difficulty == difficultyFilter }
                    filtered.ifEmpty { list }
                } else {
                    list
                }
            }

        val orderedPool = when (mode) {
            GameMode.QUICK_BRIEFING -> rawPool.take(8)
            GameMode.THEATER_FOCUS -> rawPool
            GameMode.ESCALATION -> rawPool.sortedBy { it.difficulty.ordinal }
                .groupBy { it.difficulty }
                .let { map ->
                    (map[QuestionDifficulty.STABILIZED].orEmpty().shuffled() +
                        map[QuestionDifficulty.ELEVATED].orEmpty().shuffled() +
                        map[QuestionDifficulty.CRITICAL].orEmpty().shuffled())
                }
        }.map { shuffleOptions(it) }

        val firstTimer = orderedPool.firstOrNull()?.difficulty?.timerSeconds ?: 24
        val session = QuizSessionState(
            mode = mode,
            category = category,
            queue = orderedPool,
            currentIndex = 0,
            stability = 72,
            livesRemaining = 3,
            secondsRemaining = firstTimer,
            totalSeconds = firstTimer,
        )

        _uiState.update {
            it.copy(
                currentScreen = GameScreen.QUIZ,
                quiz = session,
                quizResult = null,
            )
        }
        startTimerIfEnabled()
    }

    private fun shuffleOptions(question: CrisisQuestion): CrisisQuestion {
        val indexed = question.options.mapIndexed { idx, text -> idx to text }.shuffled()
        val newCorrect = indexed.indexOfFirst { it.first == question.correctIndex }
        return question.copy(
            options = indexed.map { it.second },
            correctIndex = newCorrect,
        )
    }

    private fun startTimerIfEnabled() {
        timerJob?.cancel()
        if (!_uiState.value.progress.timerEnabled) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                if (state.currentScreen != GameScreen.QUIZ || state.quiz.isAnswered) break
                val next = state.quiz.secondsRemaining - 1
                if (next <= 0) {
                    handleTimeout()
                    break
                } else {
                    _uiState.update {
                        it.copy(quiz = it.quiz.copy(secondsRemaining = next))
                    }
                }
            }
        }
    }

    fun selectAnswer(optionIndex: Int) {
        val state = _uiState.value
        val quiz = state.quiz
        val question = quiz.currentQuestion ?: return
        if (quiz.isAnswered || optionIndex in quiz.eliminatedIndices) return

        timerJob?.cancel()
        val isCorrect = optionIndex == question.correctIndex
        val speedBonus = if (state.progress.timerEnabled) {
            ((quiz.secondsRemaining.toFloat() / quiz.totalSeconds.coerceAtLeast(1)) * 50f).toInt()
        } else {
            20
        }
        val nextStreak = if (isCorrect) quiz.streak + 1 else 0
        val streakBonus = if (isCorrect) (nextStreak - 1).coerceAtMost(5) * 20 else 0
        val pointsEarned = if (isCorrect) question.difficulty.points + speedBonus + streakBonus else 0
        val stabilityDelta = if (isCorrect) 8 else -16
        val nextLives = if (quiz.mode == GameMode.ESCALATION && !isCorrect) {
            (quiz.livesRemaining - 1).coerceAtLeast(0)
        } else {
            quiz.livesRemaining
        }

        val prevCat = quiz.sessionCategoryStats[question.category] ?: CategoryStats()
        val updatedCatStats = quiz.sessionCategoryStats + (
            question.category to CategoryStats(
                answered = prevCat.answered + 1,
                correct = prevCat.correct + if (isCorrect) 1 else 0,
            )
            )

        _uiState.update {
            it.copy(
                quiz = quiz.copy(
                    selectedOptionIndex = optionIndex,
                    score = quiz.score + pointsEarned,
                    streak = nextStreak,
                    bestStreak = maxOf(quiz.bestStreak, nextStreak),
                    correctCount = quiz.correctCount + if (isCorrect) 1 else 0,
                    answeredCount = quiz.answeredCount + 1,
                    stability = (quiz.stability + stabilityDelta).coerceIn(0, 100),
                    livesRemaining = nextLives,
                    sessionCategoryStats = updatedCatStats,
                ),
                feedbackPulseTrigger = it.feedbackPulseTrigger + 1,
                lastAnswerWasPositive = isCorrect,
            )
        }
    }

    private fun handleTimeout() {
        val state = _uiState.value
        val quiz = state.quiz
        val question = quiz.currentQuestion ?: return
        if (quiz.isAnswered) return

        val nextLives = if (quiz.mode == GameMode.ESCALATION) {
            (quiz.livesRemaining - 1).coerceAtLeast(0)
        } else {
            quiz.livesRemaining
        }
        val prevCat = quiz.sessionCategoryStats[question.category] ?: CategoryStats()
        val updatedCatStats = quiz.sessionCategoryStats + (
            question.category to prevCat.copy(answered = prevCat.answered + 1)
            )

        _uiState.update {
            it.copy(
                quiz = quiz.copy(
                    timedOut = true,
                    secondsRemaining = 0,
                    streak = 0,
                    answeredCount = quiz.answeredCount + 1,
                    stability = (quiz.stability - 16).coerceIn(0, 100),
                    livesRemaining = nextLives,
                    sessionCategoryStats = updatedCatStats,
                ),
                feedbackPulseTrigger = it.feedbackPulseTrigger + 1,
                lastAnswerWasPositive = false,
            )
        }
    }

    fun useLifeline(type: LifelineType) {
        val quiz = _uiState.value.quiz
        val question = quiz.currentQuestion ?: return
        if (quiz.isAnswered || type in quiz.usedLifelines) return

        when (type) {
            LifelineType.TRIM_TWO -> {
                val wrongIndices = question.options.indices
                    .filter { it != question.correctIndex && it !in quiz.eliminatedIndices }
                    .shuffled()
                    .take(2)
                    .toSet()
                _uiState.update {
                    it.copy(
                        quiz = quiz.copy(
                            eliminatedIndices = quiz.eliminatedIndices + wrongIndices,
                            usedLifelines = quiz.usedLifelines + type,
                        )
                    )
                }
            }
            LifelineType.ANALYST_HINT -> {
                _uiState.update {
                    it.copy(
                        quiz = quiz.copy(
                            hintVisible = true,
                            usedLifelines = quiz.usedLifelines + type,
                        )
                    )
                }
            }
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        val quiz = state.quiz
        if (!quiz.isAnswered) return

        val shouldFinish = when (quiz.mode) {
            GameMode.ESCALATION -> quiz.livesRemaining <= 0 || quiz.stability <= 0
            else -> quiz.currentIndex >= quiz.queue.lastIndex
        }

        if (shouldFinish) {
            finishQuizSession()
            return
        }

        var nextQueue = quiz.queue
        var nextIndex = quiz.currentIndex + 1
        if (quiz.mode == GameMode.ESCALATION && nextIndex >= nextQueue.size) {
            nextQueue = nextQueue + CrisisQuestionBank.questionsForMode(shuffle = true)
                .map { shuffleOptions(it) }
        }
        val nextDuration = nextQueue[nextIndex].difficulty.timerSeconds

        _uiState.update {
            it.copy(
                quiz = quiz.copy(
                    queue = nextQueue,
                    currentIndex = nextIndex,
                    selectedOptionIndex = null,
                    timedOut = false,
                    secondsRemaining = nextDuration,
                    totalSeconds = nextDuration,
                    eliminatedIndices = emptySet(),
                    hintVisible = false,
                )
            )
        }
        startTimerIfEnabled()
    }

    private fun finishQuizSession() {
        timerJob?.cancel()
        val state = _uiState.value
        val quiz = state.quiz
        val isNewBest = quiz.score > state.progress.bestScore && quiz.score > 0
        val accuracy = if (quiz.answeredCount == 0) 0 else (quiz.correctCount * 100) / quiz.answeredCount

        val (rankTitle, rankSummary) = when {
            accuracy >= 90 && quiz.stability >= 75 ->
                "Global Crisis Director" to "Exceptional command across shifting global signals and high-stakes trade-offs."
            accuracy >= 70 ->
                "Lead Situation Analyst" to "Sharp judgment under pressure with solid cross-domain pattern recognition."
            accuracy >= 50 ->
                "Regional Desk Officer" to "Steady baseline response—review the key metrics to catch faster escalation cues."
            else ->
                "Field Observer" to "Early briefings are tough. Replay theaters or try Untimed mode to build mastery."
        }

        val result = QuizResult(
            mode = quiz.mode,
            category = quiz.category,
            score = quiz.score,
            correctCount = quiz.correctCount,
            totalAnswered = quiz.answeredCount,
            bestStreak = quiz.bestStreak,
            finalStability = quiz.stability,
            isNewBestScore = isNewBest,
            rankTitle = rankTitle,
            rankSummary = rankSummary,
        )

        _uiState.update {
            it.copy(
                currentScreen = GameScreen.RESULT,
                quizResult = result,
            )
        }

        viewModelScope.launch {
            repository.recordQuizSession(
                title = quiz.category?.displayName ?: quiz.mode.title,
                outcome = rankTitle,
                score = quiz.score,
                bestStreak = quiz.bestStreak,
                answered = quiz.answeredCount,
                correct = quiz.correctCount,
                detailSummary = "${quiz.correctCount}/${quiz.answeredCount} correct • ${quiz.stability}% stability",
                perCategory = quiz.sessionCategoryStats,
            )
        }
    }

    // ====================================================
    // BRANCHING NARRATIVE CAMPAIGN ENGINE
    // ====================================================

    fun startCampaign(campaign: CrisisCampaign) {
        timerJob?.cancel()
        val startNode = campaign.nodes.getValue(campaign.startNodeId)
        _uiState.update {
            it.copy(
                currentScreen = GameScreen.CAMPAIGN_PLAY,
                campaignSession = CampaignSessionState(
                    campaign = campaign,
                    currentNode = startNode,
                    meters = WorldMeters(stability = 60, economy = 58, trust = 58, resilience = 56),
                ),
                campaignResult = null,
            )
        }
    }

    fun selectCampaignChoice(choice: BranchChoice) {
        val session = _uiState.value.campaignSession
        if (session.hasChosen) return

        val updatedMeters = session.meters.apply(choice.meterDelta)
        val record = DecisionRecord(
            actNumber = session.currentNode.actNumber,
            nodeTitle = session.currentNode.title,
            choiceLabel = choice.label,
            consequenceSummary = choice.consequenceSummary,
            consequenceTag = choice.consequenceTag,
            wasOptimalInsight = choice.isOptimalInsight,
            meterDelta = choice.meterDelta,
        )
        val scoreDelta = (if (choice.isOptimalInsight) 220 else 110) +
            ((updatedMeters.average - session.meters.average).coerceAtLeast(0) * 12)

        _uiState.update {
            it.copy(
                campaignSession = session.copy(
                    meters = updatedMeters,
                    selectedChoice = choice,
                    decisions = session.decisions + record,
                    tags = session.tags + choice.consequenceTag,
                    optimalInsights = session.optimalInsights + if (choice.isOptimalInsight) 1 else 0,
                    score = session.score + scoreDelta,
                    pendingMeterDelta = choice.meterDelta,
                ),
                feedbackPulseTrigger = it.feedbackPulseTrigger + 1,
                lastAnswerWasPositive = choice.isOptimalInsight,
            )
        }
    }

    fun advanceCampaignNode() {
        val state = _uiState.value
        val session = state.campaignSession
        val chosen = session.selectedChoice ?: return
        val nextId = chosen.nextNodeId

        if (nextId == null) {
            val ending = CampaignStoryBank.resolveEnding(
                campaign = session.campaign,
                meters = session.meters,
                tags = session.tags,
            )
            val endingBonus = when (ending.tone) {
                EndingTone.TRIUMPH -> 300
                EndingTone.TRANSFORMATION -> 280
                EndingTone.PRAGMATIC -> 180
                EndingTone.CRITICAL -> 80
            }
            val finalScore = session.score + endingBonus + session.meters.average * 5
            val wasNewEnding = ending.id !in state.progress.unlockedEndings
            val campaignEndingIds = session.campaign.endings.map { it.id }.toSet()
            val unlockedForCampaign = (state.progress.unlockedEndings + ending.id)
                .count { it in campaignEndingIds }

            val result = CampaignResult(
                campaign = session.campaign,
                ending = ending,
                finalMeters = session.meters,
                decisions = session.decisions,
                optimalInsights = session.optimalInsights,
                score = finalScore,
                isNewlyUnlockedEnding = wasNewEnding,
                totalUnlockedForCampaign = unlockedForCampaign,
            )

            _uiState.update {
                it.copy(
                    currentScreen = GameScreen.CAMPAIGN_ENDING,
                    campaignResult = result,
                )
            }

            viewModelScope.launch {
                repository.recordCampaignEnding(
                    campaignTitle = session.campaign.title,
                    endingId = ending.id,
                    endingTitle = ending.title,
                    score = finalScore,
                    pathwaySummary = session.tags.joinToString(" → "),
                )
            }
            return
        }

        val nextNode = session.campaign.nodes[nextId] ?: return
        _uiState.update {
            it.copy(
                campaignSession = session.copy(
                    currentNode = nextNode,
                    selectedChoice = null,
                    pendingMeterDelta = null,
                )
            )
        }
    }

    // ====================================================
    // NAVIGATION & PREFERENCES
    // ====================================================

    fun exitActiveSession() {
        timerJob?.cancel()
        _uiState.update { it.copy(currentScreen = GameScreen.MAIN) }
    }

    fun handleBack(): Boolean {
        val state = _uiState.value
        return when {
            state.currentScreen != GameScreen.MAIN -> {
                exitActiveSession()
                true
            }
            state.activeTab != AppTab.HOME -> {
                _uiState.update { it.copy(activeTab = AppTab.HOME) }
                true
            }
            else -> false
        }
    }

    fun toggleTimer(enabled: Boolean) {
        viewModelScope.launch { repository.setTimerEnabled(enabled) }
    }

    fun toggleHaptics(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkTheme(enabled) }
    }

    fun resetProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
