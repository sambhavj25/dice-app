package com.example.dice_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.Announcement
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.DiceApplication
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.DiceWordmarkLogo
import com.example.dice_app.ui.components.EventSummaryCard
import com.example.dice_app.ui.components.HazardBorderCard
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.DiceYellow
import com.example.dice_app.ui.theme.SpaceGroteskFamily

private val DICE_BRANCHES = listOf("CSE", "CSE-AIML", "CSE-AIFT", "ECE", "ME")

private val DICE_SEMESTERS = listOf(
    "Semester 1",
    "Semester 2",
    "Semester 3",
    "Semester 4",
    "Semester 5",
    "Semester 6",
    "Semester 7",
    "Semester 8"
)

private val DICE_TRACKS = listOf(
    "Robotics & Embedded",
    "IoT & Edge AI",
    "EV & Power Systems",
    "VLSI & FPGA Design",
    "AI / ML & Computer Vision",
    "Drones & Autonomous Systems",
    "3D Printing & Rapid Prototyping",
    "Assistive & Biomedical Tech",
    "Product Design & CAD",
    "Full-Stack & Cloud IoT"
)

@Composable
fun ApplyDiceScreen(
    profile: StudentProfile,
    application: DiceApplication,
    onSubmitApplication: (DiceApplication) -> Unit,
    onSimulateStatus: (ApplicationStatus) -> Unit,
    onOpenWhatsAppQr: () -> Unit = {},
    memberAnnouncements: List<Announcement> = emptyList(),
    memberEvents: List<DiceEvent> = emptyList(),
    onAnnouncementClick: (Announcement) -> Unit = {},
    onEventClick: (DiceEvent) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    var fullName by rememberSaveable {
        mutableStateOf(application.fullName.ifBlank { profile.name })
    }
    var rollNumber by rememberSaveable {
        mutableStateOf(application.rollNumber.ifBlank { profile.rollNumber })
    }
    var selectedBranch by rememberSaveable {
        mutableStateOf(
            DICE_BRANCHES.firstOrNull { it.equals(profile.department, ignoreCase = true) }
                ?: DICE_BRANCHES.first()
        )
    }
    var selectedSemester by rememberSaveable {
        mutableStateOf(
            DICE_SEMESTERS.firstOrNull { it.equals(profile.semester, ignoreCase = true) }
                ?: "Semester 4"
        )
    }
    var selectedTrack by rememberSaveable {
        mutableStateOf(
            DICE_TRACKS.firstOrNull { it == application.track } ?: DICE_TRACKS.first()
        )
    }
    var pitch by rememberSaveable { mutableStateOf(application.pitch) }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DiceBackground)
            .imePadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = if (profile.isDiceMember) "DICE Member Hub" else "Apply to DICE",
                    color = DiceInk,
                    fontSize = 24.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (profile.isDiceMember) {
                        "Verified lab member access · Exclusive notices, BOM & community"
                    } else {
                        "Join Chitkara's interdisciplinary hardware & research labs"
                    },
                    color = DiceMuted,
                    fontSize = 13.sp
                )
            }
        }

        if (profile.isDiceMember) {
            item {
                HazardBorderCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    borderWidth = 5.dp
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DiceWordmarkLogo(
                                onDarkSurface = true,
                                modifier = Modifier.height(26.dp)
                            )
                            DiceTagChip(
                                text = "ACTIVE MEMBER",
                                backgroundColor = Color(0xFFDCFCE7)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Welcome to DICE Lab, ${profile.firstName}",
                            color = Color(0xFFFAF8F4),
                            fontSize = 20.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${profile.memberTrack} · ${profile.department} (${profile.rollNumber})",
                            color = Color(0xFFFACC15),
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onOpenWhatsAppQr,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF1E7E48),
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Open DICE WhatsApp Group QR →",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            if (memberAnnouncements.isNotEmpty()) {
                item {
                    Text(
                        text = "Internal Lab Notices",
                        color = DiceInk,
                        fontSize = 17.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(memberAnnouncements.size, key = { idx -> memberAnnouncements[idx].id }) { idx ->
                    val notice = memberAnnouncements[idx]
                    DiceCard(onClick = { onAnnouncementClick(notice) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DiceTagChip(text = "Members Only")
                                DiceTagChip(text = notice.category.label, backgroundColor = Color(0xFFFEE2E2))
                            }
                            Text(
                                text = notice.timeAgo,
                                color = DiceMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = notice.title,
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = notice.description,
                            color = DiceMuted,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (notice.isUnread) "Unread · Open Notice →" else "Open Notice →",
                            color = DiceRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (memberEvents.isNotEmpty()) {
                item {
                    Text(
                        text = "Internal Lab Sessions",
                        color = DiceInk,
                        fontSize = 17.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(memberEvents.size, key = { idx -> memberEvents[idx].id }) { idx ->
                    val event = memberEvents[idx]
                    EventSummaryCard(
                        event = event,
                        onClick = { onEventClick(event) }
                    )
                }
            }

            item {
                DiceCard {
                    Text(
                        text = "Member Privileges Unlocked",
                        color = DiceInk,
                        fontSize = 16.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Exclusive DICE Members Only announcements & BOM notices\n• Internal hardware standups & mentor review schedules\n• Direct lab equipment & soldering bay access at Turing Block",
                        color = DiceMuted,
                        fontSize = 13.sp,
                        lineHeight = 21.sp
                    )
                }
            }
        } else {
        item {
            ApplicationStatusCard(
                status = application.status,
                onJoinWhatsapp = onOpenWhatsAppQr
            )
        }

        if (application.status == ApplicationStatus.NOT_APPLIED ||
            application.status == ApplicationStatus.REJECTED
        ) {
            item {
                DiceCard {
                    Text(
                        text = "Membership Application",
                        color = DiceInk,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FormFieldLabel("Full Name")
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; validationError = null },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = diceTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    FormFieldLabel("Roll Number")
                    OutlinedTextField(
                        value = rollNumber,
                        onValueChange = { rollNumber = it; validationError = null },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = diceTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            FormFieldLabel("Branch")
                            DiceDropdownField(
                                selectedValue = selectedBranch,
                                options = DICE_BRANCHES,
                                onSelect = {
                                    selectedBranch = it
                                    validationError = null
                                }
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            FormFieldLabel("Semester")
                            DiceDropdownField(
                                selectedValue = selectedSemester,
                                options = DICE_SEMESTERS,
                                onSelect = {
                                    selectedSemester = it
                                    validationError = null
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    FormFieldLabel("Preferred Lab Track")
                    DiceDropdownField(
                        selectedValue = selectedTrack,
                        options = DICE_TRACKS,
                        onSelect = {
                            selectedTrack = it
                            validationError = null
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    FormFieldLabel("What do you want to build at DICE?")
                    OutlinedTextField(
                        value = pitch,
                        onValueChange = { pitch = it; validationError = null },
                        placeholder = {
                            Text("Share past projects, skills, or hardware interests...", fontSize = 13.sp)
                        },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = diceTextFieldColors()
                    )

                    if (validationError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = validationError!!,
                            color = DiceRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            if (fullName.isBlank() || rollNumber.isBlank() || pitch.isBlank()) {
                                validationError = "Please complete all fields before submitting."
                            } else {
                                onSubmitApplication(
                                    application.copy(
                                        fullName = fullName.trim(),
                                        rollNumber = rollNumber.trim(),
                                        branchSemester = "$selectedBranch · $selectedSemester",
                                        track = selectedTrack,
                                        pitch = pitch.trim(),
                                        status = ApplicationStatus.PENDING
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DiceRed,
                            contentColor = DiceSurfaceElevated
                        )
                    ) {
                        Text(
                            text = "Submit Application",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            item {
                DiceCard {
                    Text(
                        text = "Submitted Details",
                        color = DiceInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${application.fullName} · ${application.rollNumber}",
                        color = DiceInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${application.branchSemester} · ${application.track}",
                        color = DiceMuted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    if (application.pitch.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = application.pitch,
                            color = DiceMuted,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }

                    if (application.status == ApplicationStatus.PENDING) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { onSimulateStatus(ApplicationStatus.ACCEPTED) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, DiceBorder)
                        ) {
                            Text(
                                text = "Preview Accepted State (Demo)",
                                color = DiceInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun ApplicationStatusCard(
    status: ApplicationStatus,
    onJoinWhatsapp: () -> Unit
) {
    val badgeColor = when (status) {
        ApplicationStatus.NOT_APPLIED -> DiceSurfaceElevated
        ApplicationStatus.PENDING -> DiceYellow
        ApplicationStatus.ACCEPTED -> Color(0xFFB7DFC3)
        ApplicationStatus.REJECTED -> Color(0xFFF1C0C0)
    }

    val statusDescription = when (status) {
        ApplicationStatus.NOT_APPLIED -> "Submit your application below to join a DICE lab track."
        ApplicationStatus.PENDING -> "Your application is under review by DICE faculty & leads."
        ApplicationStatus.ACCEPTED -> "Welcome to DICE! Join the official WhatsApp group for lab onboarding."
        ApplicationStatus.REJECTED -> "Please update your pitch or track preferences and re-apply."
    }

    DiceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Application Status",
                color = DiceInk,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            DiceTagChip(
                text = status.label,
                backgroundColor = badgeColor
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = statusDescription,
            color = DiceMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )

        if (status == ApplicationStatus.ACCEPTED) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onJoinWhatsapp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1E7E48),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Join DICE WhatsApp Group ↗",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun FormFieldLabel(text: String) {
    Text(
        text = text,
        color = DiceInk,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold
    )
    Spacer(modifier = Modifier.height(4.dp))
}

@Composable
private fun DiceDropdownField(
    selectedValue: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { expanded = true },
            shape = RoundedCornerShape(10.dp),
            color = DiceSurfaceElevated,
            border = BorderStroke(1.dp, DiceBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedValue,
                    color = DiceInk,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Select option",
                    tint = DiceMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = DiceSurfaceElevated
        ) {
            options.forEach { option ->
                val isSelected = option == selectedValue
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = if (isSelected) DiceRed else DiceInk,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun diceTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = DiceInk,
    unfocusedBorderColor = DiceBorder,
    focusedContainerColor = DiceSurfaceElevated,
    unfocusedContainerColor = DiceSurfaceElevated
)
