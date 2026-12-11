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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.Announcement
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.DiceOpportunity
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceTab
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.EventSummaryCard
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceStripeGold
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceYellow
import com.example.dice_app.ui.theme.SpaceGroteskFamily
import java.util.Calendar

@Composable
fun HomeScreen(
    profile: StudentProfile,
    announcements: List<Announcement>,
    upcomingEvents: List<DiceEvent>,
    opportunities: List<DiceOpportunity>,
    onNavigateToTab: (DiceTab) -> Unit,
    onSeeAllEventsClick: () -> Unit,
    onSeeAllAnnouncementsClick: () -> Unit,
    onOpenAchievementsClick: () -> Unit,
    onOpenOpportunitiesClick: () -> Unit,
    onOpenIdeaBoxClick: () -> Unit,
    onOpportunityClick: (DiceOpportunity) -> Unit,
    onAnnouncementClick: (Announcement) -> Unit,
    onEventClick: (DiceEvent) -> Unit,
    showQuickNav: Boolean = true,
    modifier: Modifier = Modifier
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val activeAnnouncements = remember(announcements) { announcements.filterNot { it.isArchived } }
    val pinnedAnnouncements = remember(activeAnnouncements) { activeAnnouncements.filter { it.isPinned } }
    val latestAnnouncements = remember(activeAnnouncements) { activeAnnouncements.filterNot { it.isPinned } }
    val featuredEvents = remember(upcomingEvents) { upcomingEvents.filter { it.isFeatured } }
    val recommendedOpportunities = remember(opportunities, profile.interests) {
        val now = System.currentTimeMillis()
        val active = opportunities.filter { it.expiresAtMillis > now }
        val matched = active.filter { opp ->
            profile.interests.any { it.equals(opp.domain, ignoreCase = true) }
        }
        (matched + active).distinctBy { it.id }.take(3)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DiceBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Personalized Home Feed Header
        item {
            Column {
                Text(
                    text = "$greeting, ${profile.firstName}",
                    color = DiceInk,
                    fontSize = 23.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiceTagChip(text = profile.badgeLabel)
                    if (profile.interests.isNotEmpty()) {
                        Text(
                            text = profile.interests.take(2).joinToString(" · "),
                            color = DiceMuted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Quick Navigation
        if (showQuickNav) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickNavTile(
                        icon = Icons.Outlined.DateRange,
                        label = "Events",
                        onClick = { onNavigateToTab(DiceTab.EVENTS) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickNavTile(
                        icon = Icons.Outlined.AddCircle,
                        label = "Apply DICE",
                        onClick = { onNavigateToTab(DiceTab.APPLY) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickNavTile(
                        icon = Icons.Outlined.Build,
                        label = "Projects",
                        onClick = { onNavigateToTab(DiceTab.PROJECTS) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickNavTile(
                        icon = Icons.Outlined.Person,
                        label = "IdeaBox",
                        onClick = onOpenIdeaBoxClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Important Pinned Announcements
        if (pinnedAnnouncements.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Pinned",
                    actionText = "All notices →",
                    onActionClick = onSeeAllAnnouncementsClick
                )
            }
            items(pinnedAnnouncements, key = { it.id }) { pinned ->
                PinnedAnnouncementCard(
                    announcement = pinned,
                    onClick = { onAnnouncementClick(pinned) }
                )
            }
        }

        // 4. This Week at DICE Overview
        item {
            ThisWeekOverviewCard(
                eventsCount = upcomingEvents.size,
                openLabsCount = 3,
                grantsCount = opportunities.size
            )
        }

        // Hall of Fame Entry
        item {
            DiceCard(onClick = onOpenAchievementsClick) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        DiceTagChip(text = "Hall of Fame")
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "DICE Achievements & Wins",
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "SIH winners, drone gold, patents & collaborations",
                            color = DiceMuted,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "Explore →",
                        color = DiceRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 5. Featured DICE Events
        if (featuredEvents.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Featured DICE events",
                    actionText = "See all →",
                    onActionClick = onSeeAllEventsClick
                )
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(featuredEvents, key = { "feat-${it.id}" }) { event ->
                        FeaturedEventCard(
                            event = event,
                            onClick = { onEventClick(event) }
                        )
                    }
                }
            }
        }

        // 6. Recommended Opportunities
        if (recommendedOpportunities.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recommended for you",
                    actionText = "Explore →",
                    onActionClick = onOpenOpportunitiesClick
                )
            }
            items(recommendedOpportunities, key = { it.id }) { opp ->
                OpportunityCard(
                    opportunity = opp,
                    onClick = { onOpportunityClick(opp) }
                )
            }
        }

        // 7. Latest Announcements
        item {
            SectionHeader(
                title = "Latest announcements",
                actionText = "See all →",
                onActionClick = onSeeAllAnnouncementsClick
            )
        }

        items(latestAnnouncements, key = { it.id }) { announcement ->
            AnnouncementCard(
                announcement = announcement,
                onClick = { onAnnouncementClick(announcement) }
            )
        }

        // 8. Upcoming Events
        item {
            SectionHeader(
                title = "Upcoming events",
                actionText = "See all →",
                onActionClick = onSeeAllEventsClick
            )
        }

        items(upcomingEvents.take(2), key = { it.id }) { event ->
            EventSummaryCard(
                event = event,
                onClick = { onEventClick(event) }
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = DiceInk,
            fontSize = 16.sp,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold
        )
        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                color = DiceRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun QuickNavTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = DiceSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, DiceBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = DiceRed,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = DiceInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PinnedAnnouncementCard(
    announcement: Announcement,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = DiceSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.25.dp, DiceRed.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DiceTagChip(
                    text = "PINNED",
                    backgroundColor = Color(0xFFFEE2E2)
                )
                Text(
                    text = "Action Required",
                    color = DiceRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = announcement.title,
                color = DiceInk,
                fontSize = 15.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = announcement.description,
                color = DiceMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun ThisWeekOverviewCard(
    eventsCount: Int,
    openLabsCount: Int,
    grantsCount: Int
) {
    DiceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "This week at DICE",
                color = DiceInk,
                fontSize = 15.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Turing & Exploretorium",
                color = DiceMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WeekStatItem(value = eventsCount.toString(), label = "Events", modifier = Modifier.weight(1f))
            WeekStatItem(value = openLabsCount.toString(), label = "Open Labs", modifier = Modifier.weight(1f))
            WeekStatItem(value = grantsCount.toString(), label = "Opportunities", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun WeekStatItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = value,
            color = DiceRed,
            fontSize = 20.sp,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = DiceMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun FeaturedEventCard(
    event: DiceEvent,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(248.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = DiceSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, DiceBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DiceTagChip(text = "Featured · ${event.tag}")
                Text(
                    text = event.shortDateTime.substringBefore(" ·"),
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = event.title,
                color = DiceInk,
                fontSize = 15.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = DiceMuted,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = event.venue,
                    color = DiceMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OpportunityCard(
    opportunity: DiceOpportunity,
    onClick: () -> Unit
) {
    DiceCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DiceTagChip(text = opportunity.badge)
            Text(
                text = opportunity.deadline,
                color = DiceMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = opportunity.title,
            color = DiceInk,
            fontSize = 15.sp,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = opportunity.subtitle,
            color = DiceMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    onClick: () -> Unit
) {
    DiceCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (announcement.isUnread) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(DiceStripeGold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = announcement.title,
                    color = DiceInk,
                    fontSize = 15.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = announcement.timeAgo,
                color = DiceMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = announcement.description,
            color = DiceMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}
