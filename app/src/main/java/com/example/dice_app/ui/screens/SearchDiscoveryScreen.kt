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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.Announcement
import com.example.dice_app.model.DiceAchievement
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.DiceOpportunity
import com.example.dice_app.model.EventStatus
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.HazardStripeBar
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.SpaceGroteskFamily

enum class SearchScope(val label: String) {
    ALL("All"),
    ANNOUNCEMENTS("Announcements"),
    EVENTS("Events"),
    OPPORTUNITIES("Opportunities"),
    PAST_EVENTS("Past Events"),
    ACHIEVEMENTS("Achievements")
}

enum class DateFilter(val label: String) {
    ANY("Any Date"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    PAST("Past")
}

enum class SearchSort(val label: String) {
    RECOMMENDED("Recommended"),
    UPCOMING_FIRST("Upcoming First"),
    NEWEST_FIRST("Newest First"),
    DEADLINE_SOONEST("Deadline Soonest")
}

sealed interface SearchHit {
    val id: String
    val scope: SearchScope
    val title: String
    val subtitle: String
    val dateTag: String
    val recencyOrder: Int
    val upcomingOrder: Int
    val deadlineOrder: Int
    val dateBucket: DateFilter
    val matchesInterest: Boolean

    data class AnnouncementHit(val item: Announcement, override val matchesInterest: Boolean, override val recencyOrder: Int) : SearchHit {
        override val id = "hit-ann-${item.id}"
        override val scope = SearchScope.ANNOUNCEMENTS
        override val title = item.title
        override val subtitle = item.description
        override val dateTag = item.timeAgo
        override val upcomingOrder = 50 + recencyOrder
        override val deadlineOrder = if (item.category.name == "DEADLINES") 1 else 60
        override val dateBucket = DateFilter.THIS_WEEK
    }

    data class EventHit(val item: DiceEvent, override val matchesInterest: Boolean, override val recencyOrder: Int) : SearchHit {
        override val id = "hit-evt-${item.id}"
        override val scope = if (item.status == EventStatus.PAST) SearchScope.PAST_EVENTS else SearchScope.EVENTS
        override val title = item.title
        override val subtitle = "${item.venue} · ${item.organizer}"
        override val dateTag = item.shortDateTime
        override val upcomingOrder = if (item.status == EventStatus.PAST) 90 + recencyOrder else recencyOrder
        override val deadlineOrder = if (item.status == EventStatus.PAST) 95 else 10 + recencyOrder
        override val dateBucket = if (item.status == EventStatus.PAST) DateFilter.PAST else DateFilter.THIS_MONTH
    }

    data class OpportunityHit(val item: DiceOpportunity, override val matchesInterest: Boolean, override val recencyOrder: Int) : SearchHit {
        override val id = "hit-opp-${item.id}"
        override val scope = SearchScope.OPPORTUNITIES
        override val title = item.title
        override val subtitle = "${item.organization} · ${item.eligibility}"
        override val dateTag = item.deadline
        override val upcomingOrder = 20 + recencyOrder
        override val deadlineOrder = recencyOrder
        override val dateBucket = DateFilter.THIS_MONTH
    }

