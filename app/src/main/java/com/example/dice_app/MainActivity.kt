package com.example.dice_app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.dice_app.auth.AppPreferences
import com.example.dice_app.auth.AuthRepository
import com.example.dice_app.data.DiceRepositoryProvider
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
import com.example.dice_app.ui.screens.AboutDiceScreen
import com.example.dice_app.ui.screens.AcademicDetailsStep
import com.example.dice_app.ui.screens.AchievementDetailScreen
import com.example.dice_app.ui.screens.AchievementsScreen
import com.example.dice_app.ui.screens.AnnouncementDetailScreen
import com.example.dice_app.ui.screens.AnnouncementsScreen
import com.example.dice_app.ui.screens.AppPreferencesScreen
import com.example.dice_app.ui.screens.ApplyDiceScreen
import com.example.dice_app.ui.screens.CalendarScheduleScreen
import com.example.dice_app.ui.screens.EditProfileScreen
import com.example.dice_app.ui.screens.EventDetailScreen
import com.example.dice_app.ui.screens.EventsScreen
import com.example.dice_app.ui.screens.ExploreHubScreen
import com.example.dice_app.ui.screens.HomeScreen
import com.example.dice_app.ui.screens.IdeaBoxScreen
import com.example.dice_app.ui.screens.IdentityOtpStep
import com.example.dice_app.ui.screens.InterestSelectionScreen
import com.example.dice_app.ui.screens.LoginScreen
import com.example.dice_app.ui.screens.ManageInterestsScreen
import com.example.dice_app.ui.screens.MyEventPassesScreen
import com.example.dice_app.ui.screens.NameInputStep
import com.example.dice_app.ui.screens.NotificationsScreen
import com.example.dice_app.ui.screens.OpportunitiesScreen
import com.example.dice_app.ui.screens.OpportunityDetailScreen
import com.example.dice_app.ui.screens.PastEventDetailScreen
import com.example.dice_app.ui.screens.PastEventsArchiveScreen
import com.example.dice_app.ui.screens.ProfileScreen
import com.example.dice_app.ui.screens.ProjectsScreen
import com.example.dice_app.ui.screens.RollAndEmailStep
import com.example.dice_app.ui.screens.SavedItemsScreen
import com.example.dice_app.ui.screens.SearchDiscoveryScreen
import com.example.dice_app.ui.screens.WhatsAppQrScreen
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceappTheme
import kotlinx.coroutines.launch

