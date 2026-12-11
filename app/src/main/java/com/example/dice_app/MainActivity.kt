package com.example.dice_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.dice_app.auth.AuthRepository
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.DiceApplication
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.DiceSampleData
import com.example.dice_app.ui.components.DiceBottomBar
import com.example.dice_app.ui.components.DiceIntroOverlay
import com.example.dice_app.ui.components.DiceTab
import com.example.dice_app.ui.components.DiceTopBar
import com.example.dice_app.ui.screens.ApplyDiceScreen
import com.example.dice_app.ui.screens.EventDetailScreen
import com.example.dice_app.ui.screens.EventsScreen
import com.example.dice_app.ui.screens.HomeScreen
import com.example.dice_app.ui.screens.LoginScreen
import com.example.dice_app.ui.screens.ProfileScreen
import com.example.dice_app.ui.screens.ProjectsScreen
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceappTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
    var showIntro by rememberSaveable { mutableStateOf(true) }
    var isLoggedIn by rememberSaveable { mutableStateOf(AuthRepository.currentUserEmail() != null) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!isLoggedIn) {
            LoginScreen(
                onLoginSuccess = { isLoggedIn = true }
            )
        } else {
            DiceApp(
                onSignOut = {
                    AuthRepository.signOut()
                    isLoggedIn = false
                }
            )
        }

        if (showIntro) {
            DiceIntroOverlay(
                onFinished = { showIntro = false }
            )
        }
    }
}

@Composable
fun DiceApp(
    onSignOut: () -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableStateOf(DiceTab.HOME) }
    var selectedEventId by rememberSaveable { mutableStateOf<String?>(null) }
    var registeredEventIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var appliedProjectIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var diceApplication by remember { mutableStateOf(DiceApplication()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val events = DiceSampleData.events
    val selectedEvent: DiceEvent? = selectedEventId?.let { id ->
        events.find { it.id == id }
    }

    BackHandler(enabled = selectedEvent != null) {
        selectedEventId = null
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DiceBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (selectedEvent == null) {
                DiceTopBar(
                    hasUnreadNotifications = DiceSampleData.announcements.any { it.isUnread },
                    onNotificationClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar("You have ${DiceSampleData.announcements.size} announcements")
                        }
                    }
                )
            }
        },
        bottomBar = {
            DiceBottomBar(
                selectedTab = if (selectedEvent != null) DiceTab.EVENTS else selectedTab,
                onTabSelected = { tab ->
                    selectedEventId = null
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
            if (selectedEvent != null) {
                val isRegistered = selectedEvent.id in registeredEventIds
                EventDetailScreen(
                    event = selectedEvent,
                    isRegistered = isRegistered,
                    onBackClick = { selectedEventId = null },
                    onToggleRegister = {
                        registeredEventIds = if (isRegistered) {
                            registeredEventIds - selectedEvent.id
                        } else {
                            registeredEventIds + selectedEvent.id
                        }
                    },
                    onShareClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Share link ready for ${selectedEvent.title}")
                        }
                    }
                )
            } else {
                when (selectedTab) {
                    DiceTab.HOME -> HomeScreen(
                        profile = DiceSampleData.profile,
                        announcements = DiceSampleData.announcements,
                        upcomingEvents = events,
                        onSeeAllEventsClick = { selectedTab = DiceTab.EVENTS },
                        onEventClick = { event -> selectedEventId = event.id }
                    )
                    DiceTab.EVENTS -> EventsScreen(
                        events = events,
                        onEventClick = { event -> selectedEventId = event.id }
                    )
                    DiceTab.APPLY -> ApplyDiceScreen(
                        profile = DiceSampleData.profile,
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
                        profile = DiceSampleData.profile,
                        applicationStatus = diceApplication.status,
                        registeredEventsCount = DiceSampleData.profile.eventsRegistered + registeredEventIds.size,
                        onOpenApplyDice = { selectedTab = DiceTab.APPLY },
                        onEventPassesClick = {
                            scope.launch { snackbarHostState.showSnackbar("Event passes coming soon") }
                        },
                        onLabBookingsClick = {
                            scope.launch { snackbarHostState.showSnackbar("Lab bookings coming soon") }
                        },
                        onSignOutClick = onSignOut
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
