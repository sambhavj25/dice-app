package com.example.dice_app.ui.screens

import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.DiceSampleData
import com.example.dice_app.model.EventFeedback
import com.example.dice_app.model.EventStatus
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.DiceWordmarkLogo
import com.example.dice_app.ui.components.EventPassDialog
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

@Composable
fun EventDetailScreen(
    event: DiceEvent,
    isRegistered: Boolean,
    isBookmarked: Boolean,
    hasReminder: Boolean,
    submittedFeedback: EventFeedback?,
    onBackClick: () -> Unit,
    onToggleRegister: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleReminder: () -> Unit,
    onSubmitFeedback: (EventFeedback) -> Unit,
    modifier: Modifier = Modifier,
    profile: StudentProfile = DiceSampleData.profile
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showPassDialog by rememberSaveable { mutableStateOf(false) }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailIconButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBackClick
                )
                Text(
                    text = "Event details",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleBookmark),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isBookmarked) DiceYellow else DiceSurfaceElevated,
                        border = BorderStroke(1.dp, DiceBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isBookmarked) "★" else "☆",
                                color = if (isBookmarked) DiceRed else DiceInk,
                                fontSize = 17.sp
                            )
                        }
                    }
                    DetailIconButton(
                        icon = Icons.Outlined.Share,
                        contentDescription = "Share",
                        onClick = {
                            val shareText = "${event.title}\n${event.fullDateTime}\n${event.venue}\nRegister: ${event.registrationUrl}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, event.title)
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share DICE Event"))
                        }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 6.dp, bottom = 32.dp)
        ) {
            EventPosterCard(event = event)
            Spacer(modifier = Modifier.height(14.dp))

            if (event.status == EventStatus.POSTPONED || event.status == EventStatus.CANCELLED) {
                EventStatusAlertBanner(
                    status = event.status,
                    note = event.statusNote ?: "Check DICE announcements for updated schedule."
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DiceTagChip(text = event.tag)
                if (event.isFeatured) {
                    DiceTagChip(text = "Featured", backgroundColor = Color(0xFFFEE2E2))
                }
                if (event.status == EventStatus.PAST) {
                    DiceTagChip(text = "Completed", backgroundColor = DiceSurface)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = event.title,
                color = DiceInk,
                fontSize = 22.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp,
                letterSpacing = (-0.3).sp
            )

            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DiceSurface,
                border = BorderStroke(1.dp, DiceBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    EventMetaRow(
                        icon = Icons.Outlined.DateRange,
                        label = "Date & time",
                        primary = event.fullDateTime,
                        secondary = null
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), thickness = 1.dp, color = DiceBorder)
                    EventMetaRow(
                        icon = Icons.Outlined.LocationOn,
                        label = "Venue",
                        primary = event.venue,
                        secondary = event.campus
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), thickness = 1.dp, color = DiceBorder)
                    EventMetaRow(
                        icon = Icons.Outlined.Person,
                        label = "Organizer",
                        primary = event.organizer,
                        secondary = null
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), thickness = 1.dp, color = DiceBorder)
                    EventMetaRow(
                        icon = Icons.Outlined.Info,
                        label = "Registration deadline",
                        primary = event.registrationDeadline,
                        secondary = null
                    )
                }
            }

            if (event.status != EventStatus.PAST && event.status != EventStatus.CANCELLED) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val calIntent = Intent(Intent.ACTION_INSERT).apply {
                                data = CalendarContract.Events.CONTENT_URI
                                putExtra(CalendarContract.Events.TITLE, event.title)
                                putExtra(CalendarContract.Events.EVENT_LOCATION, "${event.venue}, ${event.campus}")
                                putExtra(CalendarContract.Events.DESCRIPTION, event.aboutParagraphs.joinToString("\n\n"))
                                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.startTimeMillis)
                                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endTimeMillis)
                            }
                            context.startActivity(calIntent)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DiceBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DiceSurface,
                            contentColor = DiceInk
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Google Calendar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onToggleReminder,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (hasReminder) DiceInk else DiceBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (hasReminder) DiceYellow else DiceSurface,
                            contentColor = DiceInk
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (hasReminder) "Reminder Set ✓" else "Remind Me",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "About this event",
                color = DiceInk,
                fontSize = 16.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            event.aboutParagraphs.forEachIndexed { index, paragraph ->
                Text(
                    text = paragraph,
                    color = DiceMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                if (index < event.aboutParagraphs.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (event.status == EventStatus.PAST) {
                Spacer(modifier = Modifier.height(18.dp))
                EventFeedbackCard(
                    submittedFeedback = submittedFeedback,
                    onSubmitFeedback = onSubmitFeedback
                )
            } else {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleRegister()
                        uriHandler.openUri(event.registrationUrl)
                    },
                    enabled = event.status != EventStatus.CANCELLED,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRegistered) DiceInk else DiceRed,
                        contentColor = DiceSurfaceElevated
                    )
                ) {
                    Text(
                        text = when {
                            event.status == EventStatus.CANCELLED -> "Registration Closed (Cancelled)"
                            isRegistered -> "Registered · Open Form ↗"
                            else -> "Register (External Form) ↗"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (isRegistered && event.status != EventStatus.CANCELLED) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showPassDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DiceBorder)
                    ) {
                        Text(
                            text = "View My Event Pass",
                            color = DiceInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = event.registrationUrl,
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }

    if (showPassDialog) {
        EventPassDialog(
            event = event,
            profile = profile,
            onDismiss = { showPassDialog = false }
        )
    }
}

@Composable
private fun EventPosterCard(event: DiceEvent) {
    HazardBorderCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderWidth = 5.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DiceWordmarkLogo(
                        onDarkSurface = true,
                        modifier = Modifier.height(26.dp)
                    )
                    DiceTagChip(text = event.tag.uppercase())
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = event.posterTagline,
                    color = Color(0xFFFACC15),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event.title,
                    color = Color(0xFFFAF8F4),
                    fontSize = 19.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 24.sp
                )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${event.shortDateTime} · ${event.venue}",
                color = Color(0xFFA1A1AA),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun EventStatusAlertBanner(
    status: EventStatus,
    note: String
) {
    val bg = if (status == EventStatus.CANCELLED) Color(0xFFFEE2E2) else Color(0xFFFEF3C7)
    val accent = if (status == EventStatus.CANCELLED) DiceRed else DiceInk
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Event ${status.label}",
                color = accent,
                fontSize = 13.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = note,
                color = DiceInk,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun EventFeedbackCard(
    submittedFeedback: EventFeedback?,
    onSubmitFeedback: (EventFeedback) -> Unit
) {
    var rating by rememberSaveable { mutableIntStateOf(submittedFeedback?.rating ?: 0) }
    var comment by rememberSaveable { mutableStateOf(submittedFeedback?.comment.orEmpty()) }

    DiceCard {
        Text(
            text = "Event Feedback & Rating",
            color = DiceInk,
            fontSize = 15.sp,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        if (submittedFeedback != null) {
            Text(
                text = "Your rating: ${"★".repeat(submittedFeedback.rating)}${"☆".repeat(5 - submittedFeedback.rating)} (${submittedFeedback.rating}/5)",
                color = DiceRed,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            if (submittedFeedback.comment.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "\"${submittedFeedback.comment}\"",
                    color = DiceMuted,
                    fontSize = 13.sp
                )
            }
        } else {
            Text(
                text = "How was your experience at this session?",
                color = DiceMuted,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { star ->
                    Text(
                        text = if (star <= rating) "★" else "☆",
                        color = if (star <= rating) DiceRed else DiceMuted,
                        fontSize = 26.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { rating = star }
                            .padding(horizontal = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                placeholder = { Text("Share feedback for DICE organizers (optional)...", fontSize = 13.sp) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DiceInk,
                    unfocusedBorderColor = DiceBorder,
                    focusedContainerColor = DiceSurfaceElevated,
                    unfocusedContainerColor = DiceSurfaceElevated
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (rating > 0) {
                        onSubmitFeedback(EventFeedback(rating = rating, comment = comment.trim()))
                    }
                },
                enabled = rating > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiceRed,
                    contentColor = DiceSurfaceElevated
                )
            ) {
                Text("Submit Feedback", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DetailIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = DiceSurfaceElevated,
        border = BorderStroke(1.dp, DiceBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = DiceInk,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun EventMetaRow(
    icon: ImageVector,
    label: String,
    primary: String,
    secondary: String?
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(DiceYellow),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DiceInk,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                color = DiceMuted,
                fontSize = 11.sp
            )
            Text(
                text = primary,
                color = DiceInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            if (secondary != null) {
                Text(
                    text = secondary,
                    color = DiceMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}
