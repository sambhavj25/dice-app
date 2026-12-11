package com.example.dice_app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.auth.AppPreferences
import com.example.dice_app.auth.AuthRepository
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.DiceApplication
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.DiceSampleData
import com.example.dice_app.model.EventFeedback
import com.example.dice_app.model.IdeaSubmission
import com.example.dice_app.model.IdeaSubmissionStatus
import com.example.dice_app.model.NotificationPreferences
import com.example.dice_app.model.NotificationType
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.components.DiceBottomBar
import com.example.dice_app.ui.components.DiceIntroOverlay
import com.example.dice_app.ui.components.DiceTab
import com.example.dice_app.ui.components.DiceTopBar
import com.example.dice_app.ui.screens.AcademicDetailsStep
import com.example.dice_app.ui.screens.AchievementDetailScreen
import com.example.dice_app.ui.screens.AchievementsScreen
import com.example.dice_app.ui.screens.AnnouncementDetailScreen
import com.example.dice_app.ui.screens.AnnouncementsScreen
import com.example.dice_app.ui.screens.ApplyDiceScreen
import com.example.dice_app.ui.screens.CalendarScheduleScreen
import com.example.dice_app.ui.screens.EventDetailScreen
import com.example.dice_app.ui.screens.EventsScreen
import com.example.dice_app.ui.screens.HomeScreen
import com.example.dice_app.ui.screens.IdeaBoxScreen
import com.example.dice_app.ui.screens.IdentityOtpStep
import com.example.dice_app.ui.screens.InterestSelectionScreen
import com.example.dice_app.ui.screens.LoginScreen
import com.example.dice_app.ui.screens.NameInputStep
import com.example.dice_app.ui.screens.NotificationsScreen
import com.example.dice_app.ui.screens.OpportunitiesScreen
import com.example.dice_app.ui.screens.OpportunityDetailScreen
import com.example.dice_app.ui.screens.PastEventDetailScreen
import com.example.dice_app.ui.screens.PastEventsArchiveScreen
import com.example.dice_app.ui.screens.ProfileScreen
import com.example.dice_app.ui.screens.ProjectsScreen
import com.example.dice_app.ui.screens.RollAndEmailStep
import com.example.dice_app.ui.screens.SearchDiscoveryScreen
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.DiceappTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                splashScreenView.remove()
            }
        }
        AuthRepository.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            DiceappTheme {
                DiceAppRoot()
            }
        }
    }
}

