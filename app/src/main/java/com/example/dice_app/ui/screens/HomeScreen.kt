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
import androidx.compose.material.icons.outlined.Star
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
import com.example.dice_app.model.EventStatus
import com.example.dice_app.model.StudentProfile
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceRefreshableBox
import com.example.dice_app.ui.components.DiceTab
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceStripeGold
import com.example.dice_app.ui.theme.DiceSurface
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
    isLoading: Boolean = false,
    isRefreshing: Boolean = false,
    errorMessage: String? = null,
    onRefresh: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val publicAnnouncements = remember(announcements) {
        announcements.filterNot { it.isArchived || it.isMembersOnly }
    }
    val memberAnnouncements = remember(announcements) {
        announcements.filter { !it.isArchived && it.isMembersOnly }
    }
    val pinnedAnnouncement = remember(publicAnnouncements) { publicAnnouncements.firstOrNull { it.isPinned } }
    val latestAnnouncements = remember(publicAnnouncements) {
        publicAnnouncements.filterNot { it.isPinned }.take(2)
    }
    val featuredEvents = remember(upcomingEvents) {
        val active = upcomingEvents.filter { it.status != EventStatus.PAST && !it.isMembersOnly }
        active.filter { it.isFeatured }.ifEmpty { active.take(2) }
    }
    val topOpportunity = remember(opportunities, profile.interests) {
        val now = System.currentTimeMillis()
        val active = opportunities.filter { it.expiresAtMillis > now }
        active.firstOrNull { opp ->
            profile.interests.any { it.equals(opp.domain, ignoreCase = true) }
        } ?: active.firstOrNull()
    }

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
        // 1. Clean Greeting Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$greeting, ${profile.firstName}",
                    color = DiceInk,
                    fontSize = 24.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
                if (profile.isDiceMember) {
                    DiceTagChip(text = "DICE Member")
                }
            }
        }

        // 2. Quick Shortcuts (only 4 compact tiles)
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
                        icon = Icons.Outlined.Build,
                        label = "Explore",
                        onClick = { onNavigateToTab(DiceTab.EXPLORE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickNavTile(
                        icon = if (profile.isDiceMember) Icons.Outlined.Star else Icons.Outlined.AddCircle,
                        label = if (profile.isDiceMember) "Lab Hub" else "Apply",
                        onClick = { onNavigateToTab(DiceTab.APPLY) },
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

        // 2b. Dedicated DICE Lab Internal Spotlight (only for DICE Members, separate from public notices)
        if (profile.isDiceMember && memberAnnouncements.isNotEmpty()) {
            val topInternal = memberAnnouncements.first()
            item {
                DiceCard(onClick = { onNavigateToTab(DiceTab.APPLY) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DiceTagChip(text = "DICE LAB INTERNAL · ${memberAnnouncements.size} NOTICE(S)")
                        Text(
                            text = "Open Lab Hub →",
                            color = DiceRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = topInternal.title,
                        color = DiceInk,
                        fontSize = 15.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = topInternal.description,
                        color = DiceMuted,
                        fontSize = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // 3. Single Public Pinned Notice (if any)
        if (pinnedAnnouncement != null) {
            item {
                PinnedAnnouncementBanner(
                    announcement = pinnedAnnouncement,
                    onClick = { onAnnouncementClick(pinnedAnnouncement) }
                )
            }
        }

        // 4. Featured Events Carousel
        if (featuredEvents.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Upcoming & Featured",
                        actionText = "All events →",
                        onActionClick = onSeeAllEventsClick
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(featuredEvents, key = { "feat-${it.id}" }) { event ->
                            FeaturedEventCard(
                                event = event,
                                onClick = { onEventClick(event) }
                            )
                        }
                    }
                }
            }
        }

        // 5. Latest Announcements (max 2)
        if (latestAnnouncements.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Latest announcements",
                        actionText = "See all →",
                        onActionClick = onSeeAllAnnouncementsClick
                    )
                    latestAnnouncements.forEach { announcement ->
                        AnnouncementCard(
                            announcement = announcement,
                            onClick = { onAnnouncementClick(announcement) }
                        )
                    }
                }
            }
        }

        // 6. Single Recommended Opportunity Spotlight
        if (topOpportunity != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "For you",
                        actionText = "Explore all →",
                        onActionClick = onOpenOpportunitiesClick
                    )
                    OpportunitySpotlightCard(
                        opportunity = topOpportunity,
                        onClick = { onOpportunityClick(topOpportunity) }
                    )
                }
            }
        }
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
                modifier = Modifier.size(19.dp)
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
private fun PinnedAnnouncementBanner(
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
        border = BorderStroke(1.25.dp, DiceRed.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DiceTagChip(
                        text = "PINNED NOTICE",
                        backgroundColor = Color(0xFFFEE2E2)
                    )
                    if (announcement.isMembersOnly) {
                        DiceTagChip(text = "Members Only")
                    }
                }
                Text(
                    text = "Read →",
                    color = DiceRed,
                    fontSize = 12.sp,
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
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = announcement.description,
                color = DiceMuted,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun FeaturedEventCard(
    event: DiceEvent,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(244.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = DiceSurface,
        border = BorderStroke(1.dp, DiceBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DiceTagChip(text = event.tag)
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
private fun OpportunitySpotlightCard(
    opportunity: DiceOpportunity,
    onClick: () -> Unit
) {
    DiceCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DiceTagChip(text = opportunity.category.label)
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
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = announcement.description,
            color = DiceMuted,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 18.sp
        )
    }
}
