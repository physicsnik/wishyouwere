package com.xx.wishyouwere.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.window.Dialog
import com.xx.wishyouwere.data.Achievement
import com.xx.wishyouwere.data.AlbumRecord
import com.xx.wishyouwere.data.GameStorage
import com.xx.wishyouwere.data.PostcardEntry
import com.xx.wishyouwere.data.PostcardMode
import com.xx.wishyouwere.game.LatLon
import com.xx.wishyouwere.data.WikimediaPhotoMeta
import com.xx.wishyouwere.data.WikimediaPhotoRepository
import com.xx.wishyouwere.game.GeoMath
import com.xx.wishyouwere.game.Scoring
import com.xx.wishyouwere.ui.components.CancellationStamp
import com.xx.wishyouwere.ui.components.MapArc
import com.xx.wishyouwere.ui.components.PostcardModeToggle
import com.xx.wishyouwere.ui.components.PostcardThumb
import com.xx.wishyouwere.ui.components.PostcardVisual
import com.xx.wishyouwere.ui.components.WorldMapCanvas
import com.xx.wishyouwere.ui.theme.AmberGold
import com.xx.wishyouwere.ui.theme.CardBorder
import com.xx.wishyouwere.ui.theme.CardPaper
import com.xx.wishyouwere.ui.theme.ForestGreen
import com.xx.wishyouwere.ui.theme.InkDark
import com.xx.wishyouwere.ui.theme.InkMuted
import com.xx.wishyouwere.ui.theme.ParchmentBg
import com.xx.wishyouwere.ui.theme.StampTerracotta

private enum class AlbumTab(val label: String, val icon: String) {
    PASSPORT("Passport", "🛂"),
    POSTCARDS("Postcards", "📮"),
    STARRED("Starred", "⭐"),
}

