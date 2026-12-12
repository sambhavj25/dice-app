package com.example.dice_app

import com.example.dice_app.data.LocalDiceRepository
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.DiceApplication
import com.example.dice_app.model.DiceSampleData
import com.example.dice_app.model.EventFeedback
import com.example.dice_app.model.IdeaBoxCategory
import com.example.dice_app.model.IdeaSubmission
import com.example.dice_app.model.IdeaSubmissionStatus
import com.example.dice_app.model.NotificationPreferences
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DiceRepositoryTest {

    @Test
    fun diceApplication_roundTripSerialization() {
        val input = DiceApplication(
            fullName = "Aarav Sharma",
            rollNumber = "2310990142",
            branchSemester = "CSE-AIML · Semester 4",
            track = "IoT & Edge AI",
            pitch = "Building an ESP32-S3 telemetry node",
            status = ApplicationStatus.ACCEPTED,
            whatsappInviteUrl = "https://chat.whatsapp.com/example"
        )
        val json = LocalDiceRepository.serializeDiceApplication(input)
        val decoded = LocalDiceRepository.deserializeDiceApplication(json)
        assertEquals(input, decoded)
    }

    @Test
    fun ideaSubmissions_roundTripSerialization() {
        val input = listOf(
            IdeaSubmission(
                id = "IDB-201",
                title = "New Oscilloscope Probes",
                description = "Add 4 new 10x probes to Lab 108",
                category = IdeaBoxCategory.LABS,
                status = IdeaSubmissionStatus.UNDER_REVIEW,
                submittedAt = "12 Dec 2026",
                reviewerNote = "Checking inventory"
            ),
            IdeaSubmission(
                id = "IDB-202",
                title = "TinyML Bootcamp",
                description = "Host a weekend Edge Impulse workshop",
                category = IdeaBoxCategory.EVENTS,
                status = IdeaSubmissionStatus.RECEIVED,
                submittedAt = "Just now",
                reviewerNote = null
            )
        )
        val json = LocalDiceRepository.serializeIdeaSubmissions(input)
        val decoded = LocalDiceRepository.deserializeIdeaSubmissions(json)
        assertEquals(2, decoded.size)
        assertEquals("Checking inventory", decoded[0].reviewerNote)
        assertNull(decoded[1].reviewerNote)
        assertEquals(IdeaSubmissionStatus.RECEIVED, decoded[1].status)
    }

    @Test
    fun eventFeedbacks_roundTripSerialization() {
        val input = mapOf(
            "evt-1" to EventFeedback(rating = 5, comment = "Great hands-on lab!"),
            "evt-5" to EventFeedback(rating = 4, comment = "")
        )
        val json = LocalDiceRepository.serializeEventFeedbacks(input)
        val decoded = LocalDiceRepository.deserializeEventFeedbacks(json)
        assertEquals(input, decoded)
    }

    @Test
    fun notificationPreferences_roundTripSerialization() {
        val input = NotificationPreferences(
            pushEnabled = true,
            newAnnouncements = false,
            newEvents = true,
            opportunityDeadlines = false,
            eventReminders = true,
            cancellationAndVenueAlerts = true
        )
        val json = LocalDiceRepository.serializeNotificationPreferences(input)
        val decoded = LocalDiceRepository.deserializeNotificationPreferences(json)
        assertEquals(input, decoded)
    }

    @Test
    fun sampleData_hasValidUniqueIdsAndBundledAchievementMedia() {
        val eventIds = DiceSampleData.events.map { it.id }
        assertEquals(eventIds.size, eventIds.toSet().size)

        val achievementIds = DiceSampleData.achievements.map { it.id }
        assertEquals(achievementIds.size, achievementIds.toSet().size)
        assertTrue(DiceSampleData.achievements.any { it.media.isNotEmpty() })

        val announcements = runBlocking { LocalDiceRepository.getAnnouncements() }
        assertFalse(announcements.isEmpty())
    }
}
