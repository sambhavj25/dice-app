package com.example.dice_app.data

import android.content.Context
import android.content.SharedPreferences
import com.example.dice_app.model.Announcement
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.DiceAchievement
import com.example.dice_app.model.DiceApplication
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.DiceNotification
import com.example.dice_app.model.DiceOpportunity
import com.example.dice_app.model.DiceProject
import com.example.dice_app.model.DiceSampleData
import com.example.dice_app.model.EventFeedback
import com.example.dice_app.model.IdeaBoxCategory
import com.example.dice_app.model.IdeaSubmission
import com.example.dice_app.model.IdeaSubmissionStatus
import com.example.dice_app.model.NotificationPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Single data-access contract for the DICE app.
 *
 * Currently backed by [LocalDiceRepository] (SharedPreferences + local fallback data).
 * To switch to a live Supabase backend, implement [DiceRepository] with Supabase
 * PostgREST/RPC calls and assign it to [DiceRepositoryProvider.current].
 */
interface DiceRepository {
    fun init(context: Context)

    // Role & allowlist check (replace with Supabase `dice_members` table lookup)
    fun isDiceMemberEmail(email: String): Boolean

    // Content feeds (replace with Supabase queries in production)
    fun getAnnouncements(isDiceMember: Boolean = false): List<Announcement>
    fun getEvents(isDiceMember: Boolean = false): List<DiceEvent>
    fun getProjects(): List<DiceProject>
    fun getOpportunities(): List<DiceOpportunity>
    fun getAchievements(): List<DiceAchievement>
    fun getNotifications(isDiceMember: Boolean = false): List<DiceNotification>

    // Persisted student actions & preferences
    fun loadRegisteredEventIds(): Set<String>
    fun saveRegisteredEventIds(ids: Set<String>)

    fun loadBookmarkedEventIds(): Set<String>
    fun saveBookmarkedEventIds(ids: Set<String>)

    fun loadReminderEventIds(): Set<String>
    fun saveReminderEventIds(ids: Set<String>)

    fun loadSavedOpportunityIds(): Set<String>
    fun saveSavedOpportunityIds(ids: Set<String>)

    fun loadAppliedProjectIds(): Set<String>
    fun saveAppliedProjectIds(ids: Set<String>)

    fun loadReadAnnouncementIds(): Set<String>
    fun saveReadAnnouncementIds(ids: Set<String>)

    fun loadReadNotificationIds(): Set<String>
    fun saveReadNotificationIds(ids: Set<String>)

    fun loadEventFeedbacks(): Map<String, EventFeedback>
    fun saveEventFeedbacks(feedbacks: Map<String, EventFeedback>)

    fun loadDiceApplication(): DiceApplication
    fun saveDiceApplication(application: DiceApplication)

    fun loadIdeaSubmissions(): List<IdeaSubmission>
    fun saveIdeaSubmissions(submissions: List<IdeaSubmission>)

    fun loadNotificationPreferences(): NotificationPreferences
    fun saveNotificationPreferences(preferences: NotificationPreferences)

    fun clearUserSessionData()
}

object DiceRepositoryProvider {
    var current: DiceRepository = LocalDiceRepository
}

object LocalDiceRepository : DiceRepository {
    private const val PREFS_NAME = "dice_app_state"
    private const val KEY_REGISTERED_EVENTS = "registered_event_ids"
    private const val KEY_BOOKMARKED_EVENTS = "bookmarked_event_ids"
    private const val KEY_REMINDER_EVENTS = "reminder_event_ids"
    private const val KEY_SAVED_OPPORTUNITIES = "saved_opportunity_ids"
    private const val KEY_APPLIED_PROJECTS = "applied_project_ids"
    private const val KEY_READ_ANNOUNCEMENTS = "read_announcement_ids"
    private const val KEY_READ_NOTIFICATIONS = "read_notification_ids"
    private const val KEY_EVENT_FEEDBACKS = "event_feedbacks_json"
    private const val KEY_DICE_APPLICATION = "dice_application_json"
    private const val KEY_IDEA_SUBMISSIONS = "idea_submissions_json"
    private const val KEY_NOTIFICATION_PREFS = "notification_prefs_json"

    private var prefs: SharedPreferences? = null

    override fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    private val demoMemberAllowlist = setOf(
        "sehjalsaxena@chitkara.edu.in",
        "sambhav@chitkara.edu.in",
        "deepak@chitkara.edu.in"
    )

    override fun isDiceMemberEmail(email: String): Boolean =
        email.trim().lowercase() in demoMemberAllowlist

