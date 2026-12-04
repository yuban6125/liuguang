package com.shiningmemory.cards.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.shiningmemory.cards.data.PhotoStorage
import com.shiningmemory.cards.model.CardRarity
import com.shiningmemory.cards.model.MemoryCard
import com.shiningmemory.cards.ui.AppTab
import com.shiningmemory.cards.ui.components.HolographicMemoryCard
import com.shiningmemory.cards.ui.components.rememberGyroTiltOffset
import com.shiningmemory.cards.ui.theme.appleCorner
import kotlinx.coroutines.launch

@Composable
fun MainShowcaseScreen(
    cards: List<MemoryCard>,
    photoMap: Map<String, ImageBitmap>,
    currentCard: MemoryCard?,
    activeTab: AppTab,
    gyroEnabled: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onToggleGyro: () -> Unit,
    onStepCard: (Int) -> Unit,
    onQuickChangeRarity: (CardRarity) -> Unit,
    onSelectCardFromWall: (MemoryCard) -> Unit,
    onToggleFavorite: (MemoryCard) -> Unit,
    onCreateNew: () -> Unit,
    onEditCard: (MemoryCard) -> Unit,
    onDeleteCard: (MemoryCard) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp.dp
    val stageCardWidth = screenWidthDp - 36.dp

    var gyroRecenterTrigger by remember { mutableIntStateOf(0) }
    val gyroOffset by rememberGyroTiltOffset(
        enabled = gyroEnabled && activeTab == AppTab.SHOWCASE,
        recenterTrigger = gyroRecenterTrigger
    )

    // STAGE-LEVEL SHARED 3D TILT:
    // Hoisted above individual cards so outgoing & incoming cards share the EXACT same 3D tilt angle
    // on every millisecond of a card switch — completely eliminating tilted corner snapping/jitter!
    var stageTouchTilt by remember { mutableStateOf(Offset.Zero) }
    var stageIsTouching by remember { mutableStateOf(false) }

    val stageSmoothXState = animateFloatAsState(
        targetValue = if (stageIsTouching) stageTouchTilt.x else gyroOffset.x,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
            visibilityThreshold = 0.003f
        ),
        label = "stageSmoothTiltX"
    )
    val stageSmoothYState = animateFloatAsState(
        targetValue = if (stageIsTouching) stageTouchTilt.y else gyroOffset.y,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
            visibilityThreshold = 0.003f
        ),
        label = "stageSmoothTiltY"
    )

    // TWO-SLOT CARD TRANSITION ENGINE:
    // - At most 2 cards (outgoingCard + activeStageCard) ever exist on screen.
    // - Rapid clicks replace activeStageCard directly without promoting skipped intermediate cards to outgoing,
    //   preventing intermediate photos from flashing past AND eliminating multi-card lag!
    var slideDirection by remember { mutableIntStateOf(1) }
    var activeStageCard by remember { mutableStateOf(currentCard) }
    var outgoingStageCard by remember { mutableStateOf<MemoryCard?>(null) }
    val transitionProgress = remember { Animatable(1f) }

    val currentIndex = remember(cards, currentCard?.id) {
        cards.indexOfFirst { it.id == currentCard?.id }.coerceAtLeast(0)
    }

    LaunchedEffect(currentCard) {
        if (currentCard == null) {
            activeStageCard = null
            outgoingStageCard = null
            return@LaunchedEffect
        }
        val prev = activeStageCard
        if (prev == null) {
            activeStageCard = currentCard
            transitionProgress.snapTo(1f)
            return@LaunchedEffect
        }
        if (prev.id == currentCard.id) {
            // Same card edited in-place (e.g. rarity quick-switch or favorite star) -> update immediately
            activeStageCard = currentCard
            return@LaunchedEffect
        }

        val wasMidRapidSwitch = transitionProgress.isRunning && transitionProgress.value < 0.62f
        if (!wasMidRapidSwitch) {
            // Normal switch: promote previous card to outgoing slot
            outgoingStageCard = prev
            activeStageCard = currentCard
            transitionProgress.snapTo(0f)
            transitionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 255, easing = FastOutSlowInEasing)
            )
            outgoingStageCard = null
        } else {
            // Rapid multi-click switch: skip promoting intermediate card so its photo never flashes!
            activeStageCard = currentCard
            transitionProgress.snapTo(0.28f)
            transitionProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 195, easing = FastOutSlowInEasing)
            )
            outgoingStageCard = null
        }
    }

    var showZoomInspect by remember { mutableStateOf(false) }
    val cardCaptureLayer = rememberGraphicsLayer()

    val ambientGlowColor by animateColorAsState(
        targetValue = currentCard?.rarity?.ambientGlow ?: Color(0xFFD99B26),
        animationSpec = tween(420),
        label = "ambientStageGlow"
    )

    // Fullscreen Inspect Modal
    if (showZoomInspect && currentCard != null) {
        val currentBitmap = currentCard.photoPath?.let { photoMap[it] }
        val inspectWidth = screenWidthDp * 0.94f
        Dialog(
            onDismissRequest = { showZoomInspect = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xF206080D))
                        .pointerInput(Unit) {
                            detectTapGestures { showZoomInspect = false }
                        }
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    HolographicMemoryCard(
                        card = currentCard,
                        photoBitmap = currentBitmap,
                        cardWidth = inspectWidth,
                        interactive = true,
                        gyroOffset = gyroOffset,
                        onTap = null
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "拖动或倾斜欣赏流光  •  双击卡片翻转背面  •  点击空白处退出",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Surface(
                    onClick = { showZoomInspect = false },
                    color = Color(0xFF1A2030),
                    shape = appleCorner(12.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(20.dp)
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "关闭预览",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090E))
    ) {
        // Cached Ambient Stage Glow + Collector Dot Matrix Background
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val step = 44f
                    val cols = (size.width / step).toInt()
                    val rows = (size.height / step).toInt()
                    val dotsPath = Path().apply {
                        for (r in 0..rows) {
                            for (c in 0..cols) {
                                val cx = c * step
                                val cy = r * step
                                addOval(
                                    androidx.compose.ui.geometry.Rect(
                                        cx - 1.3f,
                                        cy - 1.3f,
                                        cx + 1.3f,
                                        cy + 1.3f
                                    )
                                )
                            }
                        }
                    }
                    val glowCenter = Offset(size.width * 0.5f, size.height * 0.45f)
                    val glowRadius = size.minDimension * 0.78f

                    onDrawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    ambientGlowColor.copy(alpha = 0.22f),
                                    ambientGlowColor.copy(alpha = 0.06f),
                                    Color.Transparent
                                ),
                                center = glowCenter,
                                radius = glowRadius
                            ),
                            radius = glowRadius,
                            center = glowCenter
                        )
                        drawPath(dotsPath, Color.White.copy(alpha = 0.032f))
                    }
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Controls Bar (1.3.0 Pure Dark Collector Style)
            val tiltShape = appleCorner(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "✦ 留光",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-0.3).sp
                )

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(tiltShape)
                        .background(
                            if (gyroEnabled) ambientGlowColor.copy(alpha = 0.20f)
                            else Color(0xFF131722),
                            tiltShape
                        )
                        .border(
                            width = 1.dp,
                            color = if (gyroEnabled) ambientGlowColor.copy(alpha = 0.75f) else Color(0xFF252E42),
                            shape = tiltShape
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            gyroRecenterTrigger++
                            onToggleGyro()
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ScreenRotation,
                            contentDescription = "Tilt",
                            tint = if (gyroEnabled) ambientGlowColor else Color(0xFF94A3B8),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (gyroEnabled) "Tilt 感应开" else "Tilt 感应关",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (gyroEnabled) Color.White else Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // Concentric Segmented Control
            val segOuterShape = appleCorner(14.dp)
            Row(
                modifier = Modifier
                    .padding(horizontal = 18.dp)
                    .fillMaxWidth()
                    .clip(segOuterShape)
                    .background(Color(0xFF111521), segOuterShape)
                    .border(1.dp, Color(0xFF1E2638), segOuterShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NavSegmentItem(
                    title = "3D 展台",
                    selected = activeTab == AppTab.SHOWCASE,
                    onClick = { onSelectTab(AppTab.SHOWCASE) },
                    modifier = Modifier.weight(1f)
                )
                NavSegmentItem(
                    title = "记忆墙 (${cards.size})",
                    selected = activeTab == AppTab.WALL,
                    onClick = { onSelectTab(AppTab.WALL) },
                    modifier = Modifier.weight(1f)
                )
                NavSegmentItem(
                    title = "高光精选 (${cards.count { it.isFavorite }})",
                    selected = activeTab == AppTab.HIGHLIGHTS,
                    onClick = { onSelectTab(AppTab.HIGHLIGHTS) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (activeTab) {
                AppTab.SHOWCASE -> {
                    val headerCard = currentCard
                    if (headerCard != null) {
                        val slideDistancePx = with(density) { (screenWidthDp * 0.44f).toPx() }
                        val headerSlidePx = with(density) { 28.dp.toPx() }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(modifier = Modifier.height(6.dp))

                            // Steady Left/Right Switcher Arrows + Smoothly Sliding Header Metadata
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (cards.size > 1) {
                                    val arrowShape = appleCorner(10.dp)
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(arrowShape)
                                            .background(Color(0xFF121723), arrowShape)
                                            .border(1.dp, Color(0xFF232B3E), arrowShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                slideDirection = -1
                                                onStepCard(-1)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.ChevronLeft,
                                            contentDescription = "上一张",
                                            tint = Color(0xFFCBD5E1),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                        .graphicsLayer {
                                            val p = transitionProgress.value
                                            translationX = slideDirection * headerSlidePx * (1f - p)
                                            alpha = (0.25f + p * 0.75f).coerceIn(0f, 1f)
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = headerCard.subtitle.uppercase(),
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF8C9BB0),
                                        letterSpacing = 0.8.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = headerCard.title,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = "№ ${headerCard.field1Value}",
                                            fontSize = 11.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFE2E8F0)
                                        )
                                        Spacer(modifier = Modifier.width(7.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(18.dp)
                                                .height(2.2.dp)
                                                .background(headerCard.rarity.accent, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(7.dp))
                                        Text(
                                            text = "${headerCard.rarity.displayNameCn} • ${headerCard.rarity.subtitleCn}",
                                            fontSize = 11.5.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = Color(0xFF9FB0C7)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "• ${headerCard.shineGradePrefix} ${headerCard.formattedShineValue} (${headerCard.shineGradeCn})",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF7D8DA6)
                                    )
                                }

                                if (cards.size > 1) {
                                    val arrowShape = appleCorner(10.dp)
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(arrowShape)
                                            .background(Color(0xFF121723), arrowShape)
                                            .border(1.dp, Color(0xFF232B3E), arrowShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                slideDirection = 1
                                                onStepCard(1)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.ChevronRight,
                                            contentDescription = "下一张",
                                            tint = Color(0xFFCBD5E1),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // CENTER 3D STAGE (Unclipped vertical breathing room + Shared Tilt + Two-Slot Transition)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val exiting = outgoingStageCard
                                if (exiting != null && exiting.id != activeStageCard?.id) {
                                    key(exiting.id) {
                                        Box(
                                            modifier = Modifier.graphicsLayer {
                                                val p = transitionProgress.value
                                                translationX = -slideDirection * slideDistancePx * p
                                                val s = lerp(1f, 0.90f, p)
                                                scaleX = s
                                                scaleY = s
                                                alpha = (1f - p * 1.25f).coerceIn(0f, 1f)
                                            }
                                        ) {
                                            HolographicMemoryCard(
                                                card = exiting,
                                                photoBitmap = exiting.photoPath?.let { photoMap[it] },
                                                cardWidth = stageCardWidth,
                                                interactive = false,
                                                sharedStageTiltProvider = {
                                                    Offset(stageSmoothXState.value, stageSmoothYState.value)
                                                }
                                            )
                                        }
                                    }
                                }

                                val active = activeStageCard ?: headerCard
                                key(active.id) {
                                    Box(
                                        modifier = Modifier.graphicsLayer {
                                            val p = transitionProgress.value
                                            translationX = slideDirection * slideDistancePx * (1f - p)
                                            val s = lerp(0.90f, 1f, p)
                                            scaleX = s
                                            scaleY = s
                                            alpha = (p * 1.35f).coerceIn(0f, 1f)
                                        }
                                    ) {
                                        HolographicMemoryCard(
                                            card = active,
                                            photoBitmap = active.photoPath?.let { photoMap[it] },
                                            cardWidth = stageCardWidth,
                                            interactive = true,
                                            sharedStageTiltProvider = {
                                                Offset(stageSmoothXState.value, stageSmoothYState.value)
                                            },
                                            onTouchTiltChanged = { offset, touching ->
                                                stageTouchTilt = offset
                                                stageIsTouching = touching
                                            },
                                            captureLayer = cardCaptureLayer,
                                            onTap = { showZoomInspect = true }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Animated Capsule Page Indicator Dots
                            if (cards.size > 1) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    cards.forEachIndexed { idx, item ->
                                        val isActive = idx == currentIndex
                                        val dotWidth by animateDpAsState(
                                            targetValue = if (isActive) 18.dp else 6.dp,
                                            animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
                                            label = "pageDotWidth"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .width(dotWidth)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isActive) headerCard.rarity.accent
                                                    else Color(0xFF283246)
                                                )
                                                .clickable {
                                                    if (idx != currentIndex) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        slideDirection = if (idx > currentIndex) 1 else -1
                                                        onSelectCardFromWall(item)
                                                    }
                                                }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            Text(
                                text = "双击卡片任意位置翻转背面  •  单击全屏检视",
                                fontSize = 11.sp,
                                color = Color(0xFF6E7E96)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Rarity Switcher Bar
                            val chipShape = appleCorner(11.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                CardRarity.entries.forEach { tier ->
                                    val isCurrent = headerCard.rarity == tier
                                    Row(
                                        modifier = Modifier
                                            .clip(chipShape)
                                            .background(
                                                if (isCurrent) tier.accent.copy(alpha = 0.22f)
                                                else Color(0xFF121622),
                                                chipShape
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isCurrent) tier.accent else Color(0xFF232B3E),
                                                shape = chipShape
                                            )
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onQuickChangeRarity(tier)
                                            }
                                            .padding(horizontal = 11.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(tier.accent)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = tier.displayNameCn,
                                            fontSize = 11.sp,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isCurrent) Color.White else Color(0xFF94A3B8)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Primary Action Row
                            val primaryBtnShape = appleCorner(15.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { onSelectTab(AppTab.WALL) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color(0xFF0B0E14)
                                    ),
                                    shape = primaryBtnShape,
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "查看记忆墙",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        scope.launch {
                                            try {
                                                val img = cardCaptureLayer.toImageBitmap()
                                                val uri = PhotoStorage.saveCardBitmapToGallery(
                                                    context = context,
                                                    bitmap = img.asAndroidBitmap(),
                                                    cardTitle = headerCard.title
                                                )
                                                if (uri != null) {
                                                    Toast.makeText(
                                                        context,
                                                        "✨ 已保存高清卡面至系统相册 (Pictures/ShiningMemory)",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                } else {
                                                    Toast.makeText(context, "保存失败，请重试", Toast.LENGTH_SHORT).show()
                                                }
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "导出异常: ${e.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    shape = primaryBtnShape,
                                    border = BorderStroke(1.dp, Color(0xFF2D364B)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color(0xFF121723),
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        Icons.Default.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "保存高清 PNG",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Secondary Action Row
                            val secondaryBtnShape = appleCorner(14.dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { onEditCard(headerCard) },
                                    shape = secondaryBtnShape,
                                    border = BorderStroke(1.dp, Color(0xFF283145)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color(0xFF0E121C),
                                        contentColor = Color(0xFFE2E8F0)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("编辑卡片", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(secondaryBtnShape)
                                        .background(
                                            if (headerCard.isFavorite) Color(0x26F4B728) else Color(0xFF0E121C),
                                            secondaryBtnShape
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (headerCard.isFavorite) Color(0x99F4B728) else Color(0xFF283145),
                                            shape = secondaryBtnShape
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleFavorite(headerCard)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (headerCard.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = "收藏高光",
                                        tint = if (headerCard.isFavorite) Color(0xFFF4B728) else Color(0xFFCBD5E1),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(secondaryBtnShape)
                                        .background(Color(0xFF0E121C), secondaryBtnShape)
                                        .border(1.dp, Color(0xFF283145), secondaryBtnShape)
                                        .clickable {
                                            scope.launch {
                                                try {
                                                    val img = cardCaptureLayer.toImageBitmap()
                                                    PhotoStorage.shareCardBitmap(
                                                        context = context,
                                                        bitmap = img.asAndroidBitmap(),
                                                        cardTitle = headerCard.title
                                                    )
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "分享失败: ${e.message}", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Share,
                                        contentDescription = "分享",
                                        tint = Color(0xFFE2E8F0),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Button(
                                    onClick = onCreateNew,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = headerCard.rarity.accent,
                                        contentColor = Color(0xFF0E1117)
                                    ),
                                    shape = secondaryBtnShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("新建卡片", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }

                AppTab.WALL, AppTab.HIGHLIGHTS -> {
                    CardWallScreen(
                        cards = cards,
                        photoMap = photoMap,
                        highlightsOnly = activeTab == AppTab.HIGHLIGHTS,
                        onSelectCard = onSelectCardFromWall,
                        onToggleFavorite = onToggleFavorite,
                        onEditCard = onEditCard,
                        onDeleteCard = onDeleteCard,
                        onCreateNew = onCreateNew
                    )
                }
            }
        }
    }
}

@Composable
private fun NavSegmentItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val segInnerShape = appleCorner(10.dp)
    Box(
        modifier = modifier
            .clip(segInnerShape)
            .background(if (selected) Color(0xFF222A3E) else Color.Transparent, segInnerShape)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else Color(0xFF8A99B0),
            maxLines = 1
        )
    }
}
