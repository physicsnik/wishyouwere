package com.wishyouwere.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wishyouwere.app.ui.theme.AmberGold
import com.wishyouwere.app.ui.theme.CardBorder
import com.wishyouwere.app.ui.theme.CardPaper
import com.wishyouwere.app.ui.theme.ForestGreen
import com.wishyouwere.app.ui.theme.InkDark
import com.wishyouwere.app.ui.theme.InkMuted
import com.wishyouwere.app.ui.theme.ParchmentBg
import com.wishyouwere.app.ui.theme.StampTerracotta

data class WalkthroughPage(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val badgeText: String,
    val badgeColor: Color,
)

private val PAGES = listOf(
    WalkthroughPage(
        emoji = "📮",
        title = "Vintage Postcards",
        subtitle = "300 Bundled Illustrative Wonders",
        description = "Guess postcard locations from 300 AI-illustrated vintage travel posters or real Wikimedia Commons landmark photography across 6 continents.",
        badgeText = "STEP 1 OF 4 · DISCOVERY",
        badgeColor = StampTerracotta,
    ),
    WalkthroughPage(
        emoji = "🗺️",
        title = "Equirectangular World Map",
        subtitle = "High-Resolution Natural Earth Atlas",
        description = "Pinch to zoom and pan the world map canvas. Tap or drag to place your guess pin and reveal the exact distance and compass direction.",
        badgeText = "STEP 2 OF 4 · GEOGRAPHY",
        badgeColor = ForestGreen,
    ),
    WalkthroughPage(
        emoji = "⚡",
        title = "Multiplayer & Arcade",
        subtitle = "Online Rooms, Pass & Play & Speed Run",
        description = "Host multi-phone matches with 4-digit PINs, gather friends for local Pass & Play party mode, or race against the 60-second Speed Run clock!",
        badgeText = "STEP 3 OF 4 · MULTIPLAYER",
        badgeColor = AmberGold,
    ),
    WalkthroughPage(
        emoji = "🛂",
        title = "Passport & Stamps",
        subtitle = "Collect Seals & Unlock Badges",
        description = "Earn authentic cancellation postmark seals, track visited countries in your Passport Travel Journal, and collect continental achievement badges.",
        badgeText = "STEP 4 OF 4 · ACHIEVEMENTS",
        badgeColor = Color(0xFF38283A),
    ),
)

@Composable
fun OnboardingWalkthroughScreen(
    onComplete: () -> Unit,
) {
    var currentPage by remember { mutableIntStateOf(0) }
    val page = PAGES[currentPage]
    val isLast = currentPage >= PAGES.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .padding(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Bar with Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = page.badgeColor,
                ) {
                    Text(
                        text = page.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                if (!isLast) {
                    TextButton(onClick = onComplete) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkMuted,
                        )
                    }
                }
            }

            // Main Walkthrough Content Card
            AnimatedContent(
                targetState = currentPage,
                label = "walkthrough_card",
            ) { pageIdx ->
                val p = PAGES[pageIdx]
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = CardPaper,
                    border = BorderStroke(1.5.dp, CardBorder),
                    shadowElevation = 8.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ParchmentBg,
                            border = BorderStroke(1.5.dp, CardBorder),
                            modifier = Modifier.size(90.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = p.emoji,
                                    style = MaterialTheme.typography.headlineLarge,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = p.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkDark,
                            textAlign = TextAlign.Center,
                        )

                        Text(
                            text = p.subtitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = p.badgeColor,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = p.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }
            }

            // Bottom Action & Page Indicators
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Indicator dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PAGES.indices.forEach { idx ->
                        Box(
                            modifier = Modifier
                                .size(if (idx == currentPage) 12.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (idx == currentPage) ForestGreen else CardBorder),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (isLast) {
                            onComplete()
                        } else {
                            currentPage++
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    Text(
                        text = if (isLast) "Start Exploring!" else "Next Step",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
