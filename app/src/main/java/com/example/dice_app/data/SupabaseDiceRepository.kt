package com.example.dice_app.data

import android.content.Context
import com.example.dice_app.auth.AuthRepository
import com.example.dice_app.model.AchievementCategory
import com.example.dice_app.model.Announcement
import com.example.dice_app.model.AnnouncementCategory
import com.example.dice_app.model.AnnouncementPriority
import com.example.dice_app.model.AppRemoteConfig
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.DiceAchievement
import com.example.dice_app.model.DiceApplication
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.DiceNotification
import com.example.dice_app.model.DiceOpportunity
import com.example.dice_app.model.DiceProject
import com.example.dice_app.model.DiceSampleData
import com.example.dice_app.model.EventCategory
import com.example.dice_app.model.EventFeedback
import com.example.dice_app.model.EventStatus
import com.example.dice_app.model.IdeaBoxCategory
import com.example.dice_app.model.IdeaSubmission
import com.example.dice_app.model.IdeaSubmissionStatus
import com.example.dice_app.model.NotificationPreferences
import com.example.dice_app.model.NotificationType
import com.example.dice_app.model.OpportunityCategory
import com.example.dice_app.model.PastEventRecap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Live Supabase PostgREST implementation of [DiceRepository].
 *
 * Falls back to [LocalDiceRepository] when `SUPABASE_URL` / `SUPABASE_ANON_KEY`
 * in [AuthRepository] are still placeholders, so local previews and unit tests
 * continue to work until credentials are configured.
 */
object SupabaseDiceRepository : DiceRepository {

    override fun init(context: Context) {
        LocalDiceRepository.init(context)
    }

    private fun isConfigured(): Boolean =
        !AuthRepository.SUPABASE_URL.contains("YOUR_PROJECT_REF") &&
            !AuthRepository.SUPABASE_ANON_KEY.contains("YOUR_SUPABASE_ANON_KEY")

    private fun authToken(): String =
        AuthRepository.currentAccessToken() ?: AuthRepository.SUPABASE_ANON_KEY

    private fun currentUserId(): String? = AuthRepository.currentUserId()

    override suspend fun isDiceMemberEmail(email: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext LocalDiceRepository.isDiceMemberEmail(email)
        if (AuthRepository.currentAccessToken().isNullOrBlank()) return@withContext false
        val normalized = email.trim().lowercase()
        val encoded = URLEncoder.encode(normalized, "UTF-8")
        val arr = getJsonArray("dice_members?email=eq.$encoded&select=email")
        arr.length() > 0
    }

