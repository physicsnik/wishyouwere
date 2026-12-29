package com.wishyouwere.app.ui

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wishyouwere.app.data.OnlineRoom
import com.wishyouwere.app.data.PostcardMode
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
fun CreateRoomScreen(
    selectedMode: PostcardMode,
    onSelectMode: (PostcardMode) -> Unit,
    onCreateRoom: (String) -> Unit,
    onBack: () -> Unit,
) {
    var hostName by remember { mutableStateOf("Host Player") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkDark)
            }
            Text("Create Online Room", style = MaterialTheme.typography.headlineSmall, color = InkDark)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CardPaper,
            border = BorderStroke(1.dp, CardBorder),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Wifi, contentDescription = null, tint = ForestGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Host Online Game", style = MaterialTheme.typography.titleMedium, color = InkDark)
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = hostName,
                    onValueChange = { hostName = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(20.dp))
                Text("Postcard Mode", style = MaterialTheme.typography.titleMedium, color = InkDark)
                Spacer(modifier = Modifier.height(8.dp))
                PostcardModeToggle(selectedMode = selectedMode, onSelectMode = onSelectMode)

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = { onCreateRoom(hostName.ifBlank { "Host" }) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    Icon(Icons.Filled.Wifi, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Room PIN", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun JoinRoomScreen(
    onJoinRoom: (String, String) -> Unit,
    onBack: () -> Unit,
) {
    var playerName by remember { mutableStateOf("") }
    var roomPinInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkDark)
            }
            Text("Join Online Room", style = MaterialTheme.typography.headlineSmall, color = InkDark)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CardPaper,
            border = BorderStroke(1.dp, CardBorder),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Enter Room PIN", style = MaterialTheme.typography.titleMedium, color = InkDark)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Ask your friend for their 4-digit room code:", style = MaterialTheme.typography.bodySmall, color = InkMuted)

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = roomPinInput,
                    onValueChange = { roomPinInput = it.take(6) },
                    label = { Text("Room PIN (e.g. 4829)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (roomPinInput.isNotBlank()) {
                            onJoinRoom(roomPinInput.trim(), playerName.ifBlank { "Player" })
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                ) {
                    Text("Join Online Room", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun RoomLobbyScreen(
    room: OnlineRoom,
    myPlayerId: String,
    onToggleReady: () -> Unit,
    onStartGame: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val isHost = room.hostId == myPlayerId
    val me = room.players.firstOrNull { it.playerId == myPlayerId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkDark)
            }
            Text("Online Lobby", style = MaterialTheme.typography.headlineSmall, color = InkDark)
            Spacer(modifier = Modifier.width(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = CardPaper,
            border = BorderStroke(1.2.dp, StampTerracotta),
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("ROOM PIN CODE", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                Text(
                    text = room.roomCode,
                    style = MaterialTheme.typography.displayMedium,
                    color = StampTerracotta,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val shareText = "Join my online WishYouWere game! Room PIN: ${room.roomCode} 🌍"
                        Scoring.shareToSocialApps(
                            context = context,
                            shareText = shareText,
                            title = "Share Room PIN via WhatsApp, WeChat, Messages...",
                        )
                    },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share PIN Code")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Connected Players (${room.players.size})", style = MaterialTheme.typography.titleMedium, color = InkDark)
            Text(if (room.modeKey == "cartoon") "Cartoons" else "Real Photos", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            room.players.forEach { p ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = CardPaper,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = if (p.isHost) StampTerracotta else ForestGreen,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = p.playerName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(p.playerName, style = MaterialTheme.typography.titleMedium, color = InkDark)
                                if (p.isHost) {
                                    Text("Host", style = MaterialTheme.typography.labelSmall, color = StampTerracotta)
                                }
                            }
                        }

                        if (p.isReady || p.isHost) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ready", style = MaterialTheme.typography.labelSmall, color = ForestGreen)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isHost) {
            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Start Game for All Players", style = MaterialTheme.typography.labelLarge)
            }
        } else {
            OutlinedButton(
                onClick = onToggleReady,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (me?.isReady == true) ForestGreen else StampTerracotta),
            ) {
                Text(
                    text = if (me?.isReady == true) "I'm Ready! (Waiting for Host)" else "Mark Myself as Ready",
                    color = if (me?.isReady == true) ForestGreen else StampTerracotta,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
fun OnlineRoomSummaryScreen(
    room: OnlineRoom,
    useMiles: Boolean,
    onDone: () -> Unit,
) {
    val ranked = room.players.sortedByDescending { it.totalScore }
    val winner = ranked.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentBg)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onDone) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Home", tint = InkDark)
            }
            Text("Online Scoreboard", style = MaterialTheme.typography.headlineSmall, color = InkDark)
            Spacer(modifier = Modifier.width(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (winner != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CardPaper,
                border = BorderStroke(1.2.dp, AmberGold),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberGold, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("ONLINE ROOM WINNER", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                    Text(winner.playerName, style = MaterialTheme.typography.headlineMedium, color = InkDark)
                    Text("${winner.totalScore} pts", style = MaterialTheme.typography.titleLarge, color = ForestGreen)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ranked.forEachIndexed { idx, p ->
                val medal = when (idx) {
                    0 -> "🥇"
                    1 -> "🥈"
                    2 -> "🥉"
                    else -> "#${idx + 1}"
                }
                val avgDist = if (p.cardResults.isNotEmpty()) p.cardResults.map { it.distanceKm }.average() else 0.0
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(medal, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(end = 12.dp))
                            Column {
                                Text(p.playerName, style = MaterialTheme.typography.titleMedium, color = InkDark)
                                Text("Avg error: ${Scoring.formatDistance(avgDist, useMiles)}", style = MaterialTheme.typography.bodySmall, color = InkMuted)
                            }
                        }
                        Text("${p.totalScore} pts", style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
        ) {
            Text("Back to Home", style = MaterialTheme.typography.labelLarge)
        }
    }
}