private val SmoothEmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
private val SmoothDecelEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                splashScreenView.remove()
            }
        }
        AuthRepository.init(applicationContext)
        DiceRepositoryProvider.current.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            DiceAppRoot()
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

    DiceappTheme(darkTheme = appPreferences.darkMode) {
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
                        val forward = targetState > initialState
                        if (forward) {
                            (slideInHorizontally(tween(320, easing = SmoothEmphasizedEasing)) { (it * 0.24f).toInt() } +
                                fadeIn(tween(240, easing = SmoothDecelEasing))) togetherWith
                                (slideOutHorizontally(tween(280, easing = SmoothEmphasizedEasing)) { -(it * 0.12f).toInt() } +
                                    fadeOut(tween(180)))
                        } else {
                            (slideInHorizontally(tween(300, easing = SmoothEmphasizedEasing)) { -(it * 0.12f).toInt() } +
                                fadeIn(tween(240, easing = SmoothDecelEasing))) togetherWith
                                (slideOutHorizontally(tween(280, easing = SmoothEmphasizedEasing)) { (it * 0.24f).toInt() } +
                                    fadeOut(tween(180)))
                        }.apply {
                            targetContentZIndex = if (forward) 1f else -1f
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
                        DiceRepositoryProvider.current.clearUserSessionData()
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
    data object WhatsAppQr : DiceRoute
    data object EditProfile : DiceRoute
    data object ManageInterests : DiceRoute
    data object EventPasses : DiceRoute
    data object SavedItems : DiceRoute
    data object AppPreferencesRoute : DiceRoute
    data object AboutDice : DiceRoute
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

    val haptic = LocalHapticFeedback.current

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
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        lastStackSize = 1
        backStack = listOf(DiceRoute.Tab(tab))
    }

    // Repository-backed domain state (ready for Supabase swap)
    val repo = DiceRepositoryProvider.current
    val effectiveIsDiceMember = repo.isDiceMemberEmail(profile.email) || appPreferences.previewDiceMemberMode
    val effectiveProfile = remember(profile, effectiveIsDiceMember) {
        profile.copy(isDiceMember = effectiveIsDiceMember)
    }

    var announcements by remember { mutableStateOf(repo.getAnnouncements(effectiveIsDiceMember)) }
    var registeredEventIds by remember { mutableStateOf(repo.loadRegisteredEventIds()) }
    var bookmarkedEventIds by remember { mutableStateOf(repo.loadBookmarkedEventIds()) }
    var reminderEventIds by remember { mutableStateOf(repo.loadReminderEventIds()) }
    var eventFeedbacks by remember { mutableStateOf(repo.loadEventFeedbacks()) }
    var appliedProjectIds by remember { mutableStateOf(repo.loadAppliedProjectIds()) }
    var diceApplication by remember { mutableStateOf(repo.loadDiceApplication()) }
    var savedOpportunityIds by remember { mutableStateOf(repo.loadSavedOpportunityIds()) }
    var ideaSubmissions by remember { mutableStateOf(repo.loadIdeaSubmissions()) }
    var notifications by remember { mutableStateOf(repo.getNotifications(effectiveIsDiceMember)) }
    var notificationPreferences by remember { mutableStateOf(repo.loadNotificationPreferences()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveableStateHolder = rememberSaveableStateHolder()
    val events = remember(effectiveIsDiceMember) { repo.getEvents(effectiveIsDiceMember) }
    val opportunities = remember { repo.getOpportunities() }
    val projects = remember { repo.getProjects() }
    val achievements = remember { repo.getAchievements() }

    val publicAnnouncements = remember(announcements) { announcements.filterNot { it.isMembersOnly } }
    val memberAnnouncements = remember(announcements) { announcements.filter { it.isMembersOnly && !it.isArchived } }
    val publicEvents = remember(events) { events.filterNot { it.isMembersOnly } }
    val memberEvents = remember(events) { events.filter { it.isMembersOnly } }
    val registeredEvents = remember(events, registeredEventIds) { events.filter { it.id in registeredEventIds } }
    val savedEvents = remember(events, bookmarkedEventIds) { events.filter { it.id in bookmarkedEventIds } }
    val savedOpportunities = remember(opportunities, savedOpportunityIds) { opportunities.filter { it.id in savedOpportunityIds } }

    LaunchedEffect(effectiveIsDiceMember) {
        announcements = repo.getAnnouncements(effectiveIsDiceMember)
        notifications = repo.getNotifications(effectiveIsDiceMember)
    }

    BackHandler(enabled = backStack.size > 1 || activeTab != DiceTab.HOME) {
        if (backStack.size > 1) {
            pop()
        } else {
            switchTab(DiceTab.HOME)
        }
    }

    val navLayer: DiceRoute = if (isTopLevelTab) DiceRoute.Tab(DiceTab.HOME) else currentRoute

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = navLayer,
            transitionSpec = {
                val isPopping = (targetState is DiceRoute.Tab && initialState !is DiceRoute.Tab) ||
                    (backStack.size < lastStackSize)
                val isPushing = (targetState !is DiceRoute.Tab && initialState is DiceRoute.Tab) ||
                    (backStack.size > lastStackSize)

                when {
                    isPopping -> {
                        ((slideInHorizontally(tween(300, easing = SmoothEmphasizedEasing)) { -(it * 0.10f).toInt() } +
                            scaleIn(initialScale = 0.97f, animationSpec = tween(300, easing = SmoothEmphasizedEasing)) +
                            fadeIn(tween(220, easing = SmoothDecelEasing))) togetherWith
                            (slideOutHorizontally(tween(280, easing = SmoothEmphasizedEasing)) { (it * 0.28f).toInt() } +
                                fadeOut(tween(200)))).apply {
                            targetContentZIndex = -1f
                        }
                    }
                    isPushing -> {
                        ((slideInHorizontally(tween(320, easing = SmoothEmphasizedEasing)) { (it * 0.28f).toInt() } +
                            fadeIn(tween(240, easing = SmoothDecelEasing))) togetherWith
                            (slideOutHorizontally(tween(300, easing = SmoothEmphasizedEasing)) { -(it * 0.10f).toInt() } +
                                scaleOut(targetScale = 0.97f, animationSpec = tween(300, easing = SmoothEmphasizedEasing)) +
                                fadeOut(tween(200)))).apply {
                            targetContentZIndex = 1f
                        }
                    }
                    else -> {
                        fadeIn(tween(200, easing = SmoothDecelEasing)) togetherWith
                            fadeOut(tween(160))
                    }
                }
            },
            label = "DiceRouteTransition"
        ) { route ->
            when (route) {
                is DiceRoute.Tab -> {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = DiceBackground,
                        topBar = {
                            DiceTopBar(
                                hasUnreadNotifications = notifications.any { it.isUnread },
                                onSearchClick = { push(DiceRoute.Search) },
                                onNotificationClick = { push(DiceRoute.Notifications(openPrefs = false)) }
                            )
                        },
                        bottomBar = {
                            DiceBottomBar(
                                selectedTab = activeTab,
                                onTabSelected = { tab -> switchTab(tab) },
                                isDiceMember = effectiveIsDiceMember
                            )
                        }
                    ) { innerPadding ->
                        AnimatedContent(
                            targetState = activeTab,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            transitionSpec = {
                                val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                                (slideInHorizontally(tween(260, easing = SmoothEmphasizedEasing)) { dir * (it * 0.06f).toInt() } +
                                    scaleIn(initialScale = 0.985f, animationSpec = tween(260, easing = SmoothDecelEasing)) +
                                    fadeIn(tween(220, easing = SmoothDecelEasing))) togetherWith
                                    (slideOutHorizontally(tween(200, easing = SmoothEmphasizedEasing)) { -dir * (it * 0.04f).toInt() } +
                                        fadeOut(tween(150)))
                            },
                            label = "DiceTabTransition"
                        ) { tab ->
                            saveableStateHolder.SaveableStateProvider(tab.name) {
                                when (tab) {
                                DiceTab.HOME -> HomeScreen(
                                    profile = effectiveProfile,
                                    announcements = announcements,
                                    upcomingEvents = events,
                                    opportunities = opportunities,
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
                                        repo.saveReadAnnouncementIds(repo.loadReadAnnouncementIds() + item.id)
                                        push(DiceRoute.AnnouncementDetail(item.id))
                                    },
                                    onEventClick = { event -> push(DiceRoute.EventDetail(event.id)) },
                                    showQuickNav = appPreferences.showQuickNavOnHome
                                )
                                DiceTab.EVENTS -> EventsScreen(
                                    events = publicEvents,
                                    bookmarkedEventIds = bookmarkedEventIds,
                                    onToggleBookmark = { event ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val next = if (event.id in bookmarkedEventIds) {
                                            bookmarkedEventIds - event.id
                                        } else {
                                            bookmarkedEventIds + event.id
                                        }
                                        bookmarkedEventIds = next
                                        repo.saveBookmarkedEventIds(next)
                                    },
                                    onOpenCalendar = { push(DiceRoute.Calendar) },
                                    onOpenPastArchive = { push(DiceRoute.PastArchive) },
                                    onEventClick = { event -> push(DiceRoute.EventDetail(event.id)) }
                                )
                                DiceTab.EXPLORE -> {
                                    val now = System.currentTimeMillis()
                                    val activeOpps = opportunities.count { it.expiresAtMillis > now }
                                    val openProjects = projects.count { it.isOpenForApplications }
                                    val pastEvents = events.count { it.status == EventStatus.PAST }
                                    ExploreHubScreen(
                                        activeOpportunitiesCount = activeOpps,
                                        openProjectsCount = openProjects,
                                        achievementsCount = achievements.size,
                                        pastEventsCount = pastEvents,
                                        ideaSubmissionsCount = ideaSubmissions.size,
                                        onOpenOpportunities = { push(DiceRoute.OpportunitiesList) },
                                        onOpenProjects = { push(DiceRoute.ProjectsList) },
                                        onOpenAchievements = { push(DiceRoute.AchievementsList) },
                                        onOpenPastArchive = { push(DiceRoute.PastArchive) },
                                        onOpenIdeaBox = { push(DiceRoute.IdeaBox) },
                                        onOpenAnnouncements = { push(DiceRoute.AnnouncementsList) },
                                        onOpenWhatsAppQr = { push(DiceRoute.WhatsAppQr) }
                                    )
                                }
                                DiceTab.APPLY -> ApplyDiceScreen(
                                    profile = effectiveProfile,
                                    application = diceApplication,
                                    onSubmitApplication = { updated ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        diceApplication = updated
                                        repo.saveDiceApplication(updated)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("DICE application submitted!")
                                        }
                                    },
                                    onSimulateStatus = { status: ApplicationStatus ->
                                        val updated = diceApplication.copy(status = status)
                                        diceApplication = updated
                                        repo.saveDiceApplication(updated)
                                    },
                                    onOpenWhatsAppQr = { push(DiceRoute.WhatsAppQr) },
                                    memberAnnouncements = memberAnnouncements,
                                    memberEvents = memberEvents,
                                    onAnnouncementClick = { item ->
                                        announcements = announcements.map {
                                            if (it.id == item.id) it.copy(isUnread = false) else it
                                        }
                                        repo.saveReadAnnouncementIds(repo.loadReadAnnouncementIds() + item.id)
                                        push(DiceRoute.AnnouncementDetail(item.id))
                                    },
                                    onEventClick = { event -> push(DiceRoute.EventDetail(event.id)) }
                                )
                                DiceTab.PROFILE -> ProfileScreen(
                                    profile = effectiveProfile,
                                    applicationStatus = diceApplication.status,
                                    registeredEventsCount = profile.eventsRegistered + registeredEventIds.size,
                                    activePassesCount = registeredEventIds.size,
                                    savedEventsCount = bookmarkedEventIds.size,
                                    savedOpportunitiesCount = savedOpportunityIds.size,
                                    ideaSubmissionsCount = ideaSubmissions.size,
                                    onOpenEditProfile = { push(DiceRoute.EditProfile) },
                                    onOpenManageInterests = { push(DiceRoute.ManageInterests) },
                                    onOpenEventPasses = { push(DiceRoute.EventPasses) },
                                    onOpenSavedItems = { push(DiceRoute.SavedItems) },
                                    onOpenAppPreferences = { push(DiceRoute.AppPreferencesRoute) },
                                    onOpenAboutDice = { push(DiceRoute.AboutDice) },
                                    onOpenApplyDice = { switchTab(DiceTab.APPLY) },
                                    onOpenAchievements = { push(DiceRoute.AchievementsList) },
                                    onOpenCalendar = { push(DiceRoute.Calendar) },
                                    onOpenIdeaBox = { push(DiceRoute.IdeaBox) },
                                    onOpenNotificationPrefs = { push(DiceRoute.Notifications(openPrefs = true)) },
                                    onSignOutClick = onSignOut
                                )
                                }
                            }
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
                                    val next = if (isRegistered) {
                                        registeredEventIds - event.id
                                    } else {
                                        registeredEventIds + event.id
                                    }
                                    registeredEventIds = next
                                    repo.saveRegisteredEventIds(next)
                                },
                                onToggleBookmark = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val next = if (isBookmarked) {
                                        bookmarkedEventIds - event.id
                                    } else {
                                        bookmarkedEventIds + event.id
                                    }
                                    bookmarkedEventIds = next
                                    repo.saveBookmarkedEventIds(next)
                                },
                                onToggleReminder = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val next = !hasReminder
                                    val updated = if (next) reminderEventIds + event.id else reminderEventIds - event.id
                                    reminderEventIds = updated
                                    repo.saveReminderEventIds(updated)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (next) "Reminder set for ${event.title}" else "Reminder removed"
                                        )
                                    }
                                },
                                onSubmitFeedback = { fb ->
                                    val updated = eventFeedbacks + (event.id to fb)
                                    eventFeedbacks = updated
                                    repo.saveEventFeedbacks(updated)
                                    scope.launch { snackbarHostState.showSnackbar("Thank you for rating ${event.title}!") }
                                },
                                profile = effectiveProfile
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
                        announcements = publicAnnouncements,
                        onBackClick = { pop() },
                        onAnnouncementClick = { item ->
                            announcements = announcements.map {
                                if (it.id == item.id) it.copy(isUnread = false) else it
                            }
                            repo.saveReadAnnouncementIds(repo.loadReadAnnouncementIds() + item.id)
                            push(DiceRoute.AnnouncementDetail(item.id))
                        },
                        onMarkAllRead = {
                            announcements = announcements.map { it.copy(isUnread = false) }
                            repo.saveReadAnnouncementIds(announcements.map { it.id }.toSet())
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
                        val ach = achievements.find { it.id == route.id }
                        if (ach != null) {
                            AchievementDetailScreen(
                                achievement = ach,
                                onBackClick = { pop() }
                            )
                        }
                    }
                    DiceRoute.AchievementsList -> AchievementsScreen(
                        achievements = achievements,
                        onBackClick = { pop() },
                        onAchievementClick = { item -> push(DiceRoute.AchievementDetail(item.id)) }
                    )
                    is DiceRoute.OpportunityDetail -> {
                        val opp = opportunities.find { it.id == route.id }
                        if (opp != null) {
                            val isSaved = opp.id in savedOpportunityIds
                            OpportunityDetailScreen(
                                opportunity = opp,
                                isSaved = isSaved,
                                onBackClick = { pop() },
                                onToggleSave = {
                                    val updated = if (isSaved) {
                                        savedOpportunityIds - opp.id
                                    } else {
                                        savedOpportunityIds + opp.id
                                    }
                                    savedOpportunityIds = updated
                                    repo.saveSavedOpportunityIds(updated)
                                }
                            )
                        }
                    }
                    DiceRoute.OpportunitiesList -> OpportunitiesScreen(
                        opportunities = opportunities,
                        savedOpportunityIds = savedOpportunityIds,
                        onToggleSave = { opp ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val updated = if (opp.id in savedOpportunityIds) {
                                savedOpportunityIds - opp.id
                            } else {
                                savedOpportunityIds + opp.id
                            }
                            savedOpportunityIds = updated
                            repo.saveSavedOpportunityIds(updated)
                        },
                        onBackClick = { pop() },
                        onOpportunityClick = { opp -> push(DiceRoute.OpportunityDetail(opp.id)) }
                    )
                    DiceRoute.ProjectsList -> ProjectsScreen(
                        projects = projects,
                        appliedProjectIds = appliedProjectIds,
                        onBackClick = { pop() },
                        onApplyToProject = { project, _ ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val updated = appliedProjectIds + project.id
                            appliedProjectIds = updated
                            repo.saveAppliedProjectIds(updated)
                            scope.launch { snackbarHostState.showSnackbar("Applied to ${project.title}") }
                        }
                    )
                    DiceRoute.Search -> SearchDiscoveryScreen(
                        profile = effectiveProfile,
                        announcements = announcements,
                        events = events,
                        opportunities = opportunities,
                        achievements = achievements,
                        onBackClick = { pop() },
                        onAnnouncementClick = { item ->
                            announcements = announcements.map {
                                if (it.id == item.id) it.copy(isUnread = false) else it
                            }
                            repo.saveReadAnnouncementIds(repo.loadReadAnnouncementIds() + item.id)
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
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = event.id !in reminderEventIds
                            val updated = if (next) reminderEventIds + event.id else reminderEventIds - event.id
                            reminderEventIds = updated
                            repo.saveReminderEventIds(updated)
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
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val newItem = IdeaSubmission(
                                id = "IDB-${105 + ideaSubmissions.size}",
                                title = title,
                                description = description,
                                category = category,
                                status = IdeaSubmissionStatus.RECEIVED,
                                submittedAt = "Just now"
                            )
                            val updated = listOf(newItem) + ideaSubmissions
                            ideaSubmissions = updated
                            repo.saveIdeaSubmissions(updated)
                            newItem
                        }
                    )
                    DiceRoute.WhatsAppQr -> WhatsAppQrScreen(
                        onBackClick = { pop() }
                    )
                    DiceRoute.EditProfile -> EditProfileScreen(
                        profile = profile,
                        onBackClick = { pop() },
                        onSave = { fullName, dept, year, sem, club ->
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
                            pop()
                            scope.launch { snackbarHostState.showSnackbar("Profile updated") }
                        }
                    )
                    DiceRoute.ManageInterests -> ManageInterestsScreen(
                        currentInterests = profile.interests,
                        onBackClick = { pop() },
                        onSave = { updatedInterests ->
                            AuthRepository.updateInterests(updatedInterests)
                            onProfileChange(profile.copy(interests = updatedInterests))
                            pop()
                            scope.launch { snackbarHostState.showSnackbar("Interests updated") }
                        }
                    )
                    DiceRoute.EventPasses -> MyEventPassesScreen(
                        profile = effectiveProfile,
                        registeredEvents = registeredEvents,
                        onBackClick = { pop() },
                        onBrowseEvents = { switchTab(DiceTab.EVENTS) }
                    )
                    DiceRoute.SavedItems -> SavedItemsScreen(
                        savedEvents = savedEvents,
                        savedOpportunities = savedOpportunities,
                        onBackClick = { pop() },
                        onEventClick = { event -> push(DiceRoute.EventDetail(event.id)) },
                        onUnsaveEvent = { event ->
                            val next = bookmarkedEventIds - event.id
                            bookmarkedEventIds = next
                            repo.saveBookmarkedEventIds(next)
                        },
                        onOpportunityClick = { opp -> push(DiceRoute.OpportunityDetail(opp.id)) },
                        onUnsaveOpportunity = { opp ->
                            val next = savedOpportunityIds - opp.id
                            savedOpportunityIds = next
                            repo.saveSavedOpportunityIds(next)
                        },
                        onBrowseEvents = { switchTab(DiceTab.EVENTS) },
                        onBrowseOpportunities = { push(DiceRoute.OpportunitiesList) }
                    )
                    DiceRoute.AppPreferencesRoute -> AppPreferencesScreen(
                        appPreferences = appPreferences,
                        onBackClick = { pop() },
                        onUpdateAppPreferences = { updatedPrefs ->
                            onAppPreferencesChange(updatedPrefs)
                        }
                    )
                    DiceRoute.AboutDice -> AboutDiceScreen(
                        onBackClick = { pop() }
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
                            repo.saveReadNotificationIds(repo.loadReadNotificationIds() + notif.id)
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
                            repo.saveReadNotificationIds(notifications.map { it.id }.toSet())
                        },
                        onUpdatePreferences = { updated ->
                            notificationPreferences = updated
                            repo.saveNotificationPreferences(updated)
                        },
                        onPushStatusMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (isTopLevelTab) 76.dp else 16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DiceAppPreview() {
    DiceappTheme {
        DiceApp()
    }
}
