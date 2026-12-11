package com.example.dice_app.ui.screens

import android.content.Intent
import android.provider.CalendarContract
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.EventStatus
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
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

private enum class ScheduleFilter(val label: String) {
    MY_SCHEDULE("My Schedule"),
    UPCOMING("Upcoming"),
    SAVED("Saved")
}

private fun eventLocalDate(event: DiceEvent): LocalDate {
    return when (event.id) {
        "evt-1" -> LocalDate.of(2026, 12, 18)
        "evt-2" -> LocalDate.of(2026, 12, 21)
        "evt-3" -> LocalDate.of(2026, 12, 24)
        "evt-4" -> LocalDate.of(2027, 1, 6)
        "evt-5" -> LocalDate.of(2026, 11, 14)
        "evt-6" -> LocalDate.of(2026, 10, 22)
        "evt-7" -> LocalDate.of(2026, 10, 5)
        else -> Instant.ofEpochMilli(event.startTimeMillis).atZone(ZoneId.systemDefault()).toLocalDate()
    }
}

@Composable
fun CalendarScheduleScreen(
    events: List<DiceEvent>,
    registeredEventIds: Set<String>,
    bookmarkedEventIds: Set<String>,
    reminderEventIds: Set<String>,
    onBackClick: () -> Unit,
    onEventClick: (DiceEvent) -> Unit,
    onToggleReminder: (DiceEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentMonth by remember { mutableStateOf(YearMonth.of(2026, 12)) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    var activeFilter by rememberSaveable { mutableStateOf(ScheduleFilter.MY_SCHEDULE) }

    val eventsByDate = remember(events) {
        events.groupBy { eventLocalDate(it) }
    }

    val upcomingEvents = remember(events) {
        events.filter { it.status != EventStatus.PAST }
    }

    val filteredList = remember(events, upcomingEvents, activeFilter, selectedDate, registeredEventIds, bookmarkedEventIds, reminderEventIds) {
        val base = if (selectedDate != null) {
            eventsByDate[selectedDate].orEmpty()
        } else {
            when (activeFilter) {
                ScheduleFilter.MY_SCHEDULE -> {
                    val myIds = registeredEventIds + bookmarkedEventIds + reminderEventIds
                    if (myIds.isEmpty()) upcomingEvents else upcomingEvents.filter { it.id in myIds }
                }
                ScheduleFilter.UPCOMING -> upcomingEvents
                ScheduleFilter.SAVED -> events.filter { it.id in bookmarkedEventIds }
            }
        }
        base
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
                    text = "Calendar & Schedule",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(38.dp))
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Monthly Calendar Card
            item {
                MonthlyCalendarCard(
                    yearMonth = currentMonth,
                    selectedDate = selectedDate,
                    eventDates = eventsByDate.keys,
                    onPreviousMonth = { currentMonth = currentMonth.minusMonths(1) },
                    onNextMonth = { currentMonth = currentMonth.plusMonths(1) },
                    onDateSelected = { clicked ->
                        selectedDate = if (selectedDate == clicked) null else clicked
                    }
                )
            }

            // Filter Chips + Clear Date
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ScheduleFilter.entries.forEach { filter ->
                            val isSelected = selectedDate == null && filter == activeFilter
                            val label = if (filter == ScheduleFilter.SAVED) {
                                "Saved (${bookmarkedEventIds.size})"
                            } else {
                                filter.label
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedDate = null
                                        activeFilter = filter
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) DiceInk else DiceSurface,
                                border = if (isSelected) null else BorderStroke(1.dp, DiceBorder)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) DiceSurfaceElevated else DiceInk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    if (selectedDate != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Events on ${selectedDate!!.dayOfMonth} ${selectedDate!!.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${selectedDate!!.year}",
                                color = DiceInk,
                                fontSize = 14.sp,
                                fontFamily = SpaceGroteskFamily,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { selectedDate = null }) {
                                Text("Show all", color = DiceRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            if (filteredList.isEmpty()) {
                item {
                    DiceCard {
                        Text(
                            text = if (selectedDate != null) "No events scheduled on this date" else "No saved events yet",
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap any highlighted date on the calendar or bookmark events to build your personal schedule.",
                            color = DiceMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(filteredList, key = { "cal-${it.id}" }) { event ->
                    val isRegistered = event.id in registeredEventIds
                    val isSaved = event.id in bookmarkedEventIds
                    val hasReminder = event.id in reminderEventIds

                    DiceCard(onClick = { onEventClick(event) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DiceTagChip(text = event.tag)
                                if (isRegistered) {
                                    DiceTagChip(text = "Registered", backgroundColor = Color(0xFFDCFCE7))
                                } else if (isSaved) {
                                    DiceTagChip(text = "Saved", backgroundColor = Color(0xFFFEE2E2))
                                }
                            }
                            Text(
                                text = event.shortDateTime,
                                color = DiceMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = event.title,
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = DiceMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = event.venue, color = DiceMuted, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    .height(38.dp),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, DiceBorder),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DateRange,
                                    contentDescription = null,
                                    tint = DiceInk,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Google Cal", color = DiceInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }

                            OutlinedButton(
                                onClick = { onToggleReminder(event) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, if (hasReminder) DiceInk else DiceBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (hasReminder) DiceYellow else Color.Transparent,
                                    contentColor = DiceInk
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = null,
                                    tint = DiceInk,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (hasReminder) "Reminder ✓" else "Remind Me",
                                    color = DiceInk,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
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
private fun MonthlyCalendarCard(
    yearMonth: YearMonth,
    selectedDate: LocalDate?,
    eventDates: Set<LocalDate>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val monthTitle = "${yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${yearMonth.year}"
    val firstDayOfWeek = yearMonth.atDay(1).dayOfWeek.value // 1=Mon .. 7=Sun
    val leadingBlanks = firstDayOfWeek - 1
    val daysInMonth = yearMonth.lengthOfMonth()
    val totalCells = ((leadingBlanks + daysInMonth + 6) / 7) * 7
    val today = LocalDate.of(2026, 12, 11)

    DiceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = "Previous Month",
                tint = DiceInk,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onPreviousMonth)
                    .padding(2.dp)
            )
            Text(
                text = monthTitle,
                color = DiceInk,
                fontSize = 16.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Next Month",
                tint = DiceInk,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onNextMonth)
                    .padding(2.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                Text(
                    text = day,
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        val rows = totalCells / 7
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val index = r * 7 + c
                        val dayNum = index - leadingBlanks + 1
                        if (dayNum < 1 || dayNum > daysInMonth) {
                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val date = yearMonth.atDay(dayNum)
                            val hasEvent = date in eventDates
                            val isSelected = date == selectedDate
                            val isToday = date == today

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            isSelected -> DiceRed
                                            isToday -> DiceYellow
                                            hasEvent -> DiceBackground
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { onDateSelected(date) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayNum.toString(),
                                        color = if (isSelected) DiceSurfaceElevated else DiceInk,
                                        fontSize = 12.sp,
                                        fontWeight = if (hasEvent || isToday || isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (hasEvent) {
                                        Spacer(modifier = Modifier.height(1.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) DiceYellow else DiceRed)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
