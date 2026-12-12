package com.example.dice_app.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.DiceOpportunity
import com.example.dice_app.model.OpportunityCategory
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceEmptyStateCard
import com.example.dice_app.ui.components.DiceRefreshableBox
import com.example.dice_app.ui.components.DiceTagChip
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
fun OpportunitiesScreen(
    opportunities: List<DiceOpportunity>,
    savedOpportunityIds: Set<String>,
    onToggleSave: (DiceOpportunity) -> Unit,
    onBackClick: () -> Unit,
    onOpportunityClick: (DiceOpportunity) -> Unit,
    isLoading: Boolean = false,
    isRefreshing: Boolean = false,
    errorMessage: String? = null,
    onRefresh: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedCategory by rememberSaveable { mutableStateOf(OpportunityCategory.ALL) }
    var savedOnly by rememberSaveable { mutableStateOf(false) }

    val nowMillis = remember { System.currentTimeMillis() }
    val activeOpportunities = remember(opportunities, nowMillis) {
        opportunities.filter { it.expiresAtMillis > nowMillis }
    }
    val expiredCount = opportunities.size - activeOpportunities.size

    val filtered = activeOpportunities.filter { opp ->
        val matchesCat = selectedCategory == OpportunityCategory.ALL || opp.category == selectedCategory
        val matchesSaved = !savedOnly || opp.id in savedOpportunityIds
        matchesCat && matchesSaved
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
                    text = "Opportunities",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(38.dp))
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
                        text = "Explore Opportunities",
                        color = DiceInk,
                        fontSize = 23.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${activeOpportunities.size} active · $expiredCount outdated auto-expired",
                        color = DiceMuted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OpportunityCategory.entries.forEach { category ->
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
                                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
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
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                                Text(
                                    text = "★ Saved (${savedOpportunityIds.size})",
                                    color = if (savedOnly) DiceSurfaceElevated else DiceInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    DiceEmptyStateCard(
                        title = if (savedOnly) "No saved opportunities" else "No active opportunities here",
                        message = if (savedOnly) {
                            "Tap ☆ on any opportunity card to save it for later."
                        } else {
                            "Try selecting another category or reset your filters."
                        },
                        actionLabel = "Show All Opportunities",
                        onAction = {
                            selectedCategory = OpportunityCategory.ALL
                            savedOnly = false
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { opp ->
                    val isSaved = opp.id in savedOpportunityIds
                    DiceCard(onClick = { onOpportunityClick(opp) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DiceTagChip(text = opp.category.label)
                                DiceTagChip(
                                    text = opp.badge,
                                    backgroundColor = Color(0xFFFEE2E2)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = opp.deadline,
                                    color = DiceMuted,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSaved) "★" else "☆",
                                    color = if (isSaved) DiceRed else DiceMuted,
                                    fontSize = 16.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onToggleSave(opp) }
                                        .padding(horizontal = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = opp.title,
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = opp.subtitle,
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
                                text = "Eligibility: ${opp.eligibility}",
                                color = DiceInk,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Details →",
                                color = DiceRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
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
fun OpportunityDetailScreen(
    opportunity: DiceOpportunity,
    isSaved: Boolean,
    onBackClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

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
                    text = "Opportunity",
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
                            .clickable {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                                onToggleSave()
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSaved) DiceYellow else DiceSurfaceElevated,
                        border = BorderStroke(1.dp, DiceBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isSaved) "★" else "☆",
                                color = if (isSaved) DiceRed else DiceInk,
                                fontSize = 17.sp
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val shareText = "${opportunity.title} (${opportunity.organization})\nDeadline: ${opportunity.deadline}\nApply: ${opportunity.applyUrl}"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, opportunity.title)
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share DICE Opportunity"))
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = DiceSurfaceElevated,
                        border = BorderStroke(1.dp, DiceBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share Opportunity",
                                tint = DiceInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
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
                DiceTagChip(text = opportunity.category.label)
                DiceTagChip(text = opportunity.badge, backgroundColor = Color(0xFFFEE2E2))
            }

            Text(
                text = opportunity.title,
                color = DiceInk,
                fontSize = 22.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp
            )

            DiceCard {
                OpportunityMetaRow(Icons.Outlined.Person, "Offered by", opportunity.organization)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                OpportunityMetaRow(Icons.Outlined.Info, "Eligibility", opportunity.eligibility)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                OpportunityMetaRow(Icons.Outlined.DateRange, "Application Deadline", opportunity.deadline)
            }

            DiceCard {
                Text(
                    text = "About this opportunity",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = opportunity.description,
                    color = DiceMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }

            Button(
                onClick = { uriHandler.openUri(opportunity.applyUrl) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DiceRed,
                    contentColor = DiceSurfaceElevated
                )
            ) {
                Text(
                    text = "Apply Externally ↗",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = opportunity.applyUrl,
                color = DiceMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun OpportunityMetaRow(
    icon: ImageVector,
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