    override fun getAnnouncements(isDiceMember: Boolean): List<Announcement> {
        val readIds = loadReadAnnouncementIds()
        return DiceSampleData.announcements
            .filter { isDiceMember || !it.isMembersOnly }
            .map { ann ->
                if (ann.id in readIds) ann.copy(isUnread = false) else ann
            }
    }

    override fun getEvents(isDiceMember: Boolean): List<DiceEvent> =
        DiceSampleData.events.filter { isDiceMember || !it.isMembersOnly }

    override fun getProjects(): List<DiceProject> = DiceSampleData.projects
    override fun getOpportunities(): List<DiceOpportunity> = DiceSampleData.opportunities
    override fun getAchievements(): List<DiceAchievement> = DiceSampleData.achievements

    override fun getNotifications(isDiceMember: Boolean): List<DiceNotification> {
        val readIds = loadReadNotificationIds()
        return DiceSampleData.notifications
            .filter { isDiceMember || !it.isMembersOnly }
            .map { notif ->
                if (notif.id in readIds) notif.copy(isUnread = false) else notif
            }
    }

    override fun loadRegisteredEventIds(): Set<String> = loadSet(KEY_REGISTERED_EVENTS)
    override fun saveRegisteredEventIds(ids: Set<String>) = saveSet(KEY_REGISTERED_EVENTS, ids)

    override fun loadBookmarkedEventIds(): Set<String> = loadSet(KEY_BOOKMARKED_EVENTS)
    override fun saveBookmarkedEventIds(ids: Set<String>) = saveSet(KEY_BOOKMARKED_EVENTS, ids)

    override fun loadReminderEventIds(): Set<String> = loadSet(KEY_REMINDER_EVENTS)
    override fun saveReminderEventIds(ids: Set<String>) = saveSet(KEY_REMINDER_EVENTS, ids)

    override fun loadSavedOpportunityIds(): Set<String> = loadSet(KEY_SAVED_OPPORTUNITIES)
    override fun saveSavedOpportunityIds(ids: Set<String>) = saveSet(KEY_SAVED_OPPORTUNITIES, ids)

    override fun loadAppliedProjectIds(): Set<String> = loadSet(KEY_APPLIED_PROJECTS)
    override fun saveAppliedProjectIds(ids: Set<String>) = saveSet(KEY_APPLIED_PROJECTS, ids)

    override fun loadReadAnnouncementIds(): Set<String> = loadSet(KEY_READ_ANNOUNCEMENTS)
    override fun saveReadAnnouncementIds(ids: Set<String>) = saveSet(KEY_READ_ANNOUNCEMENTS, ids)

    override fun loadReadNotificationIds(): Set<String> = loadSet(KEY_READ_NOTIFICATIONS)
    override fun saveReadNotificationIds(ids: Set<String>) = saveSet(KEY_READ_NOTIFICATIONS, ids)

    override fun loadEventFeedbacks(): Map<String, EventFeedback> {
        val raw = prefs?.getString(KEY_EVENT_FEEDBACKS, null) ?: return emptyMap()
        return deserializeEventFeedbacks(raw)
    }

    override fun saveEventFeedbacks(feedbacks: Map<String, EventFeedback>) {
        prefs?.edit()?.putString(KEY_EVENT_FEEDBACKS, serializeEventFeedbacks(feedbacks))?.apply()
    }

    override fun loadDiceApplication(): DiceApplication {
        val raw = prefs?.getString(KEY_DICE_APPLICATION, null) ?: return DiceApplication()
        return deserializeDiceApplication(raw)
    }

    override fun saveDiceApplication(application: DiceApplication) {
        prefs?.edit()?.putString(KEY_DICE_APPLICATION, serializeDiceApplication(application))?.apply()
    }

    override fun loadIdeaSubmissions(): List<IdeaSubmission> {
        val raw = prefs?.getString(KEY_IDEA_SUBMISSIONS, null) ?: return DiceSampleData.ideaSubmissions
        return deserializeIdeaSubmissions(raw)
    }

    override fun saveIdeaSubmissions(submissions: List<IdeaSubmission>) {
        prefs?.edit()?.putString(KEY_IDEA_SUBMISSIONS, serializeIdeaSubmissions(submissions))?.apply()
    }

    override fun loadNotificationPreferences(): NotificationPreferences {
        val raw = prefs?.getString(KEY_NOTIFICATION_PREFS, null) ?: return NotificationPreferences()
        return deserializeNotificationPreferences(raw)
    }

    override fun saveNotificationPreferences(preferences: NotificationPreferences) {
        prefs?.edit()?.putString(KEY_NOTIFICATION_PREFS, serializeNotificationPreferences(preferences))?.apply()
    }

