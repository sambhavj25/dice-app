package com.example.dice_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.dice_app.ui.components.OnboardingScaffold
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceSurfaceElevated

private val DEPARTMENTS = listOf("CSE", "ECE", "AI & DS", "ME", "EE", "Biotech")
private val ACADEMIC_YEARS = listOf(
    "1st Year" to "Semester 2",
    "2nd Year" to "Semester 4",
    "3rd Year" to "Semester 6",
    "4th Year" to "Semester 8"
)

@Composable
fun NameInputStep(
    initialName: String,
    rollNumber: String,
    onBack: () -> Unit,
    onContinue: (fullName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by rememberSaveable { mutableStateOf(initialName) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    OnboardingScaffold(
        step = 3,
        totalSteps = 5,
        title = "What should we call you?",
        subtitle = "This name will appear on your DICE profile and event passes (Roll No. $rollNumber).",
        primaryButtonText = "Continue",
        onPrimaryClick = {
            if (fullName.trim().length < 2) {
                errorMessage = "Please enter your full name."
            } else {
                onContinue(fullName.trim())
            }
        },
        onBackClick = onBack,
        errorMessage = errorMessage,
        modifier = modifier
    ) {
        Text(
            text = "Full Name",
            color = DiceInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = fullName,
            onValueChange = {
                fullName = it
                errorMessage = null
            },
            placeholder = { Text("e.g. Aarav Sharma", fontSize = 15.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademicDetailsStep(
    initialDepartment: String?,
    initialYear: String?,
    onBack: () -> Unit,
    onContinue: (department: String, academicYear: String, semester: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var department by rememberSaveable { mutableStateOf(initialDepartment) }
    var academicYear by rememberSaveable { mutableStateOf(initialYear) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    OnboardingScaffold(
        step = 4,
        totalSteps = 5,
        title = "Department & year",
        subtitle = "Help us match you with peer cohorts, lab mentors, and open projects.",
        primaryButtonText = "Continue",
        onPrimaryClick = {
            when {
                department == null ->
                    errorMessage = "Please select your department."
                academicYear == null ->
                    errorMessage = "Please select your academic year."
                else -> {
                    val semester = ACADEMIC_YEARS.find { it.first == academicYear }?.second ?: "Semester 4"
                    onContinue(department!!, academicYear!!, semester)
                }
            }
        },
        onBackClick = onBack,
        errorMessage = errorMessage,
        modifier = modifier
    ) {
        Text(
            text = "Department",
            color = DiceInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DEPARTMENTS.forEach { dept ->
                OnboardingChip(
                    label = dept,
                    selected = dept == department,
                    onClick = {
                        department = dept
                        errorMessage = null
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Academic Year",
            color = DiceInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ACADEMIC_YEARS.forEach { (yr, _) ->
                OnboardingChip(
                    label = yr,
                    selected = yr == academicYear,
                    onClick = {
                        academicYear = yr
                        errorMessage = null
                    }
                )
            }
        }
    }
}

@Composable
private fun OnboardingChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) DiceInk else DiceSurface,
        border = if (selected) null else BorderStroke(1.dp, DiceBorder)
    ) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = label,
                color = if (selected) DiceSurfaceElevated else DiceInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
