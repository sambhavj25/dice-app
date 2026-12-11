package com.example.dice_app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.SpaceGroteskFamily

@Composable
fun ExploreHubScreen(
    activeOpportunitiesCount: Int,
    openProjectsCount: Int,
    achievementsCount: Int,
    pastEventsCount: Int,
    ideaSubmissionsCount: Int,
    onOpenOpportunities: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenPastArchive: () -> Unit,
    onOpenIdeaBox: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenWhatsAppQr: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DiceBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Explore DICE",
                    color = DiceInk,
                    fontSize = 24.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Opportunities, lab projects, Hall of Fame, archive & IdeaBox",
                    color = DiceMuted,
                    fontSize = 13.sp
                )
            }
        }

        item {
            ExploreHubCard(
                tag = "$activeOpportunitiesCount Active",
                tagColor = Color(0xFFDCFCE7),
                title = "Opportunities",
                subtitle = "Hackathons, internships, competitions, fellowships & research",
                onClick = onOpenOpportunities
            )
        }

        item {
            ExploreHubCard(
                tag = "$openProjectsCount Open Labs",
                title = "Open Projects",
                subtitle = "Browse funded student prototypes and apply to join a team",
                onClick = onOpenProjects
            )
        }

        item {
            ExploreHubCard(
                tag = "$achievementsCount Milestones",
                tagColor = Color(0xFFFEE2E2),
                title = "DICE Hall of Fame",
                subtitle = "Plinth 1st Place, SIH, IITs, 20 patents & ₹11.5L funded grants",
                onClick = onOpenAchievements
            )
        }

        item {
            ExploreHubCard(
                tag = "$pastEventsCount Archived",
                title = "Past Events Archive",
                subtitle = "Recaps, outcomes, highlights & photo galleries from conducted events",
                onClick = onOpenPastArchive
            )
        }

        item {
            ExploreHubCard(
                tag = "$ideaSubmissionsCount Submitted",
                title = "IdeaBox",
                subtitle = "Submit ideas, lab suggestions & feedback and track review status",
                onClick = onOpenIdeaBox
            )
        }

        item {
            ExploreHubCard(
                tag = "Official Notices",
                title = "Announcements & Archive",
                subtitle = "Pinned notices, deadlines, priority updates & archived circulars",
                onClick = onOpenAnnouncements
            )
        }

        item {
            ExploreHubCard(
                tag = "Community",
                tagColor = Color(0xFFDCFCE7),
                title = "DICE WhatsApp Group",
                subtitle = "Scan the official QR code to join the DICE student community",
                onClick = onOpenWhatsAppQr
            )
        }
    }
}

@Composable
private fun ExploreHubCard(
    tag: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tagColor: Color? = null
) {
    DiceCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (tagColor != null) {
                DiceTagChip(text = tag, backgroundColor = tagColor)
            } else {
                DiceTagChip(text = tag)
            }
            Text(
                text = "Open →",
                color = DiceRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            color = DiceInk,
            fontSize = 16.sp,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = subtitle,
            color = DiceMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}
