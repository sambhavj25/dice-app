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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.example.dice_app.model.ApplicationStatus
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: StudentProfile,
    applicationStatus: ApplicationStatus,
    registeredEventsCount: Int,
    onOpenApplyDice: () -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenIdeaBox: () -> Unit = {},
    onOpenNotificationPrefs: () -> Unit = {},
    onEventPassesClick: () -> Unit = {},
    onLabBookingsClick: () -> Unit = {},
    onSignOutClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showSignOutDialog by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DiceBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Profile",
                color = DiceInk,
                fontSize = 24.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )
        }

        item {
            DiceCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DiceYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.initials,
                            color = DiceInk,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = profile.name,
                                color = DiceInk,
                                fontSize = 16.sp,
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
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileStatCard(
                    value = registeredEventsCount.toString(),
                    label = "Events registered",
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    value = profile.activeProjects.toString(),
                    label = "Active projects",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DiceSurface,
                border = BorderStroke(1.dp, DiceBorder)
            ) {
                Column {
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
                        trailingText = "14 Wins",
                        onClick = onOpenAchievements,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Star,
                        title = "My Schedule & Calendar",
                        onClick = onOpenCalendar,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Info,
                        title = "IdeaBox · Ideas & Feedback",
                        onClick = onOpenIdeaBox,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Info,
                        title = "Notification Preferences",
                        onClick = onOpenNotificationPrefs,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Star,
                        title = "My event passes",
                        onClick = onEventPassesClick,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Build,
                        title = "Lab equipment bookings",
                        onClick = onLabBookingsClick,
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

        if (profile.interests.isNotEmpty()) {
            item {
                DiceCard {
                    Text(
                        text = "Selected Interests",
                        color = DiceInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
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
                    text = "Sign out",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = DiceSurfaceElevated,
            title = {
                Text(
                    text = "Sign out of DICE?",
                    color = DiceInk,
                    fontSize = 18.sp,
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
                    Text("Sign out")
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
        Row(verticalAlignment = Alignment.CenterVertically) {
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
        if (trailingText != null) {
            Text(
                text = trailingText,
                color = DiceMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        } else if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = DiceMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