@Composable
fun DiceAppRoot() {
    var appPreferences by remember { mutableStateOf(AuthRepository.loadAppPreferences()) }
    var showIntro by rememberSaveable { mutableStateOf(appPreferences.playIntroOnLaunch) }
    var activeEmail by rememberSaveable { mutableStateOf(AuthRepository.currentUserEmail()) }
    var isOnboarded by rememberSaveable { mutableStateOf(AuthRepository.isOnboardingCompleted()) }
    var onboardingStep by rememberSaveable { mutableStateOf(0) }

    // Draft onboarding state across the 5 steps (nothing pre-selected)
    var draftRollNumber by rememberSaveable { mutableStateOf("") }
    var draftEmail by rememberSaveable { mutableStateOf("") }
    var draftFullName by rememberSaveable { mutableStateOf("") }
    var draftDepartment by rememberSaveable { mutableStateOf<String?>(null) }
    var draftYear by rememberSaveable { mutableStateOf<String?>(null) }
    var draftSemester by rememberSaveable { mutableStateOf("Semester 4") }
    var studentProfile by remember { mutableStateOf(AuthRepository.loadStudentProfile()) }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            activeEmail == null -> {
                LoginScreen(
                    onLoginSuccess = { email ->
                        activeEmail = email
                        draftEmail = if (email.endsWith("@chitkara.edu.in")) email else ""
                        isOnboarded = AuthRepository.isOnboardingCompleted()
                        if (isOnboarded) {
                            studentProfile = AuthRepository.loadStudentProfile()
                        } else {
                            onboardingStep = 0
                        }
                    }
                )
            }
            !isOnboarded -> {
                AnimatedContent(
                    targetState = onboardingStep,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                    },
                    label = "OnboardingStepTransition"
                ) { step ->
                    when (step) {
                        0 -> RollAndEmailStep(
                            initialRollNumber = draftRollNumber,
                            initialEmail = draftEmail,
                            onBackToLogin = {
                                AuthRepository.signOut()
                                activeEmail = null
                                onboardingStep = 0
                            },
                            onContinue = { roll, email ->
                                draftRollNumber = roll
                                draftEmail = email
                                activeEmail = email
                                onboardingStep = 1
                            }
                        )
                        1 -> IdentityOtpStep(
                            email = draftEmail,
                            onBack = { onboardingStep = 0 },
                            onVerified = { onboardingStep = 2 }
                        )
                        2 -> NameInputStep(
                            initialName = draftFullName,
                            rollNumber = draftRollNumber,
                            onBack = { onboardingStep = 1 },
                            onContinue = { name ->
                                draftFullName = name
                                onboardingStep = 3
                            }
                        )
                        3 -> AcademicDetailsStep(
                            initialDepartment = draftDepartment,
                            initialYear = draftYear,
                            onBack = { onboardingStep = 2 },
                            onContinue = { dept, year, sem ->
                                draftDepartment = dept
                                draftYear = year
                                draftSemester = sem
                                onboardingStep = 4
                            }
                        )
                        else -> InterestSelectionScreen(
                            initialInterests = emptyList(),
                            onBack = { onboardingStep = 3 },
                            onComplete = { interests ->
                                AuthRepository.saveOnboardingProfile(
                                    email = draftEmail,
                                    fullName = draftFullName,
                                    rollNumber = draftRollNumber,
                                    department = draftDepartment ?: "CSE",
                                    academicYear = draftYear ?: "2nd Year",
                                    semester = draftSemester,
                                    campus = "Chitkara Rajpura Campus",
                                    interests = interests
                                )
                                studentProfile = AuthRepository.loadStudentProfile()
                                isOnboarded = true
                            }
                        )
                    }
                }
            }
            else -> {
                DiceApp(
                    profile = studentProfile,
                    appPreferences = appPreferences,
                    onProfileChange = { updated -> studentProfile = updated },
                    onAppPreferencesChange = { updated ->
                        appPreferences = updated
                        AuthRepository.saveAppPreferences(updated)
                    },
                    onSignOut = {
                        AuthRepository.signOut()
                        activeEmail = null
                        isOnboarded = false
                        onboardingStep = 0
                    }
                )
            }
        }

        if (showIntro) {
            DiceIntroOverlay(
                onFinished = { showIntro = false }
            )
        }
    }
}

