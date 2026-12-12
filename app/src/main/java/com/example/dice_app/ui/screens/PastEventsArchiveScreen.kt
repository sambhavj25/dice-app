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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.EventCategory
import com.example.dice_app.model.EventFeedback
import com.example.dice_app.model.EventPhoto
import com.example.dice_app.model.EventStatus
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceLogoMark
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.HazardStripeBar
import com.example.dice_app.ui.components.PhotoLightboxDialog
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
fun PastEventsArchiveScreen(
    events: List<DiceEvent>,
    onBackClick: () -> Unit,
    onEventClick: (DiceEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(EventCategory.ALL) }

    val pastEvents = remember(events) { events.filter { it.status == EventStatus.PAST } }
    val filteredEvents = remember(pastEvents, searchQuery, selectedCategory) {
        pastEvents.filter { event ->
            val matchesCategory = selectedCategory == EventCategory.ALL || event.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isBlank() ||
                event.title.lowercase().contains(q) ||
                event.venue.lowercase().contains(q) ||
                event.organizer.lowercase().contains(q) ||
                event.pastRecap?.recapSummary?.lowercase()?.contains(q) == true
            matchesCategory && matchesQuery
        }
    }

    val totalAttendees = remember(pastEvents) {
        pastEvents.sumOf { it.pastRecap?.attendanceCount ?: 0 }
    }
    val totalPhotos = remember(pastEvents) {
        pastEvents.sumOf { it.pastRecap?.gallery?.size ?: 0 }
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
                    text = "Past Events Archive",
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
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Event History & Recaps",
                        color = DiceInk,
                        fontSize = 23.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Explore past DICE sessions, photo galleries, highlights, and outcomes.",
                        color = DiceMuted,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    DiceCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ArchiveStat(value = pastEvents.size.toString(), label = "Conducted", modifier = Modifier.weight(1f))
                            ArchiveStat(value = totalAttendees.toString(), label = "Participants", modifier = Modifier.weight(1f))
                            ArchiveStat(value = totalPhotos.toString(), label = "Photos", modifier = Modifier.weight(1f))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search past events, topics, or venues...", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search",
                                tint = DiceMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear",
                                    tint = DiceMuted,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { searchQuery = "" }
                                )
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DiceInk,
                            unfocusedBorderColor = DiceBorder,
                            focusedContainerColor = DiceSurface,
                            unfocusedContainerColor = DiceSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EventCategory.entries.forEach { category ->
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
            }

            if (filteredEvents.isEmpty()) {
                item {
                    DiceCard {
                        Text(
                            text = "No past events found",
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try a different search keyword or category filter.",
                            color = DiceMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(filteredEvents, key = { it.id }) { event ->
                    PastEventArchiveCard(
                        event = event,
                        onClick = { onEventClick(event) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ArchiveStat(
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
private fun PastEventArchiveCard(
    event: DiceEvent,
    onClick: () -> Unit
) {
    val recap = event.pastRecap
    DiceCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DiceTagChip(text = event.tag)
                if (recap != null) {
                    DiceTagChip(
                        text = "${recap.attendanceCount} attended",
                        backgroundColor = Color(0xFFDCFCE7)
                    )
                }
            }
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
            fontSize = 16.sp,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold
        )
        if (recap != null) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = recap.recapSummary,
                color = DiceMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${recap.gallery.size} photos · ${recap.outcomes.firstOrNull().orEmpty()}",
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "View recap →",
                    color = DiceRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PastEventDetailScreen(
    event: DiceEvent,
    submittedFeedback: EventFeedback?,
    onBackClick: () -> Unit,
    onSubmitFeedback: (EventFeedback) -> Unit,
    modifier: Modifier = Modifier
) {
    var activePhotoIndex by remember { mutableStateOf<Int?>(null) }
    val recap = event.pastRecap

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
                    text = "Event Recap & Gallery",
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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Event Details & History Header
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DiceTagChip(text = event.tag)
                    DiceTagChip(text = "Completed", backgroundColor = Color(0xFFDCFCE7))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = event.title,
                    color = DiceInk,
                    fontSize = 22.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 28.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${event.fullDateTime} · ${event.venue}",
                    color = DiceMuted,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // History Metadata Card
            DiceCard {
                ArchiveMetaLine(icon = Icons.Outlined.DateRange, text = event.fullDateTime)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                ArchiveMetaLine(icon = Icons.Outlined.LocationOn, text = "${event.venue}, ${event.campus}")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 1.dp, color = DiceBorder)
                val participantSuffix = if ((recap?.attendanceCount ?: 0) > 0) {
                    " · ${recap!!.attendanceCount} participants"
                } else {
                    ""
                }
                ArchiveMetaLine(icon = Icons.Outlined.Person, text = "${event.organizer}$participantSuffix")
            }

            // Event Photographs & Galleries
            if (recap != null && recap.gallery.isNotEmpty()) {
                Column {
                    Text(
                        text = "Photographs & Gallery",
                        color = DiceInk,
                        fontSize = 16.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(recap.gallery.size, key = { idx -> recap.gallery[idx].id }) { idx ->
                            val photo = recap.gallery[idx]
                            GalleryPhotoTile(
                                photo = photo,
                                onClick = { activePhotoIndex = idx }
                            )
                        }
                    }
                }
            }

            // Event Recaps & Outcomes
            if (recap != null) {
                val paragraphs = remember(recap.recapSummary) {
                    formatRecapParagraphs(recap.recapSummary)
                }
                val shortOutcomes = remember(recap.outcomes) {
                    recap.outcomes.filter { it.length <= 32 }
                }
                val longOutcomes = remember(recap.outcomes) {
                    recap.outcomes.filter { it.length > 32 }
                }
                DiceCard {
                    Text(
                        text = "Recap & Outcomes",
                        color = DiceInk,
                        fontSize = 16.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    paragraphs.forEachIndexed { pIdx, paragraph ->
                        Text(
                            text = paragraph,
                            color = DiceMuted,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp
                        )
                        if (pIdx < paragraphs.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    if (shortOutcomes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            shortOutcomes.forEach { outcome ->
                                DiceTagChip(text = outcome)
                            }
                        }
                    }
                    if (longOutcomes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        longOutcomes.forEachIndexed { oIdx, outcome ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    color = DiceRed,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = outcome,
                                    color = DiceInk,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }
                            if (oIdx < longOutcomes.lastIndex) {
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                        }
                    }
                }

                // Highlights & Key Moments
                DiceCard {
                    Text(
                        text = "Highlights & Key Moments",
                        color = DiceInk,
                        fontSize = 16.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    recap.highlights.forEachIndexed { idx, highlight ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(DiceYellow),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    color = DiceInk,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = highlight,
                                color = DiceInk,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                        if (idx < recap.highlights.lastIndex) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // Feedback & Rating for past event
            ArchiveFeedbackSection(
                submittedFeedback = submittedFeedback,
                onSubmitFeedback = onSubmitFeedback
            )
        }
    }

    activePhotoIndex?.let { index ->
        PhotoLightboxDialog(
            photos = recap?.gallery.orEmpty(),
            initialIndex = index,
            onDismiss = { activePhotoIndex = null }
        )
    }
}

@Composable
private fun GalleryPhotoTile(
    photo: EventPhoto,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = DiceSurface,
        border = BorderStroke(1.dp, DiceBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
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

@Composable
private fun ArchiveMetaLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DiceMuted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = DiceInk,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun ArchiveFeedbackSection(
    submittedFeedback: EventFeedback?,
    onSubmitFeedback: (EventFeedback) -> Unit
) {
    var rating by rememberSaveable { mutableIntStateOf(submittedFeedback?.rating ?: 0) }
    var comment by rememberSaveable { mutableStateOf(submittedFeedback?.comment.orEmpty()) }

    DiceCard {
        Text(
            text = "Rate This Past Event",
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { star ->
                    Text(
                        text = if (star <= rating) "★" else "☆",
                        color = if (star <= rating) DiceRed else DiceMuted,
                        fontSize = 24.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { rating = star }
                            .padding(horizontal = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                placeholder = { Text("Add a review (optional)...", fontSize = 13.sp) },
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
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (rating > 0) onSubmitFeedback(EventFeedback(rating, comment.trim()))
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
                Text("Submit Rating", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun formatRecapParagraphs(raw: String): List<String> {
    val normalized = raw.replace("\r\n", "\n").trim()
    if (normalized.isBlank()) return emptyList()
    val explicit = normalized.split(Regex("\\n+")).map { it.trim() }.filter { it.isNotBlank() }
    val result = mutableListOf<String>()
    for (block in explicit) {
        if (block.length <= 210) {
            result.add(block)
        } else {
            val sentences = block.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
            if (sentences.size <= 2) {
                result.add(block)
            } else {
                sentences.chunked(2).forEach { chunk ->
                    result.add(chunk.joinToString(" "))
                }
            }
        }
    }
    return result
}
