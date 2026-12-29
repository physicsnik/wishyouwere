package com.xx.wishyouwere.data

import android.content.Context
import com.xx.wishyouwere.ui.theme.AppThemeStyle
import kotlinx.serialization.json.Json
import java.time.LocalDate

class GameStorage(context: Context) {
    private val prefs = context.getSharedPreferences("wish_you_were_prefs_v2", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    fun getSelectedMode(): PostcardMode =
        PostcardMode.fromKey(prefs.getString("selected_mode", PostcardMode.CARTOON.key))

    fun setSelectedMode(mode: PostcardMode) {
        prefs.edit().putString("selected_mode", mode.key).apply()
    }

    fun getUseMiles(): Boolean = prefs.getBoolean("use_miles", false)

    fun setUseMiles(useMiles: Boolean) {
        prefs.edit().putBoolean("use_miles", useMiles).apply()
    }

    fun getSoundEnabled(): Boolean = prefs.getBoolean("sound_enabled", true)

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sound_enabled", enabled).apply()
    }

    fun getFavoriteCardIds(): Set<String> {
        return prefs.getStringSet("favorite_card_ids", emptySet()) ?: emptySet()
    }

    fun toggleFavoriteCard(cardId: String): Set<String> {
        val current = getFavoriteCardIds().toMutableSet()
        if (current.contains(cardId)) {
            current.remove(cardId)
        } else {
            current.add(cardId)
        }
        val newSet = HashSet(current)
        prefs.edit().remove("favorite_card_ids").commit()
        prefs.edit().putStringSet("favorite_card_ids", newSet).apply()
        return newSet
    }

    fun isFirstRunDone(): Boolean = prefs.getBoolean("first_run_done", false)

    fun setFirstRunDone(done: Boolean = true) {
        prefs.edit().putBoolean("first_run_done", done).apply()
    }

    fun getAdsEnabled(): Boolean = prefs.getBoolean("ads_enabled", true)

    fun setAdsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("ads_enabled", enabled).apply()
    }

    fun loadModeState(mode: PostcardMode): PersistedModeState {
        val raw = prefs.getString("mode_state_${mode.key}", null) ?: return PersistedModeState()
        return runCatching {
            json.decodeFromString(PersistedModeState.serializer(), raw)
        }.getOrDefault(PersistedModeState())
    }

    private fun saveModeState(mode: PostcardMode, state: PersistedModeState) {
        val encoded = json.encodeToString(PersistedModeState.serializer(), state)
        prefs.edit().putString("mode_state_${mode.key}", encoded).apply()
    }

    fun getDailyProgress(mode: PostcardMode, dateIso: String): DailyIssueProgress? {
        return loadModeState(mode).dailyHistory[dateIso]
    }

    fun saveDailyProgress(
        mode: PostcardMode,
        dateIso: String,
        issueNumber: Int,
        results: List<CardGuessResult>,
        completed: Boolean,
    ): PersistedModeState {
        val current = loadModeState(mode)
        val updatedAlbum = current.album.toMutableMap()
        results.forEach { res ->
            val prev = updatedAlbum[res.cardId]
            if (prev == null || res.score >= prev.bestScore) {
                updatedAlbum[res.cardId] = AlbumRecord(
                    cardId = res.cardId,
                    modeKey = mode.key,
                    bestScore = maxOf(res.score, prev?.bestScore ?: 0),
                    bestDistanceKm = if (prev == null) res.distanceKm else minOf(res.distanceKm, prev.bestDistanceKm),
                    lastPlayedDate = dateIso,
                )
            }
        }

        val updatedHistory = current.dailyHistory.toMutableMap()
        updatedHistory[dateIso] = DailyIssueProgress(
            dateIso = dateIso,
            modeKey = mode.key,
            issueNumber = issueNumber,
            results = results,
            completed = completed,
        )

        var nextStreak = current.streakCount
        var lastDate = current.lastCompletedDate
        if (completed && lastDate != dateIso) {
            val today = runCatching { LocalDate.parse(dateIso) }.getOrNull()
            val prevDate = lastDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            nextStreak = if (today != null && prevDate != null && prevDate.plusDays(1) == today) {
                current.streakCount + 1
            } else {
                1
            }
            lastDate = dateIso
        }

        val next = PersistedModeState(
            streakCount = nextStreak,
            lastCompletedDate = lastDate,
            album = updatedAlbum,
            dailyHistory = updatedHistory,
        )
        saveModeState(mode, next)
        return next
    }

    fun recordPracticeStamp(mode: PostcardMode, result: CardGuessResult, dateIso: String): PersistedModeState {
        val current = loadModeState(mode)
        val updatedAlbum = current.album.toMutableMap()
        val prev = updatedAlbum[result.cardId]
        updatedAlbum[result.cardId] = AlbumRecord(
            cardId = result.cardId,
            modeKey = mode.key,
            bestScore = maxOf(result.score, prev?.bestScore ?: 0),
            bestDistanceKm = if (prev == null) result.distanceKm else minOf(result.distanceKm, prev.bestDistanceKm),
            lastPlayedDate = dateIso,
        )
        val next = current.copy(album = updatedAlbum)
        saveModeState(mode, next)
        return next
    }

    fun computeAchievements(mode: PostcardMode, allCards: List<PostcardEntry>): List<Achievement> {
        val state = loadModeState(mode)
        val album = state.album
        val totalUnlocked = album.size
        val bestScore = album.values.maxOfOrNull { it.bestScore } ?: 0

        val cardMap = allCards.associateBy { it.id }
        val unlockedContinents = album.keys.mapNotNull { cardMap[it]?.continent }.toSet()

        return listOf(
            Achievement(
                id = "first_stamp",
                title = "First Stamp",
                description = "Collect your very first postcard",
                iconEmoji = "📬",
                isUnlocked = totalUnlocked >= 1,
            ),
            Achievement(
                id = "bullseye",
                title = "Bullseye",
                description = "Score 960+ points on a single card",
                iconEmoji = "🎯",
                isUnlocked = bestScore >= 960,
            ),
            Achievement(
                id = "continent_explorer",
                title = "Continent Explorer",
                description = "Collect postcards from 3 different continents",
                iconEmoji = "🌍",
                isUnlocked = unlockedContinents.size >= 3,
            ),
            Achievement(
                id = "globe_master",
                title = "Globe Master",
                description = "Unlock 20 total postcards in your album",
                iconEmoji = "🏆",
                isUnlocked = totalUnlocked >= 20,
            ),
            Achievement(
                id = "streak_3",
                title = "Regular Collector",
                description = "Maintain a 3-day daily streak",
                iconEmoji = "🔥",
                isUnlocked = state.streakCount >= 3,
            ),
        )
    }
}
