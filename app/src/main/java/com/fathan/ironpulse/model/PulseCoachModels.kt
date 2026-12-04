package com.fathan.ironpulse.model

import androidx.compose.runtime.Immutable

enum class LoadSuggestionAction {
    INCREASE_WEIGHT,
    ADD_REPS,
    HOLD,
    DELOAD
}

@Immutable
data class PulseLoadSuggestion(
    val exerciseKey: String,
    val action: LoadSuggestionAction,
    val suggestedWeightKg: Double,
    val suggestedReps: Int,
    val previousWeightKg: Double,
    val previousReps: Int,
    val headlineId: String,
    val headlineEn: String,
    val reasonId: String,
    val reasonEn: String,
    val sessionsAnalyzed: Int
) {
    fun headline(lang: AppLanguage): String = lang.t(headlineId, headlineEn)
    fun reason(lang: AppLanguage): String = lang.t(reasonId, reasonEn)
}

enum class PulseCoachQuickPrompt(
    val id: String,
    val chipId: String,
    val chipEn: String
) {
    PROGRESS_30D("progress_30d", "Analisis progres 30 hari", "30-day progress check"),
    WEEKLY_LOAD_ADVICE("weekly_load", "Saran beban minggu ini", "Weekly load advice"),
    PLATEAU_CHECK("plateau", "Kenapa angkatan stagnan?", "Why is a lift plateauing?"),
    MUSCLE_BODY_BALANCE("balance", "Cek keseimbangan otot & tubuh", "Muscle & body balance");

    fun label(lang: AppLanguage): String = lang.t(chipId, chipEn)
}

@Immutable
data class PulseCoachAnswer(
    val prompt: PulseCoachQuickPrompt,
    val headline: String,
    val summary: String,
    val bullets: List<String>,
    val actionTip: String
)

@Immutable
data class PulseCoachReport(
    val momentumScore: Int,
    val momentumLabelId: String,
    val momentumLabelEn: String,
    val sessionsLast30Days: Int,
    val topProgressLift: String?,
    val topProgressDeltaPct: Double?,
    val plateauLifts: List<String>,
    val pushPullRatio: Float?,
    val strengthToBodyweightRatio: Double?,
    val bodyWeightTrendKg: Double?,
    val primaryHeadlineId: String,
    val primaryHeadlineEn: String,
    val primaryDetailId: String,
    val primaryDetailEn: String
) {
    fun momentumLabel(lang: AppLanguage): String = lang.t(momentumLabelId, momentumLabelEn)
    fun primaryHeadline(lang: AppLanguage): String = lang.t(primaryHeadlineId, primaryHeadlineEn)
    fun primaryDetail(lang: AppLanguage): String = lang.t(primaryDetailId, primaryDetailEn)
}
