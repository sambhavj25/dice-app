package com.example.dice_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.AchievementCategory
import com.example.dice_app.model.DiceAchievement
import com.example.dice_app.model.DiceSampleData
import com.example.dice_app.model.EventPhoto
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceLogoMark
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AchievementsScreen(
    achievements: List<DiceAchievement>,
    onBackClick: () -> Unit,
    onAchievementClick: (DiceAchievement) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by rememberSaveable { mutableStateOf(AchievementCategory.ALL) }

    val featured = remember(achievements) { achievements.filter { it.isFeatured } }
    val filtered = remember(achievements, selectedCategory) {
        if (selectedCategory == AchievementCategory.ALL) {
            achievements
        } else {
            achievements.filter { it.category == selectedCategory }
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
                    text = "Hall of Fame",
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
            item {
                Column {
                    Text(
                        text = "DICE Achievements",
                        color = DiceInk,
                        fontSize = 23.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Hackathon wins, awards, milestones & industry collaborations",
                        color = DiceMuted,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    DiceCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HallOfFameStat("19", "Competitions", Modifier.weight(1f))
                            HallOfFameStat("20", "Patents", Modifier.weight(1f))
                            HallOfFameStat("₹11.5L", "Grants", Modifier.weight(1f))
                        }
                    }
                }
            }

            if (featured.isNotEmpty()) {
                item {
                    Text(
                        text = "Featured Achievements",
                        color = DiceInk,
                        fontSize = 16.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(featured, key = { "feat-${it.id}" }) { item ->
                            FeaturedAchievementCard(
                                achievement = item,
                                onClick = { onAchievementClick(item) }
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AchievementCategory.entries.forEach { category ->
                        val isSelected = category == selectedCategory
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedCategory = category },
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
                }
            }

            items(filtered, key = { it.id }) { achievement ->
                AchievementListCard(
                    achievement = achievement,
                    onClick = { onAchievementClick(achievement) }
                )
            }

            item {
                DiceCard {
                    Text(
                        text = "Partner Institutions & Collaborators",
                        color = DiceInk,
                        fontSize = 15.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DiceSampleData.partnerInstitutions.forEach { partner ->
                            DiceTagChip(text = "${partner.name} · ${partner.tag}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HallOfFameStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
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
            fontSize = 11.sp
        )
    }
}

@Composable
private fun FeaturedAchievementCard(
    achievement: DiceAchievement,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(264.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF111113),
        border = BorderStroke(1.dp, Color(0xFF27272A))
    ) {
        Column {
            HazardStripeBar()
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DiceTagChip(text = achievement.badge)
                    Text(
                        text = achievement.dateLabel,
                        color = Color(0xFFA1A1AA),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = achievement.title,
                    color = Color(0xFFFAF8F4),
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 21.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = achievement.teamOrWinner,
                    color = Color(0xFFFACC15),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = achievement.highlightMetric,
                    color = Color(0xFFD4D4D8),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun AchievementListCard(
    achievement: DiceAchievement,
    onClick: () -> Unit
) {
    DiceCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DiceTagChip(text = achievement.category.label)
                DiceTagChip(
                    text = achievement.badge,
                    backgroundColor = Color(0xFFFEE2E2)
                )
            }
            Text(
                text = achievement.dateLabel,
                color = DiceMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = achievement.title,
            color = DiceInk,
            fontSize = 16.sp,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = achievement.shortSummary,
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
                text = achievement.teamOrWinner,
                color = DiceInk,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (achievement.media.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${achievement.media.size} media →",
                    color = DiceRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun AchievementDetailScreen(
    achievement: DiceAchievement,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activePhoto by remember { mutableStateOf<EventPhoto?>(null) }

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
                    text = "Achievement",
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
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DiceTagChip(text = achievement.category.label)
                DiceTagChip(text = achievement.badge, backgroundColor = Color(0xFFFEE2E2))
            }

            Text(
                text = achievement.title,
                color = DiceInk,
                fontSize = 22.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp
            )

            DiceCard {
                AchievementMetaRow(icon = Icons.Outlined.Person, label = "Honoree / Team", value = achievement.teamOrWinner)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                AchievementMetaRow(icon = Icons.Outlined.DateRange, label = "Date", value = achievement.dateLabel)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                AchievementMetaRow(icon = Icons.Outlined.Star, label = "Recognition", value = achievement.highlightMetric)
            }

            if (achievement.media.isNotEmpty()) {
                Column {
                    Text(
                        text = "Photographs & Supporting Media",
                        color = DiceInk,
                        fontSize = 16.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(achievement.media, key = { it.id }) { photo ->
                            Surface(
                                modifier = Modifier
                                    .width(204.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { activePhoto = photo },
                                shape = RoundedCornerShape(14.dp),
                                color = DiceSurface,
                                border = BorderStroke(1.dp, DiceBorder)
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(120.dp)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(Color(photo.accentHex), Color(0xFF18181B))
                                                )
                                            )
                                    ) {
                                        if (photo.drawableResId != null) {
                                            Image(
                                                painter = painterResource(id = photo.drawableResId),
                                                contentDescription = photo.caption,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        DiceTagChip(
                                            text = photo.tag,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(10.dp)
                                        )
                                        if (photo.drawableResId == null) {
                                            DiceLogoMark(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .align(Alignment.BottomEnd)
                                                    .padding(10.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = photo.caption,
                                        color = DiceInk,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            DiceCard {
                Text(
                    text = "Story & Impact",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                achievement.fullDescription.forEachIndexed { idx, para ->
                    Text(
                        text = para,
                        color = DiceMuted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    if (idx < achievement.fullDescription.lastIndex) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    activePhoto?.let { photo ->
        AlertDialog(
            onDismissRequest = { activePhoto = null },
            containerColor = Color(0xFF111113),
            title = {
                DiceTagChip(text = photo.tag)
            },
            text = {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(photo.accentHex), Color(0xFF111113))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photo.drawableResId != null) {
                            Image(
                                painter = painterResource(id = photo.drawableResId),
                                contentDescription = photo.caption,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                DiceLogoMark(modifier = Modifier.size(44.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = photo.tag.uppercase(),
                                    color = Color(0xFFFACC15),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = photo.caption,
                        color = Color(0xFFD4D4D8),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { activePhoto = null }) {
                    Text("Close", color = Color(0xFFFACC15), fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun AchievementMetaRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DiceRed,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = label, color = DiceMuted, fontSize = 11.sp)
            Text(text = value, color = DiceInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