@Immutable
private sealed interface DiceRoute {
    data class Tab(val tab: DiceTab) : DiceRoute
    data class EventDetail(val id: String) : DiceRoute
    data class AnnouncementDetail(val id: String) : DiceRoute
    data object AnnouncementsList : DiceRoute
    data class PastEventDetail(val id: String) : DiceRoute
    data object PastArchive : DiceRoute
    data class AchievementDetail(val id: String) : DiceRoute
    data object AchievementsList : DiceRoute
    data class OpportunityDetail(val id: String) : DiceRoute
    data object OpportunitiesList : DiceRoute
    data object Search : DiceRoute
    data object Calendar : DiceRoute
    data object IdeaBox : DiceRoute
    data object Notifications : DiceRoute
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiceApp(
    profile: StudentProfile = DiceSampleData.profile,
    appPreferences: AppPreferences = AppPreferences(),
    onProfileChange: (StudentProfile) -> Unit = {},
    onAppPreferencesChange: (AppPreferences) -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableStateOf(DiceTab.HOME) }
    var selectedEventId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAnnouncementsList by rememberSaveable { mutableStateOf(false) }
    var selectedAnnouncementId by rememberSaveable { mutableStateOf<String?>(null) }
    var showPastArchiveScreen by rememberSaveable { mutableStateOf(false) }
    var selectedPastEventId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAchievementsScreen by rememberSaveable { mutableStateOf(false) }
    var selectedAchievementId by rememberSaveable { mutableStateOf<String?>(null) }
    var showOpportunitiesScreen by rememberSaveable { mutableStateOf(false) }
    var selectedOpportunityId by rememberSaveable { mutableStateOf<String?>(null) }
    var savedOpportunityIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var showSearchScreen by rememberSaveable { mutableStateOf(false) }
    var showCalendarScreen by rememberSaveable { mutableStateOf(false) }
    var showIdeaBoxScreen by rememberSaveable { mutableStateOf(false) }
    var ideaSubmissions by remember { mutableStateOf(DiceSampleData.ideaSubmissions) }
    var showNotificationsScreen by rememberSaveable { mutableStateOf(false) }
    var openNotificationPrefs by rememberSaveable { mutableStateOf(false) }
    var notifications by remember { mutableStateOf(DiceSampleData.notifications) }
    var notificationPreferences by remember { mutableStateOf(NotificationPreferences()) }
    var announcements by remember { mutableStateOf(DiceSampleData.announcements) }
    var registeredEventIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var bookmarkedEventIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var reminderEventIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var eventFeedbacks by remember { mutableStateOf(mapOf<String, EventFeedback>()) }
    var appliedProjectIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var diceApplication by remember { mutableStateOf(DiceApplication()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val events = DiceSampleData.events
    val selectedEvent: DiceEvent? = selectedEventId?.let { id ->
        events.find { it.id == id }
    }
    val selectedAnnouncement = selectedAnnouncementId?.let { id ->
        announcements.find { it.id == id }
    }
    val selectedPastEvent = selectedPastEventId?.let { id ->
        events.find { it.id == id }
    }
    val selectedAchievement = selectedAchievementId?.let { id ->
        DiceSampleData.achievements.find { it.id == id }
    }
    val selectedOpportunity = selectedOpportunityId?.let { id ->
        DiceSampleData.opportunities.find { it.id == id }
    }

    val isFullScreenOverlay = selectedEvent != null ||
        selectedAnnouncement != null ||
        showAnnouncementsList ||
        selectedPastEvent != null ||
        showPastArchiveScreen ||
        selectedAchievement != null ||
        showAchievementsScreen ||
        selectedOpportunity != null ||
        showOpportunitiesScreen ||
        showSearchScreen ||
        showCalendarScreen ||
        showIdeaBoxScreen ||
        showNotificationsScreen

    BackHandler(enabled = isFullScreenOverlay) {
        when {
            selectedAnnouncementId != null -> selectedAnnouncementId = null
            showAnnouncementsList -> showAnnouncementsList = false
            selectedPastEventId != null -> selectedPastEventId = null
            showPastArchiveScreen -> showPastArchiveScreen = false
            selectedAchievementId != null -> selectedAchievementId = null
            showAchievementsScreen -> showAchievementsScreen = false
            selectedOpportunityId != null -> selectedOpportunityId = null
            showOpportunitiesScreen -> showOpportunitiesScreen = false
            selectedEventId != null -> selectedEventId = null
            showCalendarScreen -> showCalendarScreen = false
            showIdeaBoxScreen -> showIdeaBoxScreen = false
            showNotificationsScreen -> showNotificationsScreen = false
            showSearchScreen -> showSearchScreen = false
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DiceBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (!isFullScreenOverlay) {
                DiceTopBar(
                    hasUnreadNotifications = notifications.any { it.isUnread },
                    onSearchClick = { showSearchScreen = true },
                    onNotificationClick = {
                        openNotificationPrefs = false
                        showNotificationsScreen = true
                    }
                )
            }
        },
        bottomBar = {
            DiceBottomBar(
                selectedTab = if (selectedEvent != null || showPastArchiveScreen || selectedPastEvent != null) DiceTab.EVENTS else selectedTab,
                onTabSelected = { tab ->
                    selectedEventId = null
                    selectedAnnouncementId = null
                    showAnnouncementsList = false
                    selectedPastEventId = null
                    showPastArchiveScreen = false
                    selectedAchievementId = null
                    showAchievementsScreen = false
                    selectedOpportunityId = null
                    showOpportunitiesScreen = false
                    showSearchScreen = false
                    showCalendarScreen = false
                    showIdeaBoxScreen = false
                    showNotificationsScreen = false
                    selectedTab = tab
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val currentRoute: DiceRoute = when {
                selectedOpportunity != null -> DiceRoute.OpportunityDetail(selectedOpportunity.id)
                showOpportunitiesScreen -> DiceRoute.OpportunitiesList
                showNotificationsScreen -> DiceRoute.Notifications
                showIdeaBoxScreen -> DiceRoute.IdeaBox
                showCalendarScreen -> DiceRoute.Calendar
                showSearchScreen -> DiceRoute.Search
                selectedAchievement != null -> DiceRoute.AchievementDetail(selectedAchievement.id)
                showAchievementsScreen -> DiceRoute.AchievementsList
                selectedAnnouncement != null -> DiceRoute.AnnouncementDetail(selectedAnnouncement.id)
                showAnnouncementsList -> DiceRoute.AnnouncementsList
                selectedPastEvent != null -> DiceRoute.PastEventDetail(selectedPastEvent.id)
                showPastArchiveScreen -> DiceRoute.PastArchive
                selectedEvent != null -> DiceRoute.EventDetail(selectedEvent.id)
                else -> DiceRoute.Tab(selectedTab)
            }

            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = {
                    fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(110))
                },
                label = "DiceScreenTransition"
            ) { route ->
                if (route is DiceRoute.OpportunityDetail && selectedOpportunity != null) {
                    val isSaved = selectedOpportunity.id in savedOpportunityIds
                    OpportunityDetailScreen(
                        opportunity = selectedOpportunity,
                        isSaved = isSaved,
                        onBackClick = { selectedOpportunityId = null },
                        onToggleSave = {
                            savedOpportunityIds = if (isSaved) {
                                savedOpportunityIds - selectedOpportunity.id
                            } else {
                                savedOpportunityIds + selectedOpportunity.id
                            }
                        }
                    )
                } else if (showOpportunitiesScreen) {
                    OpportunitiesScreen(
                        opportunities = DiceSampleData.opportunities,
                        savedOpportunityIds = savedOpportunityIds,
                        onToggleSave = { opp ->
                            savedOpportunityIds = if (opp.id in savedOpportunityIds) {
                                savedOpportunityIds - opp.id
                            } else {
                                savedOpportunityIds + opp.id
                            }
                        },
                        onBackClick = { showOpportunitiesScreen = false },
                        onOpportunityClick = { opp -> selectedOpportunityId = opp.id }
                    )
                } else if (showNotificationsScreen) {
                    NotificationsScreen(
                        notifications = notifications,
                        preferences = notificationPreferences,
                        initialShowPreferences = openNotificationPrefs,
                        onBackClick = { showNotificationsScreen = false },
                        onNotificationClick = { notif ->
                            notifications = notifications.map {
                                if (it.id == notif.id) it.copy(isUnread = false) else it
                            }
                            when (notif.type) {
                                NotificationType.ANNOUNCEMENT -> {
                                    if (notif.targetId != null) selectedAnnouncementId = notif.targetId
                                }
                                NotificationType.DEADLINE -> {
                                    if (notif.targetId != null) selectedOpportunityId = notif.targetId
                                }
                                NotificationType.EVENT,
                                NotificationType.REMINDER,
                                NotificationType.ALERT -> {
                                    if (notif.targetId != null) selectedEventId = notif.targetId
                                }
                            }
                        },
                        onMarkAllRead = {
                            notifications = notifications.map { it.copy(isUnread = false) }
                        },
                        onUpdatePreferences = { updated ->
                            notificationPreferences = updated
                        },
                        onPushStatusMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
                } else if (showIdeaBoxScreen) {
                    IdeaBoxScreen(
                        submissions = ideaSubmissions,
                        onBackClick = { showIdeaBoxScreen = false },
                        onSubmitIdea = { title, description, category ->
                            val newItem = IdeaSubmission(
                                id = "IDB-${105 + ideaSubmissions.size}",
                                title = title,
                                description = description,
                                category = category,
                                status = IdeaSubmissionStatus.RECEIVED,
                                submittedAt = "Just now"
                            )
                            ideaSubmissions = listOf(newItem) + ideaSubmissions
                            newItem
                        }
                    )
                } else if (showCalendarScreen) {
                    CalendarScheduleScreen(
                        events = events,
                        registeredEventIds = registeredEventIds,
                        bookmarkedEventIds = bookmarkedEventIds,
                        reminderEventIds = reminderEventIds,
                        onBackClick = { showCalendarScreen = false },
                        onEventClick = { event ->
                            if (event.status == com.example.dice_app.model.EventStatus.PAST) {
                                selectedPastEventId = event.id
                            } else {
                                selectedEventId = event.id
                            }
                        },
                        onToggleReminder = { event ->
                            val next = event.id !in reminderEventIds
                            reminderEventIds = if (next) {
                                reminderEventIds + event.id
                            } else {
                                reminderEventIds - event.id
                            }
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (next) "Reminder set for ${event.title}" else "Reminder removed"
                                )
                            }
                        }
                    )
                } else if (showSearchScreen) {
                    SearchDiscoveryScreen(
                        profile = profile,
                        announcements = announcements,
                        events = events,
                        opportunities = DiceSampleData.opportunities,
                        achievements = DiceSampleData.achievements,
                        onBackClick = { showSearchScreen = false },
                        onAnnouncementClick = { item ->
                            announcements = announcements.map {
                                if (it.id == item.id) it.copy(isUnread = false) else it
                            }
                            selectedAnnouncementId = item.id
                        },
                        onEventClick = { event -> selectedEventId = event.id },
                        onPastEventClick = { event -> selectedPastEventId = event.id },
                        onOpportunityClick = { opp -> selectedOpportunityId = opp.id },
                        onAchievementClick = { ach -> selectedAchievementId = ach.id }
                    )
                } else if (selectedAchievement != null) {
                    AchievementDetailScreen(
                        achievement = selectedAchievement,
                        onBackClick = { selectedAchievementId = null }
                    )
                } else if (showAchievementsScreen) {
                    AchievementsScreen(
                        achievements = DiceSampleData.achievements,
                        onBackClick = { showAchievementsScreen = false },
                        onAchievementClick = { item -> selectedAchievementId = item.id }
                    )
                } else if (selectedAnnouncement != null) {
                    AnnouncementDetailScreen(
                        announcement = selectedAnnouncement,
                        onBackClick = { selectedAnnouncementId = null },
                        onToggleArchive = {
                            announcements = announcements.map {
                                if (it.id == selectedAnnouncement.id) it.copy(isArchived = !it.isArchived) else it
                            }
                            selectedAnnouncementId = null
                        }
                    )
                } else if (showAnnouncementsList) {
                    AnnouncementsScreen(
                        announcements = announcements,
                        onBackClick = { showAnnouncementsList = false },
                        onAnnouncementClick = { item ->
                            announcements = announcements.map {
                                if (it.id == item.id) it.copy(isUnread = false) else it
                            }
                            selectedAnnouncementId = item.id
                        },
                        onMarkAllRead = {
                            announcements = announcements.map { it.copy(isUnread = false) }
                        }
                    )
                } else if (selectedPastEvent != null) {
                    PastEventDetailScreen(
                        event = selectedPastEvent,
                        submittedFeedback = eventFeedbacks[selectedPastEvent.id],
                        onBackClick = { selectedPastEventId = null },
                        onSubmitFeedback = { fb ->
                            eventFeedbacks = eventFeedbacks + (selectedPastEvent.id to fb)
                            scope.launch {
                                snackbarHostState.showSnackbar("Thank you for rating ${selectedPastEvent.title}!")
                            }
                        }
                    )
                } else if (showPastArchiveScreen) {
                    PastEventsArchiveScreen(
                        events = events,
                        onBackClick = { showPastArchiveScreen = false },
                        onEventClick = { event -> selectedPastEventId = event.id }
                    )
                } else if (selectedEvent != null) {
                    val isRegistered = selectedEvent.id in registeredEventIds
                    val isBookmarked = selectedEvent.id in bookmarkedEventIds
                    val hasReminder = selectedEvent.id in reminderEventIds
                    EventDetailScreen(
                        event = selectedEvent,
                        isRegistered = isRegistered,
                        isBookmarked = isBookmarked,
                        hasReminder = hasReminder,
                        submittedFeedback = eventFeedbacks[selectedEvent.id],
                        onBackClick = { selectedEventId = null },
                        onToggleRegister = {
                            registeredEventIds = if (isRegistered) {
                                registeredEventIds - selectedEvent.id
                            } else {
                                registeredEventIds + selectedEvent.id
                            }
                        },
                        onToggleBookmark = {
                            bookmarkedEventIds = if (isBookmarked) {
                                bookmarkedEventIds - selectedEvent.id
                            } else {
                                bookmarkedEventIds + selectedEvent.id
                            }
                        },
                        onToggleReminder = {
                            val next = !hasReminder
                            reminderEventIds = if (next) {
                                reminderEventIds + selectedEvent.id
                            } else {
                                reminderEventIds - selectedEvent.id
                            }
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (next) "Reminder set for ${selectedEvent.title}" else "Reminder removed"
                                )
                            }
                        },
                        onSubmitFeedback = { fb ->
                            eventFeedbacks = eventFeedbacks + (selectedEvent.id to fb)
                            scope.launch {
                                snackbarHostState.showSnackbar("Thank you for rating ${selectedEvent.title}!")
                            }
                        }
                    )
                } else {
                    when (selectedTab) {
                        DiceTab.HOME -> HomeScreen(
                            profile = profile,
                            announcements = announcements,
                            upcomingEvents = events,
                            opportunities = DiceSampleData.opportunities,
                            onNavigateToTab = { nextTab -> selectedTab = nextTab },
                            onSeeAllEventsClick = { selectedTab = DiceTab.EVENTS },
                            onSeeAllAnnouncementsClick = { showAnnouncementsList = true },
                            onOpenAchievementsClick = { showAchievementsScreen = true },
                            onOpenOpportunitiesClick = { showOpportunitiesScreen = true },
                            onOpenIdeaBoxClick = { showIdeaBoxScreen = true },
                            onOpportunityClick = { opp -> selectedOpportunityId = opp.id },
                            onAnnouncementClick = { item ->
                                announcements = announcements.map {
                                    if (it.id == item.id) it.copy(isUnread = false) else it
                                }
                                selectedAnnouncementId = item.id
                            },
                            onEventClick = { event -> selectedEventId = event.id },
                            showQuickNav = appPreferences.showQuickNavOnHome
                        )
                        DiceTab.EVENTS -> EventsScreen(
                            events = events,
                            bookmarkedEventIds = bookmarkedEventIds,
                            onToggleBookmark = { event ->
                                bookmarkedEventIds = if (event.id in bookmarkedEventIds) {
                                    bookmarkedEventIds - event.id
                                } else {
                                    bookmarkedEventIds + event.id
                                }
                            },
                            onOpenCalendar = { showCalendarScreen = true },
                            onOpenPastArchive = { showPastArchiveScreen = true },
                            onEventClick = { event -> selectedEventId = event.id }
                        )
                        DiceTab.APPLY -> ApplyDiceScreen(
                            profile = profile,
                            application = diceApplication,
                            onSubmitApplication = { updated ->
                                diceApplication = updated
                                scope.launch {
                                    snackbarHostState.showSnackbar("DICE application submitted!")
                                }
                            },
                            onSimulateStatus = { status: ApplicationStatus ->
                                diceApplication = diceApplication.copy(status = status)
                            }
                        )
                        DiceTab.PROJECTS -> ProjectsScreen(
                            projects = DiceSampleData.projects,
                            appliedProjectIds = appliedProjectIds,
                            onApplyToProject = { project, _ ->
                                appliedProjectIds = appliedProjectIds + project.id
                                scope.launch {
                                    snackbarHostState.showSnackbar("Applied to ${project.title}")
                                }
                            }
                        )
                        DiceTab.PROFILE -> ProfileScreen(
                            profile = profile,
                            applicationStatus = diceApplication.status,
                            registeredEventsCount = profile.eventsRegistered + registeredEventIds.size,
                            savedEventsCount = bookmarkedEventIds.size,
                            savedOpportunitiesCount = savedOpportunityIds.size,
                            ideaSubmissionsCount = ideaSubmissions.size,
                            appPreferences = appPreferences,
                            onUpdateProfile = { fullName, dept, year, sem, club ->
                                AuthRepository.updatePermittedProfile(fullName, dept, year, sem, club)
                                val parts = fullName.trim().split(Regex("\\s+"))
                                val initials = parts.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "ST" }
                                val firstName = parts.firstOrNull() ?: fullName
                                onProfileChange(
                                    profile.copy(
                                        initials = initials,
                                        name = fullName,
                                        firstName = firstName,
                                        program = "B.E. $dept",
                                        department = dept,
                                        academicYear = year,
                                        semester = sem,
                                        club = club,
                                        badgeLabel = "$dept · $year"
                                    )
                                )
                                scope.launch { snackbarHostState.showSnackbar("Profile updated") }
                            },
                            onUpdateInterests = { updatedInterests ->
                                AuthRepository.updateInterests(updatedInterests)
                                onProfileChange(profile.copy(interests = updatedInterests))
                                scope.launch { snackbarHostState.showSnackbar("Interests updated") }
                            },
                            onUpdateAppPreferences = { updatedPrefs ->
                                onAppPreferencesChange(updatedPrefs)
                            },
                            onOpenApplyDice = { selectedTab = DiceTab.APPLY },
                            onOpenAchievements = { showAchievementsScreen = true },
                            onOpenCalendar = { showCalendarScreen = true },
                            onOpenOpportunities = { showOpportunitiesScreen = true },
                            onOpenIdeaBox = { showIdeaBoxScreen = true },
                            onOpenNotificationPrefs = {
                                openNotificationPrefs = true
                                showNotificationsScreen = true
                            },
                            onSignOutClick = onSignOut
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiceAppPreview() {
    DiceappTheme {
        DiceApp()
    }
}
