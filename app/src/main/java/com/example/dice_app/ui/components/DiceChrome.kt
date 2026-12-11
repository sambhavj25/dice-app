package com.example.dice_app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.ui.theme.DiceBackground
import com.example.dice_app.ui.theme.DiceBorder
import com.example.dice_app.ui.theme.DiceInk
import com.example.dice_app.ui.theme.DiceMuted
import com.example.dice_app.ui.theme.DiceRed
import com.example.dice_app.ui.theme.DiceStripeDark
import com.example.dice_app.ui.theme.DiceStripeGold
import com.example.dice_app.ui.theme.DiceSurface
import com.example.dice_app.ui.theme.DiceSurfaceElevated
import com.example.dice_app.ui.theme.DiceYellow

enum class DiceTab(val label: String) {
    HOME("Home"),
    EVENTS("Events"),
    APPLY("Apply"),
    PROJECTS("Projects"),
    PROFILE("Profile")
}

@Composable
fun HazardStripeBar(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
    ) {
        clipRect {
            drawRect(color = DiceStripeDark)
            val stripeWidth = 10.dp.toPx()
            val step = stripeWidth * 2f
            var x = -size.height
            while (x < size.width + size.height) {
                val path = Path().apply {
                    moveTo(x, size.height)
                    lineTo(x + stripeWidth, size.height)
                    lineTo(x + stripeWidth + size.height, 0f)
                    lineTo(x + size.height, 0f)
                    close()
                }
                drawPath(path = path, color = DiceStripeGold)
                x += step
            }
        }
    }
}

@Composable
fun DiceLogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(28.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        val wingPath = Path().apply {
            moveTo(w * 0.12f, h * 0.30f)
            lineTo(w * 0.56f, h * 0.18f)
            lineTo(w * 0.88f, h * 0.52f)
            lineTo(w * 0.54f, h * 0.84f)
            close()
        }
        drawPath(wingPath, color = DiceRed, style = stroke)
        drawLine(DiceRed, Offset(w * 0.24f, h * 0.42f), Offset(w * 0.68f, h * 0.42f), strokeWidth = 1.4.dp.toPx())
        drawLine(DiceRed, Offset(w * 0.32f, h * 0.56f), Offset(w * 0.66f, h * 0.56f), strokeWidth = 1.4.dp.toPx())
        drawLine(DiceRed, Offset(w * 0.42f, h * 0.70f), Offset(w * 0.60f, h * 0.70f), strokeWidth = 1.4.dp.toPx())
    }
}

@Composable
fun DiceTopBar(
    hasUnreadNotifications: Boolean = true,
    onNotificationClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DiceBackground)
            .statusBarsPadding()
    ) {
        HazardStripeBar()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DiceLogoMark()
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "DICE",
                        color = DiceInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 17.sp
                    )
                    Text(
                        text = "CHITKARA · CUIET",
                        color = DiceMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onNotificationClick),
                shape = RoundedCornerShape(10.dp),
                color = DiceSurfaceElevated,
                border = BorderStroke(1.dp, DiceBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = DiceInk,
                        modifier = Modifier.size(19.dp)
                    )
                    if (hasUnreadNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-7).dp, y = 7.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(DiceStripeGold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiceBottomBar(
    selectedTab: DiceTab,
    onTabSelected: (DiceTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DiceSurfaceElevated)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 1.dp, color = DiceBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DiceTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val tint = if (isSelected) DiceRed else DiceMuted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) DiceYellow else Color.Transparent)
                            .padding(horizontal = 16.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (tab) {
                            DiceTab.HOME -> Icon(
                                imageVector = Icons.Outlined.Home,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                            DiceTab.EVENTS -> Icon(
                                imageVector = Icons.Outlined.DateRange,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                            DiceTab.APPLY -> Icon(
                                imageVector = Icons.Outlined.AddCircle,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                            DiceTab.PROJECTS -> ProjectsNodeIcon(tint = tint)
                            DiceTab.PROFILE -> Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        color = tint,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectsNodeIcon(tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val stroke = Stroke(width = 1.6.dp.toPx())
        val r = 2.6.dp.toPx()
        drawCircle(color = tint, radius = r, center = Offset(size.width * 0.5f, size.height * 0.28f), style = stroke)
        drawCircle(color = tint, radius = r, center = Offset(size.width * 0.26f, size.height * 0.72f), style = stroke)
        drawCircle(color = tint, radius = r, center = Offset(size.width * 0.74f, size.height * 0.72f), style = stroke)
    }
}

@Composable
fun DiceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val clickableModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }
    Surface(
        modifier = clickableModifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = DiceSurface,
        border = BorderStroke(1.dp, DiceBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
fun DiceTagChip(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = DiceYellow
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = DiceInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun EventSummaryCard(
    event: DiceEvent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DiceCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DiceTagChip(text = event.tag)
            Text(
                text = event.shortDateTime,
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
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = DiceMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = event.venue,
                color = DiceMuted,
                fontSize = 12.sp
            )
        }
    }
}
