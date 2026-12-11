package com.example.dice_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.ApplicationStatus
import com.example.dice_app.model.DiceApplication
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.DiceYellow
import com.example.dice_app.ui.theme.SpaceGroteskFamily

private val DICE_TRACKS = listOf(
    "Robotics & Embedded",
    "IoT & Edge AI",
    "EV & Power Systems",
    "VLSI & Hardware"
)

@Composable
fun ApplyDiceScreen(
    profile: StudentProfile,
    application: DiceApplication,
    onSubmitApplication: (DiceApplication) -> Unit,
    onSimulateStatus: (ApplicationStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    var fullName by rememberSaveable {
        mutableStateOf(application.fullName.ifBlank { profile.name })
    }
    var rollNumber by rememberSaveable {
        mutableStateOf(application.rollNumber.ifBlank { profile.rollNumber })
    }
    var branchSemester by rememberSaveable {
        mutableStateOf(application.branchSemester.ifBlank { "${profile.program} · ${profile.semester}" })
    }
    var selectedTrack by rememberSaveable { mutableStateOf(application.track) }
    var pitch by rememberSaveable { mutableStateOf(application.pitch) }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DiceBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Apply to DICE",
                    color = DiceInk,
                    fontSize = 24.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Join Chitkara's interdisciplinary hardware & research labs",
                    color = DiceMuted,
                    fontSize = 13.sp
                )
            }
        }

        item {
            ApplicationStatusCard(
                status = application.status,
                onJoinWhatsapp = {
                    uriHandler.openUri(application.whatsappInviteUrl)
                }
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
                    FormFieldLabel("Branch & Semester")
                    OutlinedTextField(
                        value = branchSemester,
                        onValueChange = { branchSemester = it; validationError = null },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = diceTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    FormFieldLabel("Preferred Lab Track")
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DICE_TRACKS.forEach { track ->
                            val isSelected = track == selectedTrack
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedTrack = track },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) DiceInk else DiceSurfaceElevated,
                                border = if (isSelected) null else BorderStroke(1.dp, DiceBorder)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                                    Text(
                                        text = track,
                                        color = if (isSelected) DiceSurfaceElevated else DiceInk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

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
                                        branchSemester = branchSemester.trim(),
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
private fun diceTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = DiceInk,
    unfocusedBorderColor = DiceBorder,
    focusedContainerColor = DiceSurfaceElevated,
    unfocusedContainerColor = DiceSurfaceElevated
)
