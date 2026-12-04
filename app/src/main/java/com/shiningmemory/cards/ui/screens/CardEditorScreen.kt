package com.shiningmemory.cards.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shiningmemory.cards.data.PhotoStorage
import com.shiningmemory.cards.model.ArtworkPreset
import com.shiningmemory.cards.model.CardRarity
import com.shiningmemory.cards.model.CardTemplates
import com.shiningmemory.cards.model.MemoryCard
import com.shiningmemory.cards.ui.components.HolographicMemoryCard
import com.shiningmemory.cards.ui.components.MAX_BACK_STORY_LENGTH
import com.shiningmemory.cards.ui.components.SignaturePadDialog
import com.shiningmemory.cards.ui.theme.appleCorner
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CardEditorScreen(
    initialCard: MemoryCard,
    isNewCard: Boolean,
    onCancel: () -> Unit,
    onSave: (MemoryCard) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val previewCardWidth = LocalConfiguration.current.screenWidthDp.dp - 44.dp

    var draft by remember(initialCard.id) {
        val clean = CardTemplates.normalizeLegacyCard(initialCard.copy(signatureText = ""))
        mutableStateOf(clean.copy(backStory = clean.backStory.take(MAX_BACK_STORY_LENGTH)))
    }
    var selectedYear by remember(initialCard.id) {
        val extracted = Regex("(\\d{4})\\s*$").find(initialCard.subtitle)?.groupValues?.getOrNull(1)?.toIntOrNull()
        mutableIntStateOf(extracted ?: Calendar.getInstance().get(Calendar.YEAR))
    }

    var photoBitmap by remember { mutableStateOf<ImageBitmap?>(PhotoStorage.getCachedBitmap(draft.photoPath)) }
    var showSignatureDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var previewShowBack by remember { mutableStateOf<Boolean?>(null) }

    val activePreset = remember(draft.protagonistLabel, draft.field1Label) {
        CardTemplates.findMatchingPreset(draft)
    }

    LaunchedEffect(draft.photoPath) {
        photoBitmap = PhotoStorage.loadImageBitmap(draft.photoPath)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = PhotoStorage.importPhotoFromUri(context, uri)
                if (savedPath != null) {
                    previewShowBack = false
                    draft = draft.copy(
                        photoPath = savedPath,
                        photoScale = 1.0f,
                        photoOffsetX = 0f,
                        photoOffsetY = 0f
                    )
                }
            }
        }
    }

    if (showSignatureDialog) {
        SignaturePadDialog(
            initialStrokes = draft.signatureStrokes,
            onDismiss = { showSignatureDialog = false },
            onConfirm = { newStrokes ->
                previewShowBack = false
                draft = draft.copy(
                    signatureStrokes = newStrokes,
                    signatureText = ""
                )
                showSignatureDialog = false
            }
        )
    }

    if (showDatePicker) {
        val initialMillis = remember(draft.field2Value, selectedYear) {
            parseSlashDateToUtcMillis(draft.field2Value, selectedYear)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            shape = appleCorner(24.dp),
            colors = DatePickerDefaults.colors(containerColor = Color(0xFF131722)),
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = millis
                            }
                            val m = utcCal.get(Calendar.MONTH) + 1
                            val d = utcCal.get(Calendar.DAY_OF_MONTH)
                            val y = utcCal.get(Calendar.YEAR)
                            selectedYear = y
                            val formattedSlash = String.format(Locale.US, "%02d/%02d", m, d)
                            previewShowBack = false
                            draft = draft.copy(
                                field2Value = formattedSlash,
                                subtitle = activePreset.buildSubtitle(y)
                            )
                        }
                        showDatePicker = false
                    },
                    shape = appleCorner(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = draft.rarity.accent,
                        contentColor = Color(0xFF10131A)
                    )
                ) {
                    Text("确定日期", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    shape = appleCorner(12.dp)
                ) {
                    Text("取消", color = Color(0xFF94A3B8))
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = Color(0xFF131722),
                    titleContentColor = Color(0xFF94A3B8),
                    headlineContentColor = Color.White,
                    weekdayContentColor = Color(0xFF7D8DA6),
                    subheadContentColor = Color(0xFFCBD5E1),
                    navigationContentColor = Color.White,
                    yearContentColor = Color(0xFFCBD5E1),
                    currentYearContentColor = draft.rarity.accent,
                    selectedYearContainerColor = draft.rarity.accent,
                    selectedYearContentColor = Color(0xFF10131A),
                    dayContentColor = Color.White,
                    selectedDayContainerColor = draft.rarity.accent,
                    selectedDayContentColor = Color(0xFF10131A),
                    todayContentColor = draft.rarity.accent,
                    todayDateBorderColor = draft.rarity.accent
                )
            )
        }
    }

    val topBtnShape = appleCorner(12.dp)
    val actionBtnShape = appleCorner(13.dp)
    val chipShape = appleCorner(10.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080A10))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(topBtnShape)
                        .background(Color(0xFF141824), topBtnShape)
                        .border(1.dp, Color(0xFF252E42), topBtnShape)
                        .clickable(onClick = onCancel),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isNewCard) "铸造新闪耀卡" else "编辑闪耀记忆卡",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave(draft)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = draft.rarity.accent,
                    contentColor = Color(0xFF0E1016)
                ),
                shape = topBtnShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("保存", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            }
        }

        // Pinned Live 3D Holographic Card Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            draft.rarity.ambientGlow.copy(alpha = 0.20f),
                            Color(0xFF080A10)
                        )
                    )
                )
                .padding(horizontal = 22.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            HolographicMemoryCard(
                card = draft,
                photoBitmap = photoBitmap,
                cardWidth = previewCardWidth,
                interactive = true,
                externalShowBack = previewShowBack
            )
        }

        Text(
            text = "拖动预览流光  •  双击卡片任意位置翻转正反面",
            fontSize = 11.sp,
            color = Color(0xFF7D8DA6),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 6.dp)
        )

        // Streamlined Customization Form
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SECTION 1: Rarity Tier & Shine Float
            val tierCardShape = appleCorner(15.dp)
            val swatchShape = appleCorner(9.dp)
            EditorSectionCard(title = "1. 稀有度等级与闪耀值") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CardRarity.entries.forEach { tier ->
                        val selected = draft.rarity == tier
                        Column(
                            modifier = Modifier
                                .width(90.dp)
                                .clip(tierCardShape)
                                .background(
                                    if (selected) tier.accent.copy(alpha = 0.20f)
                                    else Color(0xFF151924),
                                    tierCardShape
                                )
                                .border(
                                    width = if (selected) 1.8.dp else 1.dp,
                                    color = if (selected) tier.accent else Color(0xFF262D3D),
                                    shape = tierCardShape
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    draft = draft.copy(rarity = tier)
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(swatchShape)
                                    .background(Brush.linearGradient(tier.frameColors), swatchShape)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tier.displayNameCn,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else Color(0xFFCBD5E1)
                            )
                            Text(
                                text = tier.subtitleCn,
                                fontSize = 10.sp,
                                color = tier.accent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = "编号 ${draft.field1Value}  •  ${draft.shineGradePrefix} ${draft.formattedShineValue}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "品相：${draft.shineGradeCn}（右侧骰子随机编号与成色）",
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(actionBtnShape)
                            .background(draft.rarity.accent.copy(alpha = 0.16f), actionBtnShape)
                            .border(1.dp, draft.rarity.accent.copy(alpha = 0.55f), actionBtnShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                previewShowBack = false
                                val randomFloat = (Random.nextDouble(0.0005, 0.2800)).toFloat()
                                val randomSerial = String.format(
                                    Locale.US,
                                    "%03d %03d",
                                    Random.nextInt(1, 99),
                                    Random.nextInt(100, 999)
                                )
                                draft = draft.copy(
                                    shineValue = randomFloat,
                                    field1Value = randomSerial
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Casino,
                            contentDescription = "随机生成成色与编号",
                            tint = draft.rarity.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Slider(
                    value = draft.shineValue,
                    onValueChange = {
                        previewShowBack = false
                        draft = draft.copy(shineValue = it.coerceIn(0.0001f, 0.9999f))
                    },
                    valueRange = 0.0001f..0.9999f,
                    colors = SliderDefaults.colors(
                        thumbColor = draft.rarity.accent,
                        activeTrackColor = draft.rarity.accent
                    )
                )
            }

            // SECTION 2: Photo Upload & Cropping
            EditorSectionCard(title = "2. 记忆照片") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = actionBtnShape
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (draft.photoPath == null) "从相册上传照片" else "更换相册照片",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    if (draft.photoPath != null) {
                        OutlinedButton(
                            onClick = {
                                previewShowBack = false
                                draft = draft.copy(
                                    photoPath = null,
                                    photoScale = 1f,
                                    photoOffsetX = 0f,
                                    photoOffsetY = 0f
                                )
                            },
                            shape = actionBtnShape,
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("改用插画", color = Color(0xFFCBD5E1), maxLines = 1)
                        }
                    }
                }

                if (draft.photoPath != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("照片缩放 (${String.format(Locale.US, "%.1fx", draft.photoScale)})", fontSize = 12.sp, color = Color(0xFFCBD5E1))
                    Slider(
                        value = draft.photoScale,
                        onValueChange = {
                            previewShowBack = false
                            draft = draft.copy(photoScale = it)
                        },
                        valueRange = 1.0f..2.5f,
                        colors = SliderDefaults.colors(thumbColor = draft.rarity.accent, activeTrackColor = draft.rarity.accent)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("水平位置微调", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Slider(
                                value = draft.photoOffsetX,
                                onValueChange = {
                                    previewShowBack = false
                                    draft = draft.copy(photoOffsetX = it)
                                },
                                valueRange = -1f..1f
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("垂直位置微调", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Slider(
                                value = draft.photoOffsetY,
                                onValueChange = {
                                    previewShowBack = false
                                    draft = draft.copy(photoOffsetY = it)
                                },
                                valueRange = -1f..1f
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("未上传照片时使用的意境插画：", fontSize = 12.sp, color = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ArtworkPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = draft.artworkPreset == preset,
                                onClick = {
                                    previewShowBack = false
                                    draft = draft.copy(artworkPreset = preset)
                                },
                                shape = chipShape,
                                label = { Text(preset.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = draft.rarity.accent.copy(alpha = 0.25f),
                                    selectedLabelColor = Color.White,
                                    labelColor = Color(0xFF94A3B8)
                                )
                            )
                        }
                    }
                }
            }

            // SECTION 3: Front Memory Info
            EditorSectionCard(title = "3. 正面卡片内容与手写签名") {
                Text("选择卡片主题预设：", fontSize = 12.sp, color = Color(0xFF94A3B8))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CardTemplates.presets.forEach { tpl ->
                        FilterChip(
                            selected = activePreset.name == tpl.name,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                previewShowBack = false
                                val nextField3 = if (draft.field3Value in tpl.field3Options) {
                                    draft.field3Value
                                } else {
                                    tpl.field3Options.first()
                                }
                                draft = draft.copy(
                                    subtitle = tpl.buildSubtitle(selectedYear),
                                    field1Label = tpl.field1Label,
                                    field2Label = tpl.field2Label,
                                    field3Label = tpl.field3Label,
                                    field3Value = nextField3,
                                    protagonistLabel = tpl.protagonistLabel,
                                    highlightLabel = tpl.highlightLabel,
                                    tagLabel = tpl.tagLabel,
                                    motto = tpl.motto,
                                    collectionTag = tpl.collectionTag,
                                    sealText = tpl.sealText
                                )
                            },
                            shape = chipShape,
                            leadingIcon = {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            },
                            label = { Text(tpl.name, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = draft.rarity.accent.copy(alpha = 0.25f),
                                selectedLabelColor = Color.White,
                                labelColor = Color(0xFFCBD5E1)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                DarkTextField(
                    label = "记忆标题",
                    value = draft.title,
                    onFocus = { previewShowBack = false },
                    onValueChange = { draft = draft.copy(title = it) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                val dateSelectorShape = appleCorner(12.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(dateSelectorShape)
                        .background(Color(0xFF0B0E17), dateSelectorShape)
                        .border(1.dp, Color(0xFF283145), dateSelectorShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            previewShowBack = false
                            showDatePicker = true
                        }
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "选择日期",
                            tint = draft.rarity.accent,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "记忆日期",
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = draft.field2Value,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "选择${activePreset.field3Hint}：",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                )
                Spacer(modifier = Modifier.height(8.dp))

                val optionShape = appleCorner(11.dp)
                val rows = activePreset.field3Options.chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowOptions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowOptions.forEach { opt ->
                                val isSelected = draft.field3Value == opt
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .clip(optionShape)
                                        .background(
                                            if (isSelected) draft.rarity.accent.copy(alpha = 0.22f)
                                            else Color(0xFF0B0E17),
                                            optionShape
                                        )
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) draft.rarity.accent else Color(0xFF252E42),
                                            shape = optionShape
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            previewShowBack = false
                                            draft = draft.copy(field3Value = opt)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = opt,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DarkTextField(
                        label = activePreset.protagonistHint,
                        value = draft.protagonistValue,
                        onFocus = { previewShowBack = false },
                        onValueChange = { draft = draft.copy(protagonistValue = it) },
                        modifier = Modifier.weight(1f)
                    )
                    DarkTextField(
                        label = activePreset.tagHint,
                        value = draft.tagValue,
                        onFocus = { previewShowBack = false },
                        onValueChange = { draft = draft.copy(tagValue = it) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                DarkTextField(
                    label = activePreset.highlightHint,
                    value = draft.highlightValue,
                    onFocus = { previewShowBack = false },
                    onValueChange = { draft = draft.copy(highlightValue = it) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { showSignatureDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = draft.rarity.accent,
                            contentColor = Color(0xFF10131A)
                        ),
                        shape = actionBtnShape,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (draft.signatureStrokes.isEmpty()) "手写专属签名（不签则留空）" else "重新手写签名",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    if (draft.signatureStrokes.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                previewShowBack = false
                                draft = draft.copy(signatureStrokes = emptyList(), signatureText = "")
                            },
                            shape = actionBtnShape
                        ) {
                            Text("清空留白", color = Color(0xFFF87171), maxLines = 1)
                        }
                    }
                }
            }

            // SECTION 4: Frameless Back Description (60-char limit + live counter)
            EditorSectionCard(title = "4. 卡片背面文字描述（限 $MAX_BACK_STORY_LENGTH 字）") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "无框加粗印制于碳纤维卡背下半雾化区：",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Text(
                        text = "${draft.backStory.length} / $MAX_BACK_STORY_LENGTH",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = if (draft.backStory.length >= MAX_BACK_STORY_LENGTH) draft.rarity.accent else Color(0xFF7D8DA6)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = draft.backStory,
                    onValueChange = {
                        previewShowBack = true
                        draft = draft.copy(backStory = it.replace("\n", " ").take(MAX_BACK_STORY_LENGTH))
                    },
                    placeholder = {
                        Text(
                            "写下简短的记忆描述（留空则仅居中展示标题与副标题）...",
                            fontSize = 12.sp,
                            color = Color(0xFF5D6B82)
                        )
                    },
                    minLines = 2,
                    maxLines = 3,
                    shape = appleCorner(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color(0xFFE2E8F0),
                        focusedBorderColor = draft.rarity.accent,
                        unfocusedBorderColor = Color(0xFF283145),
                        focusedContainerColor = Color(0xFF0B0E17),
                        unfocusedContainerColor = Color(0xFF0B0E17)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { state ->
                            if (state.isFocused) {
                                previewShowBack = true
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

private fun parseSlashDateToUtcMillis(dateStr: String, year: Int): Long {
    val parts = dateStr.trim().split('/', '.', '-')
    val month = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(1, 12) ?: 1
    val day = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 31) ?: 1
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, month - 1, day, 12, 0, 0)
    }.timeInMillis
}

@Composable
private fun EditorSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val sectionShape = appleCorner(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(sectionShape)
            .background(Color(0xFF10141F), sectionShape)
            .border(1.dp, Color(0xFF1E2536), sectionShape)
            .padding(15.dp)
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF8FAFC)
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun DarkTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onFocus: (() -> Unit)? = null,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        singleLine = true,
        shape = appleCorner(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color(0xFFE2E8F0),
            focusedBorderColor = Color(0xFFF4B728),
            unfocusedBorderColor = Color(0xFF283145),
            focusedLabelColor = Color(0xFFF4B728),
            unfocusedLabelColor = Color(0xFF7D8DA6),
            focusedContainerColor = Color(0xFF0B0E17),
            unfocusedContainerColor = Color(0xFF0B0E17)
        ),
        modifier = modifier.then(
            if (onFocus != null) {
                Modifier.onFocusChanged { if (it.isFocused) onFocus() }
            } else {
                Modifier
            }
        )
    )
}
