package com.wishyouwere.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.wishyouwere.app.data.CardGuessResult
import com.wishyouwere.app.data.GameStorage
import com.wishyouwere.app.data.PostcardEntry
import com.wishyouwere.app.data.PostcardMode
import com.wishyouwere.app.data.PostcardRepository
import com.wishyouwere.app.data.WikimediaPhotoRepository
import com.wishyouwere.app.ui.theme.ParchmentBg
import java.time.LocalDate

private sealed class Screen {
    data object Home : Screen()
    data class Play(
        val deck: List<PostcardEntry>,
        val startIndex: Int,
        val initialResults: List<CardGuessResult>,
        val isDaily: Boolean,
        val issueNumber: Int?,
        val dateIso: String,
    ) : Screen()
    data class Summary(
        val deck: List<PostcardEntry>,
        val results: List<CardGuessResult>,
        val issueNumber: Int?,
    ) : Screen()
    data object Album : Screen()
}

@Composable
fun WishYouWereApp() {
    val context = LocalContext.current
    val repo = remember { PostcardRepository(context) }
    val wikiRepo = remember { WikimediaPhotoRepository(context) }
    val storage = remember { GameStorage(context) }

    val today = remember { LocalDate.now() }
    val todayIso = remember { today.toString() }

    var selectedMode by remember { mutableStateOf(storage.getSelectedMode()) }
    var useMiles by remember { mutableStateOf(storage.getUseMiles()) }
    var modeState by remember(selectedMode) { mutableStateOf(storage.loadModeState(selectedMode)) }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }

    val dailyPair = remember(selectedMode, today) { repo.dailyIssue(selectedMode, today) }
    val dailyIssue = dailyPair.first
    val dailyDeck = dailyPair.second
    val dailyProgress = modeState.dailyHistory[todayIso]

    fun switchMode(next: PostcardMode) {
        selectedMode = next
        storage.setSelectedMode(next)
        modeState = storage.loadModeState(next)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .systemBarsPadding(),
    ) {
        when (val s = screen) {
            is Screen.Home -> HomeScreen(
                selectedMode = selectedMode,
                issue = dailyIssue,
                totalCardsInCatalog = repo.allCards(selectedMode).size,
                modeState = modeState,
                dailyProgress = dailyProgress,
                useMiles = useMiles,
                onSelectMode = { switchMode(it) },
                onToggleUnits = {
                    useMiles = !useMiles
                    storage.setUseMiles(useMiles)
                },
                onPlayDaily = {
                    val existing = dailyProgress?.results ?: emptyList()
                    val firstUnanswered = dailyDeck.indexOfFirst { c -> existing.none { it.cardId == c.id } }
                        .coerceAtLeast(0)
                    screen = Screen.Play(
                        deck = dailyDeck,
                        startIndex = firstUnanswered,
                        initialResults = existing,
                        isDaily = true,
                        issueNumber = dailyIssue.issueNumber,
                        dateIso = todayIso,
                    )
                },
                onViewDailySummary = {
                    if (dailyProgress != null) {
                        screen = Screen.Summary(
                            deck = dailyDeck,
                            results = dailyProgress.results,
                            issueNumber = dailyIssue.issueNumber,
                        )
                    }
                },
                onPlayPractice = { region ->
                    val allCards = repo.allCards(selectedMode)
                    val filtered = if (region.isNullOrBlank()) allCards else allCards.filter { it.continent.equals(region, ignoreCase = true) }
                    val practiceDeck = if (filtered.isNotEmpty()) filtered.shuffled().take(5) else repo.randomPracticeDeck(selectedMode, count = 5)
                    screen = Screen.Play(
                        deck = practiceDeck,
                        startIndex = 0,
                        initialResults = emptyList(),
                        isDaily = false,
                        issueNumber = null,
                        dateIso = todayIso,
                    )
                },
                onOpenAlbum = { screen = Screen.Album },
            )

            is Screen.Play -> PlayScreen(
                deck = s.deck,
                startIndex = s.startIndex,
                initialResults = s.initialResults,
                mode = selectedMode,
                isDaily = s.isDaily,
                issueNumber = s.issueNumber,
                useMiles = useMiles,
                wikiRepo = wikiRepo,
                onBack = { screen = Screen.Home },
                onSwitchToCartoon = {
                    switchMode(PostcardMode.CARTOON)
                    // Rebuild deck in cartoon mode preserving exact same card IDs & order
                    val cartoonById = repo.allCards(PostcardMode.CARTOON).associateBy { it.id }
                    val remappedDeck = s.deck.mapNotNull { cartoonById[it.id] }
                    screen = s.copy(deck = if (remappedDeck.isNotEmpty()) remappedDeck else repo.allCards(PostcardMode.CARTOON).take(5))
                },
                onCardStamped = { result, allDone ->
                    modeState = if (s.isDaily && s.issueNumber != null) {
                        val existing = modeState.dailyHistory[s.dateIso]?.results ?: s.initialResults
                        val updated = existing.filterNot { it.cardId == result.cardId } + result
                        storage.saveDailyProgress(
                            mode = selectedMode,
                            dateIso = s.dateIso,
                            issueNumber = s.issueNumber,
                            results = updated,
                            completed = allDone,
                        )
                    } else {
                        storage.recordPracticeStamp(selectedMode, result, s.dateIso)
                    }
                },
                onFinishDeck = { finalResults ->
                    screen = Screen.Summary(
                        deck = s.deck,
                        results = finalResults,
                        issueNumber = s.issueNumber,
                    )
                },
            )

            is Screen.Summary -> DailySummaryScreen(
                issueNumber = s.issueNumber,
                mode = selectedMode,
                deck = s.deck,
                results = s.results,
                useMiles = useMiles,
                onDone = { screen = Screen.Home },
            )

            is Screen.Album -> AlbumScreen(
                selectedMode = selectedMode,
                cards = repo.allCards(selectedMode),
                records = modeState.album,
                useMiles = useMiles,
                wikiRepo = wikiRepo,
                achievements = storage.computeAchievements(selectedMode, repo.allCards(selectedMode)),
                onSelectMode = { switchMode(it) },
                onBack = { screen = Screen.Home },
            )
        }
    }
}
