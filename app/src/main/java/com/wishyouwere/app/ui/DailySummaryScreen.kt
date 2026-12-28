package com.wishyouwere.app.ui

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wishyouwere.app.data.CardGuessResult
import com.wishyouwere.app.data.PostcardEntry
import com.wishyouwere.app.data.PostcardMode
import com.wishyouwere.app.game.GeoMath
import com.wishyouwere.app.game.LatLon
import com.wishyouwere.app.game.Scoring
import com.wishyouwere.app.ui.components.MapArc
import com.wishyouwere.app.ui.components.WorldMapCanvas
import com.wishyouwere.app.ui.theme.CardBorder
import com.wishyouwere.app.ui.theme.CardPaper
import com.wishyouwere.app.ui.theme.ForestGreen
import com.wishyouwere.app.ui.theme.InkDark
import com.wishyouwere.app.ui.theme.InkMuted
import com.wishyouwere.app.ui.theme.ParchmentBg
import com.wishyouwere.app.ui.theme.StampTerracotta

@Composable
fun DailySummaryScreen(
    issueNumber: Int?,
    mode: PostcardMode,
    deck: List<PostcardEntry>,
    results: List<CardGuessResult>,
    useMiles: Boolean,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val accent = if (mode == PostcardMode.CARTOON) StampTerracotta else ForestGreen
    val totalScore = results.sumOf { it.score }
    val byId = deck.associateBy { it.id }

    val arcs = results.mapNotNull { res ->
        val card = byId[res.cardId] ?: return@mapNotNull null
        MapArc(
            from = LatLon(res.guessLat, res.guessLon),
            to = LatLon(card.lat, card.lon),
            color = accent,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = accent.copy(alpha = 0.14f),
        ) {
            Text(
                text = if (issueNumber != null) {
                    "ISSUE #$issueNumber · ${mode.shortLabel.uppercase()}"
                } else {
                    "PRACTICE · ${mode.shortLabel.uppercase()}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "$totalScore / ${results.size * Scoring.MAX_CARD_SCORE}",
            style = MaterialTheme.typography.displaySmall,
            color = InkDark,
        )
        Text(
            text = results.joinToString(" ") { Scoring.ratingEmoji(it.score) },
            style = MaterialTheme.typography.headlineSmall,
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Full-world summary arc map
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(GeoMath.MAP_ASPECT_RATIO),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, CardBorder),
            shadowElevation = 2.dp,
        ) {
            WorldMapCanvas(
                interactive = false,
                extraArcs = arcs,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            results.forEachIndexed { idx, res ->
                val card = byId[res.cardId]
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CardPaper,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${idx + 1}. ${card?.city ?: res.cardId}",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDark,
                            )
                            Text(
                                text = "${card?.country ?: ""} · Off by ${Scoring.formatDistance(res.distanceKm, useMiles)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${res.score}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (res.score >= 700) ForestGreen else StampTerracotta,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(Scoring.ratingEmoji(res.score))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = {
                val text = Scoring.buildShareText(
                    issueNumber = issueNumber ?: 1,
                    mode = mode,
                    results = results,
                    useMiles = useMiles,
                )
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, text)
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(sendIntent, "Share WishYouWere Result"))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
        ) {
            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share Score", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CardBorder),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
        ) {
            Icon(Icons.Filled.Home, contentDescription = null, tint = InkDark, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Back to Home", color = InkDark, style = MaterialTheme.typography.labelLarge)
        }
    }
}
