package com.example.dice_app.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dice_app.auth.AppPreferences
import com.example.dice_app.auth.AuthRepository
import com.example.dice_app.data.DiceRepository
import com.example.dice_app.data.DiceRepositoryProvider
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
import com.example.dice_app.model.StudentProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class DiceUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val appPreferences: AppPreferences = AppPreferences(),
    val activeEmail: String? = null,
    val isOnboarded: Boolean = false,
    val studentProfile: StudentProfile = DiceSampleData.profile,
    val effectiveIsDiceMember: Boolean = false,
    val appConfig: AppRemoteConfig = AppRemoteConfig(),
    val announcements: List<Announcement> = emptyList(),
    val events: List<DiceEvent> = emptyList(),
    val projects: List<DiceProject> = emptyList(),
    val opportunities: List<DiceOpportunity> = emptyList(),
    val achievements: List<DiceAchievement> = emptyList(),
    val notifications: List<DiceNotification> = emptyList(),
    val registeredEventIds: Set<String> = emptySet(),
    val bookmarkedEventIds: Set<String> = emptySet(),
    val reminderEventIds: Set<String> = emptySet(),
    val savedOpportunityIds: Set<String> = emptySet(),
    val appliedProjectIds: Set<String> = emptySet(),
    val eventFeedbacks: Map<String, EventFeedback> = emptyMap(),
    val diceApplication: DiceApplication = DiceApplication(),
    val ideaSubmissions: List<IdeaSubmission> = emptyList(),
    val notificationPreferences: NotificationPreferences = NotificationPreferences()
) {
    val effectiveProfile: StudentProfile
        get() = studentProfile.copy(isDiceMember = effectiveIsDiceMember)

    val publicAnnouncements: List<Announcement>
        get() = announcements.filterNot { it.isMembersOnly }

    val memberAnnouncements: List<Announcement>
        get() = announcements.filter { it.isMembersOnly && !it.isArchived }

    val publicEvents: List<DiceEvent>
        get() = events.filterNot { it.isMembersOnly }

    val memberEvents: List<DiceEvent>
        get() = events.filter { it.isMembersOnly }

    val registeredEvents: List<DiceEvent>
        get() = events.filter { it.id in registeredEventIds }

    val savedEvents: List<DiceEvent>
        get() = events.filter { it.id in bookmarkedEventIds }

    val savedOpportunities: List<DiceOpportunity>
        get() = opportunities.filter { it.id in savedOpportunityIds }
}

