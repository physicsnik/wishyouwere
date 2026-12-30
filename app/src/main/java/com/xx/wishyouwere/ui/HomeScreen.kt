package com.xx.wishyouwere.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xx.wishyouwere.data.DailyIssueProgress
import com.xx.wishyouwere.data.GameStorage
import com.xx.wishyouwere.data.PersistedModeState
import com.xx.wishyouwere.data.PostcardMode
import com.xx.wishyouwere.data.ScheduledIssue
import com.xx.wishyouwere.game.Scoring
import com.xx.wishyouwere.ui.components.PostcardModeToggle
import com.xx.wishyouwere.ui.theme.AmberGold
import com.xx.wishyouwere.ui.theme.AppThemeStyle
import com.xx.wishyouwere.ui.theme.CardBorder
import com.xx.wishyouwere.ui.theme.CardPaper
import com.xx.wishyouwere.ui.theme.ForestGreen
import com.xx.wishyouwere.ui.theme.InkDark
import com.xx.wishyouwere.ui.theme.InkMuted
import com.xx.wishyouwere.ui.theme.ParchmentBg
import com.xx.wishyouwere.ui.theme.StampTerracotta

@Composable
fun HomeScreen(
    selectedMode: PostcardMode,
    issue: ScheduledIssue,
    totalCardsInCatalog: Int,
    modeState: PersistedModeState,
    dailyProgress: DailyIssueProgress?,
    useMiles: Boolean,
    soundEnabled: Boolean = true,
    currentThemeStyle: AppThemeStyle = AppThemeStyle.PARCHMENT,
    onSelectMode: (PostcardMode) -> Unit,
    onToggleUnits: () -> Unit,
    onToggleSound: () -> Unit = {},
    onToggleAds: () -> Unit = {},
    onOpenWalkthrough: () -> Unit = {},
    onSelectThemeStyle: (AppThemeStyle) -> Unit = {},
    onPlayDaily: () -> Unit,
    onViewDailySummary: () -> Unit,
    onPlayPractice: (String?) -> Unit,
    onPlayChallenge: (String) -> Unit,
    onPlayPassAndPlay: () -> Unit,
    onPlaySpeedRun: () -> Unit,
    onPlayOnlineRoom: () -> Unit,
    onOpenAlbum: () -> Unit,
) {
    val accent = if (selectedMode == PostcardMode.CARTOON) StampTerracotta else ForestGreen
    val dailyDone = dailyProgress?.completed == true
    val dailyCount = dailyProgress?.results?.size ?: 0
    val albumCount = modeState.album.size
    val regions = listOf("All", "Europe", "Asia", "Americas", "Africa", "Oceania")

    var selectedRegion by rememberSaveable { mutableStateOf("All") }
    var showChallengeDialog by rememberSaveable { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var challengeInput by rememberSaveable { mutableStateOf("") }
    var titleClickCount by remember { mutableIntStateOf(0) }
    var lastTitleClickTime by remember { mutableLongStateOf(0L) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg),
    ) {
        val isWide = this.maxWidth >= 680.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isWide) 32.dp else 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = accent,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val now = System.currentTimeMillis()
                                if (now - lastTitleClickTime > 2500L) {
                                    titleClickCount = 1
                                } else {
                                    titleClickCount++
                                }
                                lastTitleClickTime = now

                                if (titleClickCount >= 5) {
                                    titleClickCount = 0
                                    onToggleAds()
                                }
                            }
                            .padding(vertical = 2.dp, horizontal = 4.dp),
                    ) {
                        Text(
                            text = "WISH YOU WERE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkDark,
                        )
                        Text(
                            text = "Daily Postcard Geography",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CardPaper,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.clickable { showThemeDialog = true },
                    ) {
                        Text(
                            text = "🎨",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CardPaper,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.clickable { onOpenWalkthrough() },
                    ) {
                        Text(
                            text = "❓",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CardPaper,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.clickable { onToggleSound() },
                    ) {
                        Text(
                            text = if (soundEnabled) "🔊" else "🔇",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (soundEnabled) ForestGreen else StampTerracotta,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CardPaper,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.clickable { onToggleUnits() },
                    ) {
                        Text(
                            text = if (useMiles) "MI" else "KM",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Embossed Dark-Plum Passport Bar with Gold Crest
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAlbum() },
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF38283A),
                border = BorderStroke(1.2.dp, AmberGold),
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF231825),
                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.8f)),
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🧭", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            val totalPts = modeState.album.values.sumOf { it.bestScore }
                            val rank = GameStorage(LocalContext.current).getPassportRank(totalPts)
                            Text(
                                text = "TRAVELER'S PASSPORT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberGold,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                text = "${rank.iconEmoji} ${rank.title} · $totalPts pts",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFF2A1C2C),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = "$albumCount Stamps ➔",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Two-mode switcher: Cartoons | Real Photos
            PostcardModeToggle(
                selectedMode = selectedMode,
                onSelectMode = onSelectMode,
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (isWide) {
                // Tablet / Landscape Adaptive 2-Column Layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    // Left Column: Daily Hero Card
                    Box(modifier = Modifier.weight(1f)) {
                        DailyHeroCard(
                            issue = issue,
                            selectedMode = selectedMode,
                            modeState = modeState,
                            dailyProgress = dailyProgress,
                            accent = accent,
                            dailyDone = dailyDone,
                            dailyCount = dailyCount,
                            onPlayDaily = onPlayDaily,
                            onViewDailySummary = onViewDailySummary,
                        )
                    }

                    // Right Column: Play Modes & Exploration Hub
                    Column(
                        modifier = Modifier.weight(1.1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        PracticeRegionSection(
                            regions = regions,
                            selectedRegion = selectedRegion,
                            onSelectRegion = { selectedRegion = it },
                            onPlayPractice = onPlayPractice,
                        )

                        SocialMultiplayerHub(
                            albumCount = albumCount,
                            totalCardsInCatalog = totalCardsInCatalog,
                            onPlayPassAndPlay = onPlayPassAndPlay,
                            onOpenChallengeDialog = { showChallengeDialog = true },
                            onPlayOnlineRoom = onPlayOnlineRoom,
                            onPlaySpeedRun = onPlaySpeedRun,
                            onOpenAlbum = onOpenAlbum,
                        )
                    }
                }
            } else {
                // Compact Mobile Portrait Layout
                DailyHeroCard(
                    issue = issue,
                    selectedMode = selectedMode,
                    modeState = modeState,
                    dailyProgress = dailyProgress,
                    accent = accent,
                    dailyDone = dailyDone,
                    dailyCount = dailyCount,
                    onPlayDaily = onPlayDaily,
                    onViewDailySummary = onViewDailySummary,
                )

                Spacer(modifier = Modifier.height(18.dp))

                PracticeRegionSection(
                    regions = regions,
                    selectedRegion = selectedRegion,
                    onSelectRegion = { selectedRegion = it },
                    onPlayPractice = onPlayPractice,
                )

                Spacer(modifier = Modifier.height(14.dp))

                SocialMultiplayerHub(
                    albumCount = albumCount,
                    totalCardsInCatalog = totalCardsInCatalog,
                    onPlayPassAndPlay = onPlayPassAndPlay,
                    onOpenChallengeDialog = { showChallengeDialog = true },
                    onPlayOnlineRoom = onPlayOnlineRoom,
                    onPlaySpeedRun = onPlaySpeedRun,
                    onOpenAlbum = onOpenAlbum,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = CardBorder.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (selectedMode == PostcardMode.CARTOON) {
                    "Cartoon mode runs 100% offline with 350 bundled vintage poster illustrations and a Natural Earth atlas."
                } else {
                    "Real Photos mode fetches Creative Commons & Public Domain landmark images from Wikimedia Commons."
                },
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (showChallengeDialog) {
            AlertDialog(
                onDismissRequest = { showChallengeDialog = false },
                title = { Text("Enter Challenge Code", style = MaterialTheme.typography.headlineSmall, color = InkDark) },
                text = {
                    Column {
                        Text(
                            text = "Enter a 6-character challenge seed from a friend to play their exact 5-card deck:",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = challengeInput,
                            onValueChange = { challengeInput = it.uppercase().take(12) },
                            singleLine = true,
                            placeholder = { Text("e.g. WW-8492") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (challengeInput.isNotBlank()) {
                                val code = challengeInput.trim()
                                showChallengeDialog = false
                                challengeInput = ""
                                onPlayChallenge(code)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    ) {
                        Text("Play Deck")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showChallengeDialog = false }) {
                        Text("Cancel", color = InkMuted)
                    }
                },
            )
        }

        if (showThemeDialog) {
            AlertDialog(
                onDismissRequest = { showThemeDialog = false },
                title = { Text("Select App Theme Style", style = MaterialTheme.typography.headlineSmall, color = InkDark) },
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AppThemeStyle.entries.forEach { style ->
                            val selected = style == currentThemeStyle
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectThemeStyle(style)
                                        showThemeDialog = false
                                    },
                                color = if (selected) StampTerracotta else CardPaper,
                                border = BorderStroke(1.dp, CardBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = style.iconEmoji,
                                        style = MaterialTheme.typography.headlineMedium,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = style.label.split(" ").last(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) CardPaper else InkDark,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showThemeDialog = false }) {
                        Text("Close", color = InkMuted)
                    }
                },
            )
        }
    }
}

@Composable
private fun DailyHeroCard(
    issue: ScheduledIssue,
    selectedMode: PostcardMode,
    modeState: PersistedModeState,
    dailyProgress: DailyIssueProgress?,
    accent: Color,
    dailyDone: Boolean,
    dailyCount: Int,
    onPlayDaily: () -> Unit,
    onViewDailySummary: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CardPaper,
        border = BorderStroke(1.2.dp, CardBorder),
        shadowElevation = 3.dp,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.12f),
                ) {
                    Text(
                        text = "ISSUE #${issue.issueNumber} · ${selectedMode.shortLabel.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${modeState.streakCount} Day Streak",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkDark,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = issue.title,
                style = MaterialTheme.typography.headlineMedium,
                color = InkDark,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = issue.date,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 5-stamp progress row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (i in 0 until issue.cardIds.size) {
                    val res = dailyProgress?.results?.getOrNull(i)
                    val bg = when {
                        res == null -> Color(0xFFE9DFCE)
                        res.score >= 850 -> ForestGreen
                        res.score >= 550 -> AmberGold
                        else -> StampTerracotta
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(bg),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (dailyDone) {
                Text(
                    text = "Completed · ${dailyProgress?.totalScore ?: 0} / ${Scoring.MAX_ISSUE_SCORE} pts",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen,
                )
            } else if (dailyCount > 0) {
                Text(
                    text = "$dailyCount of ${issue.cardIds.size} postcards stamped today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                )
            } else {
                Text(
                    text = "${issue.cardIds.size} postcards · Pin each on the world map",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = if (dailyDone) onViewDailySummary else onPlayDaily,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
            ) {
                Icon(
                    imageVector = if (dailyDone) Icons.Filled.MarkEmailRead else Icons.Filled.Explore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        dailyDone -> "View Today's Summary"
                        dailyCount > 0 -> "Continue Daily Issue"
                        else -> "Play Daily Issue"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun PracticeRegionSection(
    regions: List<String>,
    selectedRegion: String,
    onSelectRegion: (String) -> Unit,
    onPlayPractice: (String?) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardPaper,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Practice by Region", style = MaterialTheme.typography.titleMedium, color = InkDark, fontWeight = FontWeight.Bold)
                Text(selectedRegion, style = MaterialTheme.typography.labelSmall, color = StampTerracotta)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                regions.forEach { reg ->
                    val selected = selectedRegion == reg
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSelectRegion(reg) },
                        color = if (selected) StampTerracotta else ParchmentBg,
                        border = BorderStroke(1.dp, CardBorder),
                    ) {
                        Text(
                            text = reg,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) CardPaper else InkDark,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = { onPlayPractice(if (selectedRegion == "All") null else selectedRegion) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
            ) {
                Icon(Icons.Filled.Explore, contentDescription = null, tint = InkDark, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start Practice Round", color = InkDark, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SocialMultiplayerHub(
    albumCount: Int,
    totalCardsInCatalog: Int,
    onPlayPassAndPlay: () -> Unit,
    onOpenChallengeDialog: () -> Unit,
    onPlayOnlineRoom: () -> Unit,
    onPlaySpeedRun: () -> Unit,
    onOpenAlbum: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardPaper,
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Multiplayer & Arcade Modes", style = MaterialTheme.typography.titleMedium, color = InkDark, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPlayOnlineRoom,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ForestGreen),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
                ) {
                    Icon(Icons.Filled.Wifi, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Online Room", color = ForestGreen, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }

                OutlinedButton(
                    onClick = onPlayPassAndPlay,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
                ) {
                    Icon(Icons.Filled.Group, contentDescription = null, tint = InkDark, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pass & Play", color = InkDark, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenChallengeDialog,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
                ) {
                    Icon(Icons.Filled.VpnKey, contentDescription = null, tint = InkDark, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Enter Code", color = InkDark, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }

                OutlinedButton(
                    onClick = onPlaySpeedRun,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
                ) {
                    Icon(Icons.Filled.Timer, contentDescription = null, tint = StampTerracotta, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Speed Run ⚡", color = StampTerracotta, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = onOpenAlbum,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
            ) {
                Icon(Icons.Filled.CollectionsBookmark, contentDescription = null, tint = InkDark, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Postcard Album ($albumCount / $totalCardsInCatalog)", color = InkDark, style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(10.dp))

            val context = LocalContext.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        val rateUri = Uri.parse("https://play.google.com/store/apps/details?id=com.xx.wishyouwere")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, rateUri)) }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rate App ⭐", color = InkDark, style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = {
                        val emailUri = Uri.parse("mailto:physicsnik@gmail.com?subject=WishYouWere%20Feedback")
                        runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, emailUri)) }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
                ) {
                    Icon(Icons.Filled.Email, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Feedback ✉️", color = InkDark, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