    data class AchievementHit(val item: DiceAchievement, override val matchesInterest: Boolean, override val recencyOrder: Int) : SearchHit {
        override val id = "hit-ach-${item.id}"
        override val scope = SearchScope.ACHIEVEMENTS
        override val title = item.title
        override val subtitle = "${item.teamOrWinner} · ${item.highlightMetric}"
        override val dateTag = item.dateLabel
        override val upcomingOrder = 80 + recencyOrder
        override val deadlineOrder = 90 + recencyOrder
        override val dateBucket = DateFilter.PAST
    }
}

@Composable
fun SearchDiscoveryScreen(
    profile: StudentProfile,
    announcements: List<Announcement>,
    events: List<DiceEvent>,
    opportunities: List<DiceOpportunity>,
    achievements: List<DiceAchievement>,
    onBackClick: () -> Unit,
    onAnnouncementClick: (Announcement) -> Unit,
    onEventClick: (DiceEvent) -> Unit,
    onPastEventClick: (DiceEvent) -> Unit,
    onOpportunityClick: (DiceOpportunity) -> Unit,
    onAchievementClick: (DiceAchievement) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedScope by rememberSaveable { mutableStateOf(SearchScope.ALL) }
    var selectedDate by rememberSaveable { mutableStateOf(DateFilter.ANY) }
    var selectedSort by rememberSaveable { mutableStateOf(SearchSort.RECOMMENDED) }

    val allHits = remember(announcements, events, opportunities, achievements, profile.interests) {
        val now = System.currentTimeMillis()
        fun matchesAnyInterest(text: String): Boolean =
            profile.interests.any { interest ->
                val keyword = interest.substringBefore(" ").lowercase()
                text.lowercase().contains(keyword)
            }

        buildList {
            announcements.filterNot { it.isArchived }.forEachIndexed { idx, a ->
                add(SearchHit.AnnouncementHit(a, matchesAnyInterest("${a.title} ${a.description}"), idx))
            }
            events.forEachIndexed { idx, e ->
                add(SearchHit.EventHit(e, matchesAnyInterest("${e.title} ${e.tag} ${e.aboutParagraphs.joinToString()}"), idx))
            }
            opportunities.filter { it.expiresAtMillis > now }.forEachIndexed { idx, o ->
                val match = profile.interests.any { it.equals(o.domain, ignoreCase = true) } ||
                    matchesAnyInterest("${o.title} ${o.subtitle}")
                add(SearchHit.OpportunityHit(o, match, idx))
            }
            achievements.forEachIndexed { idx, ach ->
                add(SearchHit.AchievementHit(ach, matchesAnyInterest("${ach.title} ${ach.shortSummary}"), idx))
            }
        }
    }

    val filteredHits = remember(allHits, query, selectedScope, selectedDate, selectedSort) {
        val q = query.trim().lowercase()
        val matched = allHits.filter { hit ->
            val scopeOk = selectedScope == SearchScope.ALL || hit.scope == selectedScope
            val dateOk = selectedDate == DateFilter.ANY || hit.dateBucket == selectedDate
            val queryOk = q.isBlank() ||
                hit.title.lowercase().contains(q) ||
                hit.subtitle.lowercase().contains(q) ||
                hit.scope.label.lowercase().contains(q)
            scopeOk && dateOk && queryOk
        }

        when (selectedSort) {
            SearchSort.RECOMMENDED -> matched.sortedWith(
                compareByDescending<SearchHit> { it.matchesInterest }.thenBy { it.upcomingOrder }
            )
            SearchSort.UPCOMING_FIRST -> matched.sortedBy { it.upcomingOrder }
            SearchSort.NEWEST_FIRST -> matched.sortedBy { it.recencyOrder }
            SearchSort.DEADLINE_SOONEST -> matched.sortedBy { it.deadlineOrder }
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
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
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

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search events, notices, grants, wins...", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = DiceMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear",
                                tint = DiceMuted,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { query = "" }
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DiceInk,
                        unfocusedBorderColor = DiceBorder,
                        focusedContainerColor = DiceSurface,
                        unfocusedContainerColor = DiceSurface
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Category Filter Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SearchScope.entries.forEach { scope ->
                            SearchFilterChip(
                                label = scope.label,
                                selected = scope == selectedScope,
                                selectedColor = DiceInk,
                                onClick = { selectedScope = scope }
                            )
                        }
                    }

                    // Compact Date & Sort Dropdown Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompactDropdownPill(
                            prefix = "Date",
                            selectedLabel = selectedDate.label,
                            isActive = selectedDate != DateFilter.ANY,
                            options = DateFilter.entries.map { it to it.label },
                            onSelect = { selectedDate = it }
                        )
                        CompactDropdownPill(
                            prefix = "Sort",
                            selectedLabel = selectedSort.label,
                            isActive = selectedSort != SearchSort.RECOMMENDED,
                            options = SearchSort.entries.map { it to it.label },
                            onSelect = { selectedSort = it }
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (selectedScope != SearchScope.ALL ||
                            selectedDate != DateFilter.ANY ||
                            selectedSort != SearchSort.RECOMMENDED
                        ) {
                            Text(
                                text = "Reset",
                                color = DiceRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        selectedScope = SearchScope.ALL
                                        selectedDate = DateFilter.ANY
                                        selectedSort = SearchSort.RECOMMENDED
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "${filteredHits.size} results · Tailored to ${profile.interests.take(2).joinToString(", ").ifBlank { "DICE" }}",
                        color = DiceMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            if (filteredHits.isEmpty()) {
                item {
                    DiceCard {
                        Text(
                            text = "No matching results",
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try clearing your search query or switching date/category filters.",
                            color = DiceMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(filteredHits, key = { it.id }) { hit ->
                    DiceCard(
                        onClick = {
                            when (hit) {
                                is SearchHit.AnnouncementHit -> onAnnouncementClick(hit.item)
                                is SearchHit.EventHit -> {
                                    if (hit.item.status == EventStatus.PAST) {
                                        onPastEventClick(hit.item)
                                    } else {
                                        onEventClick(hit.item)
                                    }
                                }
                                is SearchHit.OpportunityHit -> onOpportunityClick(hit.item)
                                is SearchHit.AchievementHit -> onAchievementClick(hit.item)
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DiceTagChip(text = hit.scope.label)
                                if (hit.matchesInterest) {
                                    DiceTagChip(
                                        text = "Recommended",
                                        backgroundColor = Color(0xFFDCFCE7)
                                    )
                                }
                            }
                            Text(
                                text = hit.dateTag,
                                color = DiceMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = hit.title,
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = hit.subtitle,
                            color = DiceMuted,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchFilterChip(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) selectedColor else DiceSurface,
        border = if (selected) null else BorderStroke(1.dp, DiceBorder)
    ) {
        Box(modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)) {
            Text(
                text = label,
                color = if (selected) DiceSurfaceElevated else DiceInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun <T> CompactDropdownPill(
    prefix: String,
    selectedLabel: String,
    isActive: Boolean,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { expanded = true },
            shape = RoundedCornerShape(8.dp),
            color = if (isActive) DiceInk else DiceSurfaceElevated,
            border = if (isActive) null else BorderStroke(1.dp, DiceBorder)
        ) {
            Row(
                modifier = Modifier.padding(start = 11.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isActive) selectedLabel else "$prefix: $selectedLabel",
                    color = if (isActive) DiceSurfaceElevated else DiceInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Choose $prefix",
                    tint = if (isActive) DiceSurfaceElevated else DiceMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = DiceSurfaceElevated
        ) {
            options.forEach { (value, label) ->
                val isCurrent = label == selectedLabel
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            color = if (isCurrent) DiceRed else DiceInk,
                            fontSize = 13.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSelect(value)
                        expanded = false
                    }
                )
            }
        }
    }
}
