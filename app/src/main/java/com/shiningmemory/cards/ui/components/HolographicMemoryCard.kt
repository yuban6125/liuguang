package com.shiningmemory.cards.ui.components

import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.Typeface
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.shiningmemory.cards.model.CardRarity
import com.shiningmemory.cards.model.MemoryCard
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val MAX_BACK_STORY_LENGTH = 60

private val IridescentRimColors = listOf(
    Color(0xFFFF8EC6),
    Color(0xFFFFC98A),
    Color(0xFFFFF29C),
    Color(0xFF9AF5C8),
    Color(0xFF8FD8FF),
    Color(0xFFD0A6FF),
    Color(0xFFFF8EC6)
)

private val HoloSealColors = listOf(
    Color(0xFF7AF6FF),
    Color(0xFF9F8CFF),
    Color(0xFFFF85CE),
    Color(0xFFFFD875),
    Color(0xFF82FFB5),
    Color(0xFF7AF6FF)
)

private val BackHoloPrismColors = listOf(
    Color.Transparent,
    Color(0xFF5CE1E6).copy(alpha = 0.20f),
    Color(0xFF9B8CFF).copy(alpha = 0.22f),
    Color(0xFFFF85CE).copy(alpha = 0.20f),
    Color(0xFFFFD875).copy(alpha = 0.22f),
    Color(0xFF72EFDD).copy(alpha = 0.18f),
    Color.Transparent
)

private val SparklePositions = listOf(
    Offset(0.035f, 0.14f), Offset(0.46f, 0.045f), Offset(0.68f, 0.04f),
    Offset(0.965f, 0.28f), Offset(0.47f, 0.44f), Offset(0.03f, 0.82f),
    Offset(0.32f, 0.85f), Offset(0.78f, 0.84f), Offset(0.95f, 0.90f),
    Offset(0.56f, 0.94f), Offset(0.16f, 0.95f), Offset(0.87f, 0.06f)
)

