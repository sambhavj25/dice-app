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
import com.example.dice_app.ui.components.DiceWordmarkLogo
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceStripeGold
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.DiceYellow
import com.example.dice_app.ui.theme.SpaceGroteskFamily
import com.example.dice_app.ui.theme.isDiceDarkTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: StudentProfile,
    applicationStatus: ApplicationStatus,
    registeredEventsCount: Int,
    activePassesCount: Int = 0,
    savedEventsCount: Int,
    savedOpportunitiesCount: Int,
    ideaSubmissionsCount: Int,
    onOpenEditProfile: () -> Unit = {},
    onOpenManageInterests: () -> Unit = {},
    onOpenEventPasses: () -> Unit = {},
    onOpenSavedItems: () -> Unit = {},
    onOpenAppPreferences: () -> Unit = {},
    onOpenAboutDice: () -> Unit = {},
    onOpenApplyDice: () -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    onOpenCalendar: () -> Unit = {},
    onOpenIdeaBox: () -> Unit = {},
    onOpenNotificationPrefs: () -> Unit = {},
    onSignOutClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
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
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = DiceYellow,
                        border = BorderStroke(1.dp, DiceInk.copy(alpha = 0.14f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = profile.initials,
                                color = if (isDiceDarkTheme) DiceStripeGold else Color(0xFF111113),
                                fontSize = 20.sp,
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name,
                            color = DiceInk,
                            fontSize = 18.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${profile.rollNumber} · ${profile.program}",
                            color = DiceMuted,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenEditProfile),
                        shape = RoundedCornerShape(10.dp),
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

                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (profile.isDiceMember) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DiceYellow,
                            border = BorderStroke(
                                1.dp,
                                if (isDiceDarkTheme) DiceStripeGold.copy(alpha = 0.35f)
                                else Color(0xFF111113).copy(alpha = 0.15f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                DiceWordmarkLogo(
                                    modifier = Modifier.height(15.dp),
                                    onDarkSurface = isDiceDarkTheme
                                )
                                Text(
                                    text = "Member",
                                    color = if (isDiceDarkTheme) DiceStripeGold else Color(0xFF111113),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.2.sp
                                )
                            }
                        }
                    } else if (profile.isIdentityVerified) {
                        DiceTagChip(
                            text = "Verified",
                            backgroundColor = Color(0xFFDCFCE7)
                        )
                    }
                    if (profile.residenceType.isNotBlank()) {
                        DiceTagChip(text = profile.residenceType)
                    }
                    if (profile.club.isNotBlank()) {
                        DiceTagChip(text = profile.club)
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    thickness = 1.dp,
                    color = DiceBorder
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${profile.academicYear} · ${profile.semester}",
                        color = DiceInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = profile.campus,
                        color = DiceMuted,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = profile.email,
                    color = DiceMuted,
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace
                )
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
                            .clickable(onClick = onOpenManageInterests)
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
                shape = RoundedCornerShape(16.dp),
                color = DiceSurface,
                border = BorderStroke(1.dp, DiceBorder)
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Outlined.DateRange,
                        title = "My Event Passes",
                        trailingText = "$activePassesCount active",
                        onClick = onOpenEventPasses,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Star,
                        title = "Saved Events & Opportunities",
                        trailingText = "$totalSaved saved",
                        onClick = onOpenSavedItems,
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
                shape = RoundedCornerShape(16.dp),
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
                        onClick = onOpenAppPreferences,
                        showArrow = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = DiceBorder)
                    ProfileMenuRow(
                        icon = Icons.Outlined.Info,
                        title = "About DICE",
                        trailingText = "v1.0",
                        onClick = onOpenAboutDice,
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

    // Logout Confirmation Dialog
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
        modifier = rowModifier.padding(horizontal = 16.dp, vertical = 14.dp),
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
