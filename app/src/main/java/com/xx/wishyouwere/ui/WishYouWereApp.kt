package com.xx.wishyouwere.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.xx.wishyouwere.data.CardGuessResult
import com.xx.wishyouwere.data.GameStorage
import com.xx.wishyouwere.data.PostcardEntry
import com.xx.wishyouwere.data.PostcardMode
import com.xx.wishyouwere.data.PostcardRepository
import com.xx.wishyouwere.data.WikimediaPhotoRepository
import com.xx.wishyouwere.ui.components.AdMobBanner
import com.xx.wishyouwere.ui.theme.ParchmentBg
import com.xx.wishyouwere.ui.theme.WishYouWereTheme
import java.time.LocalDate

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import com.xx.wishyouwere.data.OnlineRoom
import com.xx.wishyouwere.data.OnlineRoomRepository
import com.xx.wishyouwere.data.RoomStatus
import kotlinx.coroutines.delay

private sealed class Screen {
    data object Home : Screen()
    data class Play(
        val deck: List<PostcardEntry>,
        val startIndex: Int,
        val initialResults: List<CardGuessResult>,
        val isDaily: Boolean,
        val issueNumber: Int?,
        val dateIso: String,
        val title: String? = null,
        val isSpeedRun: Boolean = false,
        val passAndPlayState: PassAndPlayState? = null,
    ) : Screen()
    data class Summary(
        val deck: List<PostcardEntry>,
        val results: List<CardGuessResult>,
        val issueNumber: Int?,
    ) : Screen()
    data object Album : Screen()
    data object Onboarding : Screen()
    data object PassAndPlaySetup : Screen()
    data class PassAndPlayHandoff(
        val players: List<String>,
        val playerIndex: Int,
        val scores: List<PlayerScore>,
        val deck: List<PostcardEntry>,
    ) : Screen()
    data class PassAndPlaySummary(
        val scores: List<PlayerScore>,
    ) : Screen()
    data object OnlineCreate : Screen()
    data object OnlineJoin : Screen()
    data class OnlineLobby(val roomCode: String, val playerId: String) : Screen()
    data class OnlineSummary(val roomCode: String) : Screen()
}

data class PassAndPlayState(
    val players: List<String>,
    val playerIndex: Int,
    val scores: List<PlayerScore>,
)

