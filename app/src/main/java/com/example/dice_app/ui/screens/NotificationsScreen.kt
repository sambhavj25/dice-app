package com.example.dice_app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.DiceNotification
import com.example.dice_app.model.NotificationPreferences
import com.example.dice_app.model.NotificationType
import com.example.dice_app.notifications.DiceNotificationHelper
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.HazardStripeBar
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

private enum class InboxFilter(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    ALERTS("Alerts"),
    DEADLINES("Deadlines"),
    EVENTS("Events")
}

@Composable
fun NotificationsScreen(
    notifications: List<DiceNotification>,
    preferences: NotificationPreferences,
    initialShowPreferences: Boolean = false,
    onBackClick: () -> Unit,
    onNotificationClick: (DiceNotification) -> Unit,
    onMarkAllRead: () -> Unit,
    onUpdatePreferences: (NotificationPreferences) -> Unit,
    onPushStatusMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showPreferences by rememberSaveable { mutableStateOf(initialShowPreferences) }
    var activeFilter by rememberSaveable { mutableStateOf(InboxFilter.ALL) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            DiceNotificationHelper.showLocalNotification(
                context,
                "DICE · Chitkara CUIET",
                "Push notifications are enabled for announcements & event alerts."
            )
            onPushStatusMessage("Test push notification sent!")
        } else {
            onPushStatusMessage("Notification permission denied.")
        }
    }

    val unreadCount = notifications.count { it.isUnread }
    val filteredNotifications = remember(notifications, activeFilter) {
        when (activeFilter) {
            InboxFilter.ALL -> notifications
            InboxFilter.UNREAD -> notifications.filter { it.isUnread }
            InboxFilter.ALERTS -> notifications.filter { it.type == NotificationType.ALERT || it.type == NotificationType.ANNOUNCEMENT }
            InboxFilter.DEADLINES -> notifications.filter { it.type == NotificationType.DEADLINE }
            InboxFilter.EVENTS -> notifications.filter { it.type == NotificationType.EVENT || it.type == NotificationType.REMINDER }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DiceBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            HazardStripeBar()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    text = "Notifications",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                if (!showPreferences && unreadCount > 0) {
                    TextButton(onClick = onMarkAllRead) {
                        Text(
                            text = "Mark read",
                            color = DiceRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(38.dp))
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column {
                    Text(
                        text = if (showPreferences) "Notification Preferences" else "Notification Inbox",
                        color = DiceInk,
                        fontSize = 23.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (showPreferences) {
                            "Choose which push and in-app alerts you receive."
                        } else {
                            "$unreadCount unread · Alerts, reminders & deadlines"
                        },
                        color = DiceMuted,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NotifModeChip(
                            label = "Inbox ($unreadCount)",
                            selected = !showPreferences,
                            onClick = { showPreferences = false }
                        )
                        NotifModeChip(
                            label = "Preferences",
                            selected = showPreferences,
                            onClick = { showPreferences = true }
                        )
                    }
                }
            }

            if (!showPreferences) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InboxFilter.entries.forEach { filter ->
                            val isSelected = filter == activeFilter
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { activeFilter = filter },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) DiceInk else DiceSurface,
                                border = if (isSelected) null else BorderStroke(1.dp, DiceBorder)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text(
                                        text = filter.label,
                                        color = if (isSelected) DiceSurfaceElevated else DiceInk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredNotifications.isEmpty()) {
                    item {
                        DiceCard {
                            Text(
                                text = "You're all caught up",
                                color = DiceInk,
                                fontSize = 15.sp,
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "No notifications match this filter.",
                                color = DiceMuted,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    items(filteredNotifications, key = { it.id }) { notif ->
                        NotificationItemCard(
                            notification = notif,
                            onClick = { onNotificationClick(notif) }
                        )
                    }
                }
            } else {
                item {
                    DiceCard {
                        PreferenceToggleRow(
                            title = "Push Notifications",
                            subtitle = "Enable system push alerts on this device",
                            checked = preferences.pushEnabled,
                            onCheckedChange = { onUpdatePreferences(preferences.copy(pushEnabled = it)) }
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                        PreferenceToggleRow(
                            title = "New Announcements",
                            subtitle = "Official DICE lab notices and pinned updates",
                            checked = preferences.newAnnouncements,
                            onCheckedChange = { onUpdatePreferences(preferences.copy(newAnnouncements = it)) }
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                        PreferenceToggleRow(
                            title = "New Events",
                            subtitle = "Workshops, hackathons, and lab sessions",
                            checked = preferences.newEvents,
                            onCheckedChange = { onUpdatePreferences(preferences.copy(newEvents = it)) }
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                        PreferenceToggleRow(
                            title = "Opportunity Deadline Reminders",
                            subtitle = "Alerts before internships, grants & trials close",
                            checked = preferences.opportunityDeadlines,
                            onCheckedChange = { onUpdatePreferences(preferences.copy(opportunityDeadlines = it)) }
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                        PreferenceToggleRow(
                            title = "Event Reminders",
                            subtitle = "Reminders for saved & registered events",
                            checked = preferences.eventReminders,
                            onCheckedChange = { onUpdatePreferences(preferences.copy(eventReminders = it)) }
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                        PreferenceToggleRow(
                            title = "Cancellation & Venue Change Alerts",
                            subtitle = "Urgent schedule or room updates",
                            checked = preferences.cancellationAndVenueAlerts,
                            onCheckedChange = { onUpdatePreferences(preferences.copy(cancellationAndVenueAlerts = it)) }
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            if (!preferences.pushEnabled) {
                                onPushStatusMessage("Enable Push Notifications above first.")
                            } else if (!DiceNotificationHelper.hasNotificationPermission(context) &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                            ) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val sent = DiceNotificationHelper.showLocalNotification(
                                    context,
                                    "DICE · Embedded AI Workshop",
                                    "Reminder: 18 Dec at 10:00 AM in Turing Block Lab 204."
                                )
                                onPushStatusMessage(
                                    if (sent) "Test push notification sent!" else "Enable notifications in Android Settings."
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
                            text = "Send Test Push Notification",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    notification: DiceNotification,
    onClick: () -> Unit
) {
    val badgeBg = when (notification.type) {
        NotificationType.ALERT -> Color(0xFFFEE2E2)
        NotificationType.DEADLINE -> Color(0xFFFEF3C7)
        NotificationType.ANNOUNCEMENT -> DiceYellow
        NotificationType.EVENT -> Color(0xFFDCFCE7)
        NotificationType.REMINDER -> DiceBackground
    }
    DiceCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DiceTagChip(text = notification.type.label, backgroundColor = badgeBg)
            Text(
                text = notification.timeAgo,
                color = DiceMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (notification.isUnread) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(DiceStripeGold)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = notification.title,
                color = DiceInk,
                fontSize = 15.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = notification.message,
            color = DiceMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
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
            Text(
                text = title,
                color = DiceInk,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = DiceMuted,
                fontSize = 12.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DiceSurfaceElevated,
                checkedTrackColor = DiceRed
            )
        )
    }
}

@Composable
private fun NotifModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) DiceRed else DiceSurface,
        border = if (selected) null else BorderStroke(1.dp, DiceBorder)
    ) {
        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)) {
            Text(
                text = label,
                color = if (selected) DiceSurfaceElevated else DiceInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
