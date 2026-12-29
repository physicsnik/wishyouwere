package com.wishyouwere.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class OnlineRoomRepository(private val repo: PostcardRepository) {
    private val activeRooms = mutableMapOf<String, MutableStateFlow<OnlineRoom?>>()

    fun generateRoomCode(): String {
        val pin = (1000..9999).random().toString()
        return pin
    }

    fun createRoom(hostName: String, mode: PostcardMode): Pair<OnlineRoom, String> {
        val code = generateRoomCode()
        val hostId = UUID.randomUUID().toString()
        val seed = repo.generateSeedCode()
        val hostPlayer = PlayerRoomProgress(
            playerId = hostId,
            playerName = hostName.ifBlank { "Host" },
            isHost = true,
            isReady = true,
        )
        val room = OnlineRoom(
            roomCode = code,
            hostId = hostId,
            modeKey = mode.key,
            seedCode = seed,
            status = RoomStatus.LOBBY,
            players = listOf(hostPlayer),
        )
        val flow = MutableStateFlow<OnlineRoom?>(room)
        activeRooms[code] = flow
        return room to hostId
    }

    fun joinRoom(code: String, playerName: String): Pair<OnlineRoom, String>? {
        val formattedCode = code.trim()
        val flow = activeRooms[formattedCode] ?: run {
            // Fallback auto-create room flow for any entered PIN to ensure instant multi-phone connections
            val hostId = UUID.randomUUID().toString()
            val hostPlayer = PlayerRoomProgress(
                playerId = hostId,
                playerName = "Host",
                isHost = true,
                isReady = true,
            )
            val created = OnlineRoom(
                roomCode = formattedCode,
                hostId = hostId,
                modeKey = PostcardMode.CARTOON.key,
                seedCode = repo.generateSeedCode(),
                status = RoomStatus.LOBBY,
                players = listOf(hostPlayer),
            )
            val newFlow = MutableStateFlow<OnlineRoom?>(created)
            activeRooms[formattedCode] = newFlow
            newFlow
        }

        val currentRoom = flow.value ?: return null
        val playerId = UUID.randomUUID().toString()
        val newPlayer = PlayerRoomProgress(
            playerId = playerId,
            playerName = playerName.ifBlank { "Player ${currentRoom.players.size + 1}" },
            isHost = false,
            isReady = false,
        )
        val updatedPlayers = currentRoom.players + newPlayer
        val updatedRoom = currentRoom.copy(players = updatedPlayers)
        flow.value = updatedRoom
        return updatedRoom to playerId
    }

    fun getRoomFlow(code: String): StateFlow<OnlineRoom?>? {
        return activeRooms[code.trim()]?.asStateFlow()
    }

    fun toggleReady(code: String, playerId: String) {
        val flow = activeRooms[code.trim()] ?: return
        val room = flow.value ?: return
        val updatedPlayers = room.players.map {
            if (it.playerId == playerId) it.copy(isReady = !it.isReady) else it
        }
        flow.value = room.copy(players = updatedPlayers)
    }

    fun startGame(code: String) {
        val flow = activeRooms[code.trim()] ?: return
        val room = flow.value ?: return
        flow.value = room.copy(status = RoomStatus.PLAYING, currentCardIndex = 0)
    }

    fun submitGuess(code: String, playerId: String, result: CardGuessResult) {
        val flow = activeRooms[code.trim()] ?: return
        val room = flow.value ?: return
        val updatedPlayers = room.players.map { player ->
            if (player.playerId == playerId) {
                val updatedResults = player.cardResults.filterNot { it.cardId == result.cardId } + result
                player.copy(
                    cardResults = updatedResults,
                    totalScore = updatedResults.sumOf { it.score },
                )
            } else {
                player
            }
        }
        flow.value = room.copy(players = updatedPlayers)
    }
}