@Composable
fun HolographicMemoryCard(
    card: MemoryCard,
    photoBitmap: ImageBitmap?,
    modifier: Modifier = Modifier,
    cardWidth: Dp = (LocalConfiguration.current.screenWidthDp.dp - 36.dp),
    interactive: Boolean = true,
    gyroOffset: Offset = Offset.Zero,
    sharedStageTiltProvider: (() -> Offset)? = null,
    onTouchTiltChanged: ((Offset, Boolean) -> Unit)? = null,
    externalShowBack: Boolean? = null,
    captureLayer: GraphicsLayer? = null,
    onTap: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var localTouchTilt by remember { mutableStateOf(Offset.Zero) }
    var localIsTouching by remember { mutableStateOf(false) }

    var flipHalfTurns by remember(card.id) { mutableIntStateOf(0) }
    var flipPitchKick by remember { mutableStateOf(0f) }

    LaunchedEffect(externalShowBack) {
        if (externalShowBack != null) {
            val currentlyBack = abs(flipHalfTurns % 2) == 1
            if (externalShowBack != currentlyBack) {
                flipHalfTurns += 1
            }
        }
    }

    val rawTargetX = if (!interactive) 0f else if (localIsTouching) localTouchTilt.x else gyroOffset.x
    val rawTargetY = if (!interactive) 0f else (if (localIsTouching) localTouchTilt.y else gyroOffset.y) + flipPitchKick

    val localSmoothXState = animateFloatAsState(
        targetValue = rawTargetX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
            visibilityThreshold = 0.003f
        ),
        label = "tiltNormX"
    )
    val localSmoothYState = animateFloatAsState(
        targetValue = rawTargetY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
            visibilityThreshold = 0.003f
        ),
        label = "tiltNormY"
    )

    // When sharedStageTiltProvider is supplied on the 3D Showcase Stage, both outgoing & incoming cards
    // read the exact same stage-level smooth tilt, guaranteeing ZERO corner jitter during card switches!
    val readTiltX: () -> Float = {
        sharedStageTiltProvider?.invoke()?.x ?: localSmoothXState.value
    }
    val readTiltY: () -> Float = {
        (sharedStageTiltProvider?.invoke()?.y ?: localSmoothYState.value) + flipPitchKick
    }

    val flipAngleState = animateFloatAsState(
        targetValue = flipHalfTurns * 180f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 215f,
            visibilityThreshold = 0.08f
        ),
        label = "cardFlipAngle"
    )

    val isBackVisible by remember {
        derivedStateOf {
            cos(Math.toRadians(flipAngleState.value.toDouble())) < 0.0
        }
    }

    val density = LocalDensity.current
    val u: Dp = cardWidth / 420f
    fun dpU(v: Float): Dp = u * v
    fun spU(v: Float): TextUnit = with(density) { (u * v).toSp() }

    val cardShape = RoundedCornerShape(dpU(18f))

    Box(
        modifier = modifier
            .width(cardWidth)
            .aspectRatio(420f / 305f),
        contentAlignment = Alignment.Center
    ) {
        if (interactive || sharedStageTiltProvider != null) {
            val shadowShiftPx = with(density) { dpU(9f).toPx() }
            val shadowBaseYPx = with(density) { dpU(6f).toPx() }
            Box(
                modifier = Modifier
                    .fillMaxSize(0.95f)
                    .offset {
                        IntOffset(
                            x = (-readTiltX() * shadowShiftPx).roundToInt(),
                            y = (shadowBaseYPx - readTiltY() * shadowShiftPx * 0.85f).roundToInt()
                        )
                    }
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                card.rarity.ambientGlow.copy(alpha = if (isBackVisible) 0.26f else 0.36f),
                                Color.Transparent
                            )
                        ),
                        shape = cardShape
                    )
            )
        }

        // OUTER 3D Tilt Wrapper
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (interactive || sharedStageTiltProvider != null) {
                        rotationX = -readTiltY() * 14.5f
                        rotationY = readTiltX() * 18f
                    }
                    cameraDistance = 15f * this.density
                }
                .then(
                    if (interactive) {
                        Modifier.pointerInput(card.id, onTap) {
                            var lastTapTimeMs = 0L
                            var lastTapPos = Offset.Zero
                            var singleTapJob: Job? = null
                            val tapSlopPx = 22f * density.density
                            val doubleTapDistPx = 68f * density.density

                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                down.consume()
                                val downTimeMs = System.currentTimeMillis()
                                val startPos = down.position
                                var maxMove = 0f
                                localIsTouching = true

                                fun updateTiltFromPos(pos: Offset) {
                                    val nx = ((pos.x / size.width) * 2f - 1f).coerceIn(-1f, 1f)
                                    val ny = ((pos.y / size.height) * 2f - 1f).coerceIn(-1f, 1f)
                                    val offset = Offset(nx, ny)
                                    localTouchTilt = offset
                                    onTouchTiltChanged?.invoke(offset, true)
                                }
                                updateTiltFromPos(startPos)

                                do {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (change.pressed) {
                                        val dist = hypot(
                                            change.position.x - startPos.x,
                                            change.position.y - startPos.y
                                        )
                                        if (dist > maxMove) maxMove = dist
                                        updateTiltFromPos(change.position)
                                    }
                                    event.changes.forEach { it.consume() }
                                } while (event.changes.any { it.pressed })

                                localIsTouching = false
                                localTouchTilt = Offset.Zero
                                onTouchTiltChanged?.invoke(Offset.Zero, false)

                                val upTimeMs = System.currentTimeMillis()
                                val pressDuration = upTimeMs - downTimeMs
                                if (maxMove < tapSlopPx && pressDuration < 290L) {
                                    val isDoubleTap = (upTimeMs - lastTapTimeMs) < 320L &&
                                        hypot(startPos.x - lastTapPos.x, startPos.y - lastTapPos.y) < doubleTapDistPx

                                    if (isDoubleTap) {
                                        singleTapJob?.cancel()
                                        singleTapJob = null
                                        lastTapTimeMs = 0L

                                        val tapNx = ((startPos.x / size.width) * 2f - 1f).coerceIn(-1f, 1f)
                                        val tapNy = ((startPos.y / size.height) * 2f - 1f).coerceIn(-1f, 1f)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (tapNx >= -0.06f) {
                                            flipHalfTurns += 1
                                        } else {
                                            flipHalfTurns -= 1
                                        }
                                        scope.launch {
                                            flipPitchKick = (-tapNy * 0.28f).coerceIn(-0.28f, 0.28f)
                                            delay(130L)
                                            flipPitchKick = 0f
                                        }
                                    } else {
                                        lastTapTimeMs = upTimeMs
                                        lastTapPos = startPos
                                        if (onTap != null) {
                                            singleTapJob?.cancel()
                                            singleTapJob = scope.launch {
                                                delay(280L)
                                                onTap.invoke()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            // INNER 3D Physical Flip Wrapper
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val deg = flipAngleState.value
                        rotationY = deg
                        val midFlipLift = abs(sin(Math.toRadians(deg.toDouble()))).toFloat()
                        val s = 1f + midFlipLift * 0.032f
                        scaleX = s
                        scaleY = s
                        cameraDistance = 16f * this.density
                    }
            ) {
                if (!isBackVisible) {
                    // ==================== FRONT FACE ====================
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                if (captureLayer != null) {
                                    captureLayer.record {
                                        this@drawWithContent.drawContent()
                                    }
                                    drawLayer(captureLayer)
                                } else {
                                    drawContent()
                                }
                            }
                            .clip(cardShape)
                    ) {
                        CardFrontFaceContent(
                            card = card,
                            photoBitmap = photoBitmap,
                            u = u,
                            dpU = ::dpU,
                            spU = ::spU,
                            smoothNormXProvider = readTiltX,
                            smoothNormYProvider = readTiltY
                        )
                    }
                } else {
                    // ==================== BACK FACE ====================
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                            .drawWithContent {
                                if (captureLayer != null) {
                                    captureLayer.record {
                                        this@drawWithContent.drawContent()
                                    }
                                    drawLayer(captureLayer)
                                } else {
                                    drawContent()
                                }
                            }
                            .clip(cardShape)
                    ) {
                        CardBackFaceContent(
                            card = card,
                            u = u,
                            dpU = ::dpU,
                            spU = ::spU,
                            smoothNormXProvider = { -readTiltX() },
                            smoothNormYProvider = readTiltY
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardFrontFaceContent(
    card: MemoryCard,
    photoBitmap: ImageBitmap?,
    u: Dp,
    dpU: (Float) -> Dp,
    spU: (Float) -> TextUnit,
    smoothNormXProvider: () -> Float,
    smoothNormYProvider: () -> Float
) {
    // LAYER 1: Cached Metallic Diamond Foil + Tilt Light Sweep
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val unitPx = u.toPx()
                val cellW = unitPx * 25f
                val cellH = unitPx * 35f
                val cols = (w / cellW).toInt() + 3
                val rows = (h / cellH).toInt() + 3

                val evenDiamonds = Path()
                val oddDiamonds = Path()
                for (row in -1..rows) {
                    for (col in -1..cols) {
                        val cx = col * cellW + if (row % 2 != 0) cellW * 0.5f else 0f
                        val cy = row * cellH * 0.5f
                        val targetPath = if ((row + col) % 2 == 0) evenDiamonds else oddDiamonds
                        targetPath.moveTo(cx, cy - cellH * 0.48f)
                        targetPath.lineTo(cx + cellW * 0.46f, cy)
                        targetPath.lineTo(cx, cy + cellH * 0.48f)
                        targetPath.lineTo(cx - cellW * 0.16f, cy + cellH * 0.31f)
                        targetPath.lineTo(cx + cellW * 0.14f, cy)
                        targetPath.lineTo(cx - cellW * 0.16f, cy - cellH * 0.31f)
                        targetPath.close()
                    }
                }

                val sparklesPath = Path().apply {
                    val arm = unitPx * 2.6f
                    SparklePositions.forEach { pos ->
                        val sx = w * pos.x
                        val sy = h * pos.y
                        moveTo(sx - arm, sy)
                        lineTo(sx + arm, sy)
                        moveTo(sx, sy - arm)
                        lineTo(sx, sy + arm)
                    }
                }
                val sparkleStroke = Stroke(width = unitPx * 0.75f)
                val rarity = card.rarity
                val holoAlpha = if (rarity == CardRarity.PRISMATIC) 0.30f else 0.12f

                onDrawBehind {
                    val tx = smoothNormXProvider()
                    val ty = smoothNormYProvider()
                    val tiltIntensity = hypot(tx, ty).coerceIn(0f, 1f)
                    val dirShift = ((tx * 0.65f) - (ty * 0.35f)).coerceIn(-1f, 1f)

                    val topColor = lerp(
                        rarity.foilLight,
                        rarity.foilDeep,
                        (tiltIntensity * 0.42f + maxOf(0f, -dirShift) * 0.32f).coerceIn(0f, 0.82f)
                    )
                    val midColor = lerp(
                        rarity.foilMid,
                        rarity.foilDeep,
                        (tiltIntensity * 0.50f).coerceIn(0f, 0.75f)
                    )
                    val botColor = lerp(
                        rarity.foilLight,
                        rarity.foilDeep,
                        (tiltIntensity * 0.42f + maxOf(0f, dirShift) * 0.35f).coerceIn(0f, 0.85f)
                    )

                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(topColor, midColor, botColor),
                            start = Offset(w * (0.2f - tx * 0.35f), 0f),
                            end = Offset(w * (0.8f + tx * 0.35f), h)
                        )
                    )

                    drawPath(
                        evenDiamonds,
                        rarity.diamondFacetA.copy(alpha = (0.38f + tiltIntensity * 0.16f).coerceAtMost(0.58f))
                    )
                    drawPath(
                        oddDiamonds,
                        rarity.diamondFacetB.copy(alpha = (0.22f + tiltIntensity * 0.14f).coerceAtMost(0.42f))
                    )

                    val bandCenter = w * (0.52f + tx * 0.58f - ty * 0.24f)
                    val bandHalfW = w * 0.44f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                rarity.accent.copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.42f),
                                rarity.foilLight.copy(alpha = 0.30f),
                                Color.Transparent
                            ),
                            start = Offset(bandCenter - bandHalfW, -h * 0.2f),
                            end = Offset(bandCenter + bandHalfW, h * 1.2f)
                        )
                    )

                    val holoShift = (tx - ty) * w * 0.50f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFF7EB6).copy(alpha = holoAlpha * 0.6f),
                                Color(0xFFFFE07D).copy(alpha = holoAlpha),
                                Color(0xFF7CF5C4).copy(alpha = holoAlpha),
                                Color(0xFF7CC6FF).copy(alpha = holoAlpha),
                                Color(0xFFD18CFF).copy(alpha = holoAlpha * 0.7f)
                            ),
                            start = Offset(-w * 0.3f + holoShift, h * 0.1f),
                            end = Offset(w * 1.1f + holoShift, h * 0.9f)
                        ),
                        blendMode = BlendMode.Overlay
                    )

                    drawPath(
                        path = sparklesPath,
                        color = Color.White.copy(alpha = 0.55f + tiltIntensity * 0.30f),
                        style = sparkleStroke
                    )
                }
            }
    )

    // LAYER 2: Enlarged Portrait Frame (172u × 228u)
    val portraitShape = RoundedCornerShape(dpU(11.5f))
    val innerPhotoShape = RoundedCornerShape(dpU(8f))
    Box(
        modifier = Modifier
            .offset(x = dpU(18f), y = dpU(18f))
            .size(width = dpU(172f), height = dpU(228f))
            .clip(portraitShape)
            .drawWithCache {
                val frameColors = card.rarity.frameColors
                onDrawBehind {
                    val shift = (smoothNormXProvider() + smoothNormYProvider()) * size.width * 0.35f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = frameColors,
                            start = Offset(shift, 0f),
                            end = Offset(size.width + shift, size.height)
                        )
                    )
                }
            }
            .padding(dpU(4.2f))
            .clip(innerPhotoShape)
            .background(Color(0xFF1A1B24))
    ) {
        if (photoBitmap != null) {
            Image(
                bitmap = photoBitmap,
                contentDescription = card.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = card.photoScale.coerceIn(1f, 2.6f)
                        scaleY = card.photoScale.coerceIn(1f, 2.6f)
                        translationX = card.photoOffsetX * size.width * 0.35f
                        translationY = card.photoOffsetY * size.height * 0.35f
                    }
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawProceduralMemoryArt(card.artworkPreset)
            }
        }

        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val strokePx = (u * 1.3f).toPx()
                    val cr = CornerRadius((u * 8f).toPx())
                    onDrawBehind {
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.13f),
                            cornerRadius = cr,
                            style = Stroke(width = strokePx)
                        )
                    }
                }
        )
    }

    // LAYER 3: Right Header + Top-Right Rarity & Float Spectrum Indicator
    Row(
        modifier = Modifier
            .offset(x = dpU(204f), y = dpU(18f))
            .width(dpU(198f))
            .height(dpU(39f)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = dpU(6f)),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = card.title.ifBlank { "未命名闪耀记忆" },
                fontSize = spU(16.8f),
                lineHeight = spU(18.8f),
                fontWeight = FontWeight.Black,
                color = Color(0xFF101217),
                letterSpacing = spU(-0.4f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(dpU(2f)))
            Text(
                text = card.subtitle.uppercase(),
                fontSize = spU(5.7f),
                lineHeight = spU(6.8f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4F6076),
                letterSpacing = spU(0.3f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${card.rarity.badgeTitleEn} • ${card.rarity.displayNameCn}",
                fontSize = spU(5.7f),
                lineHeight = spU(6.6f),
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF231F18)
            )
            Text(
                text = card.rarity.badgeSubtitleEn,
                fontSize = spU(5.2f),
                lineHeight = spU(6.2f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF52667D)
            )
            Spacer(modifier = Modifier.height(dpU(1.5f)))
            Box(
                modifier = Modifier
                    .width(dpU(16f))
                    .height(dpU(1.8f))
                    .background(card.rarity.accent, CircleShape)
            )
            Spacer(modifier = Modifier.height(dpU(2f)))
            Text(
                text = "${card.shineGradePrefix} • ${card.formattedShineValue}",
                fontSize = spU(5.8f),
                lineHeight = spU(6.7f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF171A21)
            )
            Spacer(modifier = Modifier.height(dpU(1f)))
            Spacer(
                modifier = Modifier
                    .width(dpU(48f))
                    .height(dpU(5f))
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val barTop = h * 0.46f
                        val barH = h * 0.48f
                        val px = card.shineValue.coerceIn(0.01f, 0.99f) * w
                        val triHalfW = h * 0.38f
                        val ptrPath = Path().apply {
                            moveTo(px - triHalfW, 0f)
                            lineTo(px + triHalfW, 0f)
                            lineTo(px, barTop - 0.5f)
                            close()
                        }
                        onDrawBehind {
                            drawRect(Color(0xFF39B54A), Offset(0f, barTop), Size(w * 0.07f, barH))
                            drawRect(Color(0xFF8CC63F), Offset(w * 0.07f, barTop), Size(w * 0.08f, barH))
                            drawRect(Color(0xFFF7D117), Offset(w * 0.15f, barTop), Size(w * 0.23f, barH))
                            drawRect(Color(0xFFF7941D), Offset(w * 0.38f, barTop), Size(w * 0.07f, barH))
                            drawRect(Color(0xFFED1C24), Offset(w * 0.45f, barTop), Size(w * 0.55f, barH))
                            drawPath(ptrPath, Color(0xFF14171F))
                        }
                    }
            )
        }
    }

    // LAYER 4: Clean White Frosted Info Panel
    val infoShape = RoundedCornerShape(dpU(11.5f))
    Column(
        modifier = Modifier
            .offset(x = dpU(204f), y = dpU(61f))
            .size(width = dpU(198f), height = dpU(185f))
            .clip(infoShape)
            .background(Color(0xF5FFFFFF))
            .border(width = dpU(0.8f), color = Color(0x38BCA87C), shape = infoShape)
            .padding(horizontal = dpU(12f), vertical = dpU(9f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(dpU(27f)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardFieldCell(
                label = card.field1Label,
                value = card.field1Value,
                u = dpU,
                spU = spU,
                valueMono = true,
                modifier = Modifier.weight(1.22f)
            )
            CardFieldCell(
                label = card.field2Label,
                value = card.field2Value,
                u = dpU,
                spU = spU,
                valueMono = true,
                modifier = Modifier.weight(0.92f)
            )
            CardFieldCell(
                label = card.field3Label,
                value = card.field3Value,
                u = dpU,
                spU = spU,
                valueColor = Color(0xFF42556C),
                modifier = Modifier.weight(0.90f)
            )
        }

        PanelDivider(u = dpU)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dpU(27f)),
            contentAlignment = Alignment.CenterStart
        ) {
            CardFieldCell(
                label = card.protagonistLabel,
                value = card.protagonistValue,
                u = dpU,
                spU = spU,
                modifier = Modifier.fillMaxWidth()
            )
        }

        PanelDivider(u = dpU)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(dpU(27f)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CardFieldCell(
                label = card.highlightLabel,
                value = card.highlightValue,
                u = dpU,
                spU = spU,
                modifier = Modifier.weight(1.32f)
            )
            CardFieldCell(
                label = card.tagLabel,
                value = card.tagValue,
                u = dpU,
                spU = spU,
                valueColor = Color(0xFF42556C),
                modifier = Modifier.weight(0.88f)
            )
        }

        PanelDivider(u = dpU)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = dpU(2f))
        ) {
            Text(
                text = card.signatureLabel.uppercase(),
                fontSize = spU(5.5f),
                lineHeight = spU(6.4f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF5A6D82),
                modifier = Modifier.align(Alignment.TopStart)
            )

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val unitPx = u.toPx()
                        val baseY = size.height * 0.85f
                        val crossSize = unitPx * 3.4f
                        val crossX = unitPx * 2f
                        val dashStart = crossX + crossSize * 2.6f
                        val dashEffect = PathEffect.dashPathEffect(
                            floatArrayOf(unitPx * 2.4f, unitPx * 2.2f),
                            0f
                        )

                        val availW = size.width - dashStart
                        val availH = size.height
                        val fitScale = min(availW / SIGNATURE_PAD_ASPECT, availH)
                        val drawW = fitScale * SIGNATURE_PAD_ASPECT
                        val drawH = fitScale
                        val offsetX = dashStart + (availW - drawW) * 0.5f
                        val offsetY = (baseY - drawH * 0.80f).coerceIn(0f, size.height - drawH)

                        val strokeWidthPx = (drawH * 0.052f).coerceAtLeast(unitPx * 1.6f)
                        val strokeStyle = Stroke(
                            width = strokeWidthPx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )

                        val cachedSigPaths = mutableListOf<Path>()
                        val cachedDots = mutableListOf<Offset>()
                        card.signatureStrokes.forEach { stroke ->
                            val pts = stroke.points
                            if (pts.size == 1) {
                                cachedDots.add(
                                    Offset(offsetX + pts[0].x * drawW, offsetY + pts[0].y * drawH)
                                )
                            } else if (pts.size > 1) {
                                val p = Path().apply {
                                    moveTo(offsetX + pts[0].x * drawW, offsetY + pts[0].y * drawH)
                                    for (i in 1 until pts.size) {
                                        val prev = pts[i - 1]
                                        val curr = pts[i]
                                        val prevX = offsetX + prev.x * drawW
                                        val prevY = offsetY + prev.y * drawH
                                        val midX = offsetX + (prev.x + curr.x) * 0.5f * drawW
                                        val midY = offsetY + (prev.y + curr.y) * 0.5f * drawH
                                        quadraticTo(prevX, prevY, midX, midY)
                                    }
                                    val last = pts.last()
                                    lineTo(offsetX + last.x * drawW, offsetY + last.y * drawH)
                                }
                                cachedSigPaths.add(p)
                            }
                        }

                        onDrawBehind {
                            drawLine(
                                color = Color(0xFF7A8799),
                                start = Offset(crossX, baseY - crossSize),
                                end = Offset(crossX + crossSize, baseY),
                                strokeWidth = unitPx * 0.8f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFF7A8799),
                                start = Offset(crossX + crossSize, baseY - crossSize),
                                end = Offset(crossX, baseY),
                                strokeWidth = unitPx * 0.8f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color(0xFFBFC7D4),
                                start = Offset(dashStart, baseY),
                                end = Offset(size.width, baseY),
                                strokeWidth = unitPx * 0.7f,
                                pathEffect = dashEffect
                            )

                            cachedDots.forEach { dot ->
                                drawCircle(Color(0xFF11151E), strokeWidthPx * 0.55f, dot)
                            }
                            cachedSigPaths.forEach { sigPath ->
                                drawPath(sigPath, Color(0xFF11151E), style = strokeStyle)
                            }
                        }
                    }
            )
        }
    }

    // LAYER 5: Iridescent Rainbow Holographic Seal
    Spacer(
        modifier = Modifier
            .offset(x = dpU(171f), y = dpU(227f))
            .size(dpU(36f))
            .drawWithCache {
                val r = size.minDimension * 0.5f
                val c = Offset(r, r)
                val circlePath = AndroidPath().apply {
                    addCircle(c.x, c.y, r * 0.72f, AndroidPath.Direction.CW)
                }
                val textPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(225, 20, 24, 34)
                    textSize = r * 0.19f
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    letterSpacing = 0.12f
                }
                val label = card.sealText.ifBlank { "2026 • SHINING MEMORY • " }.uppercase()
                val outerStroke = Stroke(width = r * 0.03f)
                val innerStroke = Stroke(width = r * 0.045f)
                val tickInner = r * 0.24f
                val tickOuter = r * 0.62f

                onDrawBehind {
                    val tx = smoothNormXProvider()
                    val ty = smoothNormYProvider()
                    val shift = (tx - ty) * r * 1.4f

                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = HoloSealColors,
                            start = Offset(shift, 0f),
                            end = Offset(size.width + shift, size.height)
                        ),
                        radius = r,
                        center = c
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.52f), Color.Transparent),
                            center = Offset(c.x - tx * r * 0.45f, c.y - ty * r * 0.45f),
                            radius = r * 0.85f
                        ),
                        radius = r,
                        center = c
                    )
                    drawCircle(Color(0x88151924), r * 0.95f, c, style = outerStroke)
                    drawCircle(Color(0xCC151924), r * 0.50f, c, style = innerStroke)
                    drawCircle(Color(0xCC151924), r * 0.16f, c)

                    drawLine(Color(0xCC151924), Offset(c.x - tickOuter, c.y), Offset(c.x - tickInner, c.y), r * 0.045f)
                    drawLine(Color(0xCC151924), Offset(c.x + tickInner, c.y), Offset(c.x + tickOuter, c.y), r * 0.045f)
                    drawLine(Color(0xCC151924), Offset(c.x, c.y - tickOuter), Offset(c.x, c.y - tickInner), r * 0.045f)
                    drawLine(Color(0xCC151924), Offset(c.x, c.y + tickInner), Offset(c.x, c.y + tickOuter), r * 0.045f)

                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawTextOnPath(label, circlePath, 0f, r * 0.06f, textPaint)
                    }
                }
            }
    )

    // LAYER 6: Minimalist Refined Bottom Footer
    Row(
        modifier = Modifier
            .offset(x = dpU(18f), y = dpU(260f))
            .width(dpU(384f))
            .height(dpU(27f)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1.1f)
        ) {
            Spacer(
                modifier = Modifier
                    .size(dpU(17f))
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val star = Path().apply {
                            moveTo(w * 0.50f, 0f)
                            lineTo(w * 0.64f, h * 0.36f)
                            lineTo(w, h * 0.50f)
                            lineTo(w * 0.64f, h * 0.64f)
                            lineTo(w * 0.50f, h)
                            lineTo(w * 0.36f, h * 0.64f)
                            lineTo(0f, h * 0.50f)
                            lineTo(w * 0.36f, h * 0.36f)
                            close()
                        }
                        val outlineStroke = Stroke(width = w * 0.06f)
                        val accent = card.rarity.accent
                        onDrawBehind {
                            drawPath(star, accent)
                            drawPath(star, Color(0x66141820), style = outlineStroke)
                        }
                    }
            )

            Spacer(modifier = Modifier.width(dpU(7f)))
            Box(
                modifier = Modifier
                    .width(dpU(0.8f))
                    .height(dpU(18f))
                    .background(Color(0x555E5540))
            )
            Spacer(modifier = Modifier.width(dpU(7f)))

            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = card.motto.uppercase(),
                    fontSize = spU(6.1f),
                    lineHeight = spU(7.2f),
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1A1E28),
                    letterSpacing = spU(0.2f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = card.collectionTag.uppercase(),
                    fontSize = spU(5.2f),
                    lineHeight = spU(6.2f),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF53667D),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            val barcodeKey = "${card.field1Value}-${card.id}"
            Spacer(
                modifier = Modifier
                    .width(dpU(82f))
                    .height(dpU(11f))
                    .drawWithCache {
                        val w = size.width
                        val h = size.height
                        val barcodePath = Path()
                        var hash = barcodeKey.hashCode()
                        if (hash == 0) hash = 0x5A17C9
                        var x = 0f
                        var barIndex = 0
                        while (x < w - 2f) {
                            hash = hash xor (hash shl 13)
                            hash = hash xor (hash ushr 17)
                            hash = hash xor (hash shl 5)
                            val bits = abs(hash)
                            val barW = when (bits % 4) {
                                0 -> w * 0.012f
                                1 -> w * 0.022f
                                2 -> w * 0.032f
                                else -> w * 0.016f
                            }
                            val gapW = if (barIndex % 5 == 0) w * 0.024f else w * 0.013f
                            if (x + barW <= w) {
                                barcodePath.moveTo(x, 0f)
                                barcodePath.lineTo(x + barW, 0f)
                                barcodePath.lineTo(x + barW, h)
                                barcodePath.lineTo(x, h)
                                barcodePath.close()
                            }
                            x += barW + gapW
                            barIndex++
                        }
                        onDrawBehind {
                            drawPath(barcodePath, Color(0xFF1A1E28))
                        }
                    }
            )
            Spacer(modifier = Modifier.height(dpU(3f)))
            Text(
                text = "© 2026 SHINING MEMORY",
                fontSize = spU(5.1f),
                lineHeight = spU(6.0f),
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF57606B),
                letterSpacing = spU(0.3f),
                maxLines = 1
            )
        }
    }

    // LAYER 7: Dynamic Glossy Specular Glare + Shifting Rainbow Iridescent Rim
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val crPx = (u * 18f).toPx()
                val borderStrokePx = (u * 2.8f).toPx()
                val cornerRadius = CornerRadius(crPx, crPx)
                val rimStroke = Stroke(width = borderStrokePx)
                val rimTopLeft = Offset(borderStrokePx * 0.5f, borderStrokePx * 0.5f)
                val rimSize = Size(w - borderStrokePx, h - borderStrokePx)
                val rarity = card.rarity

                onDrawBehind {
                    val tx = smoothNormXProvider()
                    val ty = smoothNormYProvider()
                    val tiltMag = hypot(tx, ty).coerceIn(0f, 1f)
                    val glareAlpha = (0.10f + tiltMag * 0.28f).coerceIn(0.08f, 0.40f)

                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = glareAlpha),
                                rarity.foilLight.copy(alpha = glareAlpha * 0.35f),
                                Color.Transparent
                            ),
                            center = Offset(
                                x = w * (0.50f - tx * 0.48f),
                                y = h * (0.45f - ty * 0.48f)
                            ),
                            radius = w * 0.62f
                        ),
                        cornerRadius = cornerRadius,
                        blendMode = BlendMode.Plus
                    )

                    val rimShift = (tx + ty) * w * 0.45f
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = IridescentRimColors,
                            start = Offset(rimShift, 0f),
                            end = Offset(w + rimShift, h)
                        ),
                        topLeft = rimTopLeft,
                        size = rimSize,
                        cornerRadius = cornerRadius,
                        style = rimStroke
                    )
                }
            }
    )
}

