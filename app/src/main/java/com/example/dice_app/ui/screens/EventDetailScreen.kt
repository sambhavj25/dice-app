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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.ui.components.DiceTagChip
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
fun EventDetailScreen(
    event: DiceEvent,
    isRegistered: Boolean,
    onBackClick: () -> Unit,
    onToggleRegister: () -> Unit,
    onShareClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailIconButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBackClick
                )
                Text(
                    text = "Event details",
                    color = DiceInk,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                DetailIconButton(
                    icon = Icons.Outlined.Share,
                    contentDescription = "Share",
                    onClick = onShareClick
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp)
        ) {
            EventHeroBanner()
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                DiceTagChip(text = event.tag)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = event.organizer,
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = event.title,
                color = DiceInk,
                fontSize = 22.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp,
                letterSpacing = (-0.3).sp
            )

            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = DiceSurface,
                border = BorderStroke(1.dp, DiceBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    EventMetaRow(
                        icon = Icons.Outlined.DateRange,
                        label = "Date & time",
                        primary = event.fullDateTime,
                        secondary = null
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        thickness = 1.dp,
                        color = DiceBorder
                    )
                    EventMetaRow(
                        icon = Icons.Outlined.LocationOn,
                        label = "Venue",
                        primary = event.venue,
                        secondary = event.campus
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "About this event",
                color = DiceInk,
                fontSize = 16.sp,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            event.aboutParagraphs.forEachIndexed { index, paragraph ->
                Text(
                    text = paragraph,
                    color = DiceMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                if (index < event.aboutParagraphs.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    onToggleRegister()
                    uriHandler.openUri(event.registrationUrl)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRegistered) DiceInk else DiceRed,
                    contentColor = DiceSurfaceElevated
                )
            ) {
                Text(
                    text = if (isRegistered) "Registered · Open Form ↗" else "Register (External Form) ↗",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = event.registrationUrl,
                color = DiceMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun DetailIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = DiceSurfaceElevated,
        border = BorderStroke(1.dp, DiceBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = DiceInk,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun EventMetaRow(
    icon: ImageVector,
    label: String,
    primary: String,
    secondary: String?
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(DiceYellow),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DiceInk,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                color = DiceMuted,
                fontSize = 11.sp
            )
            Text(
                text = primary,
                color = DiceInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            if (secondary != null) {
                Text(
                    text = secondary,
                    color = DiceMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun EventHeroBanner() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        shape = RoundedCornerShape(16.dp),
        color = DiceSurface,
        border = BorderStroke(1.dp, DiceBorder)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFD5D1C5), Color(0xFFEAE5D7), Color(0xFFD0CCC0))
                )
            )
            val cardW = size.width * 0.40f
            val cardH = size.height * 0.90f
            val cardLeft = (size.width - cardW) / 2f
            val cardTop = size.height * 0.05f
            drawRoundRect(
                color = Color(0xFFF3EFE4),
                topLeft = Offset(cardLeft, cardTop),
                size = Size(cardW, cardH),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            val cx = size.width / 2f
            val cy = size.height / 2f
            // Circuit traces
            val traceColor = DiceStripeGold.copy(alpha = 0.7f)
            drawLine(traceColor, Offset(cx - 42.dp.toPx(), cy - 28.dp.toPx()), Offset(cx - 14.dp.toPx(), cy - 28.dp.toPx()), strokeWidth = 2.dp.toPx())
            drawLine(traceColor, Offset(cx - 14.dp.toPx(), cy - 28.dp.toPx()), Offset(cx - 14.dp.toPx(), cy - 6.dp.toPx()), strokeWidth = 2.dp.toPx())
            drawLine(traceColor, Offset(cx + 18.dp.toPx(), cy + 28.dp.toPx()), Offset(cx + 46.dp.toPx(), cy + 28.dp.toPx()), strokeWidth = 2.dp.toPx())
            // Chip node
            drawRoundRect(
                color = DiceInk,
                topLeft = Offset(cx - 14.dp.toPx(), cy - 14.dp.toPx()),
                size = Size(28.dp.toPx(), 28.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(color = DiceStripeGold, radius = 5.dp.toPx(), center = Offset(cx, cy))
            // Robotic arm accent
            drawLine(DiceInk, Offset(cx + 16.dp.toPx(), cy + 44.dp.toPx()), Offset(cx + 28.dp.toPx(), cy + 4.dp.toPx()), strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            drawLine(DiceInk, Offset(cx + 28.dp.toPx(), cy + 4.dp.toPx()), Offset(cx + 4.dp.toPx(), cy - 12.dp.toPx()), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}
