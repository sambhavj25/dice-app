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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.Announcement
import com.example.dice_app.model.AnnouncementCategory
import com.example.dice_app.model.AnnouncementPriority
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceRefreshableBox
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.DiceWordmarkLogo
import com.example.dice_app.ui.components.HazardBorderCard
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

@Composable
fun AnnouncementsScreen(
    announcements: List<Announcement>,
    onBackClick: () -> Unit,
    onAnnouncementClick: (Announcement) -> Unit,
    onMarkAllRead: () -> Unit,
    isLoading: Boolean = false,
    isRefreshing: Boolean = false,
    errorMessage: String? = null,
    onRefresh: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedCategory by rememberSaveable { mutableStateOf(AnnouncementCategory.ALL) }
    var showArchive by rememberSaveable { mutableStateOf(false) }

    val archivedCount = announcements.count { it.isArchived }
    val unreadCount = announcements.count { !it.isArchived && it.isUnread }

    val scopedList = announcements.filter { it.isArchived == showArchive }
    val filteredList = if (selectedCategory == AnnouncementCategory.ALL) {
        scopedList
    } else {
        scopedList.filter { it.category == selectedCategory }
    }
    val pinnedItems = if (!showArchive) filteredList.filter { it.isPinned } else emptyList()
    val regularItems = if (!showArchive) filteredList.filterNot { it.isPinned } else filteredList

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
                    text = "Announcements",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                if (unreadCount > 0 && !showArchive) {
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

        DiceRefreshableBox(
            modifier = Modifier.fillMaxSize(),
            isLoading = isLoading,
            isRefreshing = isRefreshing,
            errorMessage = errorMessage,
            onRefresh = onRefresh
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            item {
                Column {
                    Text(
                        text = if (showArchive) "Archived Notices" else "Official Announcements",
                        color = DiceInk,
                        fontSize = 23.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (showArchive) {
                            "$archivedCount archived announcements"
                        } else {
                            "$unreadCount unread · Updates, deadlines & notices"
                        },
                        color = DiceMuted,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ArchiveToggleChip(
                            label = "Active",
                            selected = !showArchive,
                            onClick = { showArchive = false }
                        )
                        ArchiveToggleChip(
                            label = "Archive ($archivedCount)",
                            selected = showArchive,
                            onClick = { showArchive = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnnouncementCategory.entries.forEach { category ->
                            val isSelected = category == selectedCategory
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedCategory = category },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) DiceInk else DiceSurface,
                                border = if (isSelected) null else BorderStroke(1.dp, DiceBorder)
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                    Text(
                                        text = category.label,
                                        color = if (isSelected) DiceSurfaceElevated else DiceInk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (pinnedItems.isNotEmpty()) {
                item {
                    Text(
                        text = "Pinned",
                        color = DiceInk,
                        fontSize = 15.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(pinnedItems, key = { "pin-${it.id}" }) { item ->
                    OfficialAnnouncementItemCard(
                        announcement = item,
                        onClick = { onAnnouncementClick(item) }
                    )
                }
            }

            if (regularItems.isEmpty() && pinnedItems.isEmpty()) {
                item {
                    DiceCard {
                        Text(
                            text = "No announcements here",
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try switching categories or checking the archive.",
                            color = DiceMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(regularItems, key = { it.id }) { item ->
                    OfficialAnnouncementItemCard(
                        announcement = item,
                        onClick = { onAnnouncementClick(item) }
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun OfficialAnnouncementItemCard(
    announcement: Announcement,
    onClick: () -> Unit
) {
    val borderColor = if (announcement.isPinned) DiceRed.copy(alpha = 0.45f) else DiceBorder
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = DiceSurface,
        shadowElevation = 1.dp,
        border = BorderStroke(if (announcement.isPinned) 1.25.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (announcement.isMembersOnly) {
                        DiceTagChip(text = "Members Only")
                    }
                    if (announcement.isPinned) {
                        DiceTagChip(text = "PINNED", backgroundColor = Color(0xFFFEE2E2))
                    }
                    DiceTagChip(text = announcement.category.label)
                    PriorityBadge(priority = announcement.priority)
                }
                Text(
                    text = announcement.timeAgo,
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (announcement.isUnread) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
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

            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = announcement.description,
                color = DiceMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = announcement.issuedBy,
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                if (announcement.posterTitle != null) {
                    Text(
                        text = "Poster attached →",
                        color = DiceRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun AnnouncementDetailScreen(
    announcement: Announcement,
    onBackClick: () -> Unit,
    onToggleArchive: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            if (announcement.posterTitle == null) {
                HazardStripeBar()
            }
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
                    text = "Announcement",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(38.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            if (announcement.posterTitle != null) {
                OfficialPosterBanner(
                    posterTitle = announcement.posterTitle,
                    posterSubtitle = announcement.posterSubtitle.orEmpty(),
                    categoryLabel = announcement.category.label
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (announcement.isPinned) {
                    DiceTagChip(text = "PINNED", backgroundColor = Color(0xFFFEE2E2))
                }
                DiceTagChip(text = announcement.category.label)
                PriorityBadge(priority = announcement.priority)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = announcement.title,
                color = DiceInk,
                fontSize = 22.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${announcement.issuedBy} · ${announcement.timeAgo}",
                color = DiceMuted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(14.dp))
            DiceCard {
                Text(
                    text = announcement.description,
                    color = DiceInk,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 20.sp
                )
                if (announcement.fullBody.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        thickness = 1.dp,
                        color = DiceBorder
                    )
                    announcement.fullBody.forEachIndexed { idx, para ->
                        Text(
                            text = para,
                            color = DiceMuted,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                        if (idx < announcement.fullBody.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            if (announcement.isArchived) {
                Button(
                    onClick = onToggleArchive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiceRed,
                        contentColor = DiceSurfaceElevated
                    )
                ) {
                    Text("Restore from Archive", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                OutlinedButton(
                    onClick = onToggleArchive,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DiceBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DiceSurface,
                        contentColor = DiceInk
                    )
                ) {
                    Text("Archive Announcement", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun OfficialPosterBanner(
    posterTitle: String,
    posterSubtitle: String,
    categoryLabel: String
) {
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
                    DiceTagChip(text = categoryLabel.uppercase())
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = posterTitle,
                    color = Color(0xFFFAF8F4),
                    fontSize = 20.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 25.sp
                )
            if (posterSubtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = posterSubtitle,
                    color = Color(0xFFFACC15),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun PriorityBadge(priority: AnnouncementPriority) {
    val bg = when (priority) {
        AnnouncementPriority.HIGH -> Color(0xFFFEE2E2)
        AnnouncementPriority.MEDIUM -> DiceYellow
        AnnouncementPriority.NORMAL -> DiceBackground
    }
    val fg = when (priority) {
        AnnouncementPriority.HIGH -> DiceRed
        AnnouncementPriority.MEDIUM -> DiceInk
        AnnouncementPriority.NORMAL -> DiceMuted
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = priority.label,
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ArchiveToggleChip(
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
