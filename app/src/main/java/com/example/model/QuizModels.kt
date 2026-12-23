package com.example.model

import androidx.annotation.DrawableRes

enum class AppTab {
    HOME,
    CAMPAIGNS,
    THEATERS,
    STATS,
}

enum class GameScreen {
    MAIN,
    QUIZ,
    CAMPAIGN_PLAY,
    RESULT,
    CAMPAIGN_ENDING,
}

enum class CrisisCategory(
    val displayName: String,
    val shortName: String,
    val code: String,
    val subtitle: String,
    val alertLevel: String,
) {
    CLIMATE_WATER(
        displayName = "Climate & Water",
        shortName = "Climate",
        code = "CLM",
        subtitle = "Tipping points, rivers, extreme heat & adaptation",
        alertLevel = "HIGH",
    ),
    ENERGY_GRID(
        displayName = "Energy & Grid",
        shortName = "Energy",
        code = "ENG",
        subtitle = "Solar surge, batteries, critical minerals & SMRs",
        alertLevel = "ELEVATED",
    ),
    CYBER_AI(
        displayName = "Cyber & AI Safety",
        shortName = "Cyber/AI",
        code = "CYB",
        subtitle = "Subsea cables, deepfakes, chips & AI governance",
        alertLevel = "CRITICAL",
    ),
    TRADE_ECONOMY(
        displayName = "Trade & Economy",
        shortName = "Trade",
        code = "TRD",
        subtitle = "Maritime chokepoints, sovereign debt & nearshoring",
        alertLevel = "HIGH",
    ),
    GLOBAL_HEALTH(
        displayName = "Global Health",
        shortName = "Health",
        code = "HLT",
        subtitle = "AMR resistance, heat mortality & vaccine logistics",
        alertLevel = "ELEVATED",
    ),
    DIPLOMACY_SECURITY(
        displayName = "Diplomacy & Space",
        shortName = "Security",
        code = "DIP",
        subtitle = "Orbital debris, Arctic routes & food corridors",
        alertLevel = "HIGH",
    ),
}

enum class QuestionDifficulty(val label: String, val points: Int, val timerSeconds: Int) {
    STABILIZED("Analyst", 100, 28),
    ELEVATED("Director", 140, 24),
    CRITICAL("Red Alert", 180, 20),
}

enum class GameMode(val title: String, val subtitle: String) {
    QUICK_BRIEFING("Global Briefing", "8 mixed modern crisis questions"),
    ESCALATION("Crisis Escalation", "Endless survival • 3 response tokens"),
    THEATER_FOCUS("Theater Deep Dive", "Focused dossier by crisis domain"),
}

enum class LifelineType {
    TRIM_TWO,
    ANALYST_HINT,
}

data class CrisisQuestion(
    val id: String,
    val category: CrisisCategory,
    val difficulty: QuestionDifficulty,
    val alertTag: String,
    val region: String,
    val yearLabel: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val hint: String,
    val debrief: String,
    val keyMetricValue: String,
    val keyMetricLabel: String,
)

data class QuizResult(
    val mode: GameMode,
    val category: CrisisCategory?,
    val score: Int,
    val correctCount: Int,
    val totalAnswered: Int,
    val bestStreak: Int,
    val finalStability: Int,
    val isNewBestScore: Boolean,
    val rankTitle: String,
    val rankSummary: String,
)

data class CategoryStats(
    val answered: Int = 0,
    val correct: Int = 0,
) {
    val accuracyPercent: Int
        get() = if (answered == 0) 0 else ((correct * 100f) / answered).toInt()
}

data class UserProgress(
    val bestScore: Int = 0,
    val bestStreak: Int = 0,
    val totalGames: Int = 0,
    val totalAnswered: Int = 0,
    val totalCorrect: Int = 0,
    val timerEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val darkTheme: Boolean = true,
    val categoryStats: Map<CrisisCategory, CategoryStats> = emptyMap(),
    val unlockedEndings: Set<String> = emptySet(),
    val campaignsCompleted: Int = 0,
) {
    val overallAccuracy: Int
        get() = if (totalAnswered == 0) 0 else ((totalCorrect * 100f) / totalAnswered).toInt()
}

// ==========================================
// BRANCHING NARRATIVE CAMPAIGN MODELS
// ==========================================

data class WorldMeters(
    val stability: Int = 60,
    val economy: Int = 60,
    val trust: Int = 60,
    val resilience: Int = 60,
) {
    fun apply(delta: MeterDelta): WorldMeters = WorldMeters(
        stability = (stability + delta.stability).coerceIn(0, 100),
        economy = (economy + delta.economy).coerceIn(0, 100),
        trust = (trust + delta.trust).coerceIn(0, 100),
        resilience = (resilience + delta.resilience).coerceIn(0, 100),
    )

    val average: Int
        get() = (stability + economy + trust + resilience) / 4
}

data class MeterDelta(
    val stability: Int = 0,
    val economy: Int = 0,
    val trust: Int = 0,
    val resilience: Int = 0,
)

data class BranchChoice(
    val id: String,
    val label: String,
    val subLabel: String,
    val isOptimalInsight: Boolean,
    val consequenceTag: String,
    val consequenceSummary: String,
    val intelNote: String,
    val meterDelta: MeterDelta,
    val nextNodeId: String?, // null means compute ending
)

data class NarrativeNode(
    val id: String,
    val campaignId: String,
    val actNumber: Int,
    val totalActs: Int,
    val category: CrisisCategory,
    val codeTag: String,
    val location: String,
    val title: String,
    val briefing: String,
    val keyFactBadge: String,
    val triggeredByLabel: String?, // Explains why this node appeared from earlier choice
    val choices: List<BranchChoice>,
)

data class CampaignEnding(
    val id: String,
    val campaignId: String,
    val title: String,
    val archetype: String,
    val tone: EndingTone,
    val epilogue: String,
    val worldOutlook: String,
    val requiredTagHint: String,
)

enum class EndingTone {
    TRIUMPH,
    PRAGMATIC,
    TRANSFORMATION,
    CRITICAL,
}

data class DecisionRecord(
    val actNumber: Int,
    val nodeTitle: String,
    val choiceLabel: String,
    val consequenceSummary: String,
    val consequenceTag: String,
    val wasOptimalInsight: Boolean,
    val meterDelta: MeterDelta,
)

data class CrisisCampaign(
    val id: String,
    val title: String,
    val codeName: String,
    val tagline: String,
    val actsCount: Int,
    val endingsCount: Int,
    val primaryCategory: CrisisCategory,
    @DrawableRes val imageRes: Int,
    val startNodeId: String,
    val nodes: Map<String, NarrativeNode>,
    val endings: List<CampaignEnding>,
)

data class CampaignResult(
    val campaign: CrisisCampaign,
    val ending: CampaignEnding,
    val finalMeters: WorldMeters,
    val decisions: List<DecisionRecord>,
    val optimalInsights: Int,
    val score: Int,
    val isNewlyUnlockedEnding: Boolean,
    val totalUnlockedForCampaign: Int,
)