@Composable
fun AlbumScreen(
    selectedMode: PostcardMode,
    cards: List<PostcardEntry>,
    records: Map<String, AlbumRecord>,
    useMiles: Boolean,
    wikiRepo: WikimediaPhotoRepository,
    achievements: List<Achievement> = emptyList(),
    favorites: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {},
    onSelectMode: (PostcardMode) -> Unit,
    onPlayPractice: ((String?) -> Unit)? = null,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val storage = remember { GameStorage(context) }

    var inspectedCard by remember { mutableStateOf<PostcardEntry?>(null) }
    var activeTab by remember { mutableStateOf(AlbumTab.PASSPORT) }
    var selectedContinent by remember { mutableStateOf("All") }

    var travelerName by remember { mutableStateOf(storage.getTravelerName()) }
    var showNameEditDialog by remember { mutableStateOf(false) }
    var draftNameInput by remember { mutableStateOf(travelerName) }

    val passportNumber = remember { storage.getPassportNumber() }
    val totalScore = remember(records) { records.values.sumOf { it.bestScore } }
    val rank = remember(totalScore) { storage.getPassportRank(totalScore) }

    val stampedCards = remember(cards, records) {
        cards.filter { records.containsKey(it.id) }
    }

    val countriesCount = remember(stampedCards) {
        stampedCards.map { it.country }.toSet().size
    }

    val avgAccuracy = remember(records) {
        if (records.isEmpty()) 0 else (records.values.sumOf { it.bestScore } / records.size) / 10
    }

    val avgErrorKm = remember(records) {
        if (records.isEmpty()) 0.0 else records.values.sumOf { it.bestDistanceKm } / records.size
    }

    val displayedCards = remember(cards, activeTab, selectedContinent, favorites, records) {
        val base = when (activeTab) {
            AlbumTab.STARRED -> cards.filter { favorites.contains(it.id) }
            else -> cards
        }
        val regionFiltered = if (selectedContinent == "All") base else base.filter { it.continent.equals(selectedContinent, ignoreCase = true) }
        regionFiltered.sortedWith(compareByDescending { records.containsKey(it.id) })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = InkDark,
                    )
                }
                Column {
                    Text(
                        text = "Passport & Journal",
                        style = MaterialTheme.typography.titleLarge ?: MaterialTheme.typography.headlineSmall,
                        color = InkDark,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${records.size} of ${cards.size} stamped · ${rank.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
            }

            PostcardModeToggle(
                selectedMode = selectedMode,
                onSelectMode = onSelectMode,
            )
        }

        // 3-Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AlbumTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { activeTab = tab },
                    color = if (selected) StampTerracotta else CardPaper,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Text(
                        text = "${tab.icon} ${tab.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) CardPaper else InkDark,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (activeTab == AlbumTab.PASSPORT) {
            // PASSPORT TAB VIEW
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // 1. Embossed Identity Cover Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF38283A),
                    border = BorderStroke(1.5.dp, AmberGold),
                    shadowElevation = 6.dp,
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🧭", style = MaterialTheme.typography.headlineMedium)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("TRAVELER'S PASSPORT", style = MaterialTheme.typography.labelSmall, color = AmberGold, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                                    Text(passportNumber, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                                }
                            }

                            IconButton(
                                onClick = {
                                    draftNameInput = travelerName
                                    showNameEditDialog = true
                                },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit name", tint = AmberGold, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = AmberGold.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Traveler Name & Rank
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Column {
                                Text("PASSPORT HOLDER", style = MaterialTheme.typography.labelSmall, color = AmberGold.copy(alpha = 0.7f))
                                Text(travelerName, style = MaterialTheme.typography.titleLarge ?: MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("${rank.iconEmoji} ${rank.title}", style = MaterialTheme.typography.titleMedium, color = AmberGold, fontWeight = FontWeight.Bold)
                                Text("$totalScore pts", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        val rankProgress = ((totalScore - rank.minPoints).toFloat() / (rank.maxPoints - rank.minPoints).toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { rankProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = AmberGold,
                            trackColor = Color(0xFF231825),
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // 4-Stat Ledger Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StatBox("📮 Stamped", "${records.size}", Modifier.weight(1f))
                            StatBox("🌍 Countries", "$countriesCount", Modifier.weight(1f))
                            StatBox("🎯 Accuracy", "$avgAccuracy%", Modifier.weight(1f))
                            StatBox("📏 Avg Error", Scoring.formatDistance(avgErrorKm, useMiles), Modifier.weight(1f))
                        }
                    }
                }

                // 2. Stamped World Atlas
                Column {
                    Text("STAMPED WORLD ATLAS", style = MaterialTheme.typography.labelSmall, color = InkMuted, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(GeoMath.MAP_ASPECT_RATIO),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        shadowElevation = 3.dp,
                    ) {
                        val extraArcs = remember(stampedCards) {
                            stampedCards.map { MapArc(from = LatLon(it.lat, it.lon), to = LatLon(it.lat, it.lon), color = ForestGreen) }
                        }
                        WorldMapCanvas(
                            interactive = false,
                            extraArcs = extraArcs,
                        )
                    }
                }

                // 3. Continental Regions Mastery Grid
                Column {
                    Text("CONTINENTAL MASTERY", style = MaterialTheme.typography.labelSmall, color = InkMuted, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    val continents = listOf("Europe", "Asia", "Americas", "Africa", "Oceania")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        continents.forEach { cont ->
                            val contCards = cards.filter { it.continent.equals(cont, ignoreCase = true) }
                            val contStamped = contCards.filter { records.containsKey(it.id) }
                            val contCountries = contStamped.map { it.country }.toSet().size
                            val pct = if (contCards.isEmpty()) 0f else contStamped.size.toFloat() / contCards.size.toFloat()

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = CardPaper,
                                border = BorderStroke(1.dp, CardBorder),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(cont, style = MaterialTheme.typography.titleMedium, color = InkDark, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("${contStamped.size} / ${contCards.size} (${(pct * 100).toInt()}%)", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("$contCountries countries visited", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { pct },
                                            modifier = Modifier
                                                .fillMaxWidth(0.9f)
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(999.dp)),
                                            color = ForestGreen,
                                            trackColor = Color(0xFFE7DCCA),
                                        )
                                    }

                                    if (onPlayPractice != null) {
                                        OutlinedButton(
                                            onClick = { onPlayPractice(cont) },
                                            modifier = Modifier.height(38.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, ForestGreen),
                                            colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
                                        ) {
                                            Icon(Icons.Filled.Explore, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Practice", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Visa Postmark Seals Grid
                if (stampedCards.isNotEmpty()) {
                    Column {
                        Text("RECENT VISA POSTMARKS", style = MaterialTheme.typography.labelSmall, color = InkMuted, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            stampedCards.take(4).forEach { c ->
                                val rec = records[c.id]
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { inspectedCard = c }
                                        .background(CardPaper)
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    CancellationStamp(
                                        city = c.city,
                                        score = rec?.bestScore ?: 1000,
                                        size = 68.dp,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(c.city, style = MaterialTheme.typography.labelSmall, color = InkDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // 5. Traveler Honors (Achievements)
                Column {
                    Text("TRAVELER HONORS", style = MaterialTheme.typography.labelSmall, color = InkMuted, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        achievements.forEach { ach ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = if (ach.isUnlocked) CardPaper else CardPaper.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, if (ach.isUnlocked) StampTerracotta else CardBorder),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = ach.iconEmoji,
                                        style = MaterialTheme.typography.headlineMedium,
                                        modifier = Modifier.padding(end = 14.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ach.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (ach.isUnlocked) InkDark else InkMuted,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = ach.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted,
                                        )
                                    }
                                    Text(
                                        text = if (ach.isUnlocked) "UNLOCKED" else "LOCKED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (ach.isUnlocked) ForestGreen else InkMuted,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        } else {
            // POSTCARDS OR STARRED TAB VIEW
            Column(modifier = Modifier.fillMaxSize()) {
                // Continent filter bar
                val continents = listOf("All", "Europe", "Asia", "Americas", "Africa", "Oceania")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    continents.forEach { reg ->
                        val selected = selectedContinent == reg
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedContinent = reg },
                            color = if (selected) StampTerracotta else CardPaper,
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

                Spacer(modifier = Modifier.height(6.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(displayedCards, key = { "${selectedMode.key}_${it.id}" }) { card ->
                        val rec = records[card.id]
                        val collected = rec != null
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = collected) { inspectedCard = card },
                            shape = RoundedCornerShape(14.dp),
                            color = CardPaper,
                            border = BorderStroke(1.dp, CardBorder),
                            shadowElevation = if (collected) 2.dp else 0.dp,
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(4f / 5f)
                                        .clip(RoundedCornerShape(8.dp)),
                                ) {
                                    if (collected) {
                                        PostcardThumb(
                                            card = card,
                                            mode = selectedMode,
                                            wikiRepo = wikiRepo,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0xFFE7DCCA)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = "Locked postcard",
                                                    tint = InkMuted.copy(alpha = 0.65f),
                                                    modifier = Modifier.size(22.dp),
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Unstamped",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkMuted,
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                if (collected) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = card.city,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        val isFav = favorites.contains(card.id)
                                        IconButton(
                                            onClick = { onToggleFavorite(card.id) },
                                            modifier = Modifier.size(26.dp),
                                        ) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                                contentDescription = "Star card",
                                                tint = if (isFav) AmberGold else InkMuted.copy(alpha = 0.5f),
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${rec.bestScore} pts · ${Scoring.formatDistance(rec.bestDistanceKm, useMiles)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = ForestGreen,
                                        maxLines = 1,
                                    )
                                } else {
                                    Text(
                                        text = "Mystery Card",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkMuted,
                                    )
                                    Text(
                                        text = card.continent,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted.copy(alpha = 0.8f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Traveler Name Edit Dialog
    if (showNameEditDialog) {
        AlertDialog(
            onDismissRequest = { showNameEditDialog = false },
            title = { Text("Edit Traveler Name", style = MaterialTheme.typography.headlineSmall, color = InkDark) },
            text = {
                OutlinedTextField(
                    value = draftNameInput,
                    onValueChange = { draftNameInput = it.take(24) },
                    singleLine = true,
                    label = { Text("Traveler Name") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newName = draftNameInput.trim().ifBlank { "Global Explorer" }
                        travelerName = newName
                        storage.setTravelerName(newName)
                        showNameEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameEditDialog = false }) {
                    Text("Cancel", color = InkMuted)
                }
            },
        )
    }

    val openCard = inspectedCard
    if (openCard != null) {
        AlbumDetailDialog(
            card = openCard,
            mode = selectedMode,
            record = records[openCard.id],
            useMiles = useMiles,
            wikiRepo = wikiRepo,
            isFavorite = favorites.contains(openCard.id),
            onToggleFavorite = { onToggleFavorite(openCard.id) },
            onDismiss = { inspectedCard = null },
        )
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF2B1D2C),
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = AmberGold, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, maxLines = 1)
        }
    }
}

@Composable
private fun AlbumDetailDialog(
    card: PostcardEntry,
    mode: PostcardMode,
    record: AlbumRecord?,
    useMiles: Boolean,
    wikiRepo: WikimediaPhotoRepository,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var cachedMeta by remember(card.id, mode) { mutableStateOf<WikimediaPhotoMeta?>(null) }

    LaunchedEffect(card.id, mode) {
        if (mode == PostcardMode.WIKIMEDIA) {
            cachedMeta = wikiRepo.loadCachedMeta(card.id)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CardPaper,
            border = BorderStroke(1.2.dp, CardBorder),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(card.city, style = MaterialTheme.typography.headlineSmall, color = InkDark)
                        Text(card.country, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isFavorite) "Starred" else "Star postcard",
                                tint = if (isFavorite) AmberGold else InkMuted,
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = InkDark)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 5f)
                        .clip(RoundedCornerShape(12.dp)),
                ) {
                    PostcardVisual(
                        card = card,
                        mode = mode,
                        wikiRepo = wikiRepo,
                        showModeBadge = true,
                        allowPhotoCycle = false,
                        onMetaLoaded = { if (it != null) cachedMeta = it },
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                if (record != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Best: ${record.bestScore} / 1000",
                            style = MaterialTheme.typography.titleMedium,
                            color = StampTerracotta,
                        )
                        Text(
                            text = Scoring.formatDistance(record.bestDistanceKm, useMiles),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ForestGreen,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = GeoMath.formatLatLon(card.lat, card.lon),
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = card.fact,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkDark,
                )

                Spacer(modifier = Modifier.height(10.dp))
                val wikiSearchTerm = card.city.ifBlank { card.country }.replace(" ", "_")
                val wikiUrl = "https://en.wikipedia.org/wiki/${Uri.encode(wikiSearchTerm)}"
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(wikiUrl)),
                                )
                            }
                        }
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Explore ${card.city} on Wikipedia",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open Wikipedia",
                        tint = ForestGreen,
                        modifier = Modifier.size(13.dp),
                    )
                }

                val meta = cachedMeta
                if (mode == PostcardMode.WIKIMEDIA && meta != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Photo: ${meta.artist} · ${meta.license}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkMuted,
                    )
                    if (meta.sourcePageUrl.startsWith("https://")) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(meta.sourcePageUrl)),
                                        )
                                    }
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "View on Wikimedia Commons",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Open source page",
                                tint = ForestGreen,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
