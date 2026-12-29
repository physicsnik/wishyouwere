package com.wishyouwere.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wishyouwere.app.data.CardGuessResult
import com.wishyouwere.app.data.PostcardEntry
import com.wishyouwere.app.data.PostcardMode
import com.wishyouwere.app.data.WikimediaPhotoMeta
import com.wishyouwere.app.data.WikimediaPhotoRepository
import com.wishyouwere.app.game.GeoMath
import com.wishyouwere.app.game.LatLon
import com.wishyouwere.app.game.Scoring
import com.wishyouwere.app.ui.components.PostcardVisual
import com.wishyouwere.app.ui.components.WorldMapCanvas
import com.wishyouwere.app.ui.components.CompassDial
import com.wishyouwere.app.ui.theme.AmberGold
import com.wishyouwere.app.ui.theme.CardBorder
import com.wishyouwere.app.ui.theme.CardPaper
import com.wishyouwere.app.ui.theme.ForestGreen
import com.wishyouwere.app.ui.theme.InkDark
import com.wishyouwere.app.ui.theme.InkMuted
import com.wishyouwere.app.ui.theme.ParchmentBg
import com.wishyouwere.app.ui.theme.StampTerracotta

@Composable
fun PlayScreen(
    deck: List<PostcardEntry>,
    startIndex: Int,
    initialResults: List<CardGuessResult>,
    mode: PostcardMode,
    isDaily: Boolean,
    issueNumber: Int?,
    useMiles: Boolean,
    wikiRepo: WikimediaPhotoRepository,
    headerTitle: String? = null,
    speedRunSeconds: Int? = null,
    favorites: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {},
    onBack: () -> Unit,
    onSwitchToCartoon: () -> Unit,
    onCardStamped: (CardGuessResult, Boolean) -> Unit,
    onFinishDeck: (List<CardGuessResult>) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val accent = if (mode == PostcardMode.CARTOON) StampTerracotta else ForestGreen

    var currentIndex by remember { mutableStateOf(startIndex.coerceIn(0, (deck.size - 1).coerceAtLeast(0))) }
    var results by remember { mutableStateOf(initialResults) }
    var selectedPin by remember(currentIndex) { mutableStateOf<LatLon?>(null) }
    var isDrawerOpen by remember(currentIndex) { mutableStateOf(false) }
    var showHint by remember(currentIndex) { mutableStateOf(false) }
    var currentPhotoMeta by remember(currentIndex, mode) { mutableStateOf<WikimediaPhotoMeta?>(null) }
    var selectedTriviaOption by remember(currentIndex) { mutableStateOf<Int?>(null) }

    val card = deck[currentIndex]
    val currentResult = results.firstOrNull { it.cardId == card.id }
    val isStamped = currentResult != null

    val flipRotation by animateFloatAsState(
        targetValue = if (isStamped) 180f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "postcard_flip",
    )

    LaunchedEffect(isStamped) {
        if (isStamped) {
            isDrawerOpen = false
        }
    }

    val runningScore = results.sumOf { it.score }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg),
    ) {
        val totalHeight = maxHeight

        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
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
                            text = headerTitle ?: (if (isDaily && issueNumber != null) "Issue #$issueNumber" else "Practice"),
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                        )
                        Text(
                            text = "Card ${currentIndex + 1} of ${deck.size} · ${mode.shortLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (speedRunSeconds != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = StampTerracotta,
                        ) {
                            Text(
                                text = "⏱️ ${speedRunSeconds}s",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CardPaper,
                        border = BorderStroke(1.dp, CardBorder),
                    ) {
                        Text(
                            text = "$runningScore pts",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Main postcard stage
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 5f)
                        .graphicsLayer {
                            rotationY = flipRotation
                            cameraDistance = 14f * density.density
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = CardPaper,
                    border = BorderStroke(1.5.dp, CardBorder),
                    shadowElevation = 6.dp,
                ) {
                    if (flipRotation <= 90f) {
                        // FRONT: Mystery Postcard
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp)
                                .clip(RoundedCornerShape(10.dp)),
                        ) {
                            PostcardVisual(
                                card = card,
                                mode = mode,
                                wikiRepo = wikiRepo,
                                showModeBadge = true,
                                allowPhotoCycle = true,
                                onMetaLoaded = { currentPhotoMeta = it },
                                onSwitchToCartoon = onSwitchToCartoon,
                            )
                        }
                    } else {
                        // BACK: Revealed Postmark, Distance, Arc Map & Attribution
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f },
                        ) {
                            currentResult?.let { res ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CardPaper)
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "POSTMARK · ${card.dateLabel.uppercase()} ${card.year}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = card.city,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = InkDark,
                                        )
                                        Text(
                                            text = if (card.region.isNotBlank()) "${card.region}, ${card.country}" else card.country,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted,
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val isFav = favorites.contains(card.id)
                                        IconButton(onClick = { onToggleFavorite(card.id) }) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                                contentDescription = "Star postcard",
                                                tint = if (isFav) AmberGold else InkMuted,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.Transparent,
                                            border = BorderStroke(1.5.dp, StampTerracotta),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                            ) {
                                                Text(
                                                    text = card.iso2,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = StampTerracotta,
                                                )
                                                Text(
                                                    text = "${res.score}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkDark,
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = CardBorder)
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Column {
                                        Text(
                                            text = Scoring.stampLabel(res.score),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (res.score >= 700) ForestGreen else StampTerracotta,
                                        )
                                        Text(
                                            text = "Off by ${Scoring.formatDistance(res.distanceKm, useMiles)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkMuted,
                                        )
                                    }
                                    Text(
                                        text = "${res.score} / ${Scoring.MAX_CARD_SCORE}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = InkDark,
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { res.score / Scoring.MAX_CARD_SCORE.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = when {
                                        res.score >= 850 -> ForestGreen
                                        res.score >= 550 -> AmberGold
                                        else -> StampTerracotta
                                    },
                                    trackColor = Color(0xFFE7DCCA),
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Mini arc reveal map
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(GeoMath.MAP_ASPECT_RATIO),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CardBorder),
                                ) {
                                    WorldMapCanvas(
                                        interactive = false,
                                        guessPin = LatLon(res.guessLat, res.guessLon),
                                        targetPin = LatLon(card.lat, card.lon),
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "● Your pin   ● Actual",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted,
                                    )
                                    Text(
                                        text = GeoMath.formatLatLon(card.lat, card.lon),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted,
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = card.fact,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkDark,
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = CardBorder.copy(alpha = 0.7f))
                                Spacer(modifier = Modifier.height(8.dp))

                                // Landmark Secrets Trivia Bonus Round
                                Text(
                                    text = "SECRET TRIVIA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StampTerracotta,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Which region is ${card.city} located in?",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkDark,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                val options = remember(card.id) {
                                    listOf(card.continent, "Europe", "Asia", "Americas", "Africa").distinct().take(3).shuffled()
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    options.forEachIndexed { idx, opt ->
                                        val isCorrect = opt == card.continent
                                        val isSelected = selectedTriviaOption == idx
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { selectedTriviaOption = idx },
                                            color = when {
                                                isSelected && isCorrect -> ForestGreen
                                                isSelected && !isCorrect -> StampTerracotta
                                                else -> ParchmentBg
                                            },
                                            border = BorderStroke(1.dp, CardBorder),
                                        ) {
                                            Text(
                                                text = opt,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) Color.White else InkDark,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                                if (selectedTriviaOption != null) {
                                    val chosen = options.getOrNull(selectedTriviaOption!!)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (chosen == card.continent) "Correct! +100 Passport Bonus Points 🌟" else "Correct Answer: ${card.continent}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (chosen == card.continent) ForestGreen else StampTerracotta,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = CardBorder.copy(alpha = 0.7f))
                                Spacer(modifier = Modifier.height(8.dp))

                                // License & Attribution footer
                                if (mode == PostcardMode.WIKIMEDIA && currentPhotoMeta != null) {
                                    val meta = currentPhotoMeta!!
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Photo: ${meta.artist}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "License: ${meta.license}",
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
                                } else {
                                    Text(
                                        text = card.attribution.ifBlank { "WishYouWere Postcard" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkMuted,
                                    )
                                }
                            }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Optional poetic clue pill on unflipped front
                if (!isStamped && !isDrawerOpen) {
                    AnimatedVisibility(visible = showHint, enter = fadeIn(), exit = fadeOut()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = CardPaper,
                            border = BorderStroke(1.dp, CardBorder),
                        ) {
                            Text(
                                text = card.hint,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkDark,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showHint = !showHint }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (showHint) "Hide clue" else "Show clue",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkMuted,
                        )
                    }
                }
            }

            // Bottom action bar when map drawer is closed
            if (!isStamped) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = CardPaper,
                    border = BorderStroke(1.dp, CardBorder),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    shadowElevation = 6.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedPin != null) "Pin placed" else "Open World Map",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDark,
                            )
                            Text(
                                text = selectedPin?.let { GeoMath.formatLatLon(it.lat, it.lon) }
                                    ?: "Pin where this postcard came from",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { isDrawerOpen = true },
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(46.dp),
                        ) {
                            Icon(Icons.Filled.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedPin != null) "Adjust Pin" else "Drop Pin")
                        }
                    }
                }
            } else {
                // Next Card / Finish Issue button + Share Postcard button
                val isLast = currentIndex >= deck.lastIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val curResult = results.lastOrNull()
                            val intent = Scoring.sharePostcardIntent(
                                cardCity = card.city,
                                cardCountry = card.country,
                                score = curResult?.score ?: 1000,
                                distanceKm = curResult?.distanceKm ?: 0.0,
                                useMiles = useMiles,
                            )
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier.height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = CardPaper),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share", tint = InkDark, modifier = Modifier.size(18.dp))
                    }

                    Button(
                        onClick = {
                            if (isLast) {
                                onFinishDeck(results)
                            } else {
                                currentIndex++
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    ) {
                        Text(
                            text = if (isLast) "View Summary" else "Next Postcard",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Slide-up interactive map sheet
        val sheetHeight by animateDpAsState(
            targetValue = if (isDrawerOpen && !isStamped) totalHeight * 0.72f else 0.dp,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
            label = "map_sheet_height",
        )

        if (sheetHeight > 0.dp) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x55000000))
                    .clickable { isDrawerOpen = false },
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(sheetHeight),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = CardPaper,
                shadowElevation = 14.dp,
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Sheet handle & header
                    Box(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .width(44.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(CardBorder)
                            .align(Alignment.CenterHorizontally),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "Pin the Location",
                                style = MaterialTheme.typography.headlineSmall,
                                color = InkDark,
                            )
                            Text(
                                text = selectedPin?.let { GeoMath.formatLatLon(it.lat, it.lon) }
                                    ?: "Pinch to zoom · Tap anywhere to drop a pin",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                            )
                        }
                        IconButton(onClick = { isDrawerOpen = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close map", tint = InkDark)
                        }
                    }

                    // Spacious interactive map fills available drawer height
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    ) {
                        WorldMapCanvas(
                            modifier = Modifier.fillMaxSize(),
                            interactive = true,
                            guessPin = selectedPin,
                            onDropPin = { pin -> selectedPin = pin },
                        )
                    }

                    // Confirm button bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = {
                                val pin = selectedPin ?: return@Button
                                val distKm = GeoMath.haversineKm(pin.lat, pin.lon, card.lat, card.lon)
                                val score = Scoring.scoreFromDistanceKm(distKm)
                                val newRes = CardGuessResult(
                                    cardId = card.id,
                                    guessLat = pin.lat,
                                    guessLon = pin.lon,
                                    distanceKm = distKm,
                                    score = score,
                                    modeKey = mode.key,
                                )
                                val updated = results.filterNot { it.cardId == card.id } + newRes
                                results = updated
                                val allDone = updated.size >= deck.size
                                com.wishyouwere.app.game.AudioEffects.playPostmarkStampSfx()
                                onCardStamped(newRes, allDone)
                            },
                            enabled = selectedPin != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                disabledContainerColor = CardBorder,
                            ),
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selectedPin != null) "Confirm Stamp" else "Tap the map first",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
