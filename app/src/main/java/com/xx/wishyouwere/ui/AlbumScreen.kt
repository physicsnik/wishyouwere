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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.xx.wishyouwere.data.AlbumRecord
import com.xx.wishyouwere.data.PostcardEntry
import com.xx.wishyouwere.data.PostcardMode
import com.xx.wishyouwere.data.WikimediaPhotoMeta
import com.xx.wishyouwere.data.WikimediaPhotoRepository
import com.xx.wishyouwere.game.GeoMath
import com.xx.wishyouwere.game.Scoring
import com.xx.wishyouwere.ui.components.PostcardModeToggle
import com.xx.wishyouwere.ui.components.PostcardThumb
import com.xx.wishyouwere.ui.components.PostcardVisual
import com.xx.wishyouwere.ui.theme.AmberGold
import com.xx.wishyouwere.ui.theme.CardBorder
import com.xx.wishyouwere.ui.theme.CardPaper
import com.xx.wishyouwere.ui.theme.ForestGreen
import com.xx.wishyouwere.ui.theme.InkDark
import com.xx.wishyouwere.ui.theme.InkMuted
import com.xx.wishyouwere.ui.theme.ParchmentBg
import com.xx.wishyouwere.ui.theme.StampTerracotta

import com.xx.wishyouwere.data.Achievement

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
    onBack: () -> Unit,
) {
    var inspectedCard by remember { mutableStateOf<PostcardEntry?>(null) }
    var showAchievements by remember { mutableStateOf(false) }
    var filterStarredOnly by remember { mutableStateOf(false) }

    val displayedCards = remember(cards, filterStarredOnly, favorites, records) {
        val base = if (filterStarredOnly) cards.filter { favorites.contains(it.id) } else cards
        base.sortedWith(compareByDescending { records.containsKey(it.id) })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = InkDark,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Postcard Album",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkDark,
                )
                Text(
                    text = "${records.size} of ${cards.size} destinations stamped",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { filterStarredOnly = !filterStarredOnly },
                color = if (filterStarredOnly) AmberGold else CardPaper,
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Text(
                    text = if (filterStarredOnly) "★ Starred" else "☆ Starred",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (filterStarredOnly) InkDark else InkDark,
                    fontWeight = if (filterStarredOnly) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { showAchievements = !showAchievements },
                color = if (showAchievements) StampTerracotta else CardPaper,
                border = BorderStroke(1.dp, CardBorder),
            ) {
                Text(
                    text = if (showAchievements) "Cards" else "Badges",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (showAchievements) CardPaper else InkDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        PostcardModeToggle(
            selectedMode = selectedMode,
            onSelectMode = onSelectMode,
            modifier = Modifier.padding(horizontal = 18.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (showAchievements) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF38283A),
                    border = BorderStroke(1.2.dp, AmberGold),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("PASSPORT & TRAVEL JOURNAL", style = MaterialTheme.typography.labelSmall, color = AmberGold, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        val countriesCount = records.keys.mapNotNull { k -> cards.firstOrNull { it.id == k }?.country }.toSet().size
                        Text("$countriesCount Countries Visited · ${records.size} Stamps Collected", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(1),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(achievements, key = { it.id }) { ach ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (ach.isUnlocked) CardPaper else CardPaper.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (ach.isUnlocked) StampTerracotta else CardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = ach.iconEmoji,
                                style = MaterialTheme.typography.headlineLarge,
                                modifier = Modifier.padding(end = 14.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ach.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (ach.isUnlocked) InkDark else InkMuted,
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
        } else {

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
                        Row(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .clickable {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(meta.sourcePageUrl)),
                                        )
                                    }
                                },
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

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Scoring.sharePostcardIntent(
                            cardCity = card.city,
                            cardCountry = card.country,
                            score = record?.bestScore ?: 1000,
                            distanceKm = record?.bestDistanceKm ?: 0.0,
                            useMiles = useMiles,
                        )
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = InkDark,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Postcard", color = InkDark, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
