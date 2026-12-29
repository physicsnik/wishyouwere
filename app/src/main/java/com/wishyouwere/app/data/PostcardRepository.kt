package com.wishyouwere.app.data

import android.content.Context
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class PostcardRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private val cartoonCatalog: PostcardCatalog by lazy { loadCatalog("postcards.json") }
    private val wikimediaCatalog: PostcardCatalog by lazy { loadCatalog("postcards_wikimedia.json") }
    private val schedule: DailySchedule by lazy { loadSchedule("daily_schedule.json") }

    private fun loadCatalog(assetName: String): PostcardCatalog {
        val raw = context.assets.open(assetName).bufferedReader().use { it.readText() }
        return json.decodeFromString(PostcardCatalog.serializer(), raw)
    }

    private fun loadSchedule(assetName: String): DailySchedule {
        val raw = context.assets.open(assetName).bufferedReader().use { it.readText() }
        return json.decodeFromString(DailySchedule.serializer(), raw)
    }

    fun allCards(mode: PostcardMode): List<PostcardEntry> = when (mode) {
        PostcardMode.CARTOON -> cartoonCatalog.cards
        PostcardMode.WIKIMEDIA -> wikimediaCatalog.cards
    }

    fun cardById(mode: PostcardMode, id: String): PostcardEntry? =
        allCards(mode).firstOrNull { it.id == id }

    fun dailyIssue(mode: PostcardMode, date: LocalDate = LocalDate.now()): Pair<ScheduledIssue, List<PostcardEntry>> {
        val cards = allCards(mode)
        val byId = cards.associateBy { it.id }
        val epoch = runCatching { LocalDate.parse(schedule.epochDate) }.getOrDefault(LocalDate.of(2026, 12, 25))
        val dayDelta = ChronoUnit.DAYS.between(epoch, date)
        val issueNum = (dayDelta + 1).coerceAtLeast(1).toInt()
        val dateIso = date.toString()

        val exact = schedule.issues.firstOrNull { it.date == dateIso }
        if (exact != null) {
            val resolved = exact.cardIds.mapNotNull { byId[it] }
            if (resolved.size == schedule.cardsPerIssue) {
                return exact to resolved
            }
        }

        val pool = cards.sortedBy { it.id }
        val count = schedule.cardsPerIssue.coerceAtMost(pool.size)
        val offset = Math.floorMod(dayDelta.toInt() * 3, pool.size)
        val picked = (0 until count).map { idx -> pool[(offset + idx * 2) % pool.size] }
        val generated = ScheduledIssue(
            issueNumber = issueNum,
            date = dateIso,
            title = if (issueNum % 2 == 0) "Salt, Stone & Twilight" else "Postcards from Four Horizons",
            cardIds = picked.map { it.id },
        )
        return generated to picked
    }

    fun randomPracticeDeck(mode: PostcardMode, count: Int = 5): List<PostcardEntry> {
        return allCards(mode).shuffled().take(count)
    }

    fun deckFromSeed(mode: PostcardMode, seedStr: String, count: Int = 5): List<PostcardEntry> {
        val cards = allCards(mode).sortedBy { it.id }
        if (cards.isEmpty()) return emptyList()
        val seedNum = seedStr.trim().uppercase().hashCode().toLong()
        val rng = java.util.Random(seedNum)
        return cards.shuffled(rng).take(count)
    }

    fun generateSeedCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars.random() }.joinToString("")
    }
}