/**
 * Card Back Face:
 * - Background & Border: Exact 1.3.0 obsidian metallic foil + rainbow holographic prism band + 2.4u iridescent rim.
 * - Typography & Layout: Latest upward-shifted optical golden center + frameless Bold compact ~15-char/line description.
 */
@Composable
private fun CardBackFaceContent(
    card: MemoryCard,
    u: Dp,
    dpU: (Float) -> Dp,
    spU: (Float) -> TextUnit,
    smoothNormXProvider: () -> Float,
    smoothNormYProvider: () -> Float
) {
    // LAYER B1: Exact 1.3.0 Dark Obsidian Metallic Diamond Foil + Rainbow Holographic Sheen + Iridescent Border
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val unitPx = u.toPx()
                val cellW = unitPx * 25f
                val cellH = unitPx * 35f
                val cols = (w / cellW).toInt() + 3
                val rows = (h / cellH).toInt() + 3

                val evenDiamonds = Path()
                val oddDiamonds = Path()
                for (row in -1..rows) {
                    for (col in -1..cols) {
                        val cx = col * cellW + if (row % 2 != 0) cellW * 0.5f else 0f
                        val cy = row * cellH * 0.5f
                        val targetPath = if ((row + col) % 2 == 0) evenDiamonds else oddDiamonds
                        targetPath.moveTo(cx, cy - cellH * 0.48f)
                        targetPath.lineTo(cx + cellW * 0.46f, cy)
                        targetPath.lineTo(cx, cy + cellH * 0.48f)
                        targetPath.lineTo(cx - cellW * 0.16f, cy + cellH * 0.31f)
                        targetPath.lineTo(cx + cellW * 0.14f, cy)
                        targetPath.lineTo(cx - cellW * 0.16f, cy - cellH * 0.31f)
                        targetPath.close()
                    }
                }

                val crPx = (u * 18f).toPx()
                val borderStrokePx = (u * 2.4f).toPx()
                val cornerRadius = CornerRadius(crPx, crPx)
                val rimStroke = Stroke(width = borderStrokePx)
                val rimTopLeft = Offset(borderStrokePx * 0.5f, borderStrokePx * 0.5f)
                val rimSize = Size(w - borderStrokePx, h - borderStrokePx)
                val rarity = card.rarity

                onDrawBehind {
                    val tx = smoothNormXProvider()
                    val ty = smoothNormYProvider()
                    val tiltMag = hypot(tx, ty).coerceIn(0f, 1f)

                    // Deep graphite-obsidian base gradient
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF1C202B),
                                Color(0xFF141821),
                                Color(0xFF212634)
                            ),
                            start = Offset(w * (0.2f - tx * 0.3f), 0f),
                            end = Offset(w * (0.8f + tx * 0.3f), h)
                        )
                    )

                    // Subtle gunmetal geometric facets
                    drawPath(evenDiamonds, Color.White.copy(alpha = 0.045f + tiltMag * 0.025f))
                    drawPath(oddDiamonds, Color.Black.copy(alpha = 0.22f))

                    // Sweeping holographic rainbow + rarity-tinted prism band
                    val prismCenter = w * (0.50f + tx * 0.62f - ty * 0.28f)
                    val prismHalfW = w * 0.52f
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = BackHoloPrismColors,
                            start = Offset(prismCenter - prismHalfW, -h * 0.15f),
                            end = Offset(prismCenter + prismHalfW, h * 1.15f)
                        ),
                        blendMode = BlendMode.Plus
                    )

                    // Subtle ambient rarity aura in center
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                rarity.accent.copy(alpha = 0.10f + tiltMag * 0.08f),
                                Color.Transparent
                            ),
                            center = Offset(w * (0.5f - tx * 0.3f), h * (0.5f - ty * 0.3f)),
                            radius = w * 0.55f
                        ),
                        radius = w * 0.55f,
                        center = Offset(w * (0.5f - tx * 0.3f), h * (0.5f - ty * 0.3f))
                    )

                    // 1.3.0 Dark-iridescent outer border
                    val rimShift = (tx + ty) * w * 0.45f
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = IridescentRimColors.map { it.copy(alpha = 0.55f) },
                            start = Offset(rimShift, 0f),
                            end = Offset(w + rimShift, h)
                        ),
                        topLeft = rimTopLeft,
                        size = rimSize,
                        cornerRadius = cornerRadius,
                        style = rimStroke
                    )
                }
            }
    )

    // LAYER B2: Shifted UPWARD to Optical Center + Compact ~15-char/line Frameless Bold Description
    val textDropShadow = remember {
        Shadow(
            color = Color(0xBF06080D),
            offset = Offset(0f, 1.8f),
            blurRadius = 5f
        )
    }

    val story = card.backStory.trim().take(MAX_BACK_STORY_LENGTH)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = dpU(36f), vertical = dpU(20f)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "№ ${card.field1Value}   •   ${card.field2Value}   •   ${card.rarity.displayNameCn}",
            fontSize = spU(5.9f),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFB0BCCF),
            letterSpacing = spU(0.9f),
            maxLines = 1
        )

        // Asymmetric top/bottom weights lift the center text block UPWARD to optical golden center!
        Spacer(modifier = Modifier.weight(if (story.isEmpty()) 0.72f else 0.46f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "✦",
                fontSize = spU(if (story.isEmpty()) 11f else 9.5f),
                color = card.rarity.accent
            )
            Spacer(modifier = Modifier.height(dpU(if (story.isEmpty()) 6f else 3.5f)))
            Text(
                text = card.title.ifBlank { "闪耀记忆" },
                fontSize = spU(if (story.isEmpty()) 19.5f else 18.4f),
                lineHeight = spU(if (story.isEmpty()) 22f else 20.8f),
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = spU(-0.3f),
                style = TextStyle(shadow = textDropShadow),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(dpU(if (story.isEmpty()) 4f else 2.8f)))
            Text(
                text = card.subtitle.uppercase(),
                fontSize = spU(5.9f),
                lineHeight = spU(7.0f),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFBCC7D8),
                letterSpacing = spU(0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Preserves exact 1.4.0 Bold 10.6u font & size, narrowed to 176u (~15 chars/line, max 4 lines)
            if (story.isNotEmpty()) {
                Spacer(modifier = Modifier.height(dpU(11f)))
                Box(
                    modifier = Modifier
                        .width(dpU(20f))
                        .height(dpU(1.5f))
                        .background(card.rarity.accent.copy(alpha = 0.85f), CircleShape)
                )
                Spacer(modifier = Modifier.height(dpU(10f)))
                Text(
                    text = story,
                    fontSize = spU(10.6f),
                    lineHeight = spU(16.8f),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF8FAFC),
                    letterSpacing = spU(0.3f),
                    style = TextStyle(shadow = textDropShadow),
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(dpU(176f))
                )
            }
        }

        Spacer(modifier = Modifier.weight(if (story.isEmpty()) 1.28f else 1.54f))

        Text(
            text = "© 2026 SHINING MEMORY   •   ${card.rarity.badgeTitleEn} EDITION",
            fontSize = spU(5.1f),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF8E9BB0),
            letterSpacing = spU(0.7f),
            maxLines = 1
        )
    }
}

@Composable
private fun CardFieldCell(
    label: String,
    value: String,
    u: (Float) -> Dp,
    spU: (Float) -> TextUnit,
    modifier: Modifier = Modifier,
    valueMono: Boolean = false,
    valueColor: Color = Color(0xFF12151D)
) {
    Column(
        modifier = modifier.padding(end = u(4f)),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label.uppercase(),
            fontSize = spU(5.4f),
            lineHeight = spU(6.3f),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF5A6D82),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(u(1.4f)))
        Text(
            text = value.ifBlank { "—" },
            fontSize = spU(9.5f),
            lineHeight = spU(11.0f),
            fontFamily = if (valueMono) FontFamily.Monospace else FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PanelDivider(u: (Float) -> Dp) {
    Spacer(modifier = Modifier.height(u(2.2f)))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(u(0.7f))
            .background(Color(0xFFE7E4DC))
    )
    Spacer(modifier = Modifier.height(u(2.2f)))
}
