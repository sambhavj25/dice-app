package com.example.dice_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.auth.AppPreferences
import com.example.dice_app.auth.ThemeMode
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.DiceOpportunity
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceEmptyStateCard
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.DiceWordmarkLogo
import com.example.dice_app.ui.components.EventPassDialog
import com.example.dice_app.ui.components.EventSummaryCard
import com.example.dice_app.ui.components.HazardBorderCard
import com.example.dice_app.ui.components.HazardStripeBar
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.DiceYellow
import com.example.dice_app.ui.theme.SpaceGroteskFamily

private val SUB_PROFILE_DEPTS = listOf("CSE", "CSE-AIML", "CSE-AIFT", "ECE", "ME")
private val SUB_PROFILE_YEAR_SEMESTERS = mapOf(
    "1st Year" to listOf("Semester 1", "Semester 2"),
    "2nd Year" to listOf("Semester 3", "Semester 4"),
    "3rd Year" to listOf("Semester 5", "Semester 6"),
    "4th Year" to listOf("Semester 7", "Semester 8")
)
private val SUB_ALL_SEMESTERS = listOf(
    "Semester 1", "Semester 2", "Semester 3", "Semester 4",
    "Semester 5", "Semester 6", "Semester 7", "Semester 8"
)
private val SUB_RESIDENCE_TYPES = listOf("Day Scholar", "Hosteller")
private val SUB_ALL_INTERESTS = listOf(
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

@Composable
private fun ProfileSubPageScaffold(
    title: String,
    onBackClick: () -> Unit,
    showHazardStrip: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DiceBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            if (showHazardStrip) {
                HazardStripeBar()
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onBackClick),
                    shape = RoundedCornerShape(10.dp),
                    color = DiceSurfaceElevated,
                    border = BorderStroke(1.dp, DiceBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = DiceInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(38.dp))
            }
        }
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(
    profile: StudentProfile,
    onBackClick: () -> Unit,
    onSave: (fullName: String, department: String, academicYear: String, semester: String, residenceType: String, club: String) -> Unit
) {
    var nameInput by rememberSaveable { mutableStateOf(profile.name) }
    var deptInput by rememberSaveable { mutableStateOf(profile.department) }
    var yearInput by rememberSaveable { mutableStateOf(profile.academicYear) }
    var semesterInput by rememberSaveable { mutableStateOf(profile.semester) }
    var residenceInput by rememberSaveable { mutableStateOf(profile.residenceType.ifBlank { "Day Scholar" }) }
    var clubInput by rememberSaveable { mutableStateOf(profile.club) }
    val availableSemesters = SUB_PROFILE_YEAR_SEMESTERS[yearInput] ?: SUB_ALL_SEMESTERS

    ProfileSubPageScaffold(title = "Edit Profile", onBackClick = onBackClick) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiceCard {
                Text(
                    text = "Verified University Identity",
                    color = DiceInk,
                    fontSize = 14.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Roll No. ${profile.rollNumber} and ${profile.email} are university-verified and locked.",
                    color = DiceMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }

            DiceCard {
                Text("Full Name", color = DiceInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DiceInk,
                        unfocusedBorderColor = DiceBorder,
                        focusedContainerColor = DiceSurfaceElevated,
                        unfocusedContainerColor = DiceSurfaceElevated
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("Department / Branch", color = DiceInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SUB_PROFILE_DEPTS.forEach { dept ->
                        SubPageChip(label = dept, selected = dept == deptInput) { deptInput = dept }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Academic Year", color = DiceInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SUB_PROFILE_YEAR_SEMESTERS.keys.forEach { yr ->
                        SubPageChip(label = yr, selected = yr == yearInput) {
                            yearInput = yr
                            val valid = SUB_PROFILE_YEAR_SEMESTERS[yr].orEmpty()
                            if (semesterInput !in valid) {
                                semesterInput = valid.firstOrNull() ?: semesterInput
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Semester", color = DiceInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableSemesters.forEach { sem ->
                        SubPageChip(label = sem, selected = sem == semesterInput) { semesterInput = sem }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("Accommodation", color = DiceInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SUB_RESIDENCE_TYPES.forEach { res ->
                        SubPageChip(label = res, selected = res == residenceInput) { residenceInput = res }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text("DICE Club / Guild", color = DiceInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = clubInput,
                    onValueChange = { clubInput = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DiceInk,
                        unfocusedBorderColor = DiceBorder,
                        focusedContainerColor = DiceSurfaceElevated,
                        unfocusedContainerColor = DiceSurfaceElevated
                    )
                )
            }

            Button(
                onClick = {
                    if (nameInput.trim().length >= 2) {
                        onSave(
                            nameInput.trim(),
                            deptInput,
                            yearInput,
                            semesterInput.ifBlank { profile.semester },
                            residenceInput,
                            clubInput.ifBlank { profile.club }
                        )
                    }
                },
                enabled = nameInput.trim().length >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiceRed,
                    contentColor = DiceSurfaceElevated
                )
            ) {
                Text("Save Changes", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManageInterestsScreen(
    currentInterests: List<String>,
    onBackClick: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    var draftInterests by remember { mutableStateOf(currentInterests.toSet()) }

    ProfileSubPageScaffold(title = "Manage Interests", onBackClick = onBackClick) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = "Personalize Your DICE Feed",
                    color = DiceInk,
                    fontSize = 22.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select at least 2 technical domains (${draftInterests.size} selected).",
                    color = DiceMuted,
                    fontSize = 13.sp
                )
            }

            DiceCard {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SUB_ALL_INTERESTS.forEach { item ->
                        val selected = item in draftInterests
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    draftInterests = if (selected) draftInterests - item else draftInterests + item
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) DiceInk else DiceSurfaceElevated,
                            border = if (selected) null else BorderStroke(1.dp, DiceBorder)
                        ) {
                            Text(
                                text = item,
                                color = if (selected) DiceSurfaceElevated else DiceInk,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(draftInterests.toList()) },
                enabled = draftInterests.size >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiceRed,
                    contentColor = DiceSurfaceElevated
                )
            ) {
                Text("Save Interests", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private enum class SavedTabFilter(val label: String) {
    ALL("All"),
    EVENTS("Events"),
    OPPORTUNITIES("Opportunities")
}

@Composable
fun SavedItemsScreen(
    savedEvents: List<DiceEvent>,
    savedOpportunities: List<DiceOpportunity>,
    onBackClick: () -> Unit,
    onEventClick: (DiceEvent) -> Unit,
    onUnsaveEvent: (DiceEvent) -> Unit,
    onOpportunityClick: (DiceOpportunity) -> Unit,
    onUnsaveOpportunity: (DiceOpportunity) -> Unit,
    onBrowseEvents: () -> Unit,
    onBrowseOpportunities: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf(SavedTabFilter.ALL) }

    val showEvents = filter == SavedTabFilter.ALL || filter == SavedTabFilter.EVENTS
    val showOpps = filter == SavedTabFilter.ALL || filter == SavedTabFilter.OPPORTUNITIES
    val isEmpty = (if (showEvents) savedEvents.size else 0) + (if (showOpps) savedOpportunities.size else 0) == 0

    ProfileSubPageScaffold(title = "Saved Items", onBackClick = onBackClick) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SavedTabFilter.entries.forEach { tab ->
                        SubPageChip(label = tab.label, selected = tab == filter) { filter = tab }
                    }
                }
            }

            if (isEmpty) {
                item {
                    DiceEmptyStateCard(
                        title = "Nothing saved here yet",
                        message = "Tap ★ on any event or opportunity card to bookmark it for quick access.",
                        actionLabel = if (filter == SavedTabFilter.OPPORTUNITIES) "Explore Opportunities" else "Browse Events",
                        onAction = {
                            if (filter == SavedTabFilter.OPPORTUNITIES) onBrowseOpportunities() else onBrowseEvents()
                        }
                    )
                }
            } else {
                if (showEvents && savedEvents.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Events (${savedEvents.size})",
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(savedEvents, key = { "saved-evt-${it.id}" }) { event ->
                        EventSummaryCard(
                            event = event,
                            isBookmarked = true,
                            onToggleBookmark = { onUnsaveEvent(event) },
                            onClick = { onEventClick(event) }
                        )
                    }
                }

                if (showOpps && savedOpportunities.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Opportunities (${savedOpportunities.size})",
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(savedOpportunities, key = { "saved-opp-${it.id}" }) { opp ->
                        DiceCard(onClick = { onOpportunityClick(opp) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DiceTagChip(text = opp.category.label)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = opp.deadline,
                                        color = DiceMuted,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "★",
                                        color = DiceRed,
                                        fontSize = 16.sp,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onUnsaveOpportunity(opp) }
                                            .padding(horizontal = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = opp.title,
                                color = DiceInk,
                                fontSize = 15.sp,
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = opp.organization, color = DiceMuted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyEventPassesScreen(
    profile: StudentProfile,
    registeredEvents: List<DiceEvent>,
    onBackClick: () -> Unit,
    onBrowseEvents: () -> Unit
) {
    var activePassEvent by remember { mutableStateOf<DiceEvent?>(null) }

    ProfileSubPageScaffold(title = "My Event Passes", onBackClick = onBackClick) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Registered Passes",
                        color = DiceInk,
                        fontSize = 22.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Show your DICE Event Pass at the lab or Exploretorium check-in desk.",
                        color = DiceMuted,
                        fontSize = 13.sp
                    )
                }
            }

            if (registeredEvents.isEmpty()) {
                item {
                    DiceEmptyStateCard(
                        title = "No active event passes",
                        message = "Register for any upcoming DICE workshop, hackathon, or seminar to generate your pass here.",
                        actionLabel = "Browse Upcoming Events",
                        onAction = onBrowseEvents
                    )
                }
            } else {
                items(registeredEvents, key = { "pass-${it.id}" }) { event ->
                    DiceCard(onClick = { activePassEvent = event }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DiceTagChip(text = "CONFIRMED PASS", backgroundColor = Color(0xFFDCFCE7))
                            Text(
                                text = event.shortDateTime,
                                color = DiceMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = event.title,
                            color = DiceInk,
                            fontSize = 16.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = event.venue, color = DiceMuted, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Open Event Pass →",
                            color = DiceRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    activePassEvent?.let { event ->
        EventPassDialog(
            event = event,
            profile = profile,
            onDismiss = { activePassEvent = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppPreferencesScreen(
    appPreferences: AppPreferences,
    onBackClick: () -> Unit,
    onUpdateAppPreferences: (AppPreferences) -> Unit
) {
    ProfileSubPageScaffold(title = "App Preferences", onBackClick = onBackClick) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DiceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "App Theme",
                            color = DiceInk,
                            fontSize = 14.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = appPreferences.themeMode.label,
                            color = DiceMuted,
                            fontSize = 12.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DiceBackground,
                        border = BorderStroke(1.dp, DiceBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                ThemeMode.SYSTEM to "Device theme",
                                ThemeMode.DARK to "Dark theme",
                                ThemeMode.LIGHT to "Light theme"
                            ).forEach { (mode, desc) ->
                                val selected = appPreferences.themeMode == mode
                                Surface(
                                    modifier = Modifier
                                        .size(width = 42.dp, height = 34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .semantics { contentDescription = desc }
                                        .clickable {
                                            onUpdateAppPreferences(appPreferences.copy(themeMode = mode))
                                        },
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (selected) DiceInk else Color.Transparent
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        ThemeModeIcon(
                                            mode = mode,
                                            tint = if (selected) DiceSurfaceElevated else DiceMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DiceCard {
                Text(
                    text = "Experience & Navigation",
                    color = DiceInk,
                    fontSize = 14.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                PreferenceToggleRow(
                    title = "Play DICE Intro Animation",
                    subtitle = "Show signature 3D logo animation on app launch",
                    checked = appPreferences.playIntroOnLaunch,
                    onCheckedChange = {
                        onUpdateAppPreferences(appPreferences.copy(playIntroOnLaunch = it))
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = DiceBorder)
                PreferenceToggleRow(
                    title = "Show Quick Navigation",
                    subtitle = "Display quick shortcut tiles on the Home Dashboard",
                    checked = appPreferences.showQuickNavOnHome,
                    onCheckedChange = {
                        onUpdateAppPreferences(appPreferences.copy(showQuickNavOnHome = it))
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 1.dp, color = DiceBorder)
                PreferenceToggleRow(
                    title = "Preview DICE Member Mode",
                    subtitle = "Test DICE Member-only notices, events & lab view before backend is wired",
                    checked = appPreferences.previewDiceMemberMode,
                    onCheckedChange = {
                        onUpdateAppPreferences(appPreferences.copy(previewDiceMemberMode = it))
                    }
                )
            }
        }
    }
}

@Composable
fun AboutDiceScreen(
    onBackClick: () -> Unit
) {
    val uriHandler = LocalUriHandler.current

    ProfileSubPageScaffold(
        title = "About DICE",
        onBackClick = onBackClick,
        showHazardStrip = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HazardBorderCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderWidth = 5.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    DiceWordmarkLogo(
                        onDarkSurface = true,
                        modifier = Modifier.height(34.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Department of Interdisciplinary Courses in Engineering",
                        color = Color(0xFFFAF8F4),
                        fontSize = 18.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 23.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Chitkara University, Rajpura Campus (Punjab)",
                        color = Color(0xFFFACC15),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            DiceCard {
                Text(
                    text = "Mission & Lab Culture",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "DICE at Chitkara University empowers undergraduate students across CSE, CSE-AIML, CSE-AIFT, ECE, and ME to build real hardware prototypes, file patents, secure research grants, and compete in national hackathons.",
                    color = DiceMuted,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            DiceCard {
                Text(
                    text = "Campus Lab Spaces",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Turing Block (Labs 101, 108, 204)\n• Picasso Block (VLSI & FPGA Lab 302)\n• Exploretorium Hall & DICE Arena",
                    color = DiceMuted,
                    fontSize = 13.sp,
                    lineHeight = 21.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "App Version 1.0 (2026) · Team Runtime",
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            OutlinedButton(
                onClick = { uriHandler.openUri("https://sehjalsaxena.github.io/dice-website/") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DiceBorder)
            ) {
                Text(
                    text = "Visit Official DICE Website ↗",
                    color = DiceInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = DiceInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = DiceMuted, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = DiceSurfaceElevated, checkedTrackColor = DiceRed)
        )
    }
}

@Composable
private fun SubPageChip(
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun ThemeModeIcon(
    mode: ThemeMode,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        when (mode) {
            ThemeMode.SYSTEM -> {
                val left = size.width * 0.24f
                val top = size.height * 0.10f
                val w = size.width * 0.52f
                val h = size.height * 0.80f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
                    style = stroke
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.42f, size.height * 0.78f),
                    end = Offset(size.width * 0.58f, size.height * 0.78f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            ThemeMode.DARK -> {
                val path = Path().apply {
                    val cx = size.width * 0.52f
                    val cy = size.height * 0.50f
                    val r = size.minDimension * 0.36f
                    moveTo(cx + r * 0.15f, cy - r * 0.92f)
                    cubicTo(
                        cx - r * 0.85f, cy - r * 0.80f,
                        cx - r * 0.85f, cy + r * 0.85f,
                        cx + r * 0.25f, cy + r * 0.92f
                    )
                    cubicTo(
                        cx + r * 0.65f, cy + r * 0.92f,
                        cx + r * 0.95f, cy + r * 0.65f,
                        cx + r * 0.98f, cy + r * 0.35f
                    )
                    cubicTo(
                        cx + r * 0.30f, cy + r * 0.55f,
                        cx - r * 0.10f, cy - r * 0.15f,
                        cx + r * 0.15f, cy - r * 0.92f
                    )
                    close()
                }
                drawPath(path = path, color = tint, style = stroke)
            }
            ThemeMode.LIGHT -> {
                val center = Offset(size.width / 2f, size.height / 2f)
                val r = size.minDimension * 0.21f
                drawCircle(color = tint, radius = r, center = center, style = stroke)
                val innerR = size.minDimension * 0.34f
                val outerR = size.minDimension * 0.45f
                for (i in 0 until 8) {
                    val rad = Math.toRadians((i * 45).toDouble())
                    val cos = kotlin.math.cos(rad).toFloat()
                    val sin = kotlin.math.sin(rad).toFloat()
                    drawLine(
                        color = tint,
                        start = Offset(center.x + innerR * cos, center.y + innerR * sin),
                        end = Offset(center.x + outerR * cos, center.y + outerR * sin),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