class DiceViewModel(
    private val repo: DiceRepository = DiceRepositoryProvider.current
) : ViewModel() {

    private val initialPrefs = AuthRepository.loadAppPreferences()
    private val initialEmail = AuthRepository.currentUserEmail()
    private val initialOnboarded = AuthRepository.isOnboardingCompleted()
    private val initialProfile = AuthRepository.loadStudentProfile()

    private val _uiState = MutableStateFlow(
        DiceUiState(
            isLoading = true,
            appPreferences = initialPrefs,
            activeEmail = initialEmail,
            isOnboarded = initialOnboarded,
            studentProfile = initialProfile
        )
    )
    val uiState: StateFlow<DiceUiState> = _uiState.asStateFlow()

    init {
        loadAllData(isRefresh = false)
    }

    fun loadAllData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            val current = _uiState.value
            val showSkeleton = !isRefresh && current.announcements.isEmpty()
            _uiState.update {
                it.copy(
                    isLoading = showSkeleton,
                    isRefreshing = isRefresh,
                    errorMessage = null
                )
            }
            try {
                if (_uiState.value.activeEmail != null) {
                    val sessionValid = withContext(Dispatchers.IO) { AuthRepository.isSessionStillValid() }
                    if (!sessionValid) {
                        val msg = AuthRepository.consumeSuspensionMessage()
                        signOut()
                        _uiState.update { it.copy(isLoading = false, isRefreshing = false, errorMessage = msg) }
                        return@launch
                    } else {
                        _uiState.update { it.copy(studentProfile = AuthRepository.loadStudentProfile()) }
                    }
                }
                val snapshot = coroutineScope {
                    val profile = _uiState.value.studentProfile
                    val configDeferred = async { repo.getAppConfig() }
                    val memberCheckDeferred = async { repo.isDiceMemberEmail(profile.email) }
                    val isMember = memberCheckDeferred.await()

                    val announcementsDeferred = async { repo.getAnnouncements(isMember) }
                    val eventsDeferred = async { repo.getEvents(isMember) }
                    val projectsDeferred = async { repo.getProjects() }
                    val opportunitiesDeferred = async { repo.getOpportunities() }
                    val achievementsDeferred = async { repo.getAchievements() }
                    val notificationsDeferred = async { repo.getNotifications(isMember) }
                    val registeredDeferred = async { repo.loadRegisteredEventIds() }
                    val bookmarkedDeferred = async { repo.loadBookmarkedEventIds() }
                    val reminderDeferred = async { repo.loadReminderEventIds() }
                    val savedOppDeferred = async { repo.loadSavedOpportunityIds() }
                    val appliedProjDeferred = async { repo.loadAppliedProjectIds() }
                    val feedbacksDeferred = async { repo.loadEventFeedbacks() }
                    val diceAppDeferred = async { repo.loadDiceApplication() }
                    val ideasDeferred = async { repo.loadIdeaSubmissions() }
                    val notifPrefsDeferred = async { repo.loadNotificationPreferences() }

                    _uiState.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = null,
                        effectiveIsDiceMember = isMember,
                        appConfig = configDeferred.await(),
                        announcements = announcementsDeferred.await(),
                        events = eventsDeferred.await(),
                        projects = projectsDeferred.await(),
                        opportunities = opportunitiesDeferred.await(),
                        achievements = achievementsDeferred.await(),
                        notifications = notificationsDeferred.await(),
                        registeredEventIds = registeredDeferred.await(),
                        bookmarkedEventIds = bookmarkedDeferred.await(),
                        reminderEventIds = reminderDeferred.await(),
                        savedOpportunityIds = savedOppDeferred.await(),
                        appliedProjectIds = appliedProjDeferred.await(),
                        eventFeedbacks = feedbacksDeferred.await(),
                        diceApplication = diceAppDeferred.await(),
                        ideaSubmissions = ideasDeferred.await(),
                        notificationPreferences = notifPrefsDeferred.await()
                    )
                }
                _uiState.value = snapshot
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorMessage = t.message?.takeIf { msg -> msg.isNotBlank() }
                            ?: "Unable to sync DICE feeds. Please check your connection and retry."
                    )
                }
            }
        }
    }

    fun refresh() = loadAllData(isRefresh = true)

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onLoginSuccess(email: String) {
        val onboarded = AuthRepository.isOnboardingCompleted()
        val profile = if (onboarded) AuthRepository.loadStudentProfile() else _uiState.value.studentProfile
        _uiState.update {
            it.copy(
                activeEmail = email,
                isOnboarded = onboarded,
                studentProfile = profile
            )
        }
        if (onboarded) {
            loadAllData(isRefresh = false)
        }
    }

    fun setActiveEmail(email: String?) {
        _uiState.update { it.copy(activeEmail = email) }
    }

    fun completeOnboarding(
        email: String,
        fullName: String,
        rollNumber: String,
        department: String,
        academicYear: String,
        semester: String,
        residenceType: String = "Day Scholar",
        interests: List<String>
    ) {
        AuthRepository.saveOnboardingProfile(
            email = email,
            fullName = fullName,
            rollNumber = rollNumber,
            department = department,
            academicYear = academicYear,
            semester = semester,
            campus = "Chitkara Rajpura Campus",
            residenceType = residenceType,
            interests = interests
        )
        val loadedProfile = AuthRepository.loadStudentProfile()
        _uiState.update {
            it.copy(
                studentProfile = loadedProfile,
                isOnboarded = true
            )
        }
        loadAllData(isRefresh = false)
    }

    fun signOut() {
        AuthRepository.signOut()
        viewModelScope.launch {
            runCatching { repo.clearUserSessionData() }
        }
        _uiState.update {
            it.copy(
                activeEmail = null,
                isOnboarded = false,
                effectiveIsDiceMember = false
            )
        }
    }

    fun updateAppPreferences(updated: AppPreferences) {
        AuthRepository.saveAppPreferences(updated)
        _uiState.update { it.copy(appPreferences = updated) }
    }

    fun updatePermittedProfile(
        fullName: String,
        dept: String,
        year: String,
        sem: String,
        residenceType: String,
        club: String
    ) {
        AuthRepository.updatePermittedProfile(fullName, dept, year, sem, residenceType, club)
        val parts = fullName.trim().split(Regex("\\s+"))
        val initials = parts.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "ST" }
        val firstName = parts.firstOrNull() ?: fullName
        _uiState.update { state ->
            state.copy(
                studentProfile = state.studentProfile.copy(
                    initials = initials,
                    name = fullName,
                    firstName = firstName,
                    program = "B.E. $dept",
                    department = dept,
                    academicYear = year,
                    semester = sem,
                    residenceType = residenceType,
                    club = club,
                    badgeLabel = "$dept · $year"
                )
            )
        }
    }

    fun updateInterests(updatedInterests: List<String>) {
        AuthRepository.updateInterests(updatedInterests)
        _uiState.update { state ->
            state.copy(studentProfile = state.studentProfile.copy(interests = updatedInterests))
        }
    }

    fun markAnnouncementRead(id: String) {
        _uiState.update { state ->
            state.copy(
                announcements = state.announcements.map {
                    if (it.id == id) it.copy(isUnread = false) else it
                }
            )
        }
        viewModelScope.launch {
            runCatching {
                repo.saveReadAnnouncementIds(repo.loadReadAnnouncementIds() + id)
            }
        }
    }

    fun markAllAnnouncementsRead() {
        val allIds = _uiState.value.announcements.map { it.id }.toSet()
        _uiState.update { state ->
            state.copy(announcements = state.announcements.map { it.copy(isUnread = false) })
        }
        viewModelScope.launch {
            runCatching { repo.saveReadAnnouncementIds(allIds) }
        }
    }

    fun toggleAnnouncementArchive(id: String) {
        _uiState.update { state ->
            state.copy(
                announcements = state.announcements.map {
                    if (it.id == id) it.copy(isArchived = !it.isArchived) else it
                }
            )
        }
    }

    fun toggleEventBookmark(eventId: String) {
        val current = _uiState.value.bookmarkedEventIds
        val next = if (eventId in current) current - eventId else current + eventId
        _uiState.update { it.copy(bookmarkedEventIds = next) }
        viewModelScope.launch {
            runCatching { repo.saveBookmarkedEventIds(next) }
        }
    }

    fun toggleEventRegistration(eventId: String) {
        val current = _uiState.value.registeredEventIds
        val next = if (eventId in current) current - eventId else current + eventId
        _uiState.update { it.copy(registeredEventIds = next) }
        viewModelScope.launch {
            runCatching { repo.saveRegisteredEventIds(next) }
        }
    }

    fun toggleEventReminder(eventId: String): Boolean {
        val current = _uiState.value.reminderEventIds
        val added = eventId !in current
        val next = if (added) current + eventId else current - eventId
        _uiState.update { it.copy(reminderEventIds = next) }
        viewModelScope.launch {
            runCatching { repo.saveReminderEventIds(next) }
        }
        return added
    }

    fun submitEventFeedback(eventId: String, feedback: EventFeedback) {
        val next = _uiState.value.eventFeedbacks + (eventId to feedback)
        _uiState.update { it.copy(eventFeedbacks = next) }
        viewModelScope.launch {
            runCatching { repo.saveEventFeedbacks(next) }
        }
    }

    fun submitDiceApplication(application: DiceApplication) {
        _uiState.update { it.copy(diceApplication = application) }
        viewModelScope.launch {
            runCatching { repo.saveDiceApplication(application) }
        }
    }

    fun simulateDiceApplicationStatus(status: ApplicationStatus) {
        val updated = _uiState.value.diceApplication.copy(status = status)
        _uiState.update { it.copy(diceApplication = updated) }
        viewModelScope.launch {
            runCatching { repo.saveDiceApplication(updated) }
        }
    }

    fun toggleOpportunitySave(opportunityId: String) {
        val current = _uiState.value.savedOpportunityIds
        val next = if (opportunityId in current) current - opportunityId else current + opportunityId
        _uiState.update { it.copy(savedOpportunityIds = next) }
        viewModelScope.launch {
            runCatching { repo.saveSavedOpportunityIds(next) }
        }
    }

    fun applyToProject(projectId: String) {
        val next = _uiState.value.appliedProjectIds + projectId
        _uiState.update { it.copy(appliedProjectIds = next) }
        viewModelScope.launch {
            runCatching { repo.saveAppliedProjectIds(next) }
        }
    }

    fun submitIdea(title: String, description: String, category: IdeaBoxCategory): IdeaSubmission {
        val current = _uiState.value.ideaSubmissions
        val newItem = IdeaSubmission(
            id = "IDB-${105 + current.size}",
            title = title,
            description = description,
            category = category,
            status = IdeaSubmissionStatus.RECEIVED,
            submittedAt = "Just now"
        )
        val updated = listOf(newItem) + current
        _uiState.update { it.copy(ideaSubmissions = updated) }
        viewModelScope.launch {
            runCatching { repo.saveIdeaSubmissions(updated) }
        }
        return newItem
    }

    fun markNotificationRead(notifId: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.id == notifId) it.copy(isUnread = false) else it
                }
            )
        }
        viewModelScope.launch {
            runCatching { repo.saveReadNotificationIds(repo.loadReadNotificationIds() + notifId) }
        }
    }

    fun markAllNotificationsRead() {
        val allIds = _uiState.value.notifications.map { it.id }.toSet()
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isUnread = false) })
        }
        viewModelScope.launch {
            runCatching { repo.saveReadNotificationIds(allIds) }
        }
    }

    fun updateNotificationPreferences(preferences: NotificationPreferences) {
        _uiState.update { it.copy(notificationPreferences = preferences) }
        viewModelScope.launch {
            runCatching { repo.saveNotificationPreferences(preferences) }
        }
    }
}
