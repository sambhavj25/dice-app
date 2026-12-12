package com.example.dice_app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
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
import com.example.dice_app.auth.AuthRepository
import com.example.dice_app.auth.ThemeMode
import com.example.dice_app.data.DiceRepositoryProvider
import com.example.dice_app.data.SupabaseDiceRepository
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.EventStatus
import com.example.dice_app.model.IdeaSubmission
import com.example.dice_app.model.IdeaSubmissionStatus
import com.example.dice_app.model.NotificationType
import com.example.dice_app.viewmodel.DiceUiState
import com.example.dice_app.viewmodel.DiceViewModel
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceYellow
import com.example.dice_app.ui.theme.DiceappTheme
import kotlinx.coroutines.launch

private val GPayEmphasizedDecel = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

class MainActivity : ComponentActivity() {
    private val diceViewModel: DiceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                splashScreenView.remove()
            }
        }
        AuthRepository.init(applicationContext)
        DiceRepositoryProvider.current = SupabaseDiceRepository
        DiceRepositoryProvider.current.init(applicationContext)
        enableEdgeToEdge()
        requestMaxRefreshRate()
        setContent {
            DiceAppRoot(viewModel = diceViewModel)
        }
    }

    private fun requestMaxRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val activeDisplay = display ?: return
            val currentMode = activeDisplay.mode
            val highestMode = activeDisplay.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
            if (highestMode != null && highestMode.modeId != currentMode.modeId) {
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = highestMode.modeId
                }
            }
        }
    }
}

