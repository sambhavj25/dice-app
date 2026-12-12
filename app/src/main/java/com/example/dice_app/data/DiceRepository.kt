package com.example.dice_app.data

import android.content.Context
import android.content.SharedPreferences
import com.example.dice_app.model.Announcement
import com.example.dice_app.model.AppRemoteConfig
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
    suspend fun isDiceMemberEmail(email: String): Boolean

    // Content feeds (replace with Supabase queries in production)
    suspend fun getAppConfig(): AppRemoteConfig = AppRemoteConfig()
    suspend fun getAnnouncements(isDiceMember: Boolean = false): List<Announcement>
    suspend fun getEvents(isDiceMember: Boolean = false): List<DiceEvent>
    suspend fun getProjects(): List<DiceProject>
    suspend fun getOpportunities(): List<DiceOpportunity>
    suspend fun getAchievements(): List<DiceAchievement>
    suspend fun getNotifications(isDiceMember: Boolean = false): List<DiceNotification>

    // Persisted student actions & preferences
    suspend fun loadRegisteredEventIds(): Set<String>
    suspend fun saveRegisteredEventIds(ids: Set<String>)

    suspend fun loadBookmarkedEventIds(): Set<String>
    suspend fun saveBookmarkedEventIds(ids: Set<String>)

    suspend fun loadReminderEventIds(): Set<String>
    suspend fun saveReminderEventIds(ids: Set<String>)

    suspend fun loadSavedOpportunityIds(): Set<String>
    suspend fun saveSavedOpportunityIds(ids: Set<String>)

    suspend fun loadAppliedProjectIds(): Set<String>
    suspend fun saveAppliedProjectIds(ids: Set<String>)

    suspend fun loadReadAnnouncementIds(): Set<String>
    suspend fun saveReadAnnouncementIds(ids: Set<String>)

    suspend fun loadReadNotificationIds(): Set<String>
    suspend fun saveReadNotificationIds(ids: Set<String>)

    suspend fun loadEventFeedbacks(): Map<String, EventFeedback>
    suspend fun saveEventFeedbacks(feedbacks: Map<String, EventFeedback>)

    suspend fun loadDiceApplication(): DiceApplication
    suspend fun saveDiceApplication(application: DiceApplication)

    suspend fun loadIdeaSubmissions(): List<IdeaSubmission>
    suspend fun saveIdeaSubmissions(submissions: List<IdeaSubmission>)

    suspend fun loadNotificationPreferences(): NotificationPreferences
    suspend fun saveNotificationPreferences(preferences: NotificationPreferences)

    suspend fun clearUserSessionData()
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
        "sehjal0090.becse26@chitkara.edu.in",
        "sambhav0093.becse26@chitkara.edu.in",
        "deepak0544.becse26@chitkara.edu.in"
    )

    override suspend fun isDiceMemberEmail(email: String): Boolean = withContext(Dispatchers.IO) {
        email.trim().lowercase() in demoMemberAllowlist
    }

    override suspend fun getAnnouncements(isDiceMember: Boolean): List<Announcement> = withContext(Dispatchers.IO) {
        val readIds = loadReadAnnouncementIds()
        DiceSampleData.announcements
            .filter { isDiceMember || !it.isMembersOnly }
            .map { ann ->
                if (ann.id in readIds) ann.copy(isUnread = false) else ann
            }
    }

    override suspend fun getEvents(isDiceMember: Boolean): List<DiceEvent> = withContext(Dispatchers.IO) {
        DiceSampleData.events.filter { isDiceMember || !it.isMembersOnly }
    }

    override suspend fun getProjects(): List<DiceProject> = withContext(Dispatchers.IO) {
        DiceSampleData.projects
    }

    override suspend fun getOpportunities(): List<DiceOpportunity> = withContext(Dispatchers.IO) {
        DiceSampleData.opportunities
    }

    override suspend fun getAchievements(): List<DiceAchievement> = withContext(Dispatchers.IO) {
        DiceSampleData.achievements
    }

    override suspend fun getNotifications(isDiceMember: Boolean): List<DiceNotification> = withContext(Dispatchers.IO) {
        val readIds = loadReadNotificationIds()
        DiceSampleData.notifications
            .filter { isDiceMember || !it.isMembersOnly }
            .map { notif ->
                if (notif.id in readIds) notif.copy(isUnread = false) else notif
            }
    }

    override suspend fun loadRegisteredEventIds(): Set<String> = withContext(Dispatchers.IO) { loadSet(KEY_REGISTERED_EVENTS) }
    override suspend fun saveRegisteredEventIds(ids: Set<String>) = withContext(Dispatchers.IO) { saveSet(KEY_REGISTERED_EVENTS, ids) }

    override suspend fun loadBookmarkedEventIds(): Set<String> = withContext(Dispatchers.IO) { loadSet(KEY_BOOKMARKED_EVENTS) }
    override suspend fun saveBookmarkedEventIds(ids: Set<String>) = withContext(Dispatchers.IO) { saveSet(KEY_BOOKMARKED_EVENTS, ids) }

    override suspend fun loadReminderEventIds(): Set<String> = withContext(Dispatchers.IO) { loadSet(KEY_REMINDER_EVENTS) }
    override suspend fun saveReminderEventIds(ids: Set<String>) = withContext(Dispatchers.IO) { saveSet(KEY_REMINDER_EVENTS, ids) }

    override suspend fun loadSavedOpportunityIds(): Set<String> = withContext(Dispatchers.IO) { loadSet(KEY_SAVED_OPPORTUNITIES) }
    override suspend fun saveSavedOpportunityIds(ids: Set<String>) = withContext(Dispatchers.IO) { saveSet(KEY_SAVED_OPPORTUNITIES, ids) }

    override suspend fun loadAppliedProjectIds(): Set<String> = withContext(Dispatchers.IO) { loadSet(KEY_APPLIED_PROJECTS) }
    override suspend fun saveAppliedProjectIds(ids: Set<String>) = withContext(Dispatchers.IO) { saveSet(KEY_APPLIED_PROJECTS, ids) }

    override suspend fun loadReadAnnouncementIds(): Set<String> = withContext(Dispatchers.IO) { loadSet(KEY_READ_ANNOUNCEMENTS) }
    override suspend fun saveReadAnnouncementIds(ids: Set<String>) = withContext(Dispatchers.IO) { saveSet(KEY_READ_ANNOUNCEMENTS, ids) }

    override suspend fun loadReadNotificationIds(): Set<String> = withContext(Dispatchers.IO) { loadSet(KEY_READ_NOTIFICATIONS) }
    override suspend fun saveReadNotificationIds(ids: Set<String>) = withContext(Dispatchers.IO) { saveSet(KEY_READ_NOTIFICATIONS, ids) }

    override suspend fun loadEventFeedbacks(): Map<String, EventFeedback> = withContext(Dispatchers.IO) {
        val raw = prefs?.getString(KEY_EVENT_FEEDBACKS, null) ?: return@withContext emptyMap()
        deserializeEventFeedbacks(raw)
    }

    override suspend fun saveEventFeedbacks(feedbacks: Map<String, EventFeedback>) = withContext(Dispatchers.IO) {
        prefs?.edit()?.putString(KEY_EVENT_FEEDBACKS, serializeEventFeedbacks(feedbacks))?.apply()
        Unit
    }

    override suspend fun loadDiceApplication(): DiceApplication = withContext(Dispatchers.IO) {
        val raw = prefs?.getString(KEY_DICE_APPLICATION, null) ?: return@withContext DiceApplication()
        deserializeDiceApplication(raw)
    }

    override suspend fun saveDiceApplication(application: DiceApplication) = withContext(Dispatchers.IO) {
        prefs?.edit()?.putString(KEY_DICE_APPLICATION, serializeDiceApplication(application))?.apply()
        Unit
    }

    override suspend fun loadIdeaSubmissions(): List<IdeaSubmission> = withContext(Dispatchers.IO) {
        val raw = prefs?.getString(KEY_IDEA_SUBMISSIONS, null) ?: return@withContext DiceSampleData.ideaSubmissions
        deserializeIdeaSubmissions(raw)
    }

    override suspend fun saveIdeaSubmissions(submissions: List<IdeaSubmission>) = withContext(Dispatchers.IO) {
        prefs?.edit()?.putString(KEY_IDEA_SUBMISSIONS, serializeIdeaSubmissions(submissions))?.apply()
        Unit
    }

    override suspend fun loadNotificationPreferences(): NotificationPreferences = withContext(Dispatchers.IO) {
        val raw = prefs?.getString(KEY_NOTIFICATION_PREFS, null) ?: return@withContext NotificationPreferences()
        deserializeNotificationPreferences(raw)
    }

    override suspend fun saveNotificationPreferences(preferences: NotificationPreferences) = withContext(Dispatchers.IO) {
        prefs?.edit()?.putString(KEY_NOTIFICATION_PREFS, serializeNotificationPreferences(preferences))?.apply()
        Unit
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

    override suspend fun clearUserSessionData() = withContext(Dispatchers.IO) {
        prefs?.edit()?.clear()?.apply()
        Unit
    }

    private fun loadSet(key: String): Set<String> =
        prefs?.getStringSet(key, emptySet())?.toSet() ?: emptySet()

    private fun saveSet(key: String, values: Set<String>) {
        prefs?.edit()?.putStringSet(key, values.toSet())?.apply()
    }
}