    internal fun serializeEventFeedbacks(feedbacks: Map<String, EventFeedback>): String {
        val root = JSONObject()
        feedbacks.forEach { (eventId, fb) ->
            root.put(
                eventId,
                JSONObject()
                    .put("rating", fb.rating)
                    .put("comment", fb.comment)
            )
        }
        return root.toString()
    }

    internal fun deserializeEventFeedbacks(raw: String): Map<String, EventFeedback> {
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    val item = obj.optJSONObject(key) ?: return@forEach
                    put(
                        key,
                        EventFeedback(
                            rating = item.optInt("rating", 5),
                            comment = item.optString("comment", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    internal fun serializeDiceApplication(application: DiceApplication): String {
        return JSONObject()
            .put("fullName", application.fullName)
            .put("rollNumber", application.rollNumber)
            .put("branchSemester", application.branchSemester)
            .put("track", application.track)
            .put("pitch", application.pitch)
            .put("status", application.status.name)
            .put("whatsappInviteUrl", application.whatsappInviteUrl)
            .toString()
    }

    internal fun deserializeDiceApplication(raw: String): DiceApplication {
        return runCatching {
            val obj = JSONObject(raw)
            val statusName = obj.optString("status", ApplicationStatus.NOT_APPLIED.name)
            val status = ApplicationStatus.entries.firstOrNull { it.name == statusName }
                ?: ApplicationStatus.NOT_APPLIED
            DiceApplication(
                fullName = obj.optString("fullName", ""),
                rollNumber = obj.optString("rollNumber", ""),
                branchSemester = obj.optString("branchSemester", ""),
                track = obj.optString("track", "Robotics & Embedded"),
                pitch = obj.optString("pitch", ""),
                status = status,
                whatsappInviteUrl = obj.optString("whatsappInviteUrl", DiceApplication().whatsappInviteUrl)
            )
        }.getOrDefault(DiceApplication())
    }

    internal fun serializeIdeaSubmissions(submissions: List<IdeaSubmission>): String {
        val arr = JSONArray()
        submissions.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("title", item.title)
                    .put("description", item.description)
                    .put("category", item.category.name)
                    .put("status", item.status.name)
                    .put("submittedAt", item.submittedAt)
                    .put("reviewerNote", item.reviewerNote ?: "")
            )
        }
        return arr.toString()
    }

    internal fun deserializeIdeaSubmissions(raw: String): List<IdeaSubmission> {
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val cat = IdeaBoxCategory.entries.firstOrNull { it.name == obj.optString("category") }
                        ?: IdeaBoxCategory.IDEAS
                    val status = IdeaSubmissionStatus.entries.firstOrNull { it.name == obj.optString("status") }
                        ?: IdeaSubmissionStatus.RECEIVED
                    val note = obj.optString("reviewerNote", "").ifBlank { null }
                    add(
                        IdeaSubmission(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            description = obj.optString("description"),
                            category = cat,
                            status = status,
                            submittedAt = obj.optString("submittedAt"),
                            reviewerNote = note
                        )
                    )
                }
            }
        }.getOrDefault(DiceSampleData.ideaSubmissions)
    }

    internal fun serializeNotificationPreferences(preferences: NotificationPreferences): String {
        return JSONObject()
            .put("pushEnabled", preferences.pushEnabled)
            .put("newAnnouncements", preferences.newAnnouncements)
            .put("newEvents", preferences.newEvents)
            .put("opportunityDeadlines", preferences.opportunityDeadlines)
            .put("eventReminders", preferences.eventReminders)
            .put("cancellationAndVenueAlerts", preferences.cancellationAndVenueAlerts)
            .toString()
    }

    internal fun deserializeNotificationPreferences(raw: String): NotificationPreferences {
        return runCatching {
            val obj = JSONObject(raw)
            NotificationPreferences(
                pushEnabled = obj.optBoolean("pushEnabled", true),
                newAnnouncements = obj.optBoolean("newAnnouncements", true),
                newEvents = obj.optBoolean("newEvents", true),
                opportunityDeadlines = obj.optBoolean("opportunityDeadlines", true),
                eventReminders = obj.optBoolean("eventReminders", true),
                cancellationAndVenueAlerts = obj.optBoolean("cancellationAndVenueAlerts", true)
            )
        }.getOrDefault(NotificationPreferences())
    }

    override fun clearUserSessionData() {
        prefs?.edit()?.clear()?.apply()
    }

    private fun loadSet(key: String): Set<String> =
        prefs?.getStringSet(key, emptySet())?.toSet() ?: emptySet()

    private fun saveSet(key: String, values: Set<String>) {
        prefs?.edit()?.putStringSet(key, values.toSet())?.apply()
    }
}