@Composable
fun WishYouWereApp() {
    val context = LocalContext.current
    val repo = remember { PostcardRepository(context) }
    val wikiRepo = remember { WikimediaPhotoRepository(context) }
    val storage = remember { GameStorage(context) }
    val onlineRoomRepo = remember { OnlineRoomRepository(repo) }

    val today = remember { LocalDate.now() }
    val todayIso = remember { today.toString() }

    var selectedMode by remember { mutableStateOf(storage.getSelectedMode()) }
    var useMiles by remember { mutableStateOf(storage.getUseMiles()) }
    var soundEnabled by remember { mutableStateOf(storage.getSoundEnabled()) }
    var adsEnabled by remember { mutableStateOf(storage.getAdsEnabled()) }
    var currentThemeStyle by remember { mutableStateOf(storage.getThemeStyle()) }
    var favoriteCardIds by remember { mutableStateOf(storage.getFavoriteCardIds()) }
    var modeState by remember(selectedMode) { mutableStateOf(storage.loadModeState(selectedMode)) }
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }

    LaunchedEffect(soundEnabled) {
        com.xx.wishyouwere.game.AudioEffects.isSoundEnabled = soundEnabled
    }

    val dailyPair = remember(selectedMode, today) { repo.dailyIssue(selectedMode, today) }
    val dailyIssue = dailyPair.first
    val dailyDeck = dailyPair.second
    val dailyProgress = modeState.dailyHistory[todayIso]

    fun switchMode(next: PostcardMode) {
        selectedMode = next
        storage.setSelectedMode(next)
        modeState = storage.loadModeState(next)
    }

    var speedRunTimeLeft by remember { mutableIntStateOf(60) }
    LaunchedEffect(screen) {
        val cur = screen
        if (cur is Screen.Play && cur.isSpeedRun) {
            speedRunTimeLeft = 60
            while (speedRunTimeLeft > 0) {
                delay(1000L)
                speedRunTimeLeft--
            }
        }
    }

    if (screen != Screen.Home) {
        BackHandler {
            screen = Screen.Home
        }
    }

    WishYouWereTheme(themeStyle = currentThemeStyle) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(currentThemeStyle.bgColor)
                .systemBarsPadding(),
        ) {
            if (adsEnabled) {
                AdMobBanner()
            }

        Box(modifier = Modifier.weight(1f)) {
            when (val s = screen) {
                is Screen.Home -> HomeScreen(
                    selectedMode = selectedMode,
                    issue = dailyIssue,
                    totalCardsInCatalog = repo.allCards(selectedMode).size,
                    modeState = modeState,
                    dailyProgress = dailyProgress,
                    useMiles = useMiles,
                    soundEnabled = soundEnabled,
                    currentThemeStyle = currentThemeStyle,
                    onSelectMode = { switchMode(it) },
                    onToggleUnits = {
                        useMiles = !useMiles
                        storage.setUseMiles(useMiles)
                    },
                    onToggleSound = {
                        soundEnabled = !soundEnabled
                        storage.setSoundEnabled(soundEnabled)
                    },
                    onSelectThemeStyle = { style ->
                        currentThemeStyle = style
                        storage.setThemeStyle(style)
                    },
                    onToggleAds = {
                        adsEnabled = !adsEnabled
                        storage.setAdsEnabled(adsEnabled)
                        val msg = if (adsEnabled) "AdMob Banner Ads ON 🔊" else "AdMob Banner Ads OFF 🔇"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    onOpenWalkthrough = { screen = Screen.Onboarding },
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
                onPlayChallenge = { code ->
                    val deck = repo.deckFromSeed(selectedMode, code, count = 5)
                    screen = Screen.Play(
                        deck = deck,
                        startIndex = 0,
                        initialResults = emptyList(),
                        isDaily = false,
                        issueNumber = null,
                        dateIso = todayIso,
                        title = "Challenge $code",
                    )
                },
                onPlayPassAndPlay = {
                    screen = Screen.PassAndPlaySetup
                },
                onPlaySpeedRun = {
                    val deck = repo.randomPracticeDeck(selectedMode, count = 10)
                    screen = Screen.Play(
                        deck = deck,
                        startIndex = 0,
                        initialResults = emptyList(),
                        isDaily = false,
                        issueNumber = null,
                        dateIso = todayIso,
                        title = "Speed Run ⚡",
                        isSpeedRun = true,
                    )
                },
                onPlayOnlineRoom = {
                    screen = Screen.OnlineCreate
                },
                onOpenAlbum = { screen = Screen.Album },
            )

            is Screen.Play -> {
                val pState = s.passAndPlayState
                PlayScreen(
                    deck = s.deck,
                    startIndex = s.startIndex,
                    initialResults = s.initialResults,
                    mode = selectedMode,
                    isDaily = s.isDaily,
                    issueNumber = s.issueNumber,
                    useMiles = useMiles,
                    wikiRepo = wikiRepo,
                    headerTitle = if (pState != null) "${pState.players[pState.playerIndex]}'s Turn" else s.title,
                    speedRunSeconds = if (s.isSpeedRun) speedRunTimeLeft else null,
                    favorites = favoriteCardIds,
                    onToggleFavorite = { id -> favoriteCardIds = HashSet(storage.toggleFavoriteCard(id)) },
                    onBack = { screen = Screen.Home },
                    onSwitchToCartoon = {
                        switchMode(PostcardMode.CARTOON)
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
                        if (pState != null) {
                            val playerScore = PlayerScore(
                                playerName = pState.players[pState.playerIndex],
                                totalScore = finalResults.sumOf { it.score },
                                results = finalResults,
                            )
                            val updatedScores = pState.scores + playerScore
                            val nextIndex = pState.playerIndex + 1
                            if (nextIndex < pState.players.size) {
                                screen = Screen.PassAndPlayHandoff(
                                    players = pState.players,
                                    playerIndex = nextIndex,
                                    scores = updatedScores,
                                    deck = s.deck,
                                )
                            } else {
                                screen = Screen.PassAndPlaySummary(scores = updatedScores)
                            }
                        } else {
                            screen = Screen.Summary(
                                deck = s.deck,
                                results = finalResults,
                                issueNumber = s.issueNumber,
                            )
                        }
                    },
                )
            }

            is Screen.Summary -> DailySummaryScreen(
                issueNumber = s.issueNumber,
                mode = selectedMode,
                deck = s.deck,
                results = s.results,
                useMiles = useMiles,
                onDone = { screen = Screen.Home },
            )

            is Screen.Onboarding -> OnboardingWalkthroughScreen(
                onComplete = {
                    storage.setFirstRunDone(true)
                    screen = Screen.Home
                },
            )

            is Screen.Album -> AlbumScreen(
                selectedMode = selectedMode,
                cards = repo.allCards(selectedMode),
                records = modeState.album,
                useMiles = useMiles,
                wikiRepo = wikiRepo,
                achievements = storage.computeAchievements(selectedMode, repo.allCards(selectedMode)),
                favorites = favoriteCardIds,
                onToggleFavorite = { id -> favoriteCardIds = storage.toggleFavoriteCard(id) },
                onSelectMode = { switchMode(it) },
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
                onBack = { screen = Screen.Home },
            )

            is Screen.PassAndPlaySetup -> PassAndPlaySetupScreen(
                onStartGame = { players ->
                    val sharedDeck = repo.randomPracticeDeck(selectedMode, count = 5)
                    screen = Screen.PassAndPlayHandoff(
                        players = players,
                        playerIndex = 0,
                        scores = emptyList(),
                        deck = sharedDeck,
                    )
                },
                onBack = { screen = Screen.Home },
            )

            is Screen.PassAndPlayHandoff -> PassAndPlayHandoffScreen(
                playerName = s.players[s.playerIndex],
                playerIndex = s.playerIndex,
                totalPlayers = s.players.size,
                onReady = {
                    screen = Screen.Play(
                        deck = s.deck,
                        startIndex = 0,
                        initialResults = emptyList(),
                        isDaily = false,
                        issueNumber = null,
                        dateIso = todayIso,
                        passAndPlayState = PassAndPlayState(
                            players = s.players,
                            playerIndex = s.playerIndex,
                            scores = s.scores,
                        ),
                    )
                },
            )

            is Screen.PassAndPlaySummary -> PassAndPlaySummaryScreen(
                scores = s.scores,
                useMiles = useMiles,
                onPlayAgain = { screen = Screen.PassAndPlaySetup },
                onHome = { screen = Screen.Home },
            )

            is Screen.OnlineCreate -> CreateRoomScreen(
                selectedMode = selectedMode,
                onSelectMode = { switchMode(it) },
                onCreateRoom = { hostName ->
                    val (room, hostId) = onlineRoomRepo.createRoom(hostName, selectedMode)
                    screen = Screen.OnlineLobby(room.roomCode, hostId)
                },
                onBack = { screen = Screen.Home },
            )

            is Screen.OnlineJoin -> JoinRoomScreen(
                onJoinRoom = { pin, name ->
                    val res = onlineRoomRepo.joinRoom(pin, name)
                    if (res != null) {
                        screen = Screen.OnlineLobby(res.first.roomCode, res.second)
                    }
                },
                onBack = { screen = Screen.Home },
            )

            is Screen.OnlineLobby -> {
                val flow = remember(s.roomCode) { onlineRoomRepo.getRoomFlow(s.roomCode) }
                val roomState = flow?.collectAsState()?.value as? OnlineRoom
                if (roomState != null) {
                    if (roomState.status == RoomStatus.PLAYING) {
                        val deck = remember(roomState.seedCode) { repo.deckFromSeed(selectedMode, roomState.seedCode, count = 5) }
                        screen = Screen.Play(
                            deck = deck,
                            startIndex = 0,
                            initialResults = emptyList(),
                            isDaily = false,
                            issueNumber = null,
                            dateIso = todayIso,
                            title = "Online Room ${roomState.roomCode}",
                        )
                    } else {
                        RoomLobbyScreen(
                            room = roomState,
                            myPlayerId = s.playerId,
                            onToggleReady = { onlineRoomRepo.toggleReady(s.roomCode, s.playerId) },
                            onStartGame = {
                                onlineRoomRepo.startGame(s.roomCode)
                            },
                            onBack = { screen = Screen.Home },
                        )
                    }
                }
            }

            is Screen.OnlineSummary -> {
                val flow = remember(s.roomCode) { onlineRoomRepo.getRoomFlow(s.roomCode) }
                val roomState = flow?.collectAsState()?.value as? OnlineRoom
                if (roomState != null) {
                    OnlineRoomSummaryScreen(
                        room = roomState,
                        useMiles = useMiles,
                        onDone = { screen = Screen.Home },
                    )
                }
            }
        }
    }
}
}
}