@Composable
fun DiceAppRoot(viewModel: DiceViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var showIntro by rememberSaveable { mutableStateOf(uiState.appPreferences.playIntroOnLaunch) }
    var onboardingStep by rememberSaveable { mutableStateOf(0) }

    var draftRollNumber by rememberSaveable { mutableStateOf("") }
    var draftEmail by rememberSaveable { mutableStateOf("") }
    var draftFullName by rememberSaveable { mutableStateOf("") }
    var draftDepartment by rememberSaveable { mutableStateOf<String?>(null) }
    var draftYear by rememberSaveable { mutableStateOf<String?>(null) }
    var draftSemester by rememberSaveable { mutableStateOf<String?>(null) }
    var draftResidenceType by rememberSaveable { mutableStateOf<String?>(null) }

    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (uiState.appPreferences.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    DiceappTheme(darkTheme = useDarkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.activeEmail == null -> {
                LoginScreen(
                    onLoginSuccess = { email ->
                        draftEmail = if (email.endsWith("@chitkara.edu.in")) email else ""
                        onboardingStep = 0
                        viewModel.onLoginSuccess(email)
                    }
                )
            }
            !uiState.isOnboarded -> {
                AnimatedContent(
                    targetState = onboardingStep,
                    transitionSpec = {
                        val forward = targetState > initialState
                        if (forward) {
                            (slideInHorizontally(tween(240, easing = GPayEmphasizedDecel)) { (it * 0.12f).toInt() } +
                                fadeIn(tween(200, easing = GPayEmphasizedDecel))) togetherWith
                                (slideOutHorizontally(tween(240, easing = GPayEmphasizedDecel)) { -(it * 0.06f).toInt() } +
                                    fadeOut(tween(180, easing = GPayEmphasizedDecel)))
                        } else {
                            (slideInHorizontally(tween(240, easing = GPayEmphasizedDecel)) { -(it * 0.06f).toInt() } +
                                fadeIn(tween(200, easing = GPayEmphasizedDecel))) togetherWith
                                (slideOutHorizontally(tween(240, easing = GPayEmphasizedDecel)) { (it * 0.12f).toInt() } +
                                    fadeOut(tween(180, easing = GPayEmphasizedDecel)))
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
                                viewModel.setActiveEmail(null)
                                onboardingStep = 0
                            },
                            onContinue = { roll, email ->
                                draftRollNumber = roll
                                draftEmail = email
                                viewModel.setActiveEmail(email)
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
                            initialSemester = draftSemester,
                            initialResidenceType = draftResidenceType,
                            onBack = { onboardingStep = 2 },
                            onContinue = { dept, year, sem, residence ->
                                draftDepartment = dept
                                draftYear = year
                                draftSemester = sem
                                draftResidenceType = residence
                                onboardingStep = 4
                            }
                        )
                        else -> InterestSelectionScreen(
                            initialInterests = emptyList(),
                            onBack = { onboardingStep = 3 },
                            onComplete = { interests ->
                                viewModel.completeOnboarding(
                                    email = draftEmail,
                                    fullName = draftFullName,
                                    rollNumber = draftRollNumber,
                                    department = draftDepartment ?: "CSE",
                                    academicYear = draftYear ?: "2nd Year",
                                    semester = draftSemester ?: "Semester 1",
                                    residenceType = draftResidenceType ?: "Day Scholar",
                                    interests = interests
                                )
                            }
                        )
                    }
                }
            }
            else -> {
                DiceApp(
                    uiState = uiState,
                    viewModel = viewModel,
                    onSignOut = {
                        viewModel.signOut()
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
    uiState: DiceUiState = DiceUiState(isLoading = false),
    viewModel: DiceViewModel? = null,
    onSignOut: () -> Unit = {}
) {
    var backStack by remember { mutableStateOf<List<DiceRoute>>(listOf(DiceRoute.Tab(DiceTab.HOME))) }
    var lastStackSize by remember { mutableIntStateOf(1) }

    val currentRoute = backStack.last()
    val isTopLevelTab = currentRoute is DiceRoute.Tab
    val activeTab = (backStack.firstOrNull() as? DiceRoute.Tab)?.tab ?: DiceTab.HOME

    if (uiState.appConfig.maintenanceMode) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DiceBackground)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "MAINTENANCE MODE",
                    color = DiceRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "DICE Lab App Paused",
                    color = DiceInk,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = uiState.appConfig.maintenanceMessage,
                    color = DiceMuted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Support: ${uiState.appConfig.contactEmail}",
                    color = DiceMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { viewModel?.refresh() },
                    colors = ButtonDefaults.buttonColors(containerColor = DiceRed)
                ) {
                    Text("Check Status", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        return
    }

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

    val profile = uiState.studentProfile
    val appPreferences = uiState.appPreferences
    val effectiveIsDiceMember = uiState.effectiveIsDiceMember
    val effectiveProfile = uiState.effectiveProfile

    val announcements = uiState.announcements
    val registeredEventIds = uiState.registeredEventIds
    val bookmarkedEventIds = uiState.bookmarkedEventIds
    val reminderEventIds = uiState.reminderEventIds
    val eventFeedbacks = uiState.eventFeedbacks
    val appliedProjectIds = uiState.appliedProjectIds
    val diceApplication = uiState.diceApplication
    val savedOpportunityIds = uiState.savedOpportunityIds
    val ideaSubmissions = uiState.ideaSubmissions
    val notifications = uiState.notifications
    val notificationPreferences = uiState.notificationPreferences

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveableStateHolder = rememberSaveableStateHolder()
    val events = uiState.events
    val opportunities = uiState.opportunities
    val projects = uiState.projects
    val achievements = uiState.achievements

    val publicAnnouncements = uiState.publicAnnouncements
    val memberAnnouncements = uiState.memberAnnouncements
    val publicEvents = uiState.publicEvents
    val memberEvents = uiState.memberEvents
    val registeredEvents = uiState.registeredEvents
    val savedEvents = uiState.savedEvents
    val savedOpportunities = uiState.savedOpportunities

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
                        ((slideInHorizontally(tween(250, easing = GPayEmphasizedDecel)) { -(it * 0.06f).toInt() } +
                            fadeIn(tween(160, easing = GPayEmphasizedDecel))) togetherWith
                            (slideOutHorizontally(tween(250, easing = GPayEmphasizedDecel)) { (it * 0.12f).toInt() } +
                                fadeOut(tween(180, easing = GPayEmphasizedDecel)))).apply {
                            targetContentZIndex = -1f
                        }
                    }
                    isPushing -> {
                        ((slideInHorizontally(tween(250, easing = GPayEmphasizedDecel)) { (it * 0.12f).toInt() } +
                            fadeIn(tween(200, easing = GPayEmphasizedDecel))) togetherWith
                            (slideOutHorizontally(tween(250, easing = GPayEmphasizedDecel)) { -(it * 0.06f).toInt() } +
                                fadeOut(tween(200, easing = GPayEmphasizedDecel)))).apply {
                            targetContentZIndex = 1f
                        }
                    }
                    else -> {
                        fadeIn(tween(180, easing = GPayEmphasizedDecel)) togetherWith
                            fadeOut(tween(150, easing = GPayEmphasizedDecel))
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
                            Column {
                                DiceTopBar(
                                    hasUnreadNotifications = notifications.any { it.isUnread },
                                    onSearchClick = { push(DiceRoute.Search) },
                                    onNotificationClick = { push(DiceRoute.Notifications(openPrefs = false)) }
                                )
                                if (uiState.appConfig.bannerEnabled && uiState.appConfig.bannerText.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(DiceYellow)
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = uiState.appConfig.bannerText,
                                            color = androidx.compose.ui.graphics.Color(0xFF111113),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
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
                                (fadeIn(tween(180, easing = GPayEmphasizedDecel)) +
                                    scaleIn(initialScale = 0.992f, animationSpec = tween(180, easing = GPayEmphasizedDecel))) togetherWith
                                    fadeOut(tween(150, easing = GPayEmphasizedDecel))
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
                                        viewModel?.markAnnouncementRead(item.id)
                                        push(DiceRoute.AnnouncementDetail(item.id))
                                    },
                                    onEventClick = { event -> push(DiceRoute.EventDetail(event.id)) },
                                    showQuickNav = appPreferences.showQuickNavOnHome,
                                    isLoading = uiState.isLoading,
                                    isRefreshing = uiState.isRefreshing,
                                    errorMessage = uiState.errorMessage,
                                    onRefresh = { viewModel?.refresh() }
                                )
                                DiceTab.EVENTS -> EventsScreen(
                                    events = publicEvents,
                                    bookmarkedEventIds = bookmarkedEventIds,
                                    onToggleBookmark = { event ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel?.toggleEventBookmark(event.id)
                                    },
                                    onOpenCalendar = { push(DiceRoute.Calendar) },
                                    onOpenPastArchive = { push(DiceRoute.PastArchive) },
                                    onEventClick = { event -> push(DiceRoute.EventDetail(event.id)) },
                                    isLoading = uiState.isLoading,
                                    isRefreshing = uiState.isRefreshing,
                                    errorMessage = uiState.errorMessage,
                                    onRefresh = { viewModel?.refresh() }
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
                                        viewModel?.submitDiceApplication(updated)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("DICE application submitted!")
                                        }
                                    },
                                    onSimulateStatus = { status: ApplicationStatus ->
                                        viewModel?.simulateDiceApplicationStatus(status)
                                    },
                                    onOpenWhatsAppQr = { push(DiceRoute.WhatsAppQr) },
                                    memberAnnouncements = memberAnnouncements,
                                    memberEvents = memberEvents,
                                    onAnnouncementClick = { item ->
                                        viewModel?.markAnnouncementRead(item.id)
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
                                    viewModel?.toggleEventRegistration(event.id)
                                },
                                onToggleBookmark = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel?.toggleEventBookmark(event.id)
                                },
                                onToggleReminder = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val next = viewModel?.toggleEventReminder(event.id) ?: !hasReminder
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (next) "Reminder set for ${event.title}" else "Reminder removed"
                                        )
                                    }
                                },
                                onSubmitFeedback = { fb ->
                                    viewModel?.submitEventFeedback(event.id, fb)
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
                                    viewModel?.toggleAnnouncementArchive(item.id)
                                    pop()
                                }
                            )
                        }
                    }
                    DiceRoute.AnnouncementsList -> AnnouncementsScreen(
                        announcements = publicAnnouncements,
                        onBackClick = { pop() },
                        onAnnouncementClick = { item ->
                            viewModel?.markAnnouncementRead(item.id)
                            push(DiceRoute.AnnouncementDetail(item.id))
                        },
                        onMarkAllRead = {
                            viewModel?.markAllAnnouncementsRead()
                        },
                        isLoading = uiState.isLoading,
                        isRefreshing = uiState.isRefreshing,
                        errorMessage = uiState.errorMessage,
                        onRefresh = { viewModel?.refresh() }
                    )
                    is DiceRoute.PastEventDetail -> {
                        val event = events.find { it.id == route.id }
                        if (event != null) {
                            PastEventDetailScreen(
                                event = event,
                                submittedFeedback = eventFeedbacks[event.id],
                                onBackClick = { pop() },
                                onSubmitFeedback = { fb ->
                                    viewModel?.submitEventFeedback(event.id, fb)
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
                                    viewModel?.toggleOpportunitySave(opp.id)
                                }
                            )
                        }
                    }
                    DiceRoute.OpportunitiesList -> OpportunitiesScreen(
                        opportunities = opportunities,
                        savedOpportunityIds = savedOpportunityIds,
                        onToggleSave = { opp ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel?.toggleOpportunitySave(opp.id)
                        },
                        onBackClick = { pop() },
                        onOpportunityClick = { opp -> push(DiceRoute.OpportunityDetail(opp.id)) },
                        isLoading = uiState.isLoading,
                        isRefreshing = uiState.isRefreshing,
                        errorMessage = uiState.errorMessage,
                        onRefresh = { viewModel?.refresh() }
                    )
                    DiceRoute.ProjectsList -> ProjectsScreen(
                        projects = projects,
                        appliedProjectIds = appliedProjectIds,
                        onBackClick = { pop() },
                        onApplyToProject = { project, _ ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel?.applyToProject(project.id)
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
                            viewModel?.markAnnouncementRead(item.id)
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
                            val next = viewModel?.toggleEventReminder(event.id) ?: (event.id !in reminderEventIds)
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
                            viewModel?.submitIdea(title, description, category)
                                ?: IdeaSubmission(
                                    id = "IDB-${105 + ideaSubmissions.size}",
                                    title = title,
                                    description = description,
                                    category = category,
                                    status = IdeaSubmissionStatus.RECEIVED,
                                    submittedAt = "Just now"
                                )
                        }
                    )
                    DiceRoute.WhatsAppQr -> WhatsAppQrScreen(
                        onBackClick = { pop() }
                    )
                    DiceRoute.EditProfile -> EditProfileScreen(
                        profile = profile,
                        onBackClick = { pop() },
                        onSave = { fullName, dept, year, sem, residenceType, club ->
                            viewModel?.updatePermittedProfile(fullName, dept, year, sem, residenceType, club)
                            pop()
                            scope.launch { snackbarHostState.showSnackbar("Profile updated") }
                        }
                    )
                    DiceRoute.ManageInterests -> ManageInterestsScreen(
                        currentInterests = profile.interests,
                        onBackClick = { pop() },
                        onSave = { updatedInterests ->
                            viewModel?.updateInterests(updatedInterests)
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
                            viewModel?.toggleEventBookmark(event.id)
                        },
                        onOpportunityClick = { opp -> push(DiceRoute.OpportunityDetail(opp.id)) },
                        onUnsaveOpportunity = { opp ->
                            viewModel?.toggleOpportunitySave(opp.id)
                        },
                        onBrowseEvents = { switchTab(DiceTab.EVENTS) },
                        onBrowseOpportunities = { push(DiceRoute.OpportunitiesList) }
                    )
                    DiceRoute.AppPreferencesRoute -> AppPreferencesScreen(
                        appPreferences = appPreferences,
                        onBackClick = { pop() },
                        onUpdateAppPreferences = { updatedPrefs ->
                            viewModel?.updateAppPreferences(updatedPrefs)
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
                            viewModel?.markNotificationRead(notif.id)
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
                            viewModel?.markAllNotificationsRead()
                        },
                        onUpdatePreferences = { updated ->
                            viewModel?.updateNotificationPreferences(updated)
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
