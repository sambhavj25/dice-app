package com.example.dice_app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.IdeaBoxCategory
import com.example.dice_app.model.IdeaSubmission
import com.example.dice_app.model.IdeaSubmissionStatus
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
import com.example.dice_app.ui.theme.DiceYellow
import com.example.dice_app.ui.theme.SpaceGroteskFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IdeaBoxScreen(
    submissions: List<IdeaSubmission>,
    onBackClick: () -> Unit,
    onSubmitIdea: (title: String, description: String, category: IdeaBoxCategory) -> IdeaSubmission,
    modifier: Modifier = Modifier
) {
    var showMySubmissions by rememberSaveable { mutableStateOf(false) }
    var selectedCategory by rememberSaveable { mutableStateOf(IdeaBoxCategory.IDEAS) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmedSubmission by remember { mutableStateOf<IdeaSubmission?>(null) }
    var statusFilter by rememberSaveable { mutableStateOf<IdeaSubmissionStatus?>(null) }

    val filteredSubmissions = remember(submissions, statusFilter) {
        if (statusFilter == null) submissions else submissions.filter { it.status == statusFilter }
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
                    text = "IdeaBox",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(38.dp))
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "DICE IdeaBox",
                        color = DiceInk,
                        fontSize = 23.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Share ideas, lab suggestions, and student feedback directly with DICE leads.",
                        color = DiceMuted,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IdeaBoxModeChip(
                            label = "Submit New",
                            selected = !showMySubmissions,
                            onClick = { showMySubmissions = false }
                        )
                        IdeaBoxModeChip(
                            label = "My Submissions (${submissions.size})",
                            selected = showMySubmissions,
                            onClick = { showMySubmissions = true }
                        )
                    }
                }
            }

            if (!showMySubmissions) {
                item {
                    DiceCard {
                        Text(
                            text = "Category",
                            color = DiceInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IdeaBoxCategory.entries.forEach { category ->
                                val isSelected = category == selectedCategory
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedCategory = category },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) DiceInk else DiceSurfaceElevated,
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
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Title",
                            color = DiceInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                errorMessage = null
                            },
                            placeholder = { Text("Short, clear title for your idea or feedback", fontSize = 13.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DiceInk,
                                unfocusedBorderColor = DiceBorder,
                                focusedContainerColor = DiceSurfaceElevated,
                                unfocusedContainerColor = DiceSurfaceElevated
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Description",
                            color = DiceInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = description,
                            onValueChange = {
                                description = it
                                errorMessage = null
                            },
                            placeholder = { Text("Explain the suggestion, impact, or feedback in detail...", fontSize = 13.sp) },
                            minLines = 4,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DiceInk,
                                unfocusedBorderColor = DiceBorder,
                                focusedContainerColor = DiceSurfaceElevated,
                                unfocusedContainerColor = DiceSurfaceElevated
                            )
                        )

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = errorMessage!!,
                                color = DiceRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                when {
                                    title.trim().length < 4 ->
                                        errorMessage = "Please enter a title (at least 4 characters)."
                                    description.trim().length < 10 ->
                                        errorMessage = "Please enter a description (at least 10 characters)."
                                    else -> {
                                        val created = onSubmitIdea(title.trim(), description.trim(), selectedCategory)
                                        title = ""
                                        description = ""
                                        confirmedSubmission = created
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DiceRed,
                                contentColor = DiceSurfaceElevated
                            )
                        ) {
                            Text(
                                text = "Submit to IdeaBox",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusFilterChip(
                            label = "All",
                            selected = statusFilter == null,
                            onClick = { statusFilter = null }
                        )
                        IdeaSubmissionStatus.entries.forEach { st ->
                            StatusFilterChip(
                                label = st.label,
                                selected = statusFilter == st,
                                onClick = { statusFilter = st }
                            )
                        }
                    }
                }

                items(filteredSubmissions, key = { it.id }) { item ->
                    DiceCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                DiceTagChip(text = item.category.label)
                                SubmissionStatusPill(status = item.status)
                            }
                            Text(
                                text = item.id,
                                color = DiceMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.title,
                            color = DiceInk,
                            fontSize = 15.sp,
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.description,
                            color = DiceMuted,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        if (item.reviewerNote != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DiceBackground,
                                border = BorderStroke(1.dp, DiceBorder)
                            ) {
                                Text(
                                    text = "DICE Note: ${item.reviewerNote}",
                                    color = DiceInk,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Submitted ${item.submittedAt}",
                            color = DiceMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }

    confirmedSubmission?.let { sub ->
        AlertDialog(
            onDismissRequest = { confirmedSubmission = null },
            containerColor = DiceSurfaceElevated,
            title = {
                Text(
                    text = "Submission Received ✓",
                    color = DiceInk,
                    fontSize = 18.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Your ${sub.category.label.lowercase()} submission has been logged with DICE.",
                        color = DiceMuted,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Reference: ${sub.id} · Status: ${sub.status.label}",
                        color = DiceInk,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmedSubmission = null
                        showMySubmissions = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DiceRed,
                        contentColor = DiceSurfaceElevated
                    )
                ) {
                    Text("View My Submissions")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmedSubmission = null }) {
                    Text("Done", color = DiceMuted)
                }
            }
        )
    }
}

@Composable
private fun SubmissionStatusPill(status: IdeaSubmissionStatus) {
    val bg = when (status) {
        IdeaSubmissionStatus.RECEIVED -> DiceBackground
        IdeaSubmissionStatus.UNDER_REVIEW -> DiceYellow
        IdeaSubmissionStatus.ACCEPTED -> Color(0xFFDCFCE7)
        IdeaSubmissionStatus.DECLINED -> Color(0xFFFEE2E2)
    }
    val fg = when (status) {
        IdeaSubmissionStatus.DECLINED -> DiceRed
        else -> DiceInk
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun IdeaBoxModeChip(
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

@Composable
private fun StatusFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) DiceInk else DiceSurface,
        border = if (selected) null else BorderStroke(1.dp, DiceBorder)
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(
                text = label,
                color = if (selected) DiceSurfaceElevated else DiceInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
