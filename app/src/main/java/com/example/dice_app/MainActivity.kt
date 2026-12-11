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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.dice_app.auth.AppPreferences
import com.example.dice_app.auth.AuthRepository
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.DiceApplication
import com.example.dice_app.model.DiceSampleData
import com.example.dice_app.model.EventFeedback
import com.example.dice_app.model.EventStatus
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
import com.example.dice_app.ui.screens.ExploreHubScreen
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
                        if (targetState > initialState) {
                            (slideInHorizontally(tween(220)) { it / 4 } + fadeIn(tween(180))) togetherWith
                                fadeOut(tween(120))
                        } else {
                            fadeIn(tween(180)) togetherWith
                                (slideOutHorizontally(tween(200)) { it / 4 } + fadeOut(tween(140)))
                        }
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
    data object ProjectsList : DiceRoute
    data object Search : DiceRoute
    data object Calendar : DiceRoute
    data object IdeaBox : DiceRoute
    data class Notifications(val openPrefs: Boolean = false) : DiceRoute
}

@Composable
fun DiceApp(
    profile: StudentProfile = DiceSampleData.profile,
    appPreferences: AppPreferences = AppPreferences(),
    onProfileChange: (StudentProfile) -> Unit = {},
    onAppPreferencesChange: (AppPreferences) -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    var backStack by remember { mutableStateOf<List<DiceRoute>>(listOf(DiceRoute.Tab(DiceTab.HOME))) }
    var lastStackSize by remember { mutableIntStateOf(1) }

    val currentRoute = backStack.last()
    val isTopLevelTab = currentRoute is DiceRoute.Tab
    val activeTab = (backStack.firstOrNull() as? DiceRoute.Tab)?.tab ?: DiceTab.HOME

    fun push(route: DiceRoute) {
        if (backStack.lastOrNull() != route) {
            lastStackSize = backStack.size
            backStack = backStack + route
        }
    }

    fun pop() {
        if (backStack.size > 1) {
            lastStackSize = backStack.size
            backStack = backStack.dropLast(1)
        }
    }

    fun switchTab(tab: DiceTab) {
        lastStackSize = 1
        backStack = listOf(DiceRoute.Tab(tab))
    }

    // Domain state
    var announcements by remember { mutableStateOf(DiceSampleData.announcements) }
    var registeredEventIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var bookmarkedEventIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var reminderEventIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var eventFeedbacks by remember { mutableStateOf(mapOf<String, EventFeedback>()) }
    var appliedProjectIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var diceApplication by remember { mutableStateOf(DiceApplication()) }
    var savedOpportunityIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var ideaSubmissions by remember { mutableStateOf(DiceSampleData.ideaSubmissions) }
    var notifications by remember { mutableStateOf(DiceSampleData.notifications) }
    var notificationPreferences by remember { mutableStateOf(NotificationPreferences()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveableStateHolder = rememberSaveableStateHolder()
    val events = DiceSampleData.events

    BackHandler(enabled = backStack.size > 1 || activeTab != DiceTab.HOME) {
        if (backStack.size > 1) {
            pop()
        } else {
            switchTab(DiceTab.HOME)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DiceBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (isTopLevelTab) {
                DiceTopBar(
                    hasUnreadNotifications = notifications.any { it.isUnread },
                    onSearchClick = { push(DiceRoute.Search) },
                    onNotificationClick = { push(DiceRoute.Notifications(openPrefs = false)) }
                )
            }
        },
        bottomBar = {
            if (isTopLevelTab) {
                DiceBottomBar(
                    selectedTab = activeTab,
                    onTabSelected = { tab -> switchTab(tab) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentRoute,
                transitionSpec = {
                    val isPushing = targetState !is DiceRoute.Tab && initialState is DiceRoute.Tab ||
                        (targetState !is DiceRoute.Tab && initialState !is DiceRoute.Tab && backStack.size >= lastStackSize)
                    val isPopping = targetState is DiceRoute.Tab && initialState !is DiceRoute.Tab ||
                        (backStack.size < lastStackSize)

                    when {
                        targetState is DiceRoute.Tab && initialState is DiceRoute.Tab -> {
                            fadeIn(tween(140)) togetherWith fadeOut(tween(100))
                        }
                        isPopping -> {
                            fadeIn(tween(160)) togetherWith
                                (slideOutHorizontally(tween(180)) { it / 3 } + fadeOut(tween(140)))
                        }
                        isPushing -> {
                            (slideInHorizontally(tween(200)) { it / 3 } + fadeIn(tween(180))) togetherWith
                                fadeOut(tween(120))
                        }
                        else -> {
                            fadeIn(tween(160)) togetherWith fadeOut(tween(110))
                        }
                    }
                },
                label = "DiceRouteTransition"
            ) { route ->
                when (route) {
                    is DiceRoute.Tab -> {
                        saveableStateHolder.SaveableStateProvider(route.tab.name) {
                            when (route.tab) {
                                DiceTab.HOME -> HomeScreen(
                                    profile = profile,
                                    announcements = announcements,
                                    upcomingEvents = events,
                                    opportunities = DiceSampleData.opportunities,
                                    onNavigateToTab = { nextTab -> switchTab(nextTab) },
                                    onSeeAllEventsClick = { switchTab(DiceTab.EVENTS) },
                                    onSeeAllAnnouncementsClick = { push(DiceRoute.AnnouncementsList) },
                                    onOpenAchievementsClick = { push(DiceRoute.AchievementsList) },
                                    onOpenOpportunitiesClick = { push(DiceRoute.OpportunitiesList) },
                                    onOpenIdeaBoxClick = { push(DiceRoute.IdeaBox) },
                                    onOpportunityClick = { opp -> push(DiceRoute.OpportunityDetail(opp.id)) },
                                    onAnnouncementClick = { item ->
                                        announcements = announcements.map {
                                            if (it.id == item.id) it.copy(isUnread = false) else it
                                        }
                                        push(DiceRoute.AnnouncementDetail(item.id))
                                    },
                                    onEventClick = { event -> push(DiceRoute.EventDetail(event.id)) },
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
                                    onOpenCalendar = { push(DiceRoute.Calendar) },
                                    onOpenPastArchive = { push(DiceRoute.PastArchive) },
                                    onEventClick = { event -> push(DiceRoute.EventDetail(event.id)) }
                                )
                                DiceTab.EXPLORE -> {
                                    val now = System.currentTimeMillis()
                                    val activeOpps = DiceSampleData.opportunities.count { it.expiresAtMillis > now }
                                    val openProjects = DiceSampleData.projects.count { it.isOpenForApplications }
                                    val pastEvents = events.count { it.status == EventStatus.PAST }
                                    ExploreHubScreen(
                                        activeOpportunitiesCount = activeOpps,
                                        openProjectsCount = openProjects,
                                        achievementsCount = DiceSampleData.achievements.size,
                                        pastEventsCount = pastEvents,
                                        ideaSubmissionsCount = ideaSubmissions.size,
                                        onOpenOpportunities = { push(DiceRoute.OpportunitiesList) },
                                        onOpenProjects = { push(DiceRoute.ProjectsList) },
                                        onOpenAchievements = { push(DiceRoute.AchievementsList) },
                                        onOpenPastArchive = { push(DiceRoute.PastArchive) },
                                        onOpenIdeaBox = { push(DiceRoute.IdeaBox) },
                                        onOpenAnnouncements = { push(DiceRoute.AnnouncementsList) }
                                    )
                                }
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
                                    onOpenApplyDice = { switchTab(DiceTab.APPLY) },
                                    onOpenAchievements = { push(DiceRoute.AchievementsList) },
                                    onOpenCalendar = { push(DiceRoute.Calendar) },
                                    onOpenOpportunities = { push(DiceRoute.OpportunitiesList) },
                                    onOpenIdeaBox = { push(DiceRoute.IdeaBox) },
                                    onOpenNotificationPrefs = { push(DiceRoute.Notifications(openPrefs = true)) },
                                    onSignOutClick = onSignOut
                                )
                            }
                        }
                    }
                    is DiceRoute.EventDetail -> {
                        val event = events.find { it.id == route.id }
                        if (event != null) {
                            val isRegistered = event.id in registeredEventIds
                            val isBookmarked = event.id in bookmarkedEventIds
                            val hasReminder = event.id in reminderEventIds
                            EventDetailScreen(
                                event = event,
                                isRegistered = isRegistered,
                                isBookmarked = isBookmarked,
                                hasReminder = hasReminder,
                                submittedFeedback = eventFeedbacks[event.id],
                                onBackClick = { pop() },
                                onToggleRegister = {
                                    registeredEventIds = if (isRegistered) {
                                        registeredEventIds - event.id
                                    } else {
                                        registeredEventIds + event.id
                                    }
                                },
                                onToggleBookmark = {
                                    bookmarkedEventIds = if (isBookmarked) {
                                        bookmarkedEventIds - event.id
                                    } else {
                                        bookmarkedEventIds + event.id
                                    }
                                },
                                onToggleReminder = {
                                    val next = !hasReminder
                                    reminderEventIds = if (next) reminderEventIds + event.id else reminderEventIds - event.id
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (next) "Reminder set for ${event.title}" else "Reminder removed"
                                        )
                                    }
                                },
                                onSubmitFeedback = { fb ->
                                    eventFeedbacks = eventFeedbacks + (event.id to fb)
                                    scope.launch { snackbarHostState.showSnackbar("Thank you for rating ${event.title}!") }
                                }
                            )
                        }
                    }
                    is DiceRoute.AnnouncementDetail -> {
                        val item = announcements.find { it.id == route.id }
                        if (item != null) {
                            AnnouncementDetailScreen(
                                announcement = item,
                                onBackClick = { pop() },
                                onToggleArchive = {
                                    announcements = announcements.map {
                                        if (it.id == item.id) it.copy(isArchived = !it.isArchived) else it
                                    }
                                    pop()
                                }
                            )
                        }
                    }
                    DiceRoute.AnnouncementsList -> AnnouncementsScreen(
                        announcements = announcements,
                        onBackClick = { pop() },
                        onAnnouncementClick = { item ->
                            announcements = announcements.map {
                                if (it.id == item.id) it.copy(isUnread = false) else it
                            }
                            push(DiceRoute.AnnouncementDetail(item.id))
                        },
                        onMarkAllRead = {
                            announcements = announcements.map { it.copy(isUnread = false) }
                        }
                    )
                    is DiceRoute.PastEventDetail -> {
                        val event = events.find { it.id == route.id }
                        if (event != null) {
                            PastEventDetailScreen(
                                event = event,
                                submittedFeedback = eventFeedbacks[event.id],
                                onBackClick = { pop() },
                                onSubmitFeedback = { fb ->
                                    eventFeedbacks = eventFeedbacks + (event.id to fb)
                                    scope.launch { snackbarHostState.showSnackbar("Thank you for rating ${event.title}!") }
                                }
                            )
                        }
                    }
                    DiceRoute.PastArchive -> PastEventsArchiveScreen(
                        events = events,
                        onBackClick = { pop() },
                        onEventClick = { event -> push(DiceRoute.PastEventDetail(event.id)) }
                    )
                    is DiceRoute.AchievementDetail -> {
                        val ach = DiceSampleData.achievements.find { it.id == route.id }
                        if (ach != null) {
                            AchievementDetailScreen(
                                achievement = ach,
                                onBackClick = { pop() }
                            )
                        }
                    }
                    DiceRoute.AchievementsList -> AchievementsScreen(
                        achievements = DiceSampleData.achievements,
                        onBackClick = { pop() },
                        onAchievementClick = { item -> push(DiceRoute.AchievementDetail(item.id)) }
                    )
                    is DiceRoute.OpportunityDetail -> {
                        val opp = DiceSampleData.opportunities.find { it.id == route.id }
                        if (opp != null) {
                            val isSaved = opp.id in savedOpportunityIds
                            OpportunityDetailScreen(
                                opportunity = opp,
                                isSaved = isSaved,
                                onBackClick = { pop() },
                                onToggleSave = {
                                    savedOpportunityIds = if (isSaved) {
                                        savedOpportunityIds - opp.id
                                    } else {
                                        savedOpportunityIds + opp.id
                                    }
                                }
                            )
                        }
                    }
                    DiceRoute.OpportunitiesList -> OpportunitiesScreen(
                        opportunities = DiceSampleData.opportunities,
                        savedOpportunityIds = savedOpportunityIds,
                        onToggleSave = { opp ->
                            savedOpportunityIds = if (opp.id in savedOpportunityIds) {
                                savedOpportunityIds - opp.id
                            } else {
                                savedOpportunityIds + opp.id
                            }
                        },
                        onBackClick = { pop() },
                        onOpportunityClick = { opp -> push(DiceRoute.OpportunityDetail(opp.id)) }
                    )
                    DiceRoute.ProjectsList -> ProjectsScreen(
                        projects = DiceSampleData.projects,
                        appliedProjectIds = appliedProjectIds,
                        onBackClick = { pop() },
                        onApplyToProject = { project, _ ->
                            appliedProjectIds = appliedProjectIds + project.id
                            scope.launch { snackbarHostState.showSnackbar("Applied to ${project.title}") }
                        }
                    )
                    DiceRoute.Search -> SearchDiscoveryScreen(
                        profile = profile,
                        announcements = announcements,
                        events = events,
                        opportunities = DiceSampleData.opportunities,
                        achievements = DiceSampleData.achievements,
                        onBackClick = { pop() },
                        onAnnouncementClick = { item ->
                            announcements = announcements.map {
                                if (it.id == item.id) it.copy(isUnread = false) else it
                            }
                            push(DiceRoute.AnnouncementDetail(item.id))
                        },
                        onEventClick = { event -> push(DiceRoute.EventDetail(event.id)) },
                        onPastEventClick = { event -> push(DiceRoute.PastEventDetail(event.id)) },
                        onOpportunityClick = { opp -> push(DiceRoute.OpportunityDetail(opp.id)) },
                        onAchievementClick = { ach -> push(DiceRoute.AchievementDetail(ach.id)) }
                    )
                    DiceRoute.Calendar -> CalendarScheduleScreen(
                        events = events,
                        registeredEventIds = registeredEventIds,
                        bookmarkedEventIds = bookmarkedEventIds,
                        reminderEventIds = reminderEventIds,
                        onBackClick = { pop() },
                        onEventClick = { event ->
                            if (event.status == EventStatus.PAST) {
                                push(DiceRoute.PastEventDetail(event.id))
                            } else {
                                push(DiceRoute.EventDetail(event.id))
                            }
                        },
                        onToggleReminder = { event ->
                            val next = event.id !in reminderEventIds
                            reminderEventIds = if (next) reminderEventIds + event.id else reminderEventIds - event.id
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (next) "Reminder set for ${event.title}" else "Reminder removed"
                                )
                            }
                        }
                    )
                    DiceRoute.IdeaBox -> IdeaBoxScreen(
                        submissions = ideaSubmissions,
                        onBackClick = { pop() },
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
                    is DiceRoute.Notifications -> NotificationsScreen(
                        notifications = notifications,
                        preferences = notificationPreferences,
                        initialShowPreferences = route.openPrefs,
                        onBackClick = { pop() },
                        onNotificationClick = { notif ->
                            notifications = notifications.map {
                                if (it.id == notif.id) it.copy(isUnread = false) else it
                            }
                            when (notif.type) {
                                NotificationType.ANNOUNCEMENT ->
                                    notif.targetId?.let { push(DiceRoute.AnnouncementDetail(it)) }
                                NotificationType.DEADLINE ->
                                    notif.targetId?.let { push(DiceRoute.OpportunityDetail(it)) }
                                NotificationType.EVENT,
                                NotificationType.REMINDER,
                                NotificationType.ALERT ->
                                    notif.targetId?.let { push(DiceRoute.EventDetail(it)) }
                            }
                        },
                        onMarkAllRead = {
                            notifications = notifications.map { it.copy(isUnread = false) }
                        },
                        onUpdatePreferences = { updated -> notificationPreferences = updated },
                        onPushStatusMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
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
