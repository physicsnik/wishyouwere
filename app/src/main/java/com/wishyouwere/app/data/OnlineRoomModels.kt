package com.wishyouwere.app.data

import kotlinx.serialization.Serializable

@Serializable
enum class RoomStatus {
    LOBBY,
    PLAYING,
    CARD_REVEAL,
    FINISHED,
}

@Serializable
data class PlayerRoomProgress(
    val playerId: String,
    val playerName: String,
    val isHost: Boolean = false,
    val isReady: Boolean = false,
    val totalScore: Int = 0,
    val cardResults: List<CardGuessResult> = emptyList(),
)

@Serializable
data class OnlineRoom(
    val roomCode: String,
    val hostId: String,
    val modeKey: String,
    val seedCode: String,
    val status: RoomStatus = RoomStatus.LOBBY,
    val currentCardIndex: Int = 0,
    val players: List<PlayerRoomProgress> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
)
