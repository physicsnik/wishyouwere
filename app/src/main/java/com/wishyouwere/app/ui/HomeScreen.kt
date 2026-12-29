package com.wishyouwere.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wishyouwere.app.data.DailyIssueProgress
import com.wishyouwere.app.data.PersistedModeState
import com.wishyouwere.app.data.PostcardMode
import com.wishyouwere.app.data.ScheduledIssue
import com.wishyouwere.app.game.Scoring
import com.wishyouwere.app.ui.components.PostcardModeToggle
import com.wishyouwere.app.ui.theme.AmberGold
import com.wishyouwere.app.ui.theme.CardBorder
import com.wishyouwere.app.ui.theme.CardPaper
import com.wishyouwere.app.ui.theme.ForestGreen
import com.wishyouwere.app.ui.theme.InkDark
import com.wishyouwere.app.ui.theme.InkMuted
import com.wishyouwere.app.ui.theme.ParchmentBg
import com.wishyouwere.app.ui.theme.StampTerracotta

@Composable
fun HomeScreen(
    selectedMode: PostcardMode,
    issue: ScheduledIssue,
    totalCardsInCatalog: Int,
    modeState: PersistedModeState,
    dailyProgress: DailyIssueProgress?,
    useMiles: Boolean,
    onSelectMode: (PostcardMode) -> Unit,
    onToggleUnits: () -> Unit,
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
    var selectedRegion by remember { mutableStateOf("All") }
    var showChallengeDialog by remember { mutableStateOf(false) }
    var challengeInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = accent,
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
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
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Where was this sent from?",
            style = MaterialTheme.typography.displaySmall,
            color = InkDark,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = selectedMode.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Two-mode switcher: Cartoons | Real Photos
        PostcardModeToggle(
            selectedMode = selectedMode,
            onSelectMode = onSelectMode,
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Daily Issue Hero Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = CardPaper,
            border = BorderStroke(1.2.dp, CardBorder),
            shadowElevation = 2.dp,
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
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${modeState.streakCount}",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = issue.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDark,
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

                Spacer(modifier = Modifier.height(10.dp))

                if (dailyDone) {
                    Text(
                        text = "Completed · ${dailyProgress.totalScore} / ${Scoring.MAX_ISSUE_SCORE} pts",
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
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Region:",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
            )
            regions.forEach { reg ->
                val selected = selectedRegion == reg
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { selectedRegion = reg },
                    color = if (selected) StampTerracotta else CardPaper,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Text(
                        text = reg,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) CardPaper else InkDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = { onPlayPractice(if (selectedRegion == "All") null else selectedRegion) },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
            ) {
                Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = null,
                    tint = InkDark,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Practice", color = InkDark, style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onOpenAlbum,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
            ) {
                Icon(
                    imageVector = Icons.Filled.CollectionsBookmark,
                    contentDescription = null,
                    tint = InkDark,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Album ($albumCount/$totalCardsInCatalog)",
                    color = InkDark,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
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

            OutlinedButton(
                onClick = { showChallengeDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
            ) {
                Icon(Icons.Filled.VpnKey, contentDescription = null, tint = InkDark, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Code", color = InkDark, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }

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
                Text("Online", color = ForestGreen, style = MaterialTheme.typography.labelMedium, maxLines = 1)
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
                Text("Speed Run", color = StampTerracotta, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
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
                        Spacer(modifier = Modifier.height(10.dp))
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

        Spacer(modifier = Modifier.height(22.dp))
        HorizontalDivider(color = CardBorder.copy(alpha = 0.8f))
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = if (selectedMode == PostcardMode.CARTOON) {
                "Cartoon mode runs 100% offline with bundled vintage poster illustrations and a Natural Earth atlas."
            } else {
                "Real Photos mode fetches Creative Commons & Public Domain images directly from Wikimedia Commons and caches them on-device."
            },
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}
