package com.example.dice_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.auth.AppPreferences
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.DiceWordmarkLogo
import com.example.dice_app.ui.components.EventPassDialog
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.DiceYellow
import com.example.dice_app.ui.theme.SpaceGroteskFamily
import com.example.dice_app.ui.theme.isDiceDarkTheme

private val PROFILE_DEPTS = listOf("CSE", "CSE-AIML", "CSE-AIFT", "ECE", "ME")
private val PROFILE_YEARS = listOf(
    "1st Year" to "Semester 2",
    "2nd Year" to "Semester 4",
    "3rd Year" to "Semester 6",
    "4th Year" to "Semester 8"
)
private val ALL_INTERESTS = listOf(
    "Embedded Systems",
    "Robotics & Drones",
    "Edge AI & Vision",
    "IoT & LoRaWAN",
    "EV & Power Systems",
    "VLSI & FPGA",
    "3D Printing & CAD",
    "Assistive Tech",
    "Hackathons",
    "Patent & Grants"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: StudentProfile,
    applicationStatus: ApplicationStatus,
    registeredEventsCount: Int,
    registeredEvents: List<DiceEvent> = emptyList(),
    savedEventsCount: Int,
    savedOpportunitiesCount: Int,
    ideaSubmissionsCount: Int,
    appPreferences: AppPreferences,
    onUpdateProfile: (fullName: String, department: String, academicYear: String, semester: String, club: String) -> Unit,
    onUpdateInterests: (List<String>) -> Unit,
    onUpdateAppPreferences: (AppPreferences) -> Unit,
    onOpenEvents: () -> Unit = {},
    onOpenApplyDice: () -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenOpportunities: () -> Unit = {},
    onOpenIdeaBox: () -> Unit = {},
    onOpenNotificationPrefs: () -> Unit = {},
    onSignOutClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showInterestsDialog by remember { mutableStateOf(false) }
    var showSavedDialog by remember { mutableStateOf(false) }
    var showPassesDialog by remember { mutableStateOf(false) }
    var activePassEvent by remember { mutableStateOf<DiceEvent?>(null) }
    var showAppPrefsDialog by remember { mutableStateOf(false) }
    var showAboutDiceDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val totalSaved = savedEventsCount + savedOpportunitiesCount

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DiceBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Profile & Settings",
                color = DiceInk,
                fontSize = 24.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )
        }

        // Student Information Card
        item {
            DiceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DiceYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.initials,
                            color = DiceInk,
                            fontSize = 18.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = profile.name,
                                color = DiceInk,
                                fontSize = 16.sp,
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold
                            )
                            if (profile.isIdentityVerified) {
                                DiceTagChip(
                                    text = "Verified",
                                    backgroundColor = Color(0xFFDCFCE7)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${profile.rollNumber} · ${profile.program}",
                            color = DiceMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${profile.academicYear} · ${profile.semester} · ${profile.club}",
                            color = DiceMuted,
                            fontSize = 12.sp
                        )
                        Text(
                            text = profile.email,
                            color = DiceMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { showEditDialog = true },
                        shape = RoundedCornerShape(9.dp),
                        color = DiceBackground,
                        border = BorderStroke(1.dp, DiceBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Edit Profile",
                                tint = DiceInk,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStatCard(
                    value = registeredEventsCount.toString(),
                    label = "Events",
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    value = totalSaved.toString(),
                    label = "Saved",
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    value = ideaSubmissionsCount.toString(),
                    label = "IdeaBox",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Manage Interests Card
        item {
            DiceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Interests",
                        color = DiceInk,
                        fontSize = 14.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Manage",
                        color = DiceRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { showInterestsDialog = true }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    profile.interests.forEach { interest ->
                        DiceTagChip(text = interest)
                    }
                }
            }
        }

        // Activity & Saved Section
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DiceSurface,
                border = BorderStroke(1.dp, DiceBorder)
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Outlined.DateRange,
                        title = "My Event Passes",
                        trailingText = "${registeredEvents.size} active",
                        onClick = { showPassesDialog = true },
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Star,
                        title = "Saved Events & Opportunities",
                        trailingText = "$totalSaved saved",
                        onClick = { showSavedDialog = true },
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Info,
                        title = "My IdeaBox Submissions",
                        trailingText = "$ideaSubmissionsCount items",
                        onClick = onOpenIdeaBox,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.DateRange,
                        title = "My Schedule & Calendar",
                        onClick = onOpenCalendar,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Star,
                        title = "DICE Membership",
                        trailingText = applicationStatus.label,
                        onClick = onOpenApplyDice,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Star,
                        title = "DICE Hall of Fame",
                        trailingText = "19+ Events",
                        onClick = onOpenAchievements,
                        showArrow = true
                    )
                }
            }
        }

        // Settings & About DICE Section
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DiceSurface,
                border = BorderStroke(1.dp, DiceBorder)
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Notification Settings",
                        onClick = onOpenNotificationPrefs,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Build,
                        title = "App Preferences",
                        onClick = { showAppPrefsDialog = true },
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Info,
                        title = "About DICE",
                        trailingText = "v1.0",
                        onClick = { showAboutDiceDialog = true },
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Info,
                        title = profile.campus,
                        trailingText = profile.curriculumTag,
                        onClick = null,
                        showArrow = false
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showSignOutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, DiceBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = DiceSurface,
                    contentColor = DiceRed
                )
            ) {
                Text(
                    text = "Logout",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    // 1. Edit Permitted Profile Details Dialog
    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(profile.name) }
        var deptInput by remember { mutableStateOf(profile.department) }
        var yearInput by remember { mutableStateOf(profile.academicYear) }
        var clubInput by remember { mutableStateOf(profile.club) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = DiceSurfaceElevated,
            title = {
                Text(
                    text = "Edit Profile Details",
                    color = DiceInk,
                    fontSize = 18.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Roll No. ${profile.rollNumber} and ${profile.email} are university-verified and locked.",
                        color = DiceMuted,
                        fontSize = 11.sp
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Department", color = DiceInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PROFILE_DEPTS.forEach { d ->
                            DialogChip(label = d, selected = d == deptInput) { deptInput = d }
                        }
                    }
                    Text("Academic Year", color = DiceInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PROFILE_YEARS.forEach { (yr, _) ->
                            DialogChip(label = yr, selected = yr == yearInput) { yearInput = yr }
                        }
                    }
                    OutlinedTextField(
                        value = clubInput,
                        onValueChange = { clubInput = it },
                        label = { Text("DICE Club / Guild") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.trim().length >= 2) {
                            val sem = PROFILE_YEARS.find { it.first == yearInput }?.second ?: profile.semester
                            onUpdateProfile(nameInput.trim(), deptInput, yearInput, sem, clubInput.ifBlank { profile.club })
                            showEditDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DiceRed, contentColor = DiceSurfaceElevated)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = DiceMuted)
                }
            }
        )
    }

    // 2. Manage Interests Dialog
    if (showInterestsDialog) {
        var draftInterests by remember { mutableStateOf(profile.interests.toSet()) }
        AlertDialog(
            onDismissRequest = { showInterestsDialog = false },
            containerColor = DiceSurfaceElevated,
            title = {
                Text(
                    text = "Manage Interests",
                    color = DiceInk,
                    fontSize = 18.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select at least 2 domains:", color = DiceMuted, fontSize = 12.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ALL_INTERESTS.forEach { item ->
                            val selected = item in draftInterests
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        draftInterests = if (selected) draftInterests - item else draftInterests + item
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) DiceYellow else DiceSurface,
                                border = BorderStroke(1.dp, if (selected) DiceInk else DiceBorder)
                            ) {
                                Text(
                                    text = if (selected) "✓ $item" else item,
                                    color = DiceInk,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (draftInterests.size >= 2) {
                            onUpdateInterests(draftInterests.toList())
                            showInterestsDialog = false
                        }
                    },
                    enabled = draftInterests.size >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = DiceRed, contentColor = DiceSurfaceElevated)
                ) {
                    Text("Update")
                }
            },
            dismissButton = {
                TextButton(onClick = { showInterestsDialog = false }) {
                    Text("Cancel", color = DiceMuted)
                }
            }
        )
    }

    // 3. Saved Events & Opportunities Summary Dialog
    if (showSavedDialog) {
        AlertDialog(
            onDismissRequest = { showSavedDialog = false },
            containerColor = DiceSurfaceElevated,
            title = {
                Text(
                    text = "Saved Items",
                    color = DiceInk,
                    fontSize = 18.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("You have $savedEventsCount saved event(s) and $savedOpportunitiesCount saved opportunity(ies).", color = DiceMuted, fontSize = 13.sp)
                    OutlinedButton(
                        onClick = {
                            showSavedDialog = false
                            onOpenCalendar()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Saved Events ($savedEventsCount)", color = DiceInk)
                    }
                    OutlinedButton(
                        onClick = {
                            showSavedDialog = false
                            onOpenOpportunities()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Saved Opportunities ($savedOpportunitiesCount)", color = DiceInk)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSavedDialog = false }) {
                    Text("Close", color = DiceRed, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // 3b. My Event Passes Dialog
    if (showPassesDialog) {
        AlertDialog(
            onDismissRequest = { showPassesDialog = false },
            containerColor = DiceSurfaceElevated,
            title = {
                Text(
                    text = "My Event Passes",
                    color = DiceInk,
                    fontSize = 18.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (registeredEvents.isEmpty()) {
                        Text(
                            text = "You haven't registered for any upcoming events yet. Register for an event to unlock your DICE Event Pass.",
                            color = DiceMuted,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                        OutlinedButton(
                            onClick = {
                                showPassesDialog = false
                                onOpenEvents()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Browse Upcoming Events", color = DiceInk)
                        }
                    } else {
                        registeredEvents.forEach { event ->
                            OutlinedButton(
                                onClick = {
                                    showPassesDialog = false
                                    activePassEvent = event
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = event.title,
                                        color = DiceInk,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${event.shortDateTime} · ${event.venue}",
                                        color = DiceMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPassesDialog = false }) {
                    Text("Close", color = DiceRed, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    activePassEvent?.let { passEvent ->
        EventPassDialog(
            event = passEvent,
            profile = profile,
            onDismiss = { activePassEvent = null }
        )
    }

    // 4. App Preferences Dialog
    if (showAppPrefsDialog) {
        AlertDialog(
            onDismissRequest = { showAppPrefsDialog = false },
            containerColor = DiceSurfaceElevated,
            title = {
                Text(
                    text = "App Preferences",
                    color = DiceInk,
                    fontSize = 18.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Play DICE Intro Animation", color = DiceInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Show signature logo animation on app launch", color = DiceMuted, fontSize = 12.sp)
                        }
                        Switch(
                            checked = appPreferences.playIntroOnLaunch,
                            onCheckedChange = {
                                onUpdateAppPreferences(appPreferences.copy(playIntroOnLaunch = it))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = DiceSurfaceElevated, checkedTrackColor = DiceRed)
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Show Quick Navigation", color = DiceInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Display quick shortcuts on Home Dashboard", color = DiceMuted, fontSize = 12.sp)
                        }
                        Switch(
                            checked = appPreferences.showQuickNavOnHome,
                            onCheckedChange = {
                                onUpdateAppPreferences(appPreferences.copy(showQuickNavOnHome = it))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = DiceSurfaceElevated, checkedTrackColor = DiceRed)
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Obsidian Dark Mode", color = DiceInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Use carbon zinc dark theme across the app", color = DiceMuted, fontSize = 12.sp)
                        }
                        Switch(
                            checked = appPreferences.darkMode,
                            onCheckedChange = {
                                onUpdateAppPreferences(appPreferences.copy(darkMode = it))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = DiceSurfaceElevated, checkedTrackColor = DiceRed)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppPrefsDialog = false }) {
                    Text("Done", color = DiceRed, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // 5. About DICE Dialog
    if (showAboutDiceDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDiceDialog = false },
            containerColor = DiceSurfaceElevated,
            title = {
                DiceWordmarkLogo(
                    onDarkSurface = isDiceDarkTheme,
                    modifier = Modifier.height(34.dp)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Department of Interdisciplinary Courses in Engineering",
                        color = DiceInk,
                        fontSize = 14.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "DICE at Chitkara University (CUIET, Rajpura) empowers undergraduate students to build hardware prototypes, file patents, and collaborate across CSE, ECE, ME, and AI.",
                        color = DiceMuted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = "Labs: Turing Block (101, 108, 204) · Picasso Block · Exploretorium\nVersion: 1.0 (2026)",
                        color = DiceMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDiceDialog = false }) {
                    Text("Close", color = DiceRed, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // 6. Logout Confirmation Dialog
    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = DiceSurfaceElevated,
            title = {
                Text(
                    text = "Logout of DICE?",
                    color = DiceInk,
                    fontSize = 18.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "You will need to sign in again with your @chitkara.edu.in account.",
                    color = DiceMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        onSignOutClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiceRed,
                        contentColor = DiceSurfaceElevated
                    )
                ) {
                    Text("Logout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel", color = DiceMuted)
                }
            }
        )
    }
}

@Composable
private fun DialogChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) DiceInk else DiceSurface,
        border = if (selected) null else BorderStroke(1.dp, DiceBorder)
    ) {
        Text(
            text = label,
            color = if (selected) DiceSurfaceElevated else DiceInk,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    DiceCard(modifier = modifier) {
        Text(
            text = value,
            color = DiceInk,
            fontSize = 22.sp,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = DiceMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    showArrow: Boolean,
    trailingText: String? = null,
    onClick: (() -> Unit)?
) {
    val rowModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    } else {
        Modifier.fillMaxWidth()
    }
    Row(
        modifier = rowModifier.padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DiceMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                color = DiceInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            if (showArrow) {
                if (trailingText != null) Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = DiceMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
