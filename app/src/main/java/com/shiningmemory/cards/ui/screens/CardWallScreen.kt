package com.shiningmemory.cards.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shiningmemory.cards.model.CardRarity
import com.shiningmemory.cards.model.MemoryCard
import com.shiningmemory.cards.ui.components.HolographicMemoryCard
import com.shiningmemory.cards.ui.theme.appleCorner

@Composable
fun CardWallScreen(
    cards: List<MemoryCard>,
    photoMap: Map<String, ImageBitmap>,
    highlightsOnly: Boolean,
    onSelectCard: (MemoryCard) -> Unit,
    onToggleFavorite: (MemoryCard) -> Unit,
    onEditCard: (MemoryCard) -> Unit,
    onDeleteCard: (MemoryCard) -> Unit,
    onCreateNew: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val wallCardWidth = LocalConfiguration.current.screenWidthDp.dp - 64.dp
    var selectedRarity by remember { mutableStateOf<CardRarity?>(null) }

    val filteredCards = remember(cards, highlightsOnly, selectedRarity) {
        cards.filter { card ->
            (!highlightsOnly || card.isFavorite) &&
                (selectedRarity == null || card.rarity == selectedRarity)
        }
    }

    val goldCount = remember(cards) { cards.count { it.rarity == CardRarity.GOLD } }
    val redCount = remember(cards) { cards.count { it.rarity == CardRarity.RED } }

    val bannerShape = appleCorner(18.dp)
    val addIconShape = appleCorner(13.dp)
    val chipShape = appleCorner(11.dp)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(bannerShape)
                .background(Color(0xFF111623), bannerShape)
                .border(1.dp, Color(0xFF20283C), bannerShape)
                .padding(horizontal = 16.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = if (highlightsOnly) "高光精选殿堂" else "留光记忆墙",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "珍藏 ${cards.size} 张  •  璀璨金 $goldCount  •  隐秘红 $redCount",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(addIconShape)
                    .background(Color(0xFFF4B728), addIconShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCreateNew()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "新建闪耀卡",
                    tint = Color(0xFF0E1117),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedRarity == null,
                onClick = { selectedRarity = null },
                shape = chipShape,
                label = { Text("全部 (${cards.size})", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color.White,
                    selectedLabelColor = Color(0xFF0E1117),
                    labelColor = Color(0xFFCBD5E1)
                )
            )
            CardRarity.entries.forEach { tier ->
                val count = cards.count { it.rarity == tier }
                FilterChip(
                    selected = selectedRarity == tier,
                    onClick = { selectedRarity = if (selectedRarity == tier) null else tier },
                    shape = chipShape,
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(tier.accent)
                        )
                    },
                    label = { Text("${tier.displayNameCn} ($count)", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = tier.accent.copy(alpha = 0.24f),
                        selectedLabelColor = Color.White,
                        labelColor = Color(0xFF94A3B8)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredCards.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✨ 暂无符合筛选条件的闪耀卡", color = Color(0xFF94A3B8), fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onCreateNew,
                        shape = appleCorner(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4B728),
                            contentColor = Color(0xFF111318)
                        )
                    ) {
                        Text("记录第一张闪耀记忆", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(filteredCards, key = { it.id }) { card ->
                    WallCardItem(
                        card = card,
                        bitmap = card.photoPath?.let { photoMap[it] },
                        cardWidth = wallCardWidth,
                        canDelete = cards.size > 1,
                        onSelect = { onSelectCard(card) },
                        onToggleFavorite = { onToggleFavorite(card) },
                        onEdit = { onEditCard(card) },
                        onDelete = { onDeleteCard(card) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WallCardItem(
    card: MemoryCard,
    bitmap: ImageBitmap?,
    cardWidth: Dp,
    canDelete: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val itemShape = appleCorner(22.dp)
    val badgeShape = appleCorner(8.dp)
    val actionBtnShape = appleCorner(10.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(itemShape)
            .background(Color(0xFF101420), itemShape)
            .border(1.dp, card.rarity.accent.copy(alpha = 0.32f), itemShape)
            .clickable(onClick = onSelect)
            .padding(14.dp)
    ) {
        HolographicMemoryCard(
            card = card,
            photoBitmap = bitmap,
            cardWidth = cardWidth,
            interactive = false
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(card.rarity.accent.copy(alpha = 0.16f), badgeShape)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${card.rarity.displayNameCn} • ${card.shineGradePrefix} ${card.formattedShineValue}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = card.rarity.accent,
                    maxLines = 1
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(actionBtnShape)
                        .background(
                            if (card.isFavorite) Color(0x24F4B728) else Color(0xFF171D2C),
                            actionBtnShape
                        )
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (card.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = "收藏高光",
                        tint = if (card.isFavorite) Color(0xFFF4B728) else Color(0xFF7D8DA6),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(actionBtnShape)
                        .background(Color(0xFF171D2C), actionBtnShape)
                        .clickable(onClick = onEdit),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "编辑",
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (canDelete) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(actionBtnShape)
                            .background(Color(0x1AF87171), actionBtnShape)
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "删除",
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
