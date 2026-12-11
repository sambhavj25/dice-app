package com.example.dice_app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val IntroBg = Color(0xFF0D0D10)
private val IntroStrokeWhite = Color(0xFFFAF8F4)
private val IntroCubeRight = Color(0xFFECE9E2)
private val IntroCubeRed = Color(0xFFDC2626)
private val IntroSubtitleTop = Color(0xFFD4D4D8)
private val IntroHazardYellow = Color(0xFFFACC15)
private val IntroHazardDark = Color(0xFF111113)

private val EaseOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val EaseExit = CubicBezierEasing(0.76f, 0f, 0.24f, 1f)

private class CachedStrokePath(val path: Path) {
    private val measure = PathMeasure().apply { setPath(path, false) }
    private val totalLength = measure.length
    val segment = Path()

    fun segmentAt(progress: Float): Path {
        if (progress >= 0.999f) return path
        segment.reset()
        measure.getSegment(0f, totalLength * progress.coerceIn(0f, 1f), segment, true)
        return segment
    }
}

private class CachedShape(val path: Path) {
    val center: Offset = path.getBounds().center
}

@Composable
fun DiceIntroOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Wordmark stroke progress (0..1)
    val dOuterProg = remember { Animatable(0f) }
    val iBarProg = remember { Animatable(0f) }
    val dStemProg = remember { Animatable(0f) }
    val cArchProg = remember { Animatable(0f) }
    val eOuterProg = remember { Animatable(0f) }
    val eMiddleProg = remember { Animatable(0f) }

    // Cube group & faces
    val cubeGroupAlpha = remember { Animatable(0f) }
    val cubeGroupScale = remember { Animatable(0.90f) }
    val cubeGroupOffsetY = remember { Animatable(8f) }
    val cubeShellStroke = remember { Animatable(0f) }
    val cubeShellFill = remember { Animatable(0f) }
    val cubeTopFaceAlpha = remember { Animatable(0f) }
    val cubeRightFaceAlpha = remember { Animatable(0f) }

    // Cube motifs (top + right chevrons & squares)
    val topOuterAlpha = remember { Animatable(0f) }
    val topOuterScale = remember { Animatable(0.80f) }
    val topInnerAlpha = remember { Animatable(0f) }
    val topInnerScale = remember { Animatable(0.78f) }
    val topSquareAlpha = remember { Animatable(0f) }
    val topSquareScale = remember { Animatable(0.45f) }

    val rightOuterAlpha = remember { Animatable(0f) }
    val rightOuterScale = remember { Animatable(0.80f) }
    val rightInnerAlpha = remember { Animatable(0f) }
    val rightInnerScale = remember { Animatable(0.78f) }
    val rightSquareAlpha = remember { Animatable(0f) }
    val rightSquareScale = remember { Animatable(0.45f) }

    // Subtitle reveal
    val subtitleAlpha = remember { Animatable(0f) }
    val subtitleOffsetY = remember { Animatable(6f) }

    // Exit state
    var exiting by remember { mutableStateOf(false) }
    val topBarSlide = remember { Animatable(0f) }
    val bottomBarSlide = remember { Animatable(0f) }
    val centerFade = remember { Animatable(1f) }
    val centerScale = remember { Animatable(1f) }
    val overlayAlpha = remember { Animatable(1f) }

    // Pre-parsed SVG paths & cached PathMeasure helpers (zero per-frame allocations)
    val paths = remember {
        fun parse(d: String) = PathParser().parsePathString(d).toPath()
        object {
            val dOuter = CachedStrokePath(parse("M 26 81.5 H 104 C 122 81.5, 128 89, 128 99.5 C 128 110, 122 117.5, 104 117.5 H 26"))
            val dStem = CachedStrokePath(parse("M 28.75 93 V 120.25"))
            val iBar = CachedStrokePath(parse("M 145 79 V 119"))
            val cArch = CachedStrokePath(parse("M 259 81.5 H 185 C 166 81.5, 161 89, 161 99.5 C 161 110, 166 117.5, 185 117.5 H 259"))
            val eOuter = CachedStrokePath(parse("M 371 82.5 H 275 V 115.5 H 371"))
            val eMiddle = CachedStrokePath(parse("M 275 99 H 345"))

            val cubeShellStroke = CachedStrokePath(parse("M 333.67 63.04 Q 320 60 330.89 51.2 L 361.11 26.8 Q 372 18 385.79 20.42 L 432.21 28.58 Q 446 31 450.36 44.3 L 462.64 81.7 Q 467 95 456.11 103.8 L 425.89 128.2 Q 415 137 410.06 123.9 L 394.47 82.55 Q 392 76 385.17 74.48 Z"))
            val cubeTopFace = parse("M 334.26 60.71 Q 324.41 58.98 332.19 52.7 L 364.99 26.2 Q 372.77 19.92 382.62 21.65 L 431.74 30.29 Q 441.59 32.02 433.81 38.3 L 401.01 64.8 Q 393.23 71.08 383.38 69.35 Z")
            val cubeRightFace = parse("M 399.68 83.27 Q 396.56 73.77 404.34 67.49 L 437.14 40.99 Q 444.92 34.71 448.04 44.21 L 461.32 84.73 Q 464.44 94.23 456.66 100.51 L 423.86 127.01 Q 416.08 133.29 412.96 123.79 Z")

            val topOuter = CachedShape(parse("M 376.84 30.1 L 418.28 37.38 L 389.16 60.9 L 382.2 59.68 L 406.43 40.11 L 371.95 34.05 Z"))
            val topInner = CachedShape(parse("M 367.99 37.25 L 397.08 42.36 L 376.81 58.73 L 369.85 57.51 L 385.22 45.09 L 363.1 41.2 Z"))
            val topSquare = CachedShape(parse("M 358.49 44.92 L 374.16 47.67 L 363.38 56.37 L 347.72 53.62 Z"))

            val rightOuter = CachedShape(parse("M 409.33 77.62 L 439.49 53.26 L 451.67 90.38 L 446.6 94.47 L 436.47 63.59 L 411.38 83.86 Z"))
            val rightInner = CachedShape(parse("M 413.03 88.9 L 434.21 71.8 L 442.68 97.64 L 437.62 101.73 L 431.18 82.13 L 415.08 95.14 Z"))
            val rightSquare = CachedShape(parse("M 417 101.01 L 428.4 91.8 L 432.91 105.53 L 421.51 114.74 Z"))
        }
    }

    LaunchedEffect(Unit) {
        // Phase 1: Wordmark Stroke Draw (40ms - 880ms)
        launch { delay(40); dOuterProg.animateTo(1f, tween(620, easing = EaseOutExpo)) }
        launch { delay(140); iBarProg.animateTo(1f, tween(420, easing = EaseOutExpo)) }
        launch { delay(200); dStemProg.animateTo(1f, tween(340, easing = EaseOutExpo)) }
        launch { delay(200); cArchProg.animateTo(1f, tween(620, easing = EaseOutExpo)) }
        launch { delay(280); eOuterProg.animateTo(1f, tween(600, easing = EaseOutExpo)) }
        launch { delay(420); eMiddleProg.animateTo(1f, tween(380, easing = EaseOutExpo)) }

        // Phase 2: 3D Cube Pop-In & Face Reveals (180ms - 1080ms)
        launch { delay(180); cubeGroupAlpha.animateTo(1f, tween(680, easing = EaseOutExpo)) }
        launch { delay(180); cubeGroupScale.animateTo(1f, tween(680, easing = EaseOutExpo)) }
        launch { delay(180); cubeGroupOffsetY.animateTo(0f, tween(680, easing = EaseOutExpo)) }
        launch { delay(200); cubeShellStroke.animateTo(1f, tween(560, easing = EaseOutExpo)) }
        launch { delay(280); cubeShellFill.animateTo(1f, tween(480, easing = EaseOutExpo)) }
        launch { delay(460); cubeTopFaceAlpha.animateTo(1f, tween(380, easing = LinearOutSlowInEasing)) }
        launch { delay(500); cubeRightFaceAlpha.animateTo(1f, tween(380, easing = LinearOutSlowInEasing)) }

        // Top & Right Face Chevrons/Squares
        launch { delay(580); topOuterAlpha.animateTo(1f, tween(340, easing = EaseOutExpo)) }
        launch { delay(580); topOuterScale.animateTo(1f, tween(340, easing = EaseOutExpo)) }
        launch { delay(660); topInnerAlpha.animateTo(1f, tween(340, easing = EaseOutExpo)) }
        launch { delay(660); topInnerScale.animateTo(1f, tween(340, easing = EaseOutExpo)) }
        launch { delay(740); topSquareAlpha.animateTo(1f, tween(300, easing = EaseOutExpo)) }
        launch { delay(740); topSquareScale.animateTo(1f, tween(300, easing = EaseOutExpo)) }

        launch { delay(620); rightOuterAlpha.animateTo(1f, tween(340, easing = EaseOutExpo)) }
        launch { delay(620); rightOuterScale.animateTo(1f, tween(340, easing = EaseOutExpo)) }
        launch { delay(700); rightInnerAlpha.animateTo(1f, tween(340, easing = EaseOutExpo)) }
        launch { delay(700); rightInnerScale.animateTo(1f, tween(340, easing = EaseOutExpo)) }
        launch { delay(780); rightSquareAlpha.animateTo(1f, tween(300, easing = EaseOutExpo)) }
        launch { delay(780); rightSquareScale.animateTo(1f, tween(300, easing = EaseOutExpo)) }

        // Phase 3: Subtitle Reveal (500ms - 980ms)
        launch { delay(500); subtitleAlpha.animateTo(1f, tween(480, easing = EaseOutExpo)) }
        launch { delay(500); subtitleOffsetY.animateTo(0f, tween(480, easing = EaseOutExpo)) }

        // Phase 4: Exit Transition at 1600ms
        delay(1600)
        exiting = true
        launch { topBarSlide.animateTo(-1f, tween(440, easing = EaseExit)) }
        launch { bottomBarSlide.animateTo(1f, tween(440, easing = EaseExit)) }
        launch { centerFade.animateTo(0f, tween(320, easing = LinearOutSlowInEasing)) }
        launch { centerScale.animateTo(1.02f, tween(320, easing = LinearOutSlowInEasing)) }

        delay(320)
        overlayAlpha.animateTo(0f, tween(240, easing = LinearOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(IntroBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (!exiting) onFinished() }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            IntroHazardBar(
                modifier = Modifier.graphicsLayer {
                    translationY = topBarSlide.value * size.height
                }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .graphicsLayer {
                        alpha = centerFade.value
                        scaleX = centerScale.value
                        scaleY = centerScale.value
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val widthDp = maxWidth
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(476f / 128f)
                            ) {
                                val scaleFactor = size.width / 476f
                                scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero) {
                                    translate(left = -12f, top = -10f) {
                                        // Wordmark strokes
                                        drawPathSegment(paths.dOuter, dOuterProg.value, IntroStrokeWhite, 5.5f, StrokeCap.Butt, StrokeJoin.Miter)
                                        drawPathSegment(paths.dStem, dStemProg.value, IntroStrokeWhite, 5.5f, StrokeCap.Butt, StrokeJoin.Miter)
                                        drawPathSegment(paths.iBar, iBarProg.value, IntroStrokeWhite, 6.2f, StrokeCap.Butt, StrokeJoin.Miter)
                                        drawPathSegment(paths.cArch, cArchProg.value, IntroStrokeWhite, 5.5f, StrokeCap.Butt, StrokeJoin.Miter)
                                        drawPathSegment(paths.eOuter, eOuterProg.value, IntroStrokeWhite, 6.2f, StrokeCap.Butt, StrokeJoin.Round)
                                        drawPathSegment(paths.eMiddle, eMiddleProg.value, IntroStrokeWhite, 6.0f, StrokeCap.Round, StrokeJoin.Miter)

                                        // 3D Isometric Cube
                                        val cubePivot = Offset(394f, 78f)
                                        translate(top = cubeGroupOffsetY.value) {
                                            scale(scaleX = cubeGroupScale.value, scaleY = cubeGroupScale.value, pivot = cubePivot) {
                                                val gAlpha = cubeGroupAlpha.value
                                                if (gAlpha > 0f) {
                                                    drawPathSegment(
                                                        paths.cubeShellStroke,
                                                        cubeShellStroke.value,
                                                        IntroCubeRed.copy(alpha = gAlpha),
                                                        1.5f,
                                                        StrokeCap.Round,
                                                        StrokeJoin.Round
                                                    )
                                                    drawPath(
                                                        path = paths.cubeShellStroke.path,
                                                        color = IntroCubeRed.copy(alpha = gAlpha * cubeShellFill.value)
                                                    )
                                                    drawPath(
                                                        path = paths.cubeTopFace,
                                                        color = IntroStrokeWhite.copy(alpha = gAlpha * cubeTopFaceAlpha.value)
                                                    )
                                                    drawPath(
                                                        path = paths.cubeRightFace,
                                                        color = IntroCubeRight.copy(alpha = gAlpha * cubeRightFaceAlpha.value)
                                                    )

                                                    // Top face chevrons & square
                                                    drawScaledPath(paths.topOuter, topOuterScale.value, IntroCubeRed.copy(alpha = gAlpha * topOuterAlpha.value))
                                                    drawScaledPath(paths.topInner, topInnerScale.value, IntroCubeRed.copy(alpha = gAlpha * topInnerAlpha.value))
                                                    drawScaledPath(paths.topSquare, topSquareScale.value, IntroCubeRed.copy(alpha = gAlpha * topSquareAlpha.value))

                                                    // Right face chevrons & square
                                                    drawScaledPath(paths.rightOuter, rightOuterScale.value, IntroCubeRed.copy(alpha = gAlpha * rightOuterAlpha.value))
                                                    drawScaledPath(paths.rightInner, rightInnerScale.value, IntroCubeRed.copy(alpha = gAlpha * rightInnerAlpha.value))
                                                    drawScaledPath(paths.rightSquare, rightSquareScale.value, IntroCubeRed.copy(alpha = gAlpha * rightSquareAlpha.value))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            val subFontSize = (widthDp.value * 0.025f).coerceIn(8.5f, 13f).sp
                            val subTracking = (widthDp.value * 0.0045f).coerceIn(1.1f, 2.2f).sp
                            Column(
                                modifier = Modifier
                                    .padding(start = widthDp * (14f / 476f))
                                    .graphicsLayer {
                                        alpha = subtitleAlpha.value
                                        translationY = subtitleOffsetY.value * density
                                    }
                            ) {
                                Text(
                                    text = "DEPARTMENT OF INTERDISCIPLINARY",
                                    color = IntroSubtitleTop,
                                    fontSize = subFontSize,
                                    fontWeight = FontWeight.Light,
                                    letterSpacing = subTracking,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "COURSES IN ENGINEERING",
                                    color = IntroHazardYellow,
                                    fontSize = subFontSize,
                                    fontWeight = FontWeight.Normal,
                                    letterSpacing = subTracking,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            IntroHazardBar(
                modifier = Modifier.graphicsLayer {
                    translationY = bottomBarSlide.value * size.height
                }
            )
        }
    }
}

@Composable
private fun IntroHazardBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(10.dp)
            .clip(RoundedCornerShape(99.dp))
            .drawWithCache {
                val stripeWidth = 11.dp.toPx()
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
                        drawRect(color = IntroHazardDark)
                        drawPath(path = stripesPath, color = IntroHazardYellow.copy(alpha = 0.92f))
                    }
                }
            }
    )
}

private fun DrawScope.drawPathSegment(
    cached: CachedStrokePath,
    progress: Float,
    color: Color,
    strokeWidth: Float,
    cap: StrokeCap,
    join: StrokeJoin
) {
    if (progress <= 0f) return
    drawPath(
        path = cached.segmentAt(progress),
        color = color.copy(alpha = color.alpha * (0.2f + 0.8f * progress)),
        style = Stroke(width = strokeWidth, cap = cap, join = join)
    )
}

private fun DrawScope.drawScaledPath(
    cached: CachedShape,
    scaleVal: Float,
    color: Color
) {
    if (color.alpha <= 0f) return
    scale(scaleX = scaleVal, scaleY = scaleVal, pivot = cached.center) {
        drawPath(path = cached.path, color = color)
    }
}