    override suspend fun getAppConfig(): AppRemoteConfig = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext AppRemoteConfig()
        runCatching {
            val arr = getJsonArray("app_config?id=eq.default&select=*")
            if (arr.length() == 0) return@runCatching AppRemoteConfig()
            val obj = arr.getJSONObject(0)
            AppRemoteConfig(
                maintenanceMode = obj.optBoolean("maintenance_mode", false),
                maintenanceMessage = obj.optString("maintenance_message")
                    .ifBlank { "DICE App is currently undergoing scheduled lab maintenance. Please check back shortly." },
                bannerEnabled = obj.optBoolean("banner_enabled", false),
                bannerText = obj.optString("banner_text", ""),
                minAppVersionCode = obj.optInt("min_app_version_code", 1),
                labTimings = obj.optString("lab_timings").ifBlank { "Mon–Fri · 9:00 AM – 5:00 PM" },
                labLocation = obj.optString("lab_location").ifBlank { "DICE Innovation Lab, Chitkara University" },
                contactEmail = obj.optString("contact_email").ifBlank { "dice@chitkara.edu.in" },
                communityUrl = obj.optString("community_url").ifBlank { "https://sehjalsaxena.github.io/dice-website/" },
                enableIdeaBox = obj.optBoolean("enable_ideabox", true),
                enableApplyDice = obj.optBoolean("enable_apply_dice", true),
                enableOpenProjects = obj.optBoolean("enable_open_projects", true)
            )
        }.getOrDefault(AppRemoteConfig())
    }

    override suspend fun getAnnouncements(isDiceMember: Boolean): List<Announcement> = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext LocalDiceRepository.getAnnouncements(isDiceMember)
        val readIds = loadReadAnnouncementIds()
        val filter = if (isDiceMember) "" else "&is_members_only=eq.false"
        val arr = getJsonArray("announcements?select=*&order=is_pinned.desc,created_at.desc$filter")
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                val summary = obj.optString("summary")
                val body = obj.optString("body")
                add(
                    Announcement(
                        id = id,
                        title = obj.optString("title"),
                        timeAgo = obj.optString("published_at").ifBlank { "Recently" },
                        description = summary.ifBlank { body },
                        category = enumOrDefault(obj.optString("category"), AnnouncementCategory.GENERAL),
                        priority = enumOrDefault(obj.optString("priority"), AnnouncementPriority.NORMAL),
                        issuedBy = obj.optString("author").ifBlank { "DICE Office · CUIET" },
                        fullBody = if (body.isNotBlank()) listOf(body) else emptyList(),
                        isUnread = id !in readIds,
                        isPinned = obj.optBoolean("is_pinned", false),
                        isArchived = obj.optBoolean("is_archived", false),
                        isMembersOnly = obj.optBoolean("is_members_only", false)
                    )
                )
            }
        }
    }

    override suspend fun getEvents(isDiceMember: Boolean): List<DiceEvent> = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext LocalDiceRepository.getEvents(isDiceMember)
        val filter = if (isDiceMember) "" else "&is_members_only=eq.false"
        val arr = getJsonArray("events?select=*&order=is_featured.desc,created_at.desc$filter")
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                val category = enumOrDefault(obj.optString("category"), EventCategory.WORKSHOP)
                val status = enumOrDefault(obj.optString("status"), EventStatus.UPCOMING)
                val dateLabel = obj.optString("date_label")
                val timeLabel = obj.optString("time_label")
                val shortDateTime = listOf(dateLabel, timeLabel).filter { it.isNotBlank() }.joinToString(" · ")
                val description = obj.optString("description")
                val highlights = jsonArrayToStringList(obj.optJSONArray("highlights"))
                val outcomes = jsonArrayToStringList(obj.optJSONArray("outcomes"))
                val sampleMatch = DiceSampleData.events.find { it.id == id }
                val pastRecap = if (status == EventStatus.PAST || highlights.isNotEmpty() || outcomes.isNotEmpty()) {
                    PastEventRecap(
                        attendanceCount = sampleMatch?.pastRecap?.attendanceCount ?: 0,
                        recapSummary = description,
                        highlights = highlights.ifEmpty { sampleMatch?.pastRecap?.highlights.orEmpty() },
                        outcomes = outcomes.ifEmpty { sampleMatch?.pastRecap?.outcomes.orEmpty() },
                        gallery = sampleMatch?.pastRecap?.gallery.orEmpty()
                    )
                } else {
                    null
                }
                add(
                    DiceEvent(
                        id = id,
                        tag = sampleMatch?.tag ?: if (status == EventStatus.PAST && timeLabel.isNotBlank()) timeLabel else category.label,
                        category = category,
                        shortDateTime = if (status == EventStatus.PAST) dateLabel.ifBlank { "Past" } else shortDateTime.ifBlank { "TBA" },
                        fullDateTime = if (status == EventStatus.PAST) dateLabel.ifBlank { "Past" } else shortDateTime.ifBlank { "TBA" },
                        title = obj.optString("title"),
                        venue = obj.optString("venue"),
                        campus = "Rajpura (Punjab)",
                        organizer = obj.optString("organizer").ifBlank { "DICE" },
                        registrationUrl = obj.optString("registration_url"),
                        registrationDeadline = obj.optString("registration_deadline").ifBlank { "Open until seats fill" },
                        status = status,
                        isFeatured = obj.optBoolean("is_featured", false),
                        isMembersOnly = obj.optBoolean("is_members_only", false),
                        aboutParagraphs = if (description.isNotBlank()) listOf(description) else emptyList(),
                        pastRecap = pastRecap
                    )
                )
            }
        }
    }

    override suspend fun getProjects(): List<DiceProject> = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext LocalDiceRepository.getProjects()
        val arr = getJsonArray("projects?select=*&order=id.asc")
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                val domain = obj.optString("domain").ifBlank { "DICE Lab" }
                add(
                    DiceProject(
                        id = id,
                        code = if (domain.startsWith("Track", ignoreCase = true)) domain.uppercase() else id.take(8).uppercase(),
                        tag = domain,
                        title = obj.optString("title"),
                        description = obj.optString("description"),
                        isOpenForApplications = obj.optBoolean("is_open_for_applications", true),
                        rolesNeeded = jsonArrayToStringList(obj.optJSONArray("tech_stack")),
                        mentor = obj.optString("lead_name").ifBlank { "DICE Lab" },
                        applyUrl = obj.optString("apply_url").ifBlank { "https://forms.gle/7LFZi1KhxaTjqkPX8" }
                    )
                )
            }
        }
    }

    override suspend fun getOpportunities(): List<DiceOpportunity> = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext LocalDiceRepository.getOpportunities()
        val arr = getJsonArray("opportunities?select=*&order=expires_at_millis.asc")
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val category = enumOrDefault(obj.optString("category"), OpportunityCategory.HACKATHONS)
                add(
                    DiceOpportunity(
                        id = obj.getString("id"),
                        badge = category.label,
                        category = category,
                        title = obj.optString("title"),
                        organization = obj.optString("organization"),
                        subtitle = obj.optString("domain"),
                        description = obj.optString("description"),
                        eligibility = obj.optString("eligibility"),
                        domain = obj.optString("domain"),
                        deadline = obj.optString("deadline_label"),
                        expiresAtMillis = obj.optLong("expires_at_millis", 0L),
                        applyUrl = obj.optString("apply_url")
                    )
                )
            }
        }
    }

    override suspend fun getAchievements(): List<DiceAchievement> = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext LocalDiceRepository.getAchievements()
        val arr = getJsonArray("achievements?select=*&order=is_featured.desc,created_at.desc")
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                val category = enumOrDefault(obj.optString("category"), AchievementCategory.HACKATHONS)
                val desc = obj.optString("description")
                val sampleMatch = DiceSampleData.achievements.find { it.id == id }
                add(
                    DiceAchievement(
                        id = id,
                        title = obj.optString("title"),
                        category = category,
                        badge = sampleMatch?.badge ?: category.label,
                        dateLabel = obj.optString("date_label"),
                        teamOrWinner = obj.optString("team_or_winner"),
                        highlightMetric = sampleMatch?.highlightMetric ?: obj.optString("date_label"),
                        shortSummary = desc,
                        fullDescription = if (desc.isNotBlank()) listOf(desc) else emptyList(),
                        isFeatured = obj.optBoolean("is_featured", false),
                        media = sampleMatch?.media.orEmpty()
                    )
                )
            }
        }
    }

    override suspend fun getNotifications(isDiceMember: Boolean): List<DiceNotification> = withContext(Dispatchers.IO) {
        if (!isConfigured()) return@withContext LocalDiceRepository.getNotifications(isDiceMember)
        val readIds = loadReadNotificationIds()
        val filter = if (isDiceMember) "" else "&is_members_only=eq.false"
        val arr = getJsonArray("notifications?select=*&order=created_at.desc$filter")
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                add(
                    DiceNotification(
                        id = id,
                        type = enumOrDefault(obj.optString("type"), NotificationType.ANNOUNCEMENT),
                        title = obj.optString("title"),
                        message = obj.optString("body"),
                        timeAgo = obj.optString("timestamp_label").ifBlank { "Just now" },
                        isUnread = id !in readIds,
                        targetId = obj.optString("target_id").ifBlank { null },
                        isMembersOnly = obj.optBoolean("is_members_only", false)
                    )
                )
            }
        }
    }

    override suspend fun loadRegisteredEventIds(): Set<String> =
        loadUserIdSet("event_registrations", "event_id") { LocalDiceRepository.loadRegisteredEventIds() }

    override suspend fun saveRegisteredEventIds(ids: Set<String>) =
        saveUserIdSet("event_registrations", "event_id", ids) { LocalDiceRepository.saveRegisteredEventIds(ids) }

    override suspend fun loadBookmarkedEventIds(): Set<String> =
        loadUserIdSet("event_bookmarks", "event_id") { LocalDiceRepository.loadBookmarkedEventIds() }

    override suspend fun saveBookmarkedEventIds(ids: Set<String>) =
        saveUserIdSet("event_bookmarks", "event_id", ids) { LocalDiceRepository.saveBookmarkedEventIds(ids) }

    override suspend fun loadReminderEventIds(): Set<String> =
        loadUserIdSet("event_reminders", "event_id") { LocalDiceRepository.loadReminderEventIds() }

    override suspend fun saveReminderEventIds(ids: Set<String>) =
        saveUserIdSet("event_reminders", "event_id", ids) { LocalDiceRepository.saveReminderEventIds(ids) }

    override suspend fun loadSavedOpportunityIds(): Set<String> =
        loadUserIdSet("saved_opportunities", "opportunity_id") { LocalDiceRepository.loadSavedOpportunityIds() }

    override suspend fun saveSavedOpportunityIds(ids: Set<String>) =
        saveUserIdSet("saved_opportunities", "opportunity_id", ids) { LocalDiceRepository.saveSavedOpportunityIds(ids) }

    override suspend fun loadAppliedProjectIds(): Set<String> =
        loadUserIdSet("project_applications", "project_id") { LocalDiceRepository.loadAppliedProjectIds() }

    override suspend fun saveAppliedProjectIds(ids: Set<String>) =
        saveUserIdSet("project_applications", "project_id", ids) { LocalDiceRepository.saveAppliedProjectIds(ids) }

    override suspend fun loadReadAnnouncementIds(): Set<String> =
        loadUserIdSet("read_announcements", "announcement_id") { LocalDiceRepository.loadReadAnnouncementIds() }

    override suspend fun saveReadAnnouncementIds(ids: Set<String>) =
        saveUserIdSet("read_announcements", "announcement_id", ids) { LocalDiceRepository.saveReadAnnouncementIds(ids) }

    override suspend fun loadReadNotificationIds(): Set<String> =
        loadUserIdSet("read_notifications", "notification_id") { LocalDiceRepository.loadReadNotificationIds() }

    override suspend fun saveReadNotificationIds(ids: Set<String>) =
        saveUserIdSet("read_notifications", "notification_id", ids) { LocalDiceRepository.saveReadNotificationIds(ids) }

    override suspend fun loadEventFeedbacks(): Map<String, EventFeedback> = withContext(Dispatchers.IO) {
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) {
            return@withContext LocalDiceRepository.loadEventFeedbacks()
        }
        val arr = getJsonArray("event_feedbacks?user_id=eq.$uid&select=*")
        buildMap {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val eventId = obj.getString("event_id")
                put(
                    eventId,
                    EventFeedback(
                        rating = obj.optInt("rating", 5),
                        comment = obj.optString("comment")
                    )
                )
            }
        }
    }

    override suspend fun saveEventFeedbacks(feedbacks: Map<String, EventFeedback>) = withContext(Dispatchers.IO) {
        LocalDiceRepository.saveEventFeedbacks(feedbacks)
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) return@withContext
        val rows = JSONArray()
        feedbacks.forEach { (eventId, fb) ->
            rows.put(
                JSONObject()
                    .put("user_id", uid)
                    .put("event_id", eventId)
                    .put("rating", fb.rating)
                    .put("comment", fb.comment)
            )
        }
        if (rows.length() > 0) {
            upsertJson("event_feedbacks?on_conflict=user_id,event_id", rows)
        }
    }

    override suspend fun loadDiceApplication(): DiceApplication = withContext(Dispatchers.IO) {
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) {
            return@withContext LocalDiceRepository.loadDiceApplication()
        }
        val arr = getJsonArray("dice_applications?user_id=eq.$uid&select=*")
        if (arr.length() == 0) return@withContext DiceApplication()
        val obj = arr.getJSONObject(0)
        DiceApplication(
            fullName = obj.optString("full_name"),
            rollNumber = obj.optString("roll_number"),
            branchSemester = obj.optString("branch_semester"),
            track = obj.optString("track"),
            pitch = obj.optString("pitch"),
            status = enumOrDefault(obj.optString("status"), ApplicationStatus.NOT_APPLIED),
            whatsappInviteUrl = obj.optString("whatsapp_invite_url")
        )
    }

    override suspend fun saveDiceApplication(application: DiceApplication) = withContext(Dispatchers.IO) {
        LocalDiceRepository.saveDiceApplication(application)
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) return@withContext
        val payload = JSONObject()
            .put("user_id", uid)
            .put("full_name", application.fullName)
            .put("roll_number", application.rollNumber)
            .put("branch_semester", application.branchSemester)
            .put("track", application.track)
            .put("pitch", application.pitch)
            .put("status", application.status.name)
            .put("whatsapp_invite_url", application.whatsappInviteUrl)
        upsertJson("dice_applications?on_conflict=user_id", JSONArray().put(payload))
    }

    override suspend fun loadIdeaSubmissions(): List<IdeaSubmission> = withContext(Dispatchers.IO) {
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) {
            return@withContext LocalDiceRepository.loadIdeaSubmissions()
        }
        val arr = getJsonArray("idea_submissions?user_id=eq.$uid&select=*&order=submitted_at.desc")
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    IdeaSubmission(
                        id = obj.getString("id"),
                        title = obj.optString("title"),
                        description = obj.optString("description"),
                        category = enumOrDefault(obj.optString("category"), IdeaBoxCategory.IDEAS),
                        status = enumOrDefault(obj.optString("status"), IdeaSubmissionStatus.UNDER_REVIEW),
                        submittedAt = obj.optString("submitted_at"),
                        reviewerNote = obj.optString("reviewer_note").ifBlank { null }
                    )
                )
            }
        }
    }

    override suspend fun saveIdeaSubmissions(submissions: List<IdeaSubmission>) = withContext(Dispatchers.IO) {
        LocalDiceRepository.saveIdeaSubmissions(submissions)
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) return@withContext
        val rows = JSONArray()
        submissions.forEach { item ->
            rows.put(
                JSONObject()
                    .put("id", item.id)
                    .put("user_id", uid)
                    .put("title", item.title)
                    .put("description", item.description)
                    .put("category", item.category.name)
                    .put("status", item.status.name)
                    .put("reviewer_note", item.reviewerNote.orEmpty())
            )
        }
        if (rows.length() > 0) {
            upsertJson("idea_submissions?on_conflict=id", rows)
        }
    }

    override suspend fun loadNotificationPreferences(): NotificationPreferences = withContext(Dispatchers.IO) {
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) {
            return@withContext LocalDiceRepository.loadNotificationPreferences()
        }
        val arr = getJsonArray("notification_preferences?user_id=eq.$uid&select=*")
        if (arr.length() == 0) return@withContext NotificationPreferences()
        val obj = arr.getJSONObject(0)
        NotificationPreferences(
            pushEnabled = obj.optBoolean("push_enabled", true),
            newAnnouncements = obj.optBoolean("new_announcements", true),
            newEvents = obj.optBoolean("new_events", true),
            opportunityDeadlines = obj.optBoolean("opportunity_deadlines", true),
            eventReminders = obj.optBoolean("event_reminders", true),
            cancellationAndVenueAlerts = obj.optBoolean("cancellation_and_venue_alerts", true)
        )
    }

    override suspend fun saveNotificationPreferences(preferences: NotificationPreferences) = withContext(Dispatchers.IO) {
        LocalDiceRepository.saveNotificationPreferences(preferences)
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) return@withContext
        val payload = JSONObject()
            .put("user_id", uid)
            .put("push_enabled", preferences.pushEnabled)
            .put("new_announcements", preferences.newAnnouncements)
            .put("new_events", preferences.newEvents)
            .put("opportunity_deadlines", preferences.opportunityDeadlines)
            .put("event_reminders", preferences.eventReminders)
            .put("cancellation_and_venue_alerts", preferences.cancellationAndVenueAlerts)
        upsertJson("notification_preferences?on_conflict=user_id", JSONArray().put(payload))
    }

    override suspend fun clearUserSessionData() {
        LocalDiceRepository.clearUserSessionData()
    }

    private suspend fun loadUserIdSet(
        table: String,
        column: String,
        fallback: suspend () -> Set<String>
    ): Set<String> = withContext(Dispatchers.IO) {
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) return@withContext fallback()
        val arr = getJsonArray("$table?user_id=eq.$uid&select=$column")
        buildSet {
            for (i in 0 until arr.length()) {
                add(arr.getJSONObject(i).getString(column))
            }
        }
    }

    private suspend fun saveUserIdSet(
        table: String,
        column: String,
        ids: Set<String>,
        fallback: suspend () -> Unit
    ) = withContext(Dispatchers.IO) {
        fallback()
        val uid = currentUserId()
        if (!isConfigured() || uid.isNullOrBlank()) return@withContext
        deleteRows("$table?user_id=eq.$uid")
        if (ids.isEmpty()) return@withContext
        val rows = JSONArray()
        ids.forEach { id ->
            rows.put(JSONObject().put("user_id", uid).put(column, id))
        }
        upsertJson("$table?on_conflict=user_id,$column", rows)
    }

    private fun getJsonArray(pathAndQuery: String): JSONArray {
        val url = "${AuthRepository.SUPABASE_URL}/rest/v1/$pathAndQuery"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("apikey", AuthRepository.SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer ${authToken()}")
            setRequestProperty("Accept", "application/json")
        }
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
        val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        if (code !in 200..299) {
            throw IllegalStateException("Supabase GET $pathAndQuery failed (HTTP $code): $text")
        }
        return if (text.isBlank()) JSONArray() else JSONArray(text)
    }

    private fun upsertJson(pathAndQuery: String, body: JSONArray) {
        val url = "${AuthRepository.SUPABASE_URL}/rest/v1/$pathAndQuery"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("apikey", AuthRepository.SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer ${authToken()}")
            setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
        }
        conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        if (code !in 200..299) {
            val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            throw IllegalStateException("Supabase POST $pathAndQuery failed (HTTP $code): $err")
        }
    }

    private fun deleteRows(pathAndQuery: String) {
        val url = "${AuthRepository.SUPABASE_URL}/rest/v1/$pathAndQuery"
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "DELETE"
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("apikey", AuthRepository.SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer ${authToken()}")
        }
        val code = conn.responseCode
        if (code !in 200..299) {
            val err = conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            throw IllegalStateException("Supabase DELETE $pathAndQuery failed (HTTP $code): $err")
        }
    }

    private fun jsonArrayToStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                add(arr.optString(i))
            }
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, default: T): T {
        return enumValues<T>().firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: default
    }
}
