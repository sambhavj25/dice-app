package com.example.dice_app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.ui.components.DiceCard
import com.example.dice_app.ui.components.DiceTagChip
import com.example.dice_app.ui.components.DiceWordmarkLogo
import com.example.dice_app.ui.components.HazardBorderCard
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.DiceYellow
import com.example.dice_app.ui.theme.SpaceGroteskFamily

@Composable
fun WhatsAppQrScreen(
    onBackClick: () -> Unit,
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
                    text = "DICE WhatsApp",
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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HazardBorderCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderWidth = 5.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DiceWordmarkLogo(
                            onDarkSurface = true,
                            modifier = Modifier.height(26.dp)
                        )
                        DiceTagChip(
                            text = "WHATSAPP GROUP",
                            backgroundColor = Color(0xFFDCFCE7)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Scan to Join DICE",
                        color = Color(0xFFFAF8F4),
                        fontSize = 22.sp,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Official student community for lab updates, hackathons, workshops & project teams",
                        color = Color(0xFFA1A1AA),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Blank QR Code slot ready for the group QR image
                    Surface(
                        modifier = Modifier.size(220.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFAF8F4)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokePx = 2.dp.toPx()
                                val cornerLen = 22.dp.toPx()
                                val inset = 6.dp.toPx()
                                val w = size.width
                                val h = size.height

                                // Subtle dashed inner frame
                                drawRect(
                                    color = Color(0xFFD4D4D8),
                                    topLeft = Offset(inset, inset),
                                    size = androidx.compose.ui.geometry.Size(w - inset * 2, h - inset * 2),
                                    style = Stroke(
                                        width = 1.2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                    )
                                )

                                // Four scanner corner brackets
                                val bracketColor = Color(0xFF111113)
                                // Top-left
                                drawLine(bracketColor, Offset(0f, cornerLen), Offset(0f, 0f), strokePx, StrokeCap.Round)
                                drawLine(bracketColor, Offset(0f, 0f), Offset(cornerLen, 0f), strokePx, StrokeCap.Round)
                                // Top-right
                                drawLine(bracketColor, Offset(w - cornerLen, 0f), Offset(w, 0f), strokePx, StrokeCap.Round)
                                drawLine(bracketColor, Offset(w, 0f), Offset(w, cornerLen), strokePx, StrokeCap.Round)
                                // Bottom-left
                                drawLine(bracketColor, Offset(0f, h - cornerLen), Offset(0f, h), strokePx, StrokeCap.Round)
                                drawLine(bracketColor, Offset(0f, h), Offset(cornerLen, h), strokePx, StrokeCap.Round)
                                // Bottom-right
                                drawLine(bracketColor, Offset(w - cornerLen, h), Offset(w, h), strokePx, StrokeCap.Round)
                                drawLine(bracketColor, Offset(w, h), Offset(w, h - cornerLen), strokePx, StrokeCap.Round)
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "QR CODE",
                                    color = Color(0xFF71717A),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.4.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Coming Soon",
                                    color = Color(0xFFA1A1AA),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "CHITKARA UNIVERSITY · RAJPURA CAMPUS",
                        color = Color(0xFFFACC15),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.9.sp
                    )
                }
            }

            DiceCard {
                Text(
                    text = "How to Join",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                JoinStepRow(number = "1", text = "Open WhatsApp on your phone or use your camera app.")
                Spacer(modifier = Modifier.height(8.dp))
                JoinStepRow(number = "2", text = "Point your scanner at the official DICE QR code above.")
                Spacer(modifier = Modifier.height(8.dp))
                JoinStepRow(number = "3", text = "Tap Join Group to receive lab updates, event links, and team announcements.")
            }
        }
    }
}

@Composable
private fun JoinStepRow(number: String, text: String) {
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
                text = number,
                color = DiceInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            color = DiceMuted,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}
