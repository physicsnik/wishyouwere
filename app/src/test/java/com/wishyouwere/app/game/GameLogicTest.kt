package com.wishyouwere.app.game

import org.junit.Assert.*
import org.junit.Test

class GameLogicTest {

    @Test
    fun testHaversineDistanceZero() {
        val dist = GeoMath.haversineKm(48.8566, 2.3522, 48.8566, 2.3522)
        assertEquals(0.0, dist, 0.001)
    }

    @Test
    fun testHaversineDistanceKnown() {
        // Paris (48.8566, 2.3522) to London (51.5074, -0.1278) is roughly 343 km
        val dist = GeoMath.haversineKm(48.8566, 2.3522, 51.5074, -0.1278)
        assertTrue(dist in 340.0..350.0)
    }

    @Test
    fun testLatLonNormalization() {
        val (nx, ny) = GeoMath.latLonToNormalized(0.0, 0.0)
        assertTrue(nx in 0f..1f)
        assertTrue(ny in 0f..1f)

        val latLon = GeoMath.normalizedToLatLon(nx, ny)
        assertEquals(0.0, latLon.lat, 0.1)
        assertEquals(0.0, latLon.lon, 0.1)
    }

    @Test
    fun testScoringDistance() {
        // Distance <= 25km gives max score (1000)
        assertEquals(1000, Scoring.scoreFromDistanceKm(10.0))
        assertEquals(1000, Scoring.scoreFromDistanceKm(25.0))

        // Further distance gives lower score
        val scoreFar = Scoring.scoreFromDistanceKm(5000.0)
        assertTrue(scoreFar < 500)
        assertTrue(scoreFar >= 0)
    }

    @Test
    fun testRatingEmoji() {
        assertEquals("🟩", Scoring.ratingEmoji(950))
        assertEquals("🟨", Scoring.ratingEmoji(750))
        assertEquals("🟧", Scoring.ratingEmoji(500))
        assertEquals("⬜", Scoring.ratingEmoji(100))
    }

    @Test
    fun testFormatDistance() {
        val kmStr = Scoring.formatDistance(5.4, useMiles = false)
        assertTrue(kmStr.contains("km"))

        val miStr = Scoring.formatDistance(5.4, useMiles = true)
        assertTrue(miStr.contains("mi"))
    }

    @Test
    fun testBearingAndCompass() {
        // Paris to North Pole should be North
        val bearing = GeoMath.initialBearingDeg(48.8566, 2.3522, 90.0, 0.0)
        val comp = GeoMath.compassDirection(bearing)
        assertEquals("N", comp)
    }

    @Test
    fun testSingleCardShareText() {
        val text = Scoring.buildSingleCardShareText("Paris", "France", 980, 12.4, useMiles = false)
        assertTrue(text.contains("Paris"))
        assertTrue(text.contains("France"))
        assertTrue(text.contains("980 / 1000 pts"))
    }

    @Test
    fun testChallengeSeedFormatting() {
        val seed1 = "PARIS5"
        val seed2 = "paris5"
        assertEquals(seed1.trim().uppercase().hashCode(), seed2.trim().uppercase().hashCode())
    }

    @Test
    fun testOnlineRoomPinCode() {
        val pin = (1000..9999).random().toString()
        assertEquals(4, pin.length)
        assertTrue(pin.toInt() in 1000..9999)
    }

    @Test
    fun testAudioEffectsToggle() {
        AudioEffects.isSoundEnabled = false
        assertFalse(AudioEffects.isSoundEnabled)
        AudioEffects.isSoundEnabled = true
        assertTrue(AudioEffects.isSoundEnabled)
    }
}
