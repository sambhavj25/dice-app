package com.example.dice_app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.example.dice_app.R
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dice_app.model.DiceEvent
import com.example.dice_app.model.EventStatus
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
import com.example.dice_app.ui.theme.SpaceGroteskFamily
import com.example.dice_app.ui.theme.isDiceDarkTheme

enum class DiceTab(val label: String) {
    HOME("Home"),
    EVENTS("Events"),
    EXPLORE("Explore"),
    APPLY("Apply"),
    PROFILE("Profile")
}

@Composable
fun HazardStripeBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(99.dp))
            .drawWithCache {
                val stripeWidth = 8.dp.toPx()
                val step = stripeWidth * 2f
                val stripesPath = Path().apply {
                    var x = -size.height * 2f
                    while (x < size.width + size.height * 2f) {
                        moveTo(x, size.height)
                        lineTo(x + stripeWidth, size.height)
                        lineTo(x + stripeWidth + size.height, 0f)
                        lineTo(x + size.height, 0f)
                        close()
                        x += step
                    }
                }
                onDrawBehind {
                    clipRect {
                        drawRect(color = Color(0xFF18181B))
                        drawPath(path = stripesPath, color = Color(0xFFEAB308))
                    }
                }
            }
    )
}

@Composable
fun HazardBorderCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 5.dp,
    containerColor: Color = Color(0xFF111113),
    content: @Composable () -> Unit
) {
    val innerRadius = (cornerRadius - borderWidth).coerceAtLeast(4.dp)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .drawWithCache {
                val stripeWidth = 8.dp.toPx()
                val step = stripeWidth * 2f
                val stripesPath = Path().apply {
                    var x = -size.height
                    while (x < size.width + size.height) {
                        moveTo(x, size.height)
                        lineTo(x + stripeWidth, size.height)
                        lineTo(x + stripeWidth + size.height, 0f)
                        lineTo(x + size.height, 0f)
                        close()
                        x += step
                    }
                }
                onDrawBehind {
                    clipRect {
                        drawRect(color = Color(0xFF18181B))
                        drawPath(path = stripesPath, color = Color(0xFFEAB308))
                    }
                }
            }
            .padding(borderWidth)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(innerRadius),
            color = containerColor
        ) {
            content()
        }
    }
}

@Composable
fun DiceLogoMark(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_dice_cube),
        contentDescription = "DICE Cube Logo",
        modifier = modifier.size(36.dp)
    )
}

@Composable
fun DiceWordmarkLogo(
    modifier: Modifier = Modifier,
    onDarkSurface: Boolean = false
) {
    Image(
        painter = painterResource(
            id = if (onDarkSurface) R.drawable.ic_dice_wordmark_logo_light else R.drawable.ic_dice_wordmark_logo
        ),
        contentDescription = "DICE Logo",
        modifier = modifier.height(34.dp)
    )
}

@Composable
fun DiceTopBar(
    hasUnreadNotifications: Boolean = true,
    onSearchClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DiceBackground)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                DiceWordmarkLogo(
                    onDarkSurface = isDiceDarkTheme,
                    modifier = Modifier.height(40.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Chitkara University",
                    color = DiceMuted,
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.6.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSearchClick),
                    shape = RoundedCornerShape(10.dp),
                    color = DiceSurfaceElevated,
                    border = BorderStroke(1.dp, DiceBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = DiceInk,
                            modifier = Modifier.size(19.dp)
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
        HazardStripeBar()
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
fun DiceBottomBar(
    selectedTab: DiceTab,
    onTabSelected: (DiceTab) -> Unit,
    isDiceMember: Boolean = false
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
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Top
        ) {
            DiceTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val tint = if (isSelected) DiceRed else DiceMuted
                val tabLabel = if (tab == DiceTab.APPLY && isDiceMember) "Lab Hub" else tab.label
                val indicatorProgress by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = tween(durationMillis = 200),
                    label = "BottomNavIndicator"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(3.dp)
                            .graphicsLayer {
                                scaleX = indicatorProgress
                                alpha = indicatorProgress
                            }
                            .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                            .background(DiceRed)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    when (tab) {
                        DiceTab.HOME -> Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(21.dp)
                        )
                        DiceTab.EVENTS -> Icon(
                            imageVector = Icons.Outlined.DateRange,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(21.dp)
                        )
                        DiceTab.EXPLORE -> ProjectsNodeIcon(tint = tint)
                        DiceTab.APPLY -> Icon(
                            imageVector = if (isDiceMember) Icons.Outlined.Build else Icons.Outlined.AddCircle,
                            contentDescription = tabLabel,
                            tint = tint,
                            modifier = Modifier.size(21.dp)
                        )
                        DiceTab.PROFILE -> Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tabLabel,
                        color = tint,
                        fontSize = 11.sp,
                        maxLines = 1,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectsNodeIcon(tint: Color) {
    Spacer(
        modifier = Modifier
            .size(21.dp)
            .drawWithCache {
                val stroke = Stroke(width = 1.6.dp.toPx())
                val r = 2.6.dp.toPx()
                val c1 = Offset(size.width * 0.5f, size.height * 0.28f)
                val c2 = Offset(size.width * 0.26f, size.height * 0.72f)
                val c3 = Offset(size.width * 0.74f, size.height * 0.72f)
                onDrawBehind {
                    drawCircle(color = tint, radius = r, center = c1, style = stroke)
                    drawCircle(color = tint, radius = r, center = c2, style = stroke)
                    drawCircle(color = tint, radius = r, center = c3, style = stroke)
                }
            }
    )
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
        shape = RoundedCornerShape(16.dp),
        color = DiceSurface,
        border = BorderStroke(1.dp, DiceBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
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
    val contentColor = if (backgroundColor.luminance() > 0.45f) {
        Color(0xFF18181B)
    } else {
        Color(0xFFFACC15)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun EventSummaryCard(
    event: DiceEvent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBookmarked: Boolean = false,
    onToggleBookmark: (() -> Unit)? = null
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DiceTagChip(text = event.tag)
                if (event.isMembersOnly) {
                    DiceTagChip(text = "Members Only")
                }
                if (event.status == EventStatus.POSTPONED) {
                    DiceTagChip(text = "Postponed", backgroundColor = Color(0xFFFDE68A))
                } else if (event.status == EventStatus.CANCELLED) {
                    DiceTagChip(text = "Cancelled", backgroundColor = Color(0xFFFEE2E2))
                } else if (event.isFeatured) {
                    DiceTagChip(text = "Featured", backgroundColor = Color(0xFFFEE2E2))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = event.shortDateTime,
                    color = DiceMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                if (onToggleBookmark != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBookmarked) "★" else "☆",
                        color = if (isBookmarked) DiceRed else DiceMuted,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onToggleBookmark)
                            .padding(horizontal = 4.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = event.title,
            color = DiceInk,
            fontSize = 15.sp,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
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
            Text(
                text = event.registrationDeadline,
                color = DiceMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
