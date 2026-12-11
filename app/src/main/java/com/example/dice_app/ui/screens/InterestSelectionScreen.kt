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
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceYellow

private val AVAILABLE_INTERESTS = listOf(
    "Embedded Systems",
    "Robotics & Drones",
    "Edge AI & Vision",
    "IoT & LoRaWAN",
    "EV & Power Systems",
    "VLSI & FPGA",
    "3D Printing & CAD",
    "Assistive Tech",
    "Hackathons",
    "Patent & Grants"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestSelectionScreen(
    initialInterests: List<String>,
    onBack: () -> Unit,
    onComplete: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedInterests by rememberSaveable {
        mutableStateOf(initialInterests.toSet())
    }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    OnboardingScaffold(
        step = 5,
        totalSteps = 5,
        title = "Pick your interests",
        subtitle = "Select at least 2 domains so DICE can tailor workshops, lab kits, and open projects.",
        primaryButtonText = "Finish & Enter DICE",
        onPrimaryClick = {
            if (selectedInterests.size < 2) {
                errorMessage = "Please select at least 2 interests to continue."
            } else {
                onComplete(selectedInterests.toList())
            }
        },
        onBackClick = onBack,
        errorMessage = errorMessage,
        modifier = modifier
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AVAILABLE_INTERESTS.forEach { interest ->
                val isSelected = interest in selectedInterests
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            selectedInterests = if (isSelected) {
                                selectedInterests - interest
                            } else {
                                selectedInterests + interest
                            }
                            errorMessage = null
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) DiceYellow else DiceSurface,
                    border = BorderStroke(1.dp, if (isSelected) DiceInk else DiceBorder)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = if (isSelected) "✓ $interest" else interest,
                            color = DiceInk,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "${selectedInterests.size} selected (minimum 2)",
            color = DiceMuted,
            fontSize = 12.sp
        )
    }
}
