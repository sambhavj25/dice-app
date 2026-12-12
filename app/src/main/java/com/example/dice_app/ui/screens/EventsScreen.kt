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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.EventCategory
import com.example.dice_app.model.EventStatus
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceEmptyStateCard
import com.example.dice_app.ui.components.DiceRefreshableBox
import com.example.dice_app.ui.components.EventSummaryCard
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.SpaceGroteskFamily

@Composable
fun EventsScreen(
    events: List<DiceEvent>,
    bookmarkedEventIds: Set<String>,
    onToggleBookmark: (DiceEvent) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenPastArchive: () -> Unit,
    onEventClick: (DiceEvent) -> Unit,
    isLoading: Boolean = false,
    isRefreshing: Boolean = false,
    errorMessage: String? = null,
    onRefresh: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedCategory by rememberSaveable { mutableStateOf(EventCategory.ALL) }
    var showPastArchive by rememberSaveable { mutableStateOf(false) }
    var savedOnly by rememberSaveable { mutableStateOf(false) }

    val scopedByTime = if (showPastArchive) {
        events.filter { it.status == EventStatus.PAST }
    } else {
        events.filter { it.status != EventStatus.PAST }
    }

    val filteredEvents = scopedByTime.filter { event ->
        val matchesCat = selectedCategory == EventCategory.ALL || event.category == selectedCategory
        val matchesSaved = !savedOnly || event.id in bookmarkedEventIds
        matchesCat && matchesSaved
    }

    val pastCount = events.count { it.status == EventStatus.PAST }

    DiceRefreshableBox(
        modifier = modifier,
        isLoading = isLoading,
        isRefreshing = isRefreshing,
        errorMessage = errorMessage,
        onRefresh = onRefresh
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(DiceBackground),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        item {
            Column {
                Text(
                    text = if (showPastArchive) "Past Events Archive" else "Events",
                    color = DiceInk,
                    fontSize = 24.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (showPastArchive) {
                        "Completed workshops & hackathons · Tap to rate"
                    } else {
                        "Workshops, hackathons, and lab sessions"
                    },
                    color = DiceMuted,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EventModeChip(
                        label = "Upcoming",
                        selected = !showPastArchive,
                        onClick = { showPastArchive = false }
                    )
                    EventModeChip(
                        label = "Calendar",
                        selected = false,
                        onClick = onOpenCalendar
                    )
                    EventModeChip(
                        label = "Past Archive ($pastCount)",
                        selected = showPastArchive,
                        onClick = onOpenPastArchive
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EventCategory.entries.forEach { category ->
                        val isSelected = !savedOnly && category == selectedCategory
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    savedOnly = false
                                    selectedCategory = category
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) DiceInk else DiceSurface,
                            border = if (isSelected) null else BorderStroke(1.dp, DiceBorder)
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)) {
                                Text(
                                    text = category.label,
                                    color = if (isSelected) DiceSurfaceElevated else DiceInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { savedOnly = !savedOnly },
                        shape = RoundedCornerShape(8.dp),
                        color = if (savedOnly) DiceInk else DiceSurface,
                        border = if (savedOnly) null else BorderStroke(1.dp, DiceBorder)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)) {
                            Text(
                                text = "★ Saved (${bookmarkedEventIds.size})",
                                color = if (savedOnly) DiceSurfaceElevated else DiceInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        if (filteredEvents.isEmpty()) {
            item {
                DiceEmptyStateCard(
                    title = if (savedOnly) "No saved events yet" else "No events match this filter",
                    message = if (savedOnly) {
                        "Tap ☆ on any event card to bookmark it here."
                    } else {
                        "Try selecting another category or reset your filters."
                    },
                    actionLabel = "Show All Events",
                    onAction = {
                        selectedCategory = EventCategory.ALL
                        savedOnly = false
                        showPastArchive = false
                    }
                )
            }
        } else {
            items(filteredEvents, key = { it.id }) { event ->
                EventSummaryCard(
                    event = event,
                    isBookmarked = event.id in bookmarkedEventIds,
                    onToggleBookmark = { onToggleBookmark(event) },
                    onClick = { onEventClick(event) }
                )
            }
        }
    }
    }
}

@Composable
private fun EventModeChip(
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
