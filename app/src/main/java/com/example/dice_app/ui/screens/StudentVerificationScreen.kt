package com.example.dice_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.auth.AuthRepository
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.OnboardingScaffold
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceYellow

@Composable
fun RollAndEmailStep(
    initialRollNumber: String,
    initialEmail: String,
    onBackToLogin: () -> Unit,
    onContinue: (rollNumber: String, email: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var rollNumber by rememberSaveable { mutableStateOf(initialRollNumber) }
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    OnboardingScaffold(
        step = 1,
        totalSteps = 5,
        title = "Your university details",
        subtitle = "Enter your Chitkara Rajpura roll number and official university email.",
        primaryButtonText = "Continue",
        onPrimaryClick = {
            when {
                rollNumber.length < 6 ->
                    errorMessage = "Enter a valid university roll number (at least 6 digits)."
                !AuthRepository.isAllowedChitkaraEmail(email) ->
                    errorMessage = "Enter a valid @chitkara.edu.in email address."
                else -> onContinue(rollNumber.trim(), email.trim().lowercase())
            }
        },
        onBackClick = onBackToLogin,
        errorMessage = errorMessage,
        modifier = modifier
    ) {
        Text(
            text = "University Roll Number",
            color = DiceInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = rollNumber,
            onValueChange = {
                rollNumber = it.filter { ch -> ch.isDigit() }
                errorMessage = null
            },
            placeholder = { Text("Enter your university roll number", fontSize = 14.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DiceInk,
                unfocusedBorderColor = DiceBorder,
                focusedContainerColor = DiceSurface,
                unfocusedContainerColor = DiceSurface
            )
        )

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "University Email (@chitkara.edu.in)",
            color = DiceInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            placeholder = { Text("Enter your @chitkara.edu.in email", fontSize = 14.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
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

@Composable
fun IdentityOtpStep(
    email: String,
    onBack: () -> Unit,
    onVerified: () -> Unit,
    modifier: Modifier = Modifier
) {
    var otpCode by rememberSaveable { mutableStateOf("") }
    var codeSent by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    OnboardingScaffold(
        step = 2,
        totalSteps = 5,
        title = "Verify your email",
        subtitle = "Send and enter the 6-digit verification code to confirm your @chitkara.edu.in identity.",
        primaryButtonText = "Verify & Continue",
        onPrimaryClick = {
            when {
                !codeSent ->
                    errorMessage = "Tap Send Code first to receive your verification code."
                otpCode != "123456" && otpCode.length != 6 ->
                    errorMessage = "Enter the 6-digit verification code."
                otpCode.length != 6 ->
                    errorMessage = "Verification code must be 6 digits."
                else -> onVerified()
            }
        },
        onBackClick = onBack,
        errorMessage = errorMessage,
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = DiceSurface,
            border = BorderStroke(1.dp, DiceBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Email to verify",
                        color = DiceMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = email,
                        color = DiceInk,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                DiceTagChip(
                    text = "Unverified",
                    backgroundColor = DiceYellow
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "6-Digit Verification Code",
                color = DiceInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedButton(
                onClick = {
                    codeSent = true
                    errorMessage = null
                },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, DiceBorder)
            ) {
                Text(
                    text = if (codeSent) "Resend Code" else "Send Code",
                    color = DiceInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = otpCode,
            onValueChange = {
                if (it.length <= 6) otpCode = it.filter { ch -> ch.isDigit() }
                errorMessage = null
            },
            placeholder = { Text("Enter 6-digit code", fontSize = 14.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = DiceInk,
                unfocusedBorderColor = DiceBorder,
                focusedContainerColor = DiceSurface,
                unfocusedContainerColor = DiceSurface
            )
        )

        if (codeSent) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Code sent to $email (for demo testing, enter 123456).",
                color = DiceMuted,
                fontSize = 12.sp
            )
        }
    }
}
