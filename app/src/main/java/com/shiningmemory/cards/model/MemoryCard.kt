package com.shiningmemory.cards.model

import java.util.Locale
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
data class NormalizedPoint(
    val x: Float,
    val y: Float
)

@Serializable
data class SignatureStroke(
    val points: List<NormalizedPoint>
)

@Serializable
enum class ArtworkPreset(val label: String) {
    SUNSET_OCEAN("橘子海日落"),
    STARRY_FIREWORKS("漫天星河烟火"),
    SNOW_MOUNTAIN("日照金山"),
    SAKURA_BREEZE("春日樱吹雪")
}

@Serializable
data class MemoryCard(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "盛夏海边的日落",
    val subtitle: String = "MEMORY ID • LIFE • 2026",
    val rarity: CardRarity = CardRarity.GOLD,
    val shineValue: Float = 0.018214f,

    // Photo & illustration fallback
    val photoPath: String? = null,
    val artworkPreset: ArtworkPreset = ArtworkPreset.SUNSET_OCEAN,
    val photoScale: Float = 1.0f,
    val photoOffsetX: Float = 0.0f,
    val photoOffsetY: Float = 0.0f,

    // White frosted panel fields
    val field1Label: String = "NO.",
    val field1Value: String = "001 163",
    val field2Label: String = "DATE",
    val field2Value: String = "08/19",
    val field3Label: String = "MOOD",
    val field3Value: String = "微醺",

    val protagonistLabel: String = "PROTAGONIST",
    val protagonistValue: String = "Wooyou",

    val highlightLabel: String = "MOMENT",
    val highlightValue: String = "日落沉入海岸线",
    val tagLabel: String = "PLACE",
    val tagValue: String = "青岛海边",

    // Back of card custom text story/description
    val backStory: String = "",

    // Handwritten signature ONLY (if empty, left cleanly blank on card)
    val signatureLabel: String = "SIGNATURE",
    val signatureText: String = "",
    val signatureStrokes: List<SignatureStroke> = emptyList(),

    // Preset-managed collector inscriptions
    val sealText: String = "2026 • SHINING MEMORY • OFFICIAL • ",
    val badgeTitle: String = "SHINING",
    val motto: String = "KEEP EVERY SPARKLE ALIVE",
    val collectionTag: String = "LIFE HIGHLIGHT SERIES",
    val footerCopyright: String = "© 2026 SHINING MEMORY",

    val isFavorite: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    val shineGradePrefix: String
        get() = when {
            shineValue < 0.07f -> "FN"
            shineValue < 0.15f -> "MW"
            shineValue < 0.38f -> "FT"
            shineValue < 0.45f -> "WW"
            else -> "BS"
        }

    val shineGradeCn: String
        get() = when {
            shineValue < 0.07f -> "崭新闪耀"
            shineValue < 0.15f -> "璀璨珍藏"
            shineValue < 0.38f -> "温柔留痕"
            shineValue < 0.45f -> "时光印记"
            else -> "岁月铭刻"
        }

    val formattedShineValue: String
        get() = String.format(Locale.US, "%.6f", shineValue.coerceIn(0.000001f, 0.999999f))
}

data class CardSceneTemplate(
    val name: String,
    val subtitleBase: String,
    val field1Label: String,
    val field2Label: String,
    val field3Label: String,
    val protagonistLabel: String,
    val highlightLabel: String,
    val tagLabel: String,
    val protagonistHint: String,
    val highlightHint: String,
    val tagHint: String,
    val field3Hint: String,
    val field3Options: List<String>,
    val motto: String,
    val collectionTag: String,
    val sealText: String
) {
    fun buildSubtitle(year: Int = 2026): String = "$subtitleBase • $year"
}

object CardTemplates {
    val presets = listOf(
        CardSceneTemplate(
            name = "生活高光",
            subtitleBase = "MEMORY ID • LIFE",
            field1Label = "NO.",
            field2Label = "DATE",
            field3Label = "MOOD",
            protagonistLabel = "PROTAGONIST",
            highlightLabel = "MOMENT",
            tagLabel = "PLACE",
            protagonistHint = "主角 / 记忆人",
            highlightHint = "高光瞬间",
            tagHint = "地点 / 场景",
            field3Hint = "心情状态",
            field3Options = listOf("开心", "治愈", "微醺", "悸动", "惬意", "感动", "自由", "元气"),
            motto = "KEEP EVERY SPARKLE ALIVE",
            collectionTag = "LIFE HIGHLIGHT SERIES",
            sealText = "2026 • SHINING MEMORY • OFFICIAL • "
        ),
        CardSceneTemplate(
            name = "旅行足迹",
            subtitleBase = "JOURNEY PASS",
            field1Label = "PASS",
            field2Label = "DATE",
            field3Label = "WEATHER",
            protagonistLabel = "TRAVELER",
            highlightLabel = "SCENERY",
            tagLabel = "CITY",
            protagonistHint = "旅行者 / 同伴",
            highlightHint = "最美风景",
            tagHint = "城市 / 目的地",
            field3Hint = "当日天气",
            field3Options = listOf("晴朗", "微风", "晚霞", "多云", "初雪", "细雨", "星夜", "破晓"),
            motto = "COLLECT THE WORLD IN LIGHT",
            collectionTag = "WANDERLUST EDITION",
            sealText = "2026 • JOURNEY PASS • VERIFIED • "
        ),
        CardSceneTemplate(
            name = "挚爱纪念",
            subtitleBase = "PRECIOUS BOND",
            field1Label = "NO.",
            field2Label = "DATE",
            field3Label = "FEELING",
            protagonistLabel = "WITH",
            highlightLabel = "MEMORY",
            tagLabel = "CHAPTER",
            protagonistHint = "相伴之人",
            highlightHint = "心动时刻",
            tagHint = "纪念篇章",
            field3Hint = "当时心境",
            field3Options = listOf("甜蜜", "心动", "温暖", "浪漫", "眷恋", "默契", "永恒", "圆满"),
            motto = "EVERY SECOND WITH YOU SHINES",
            collectionTag = "ETERNAL HEART ARCHIVE",
            sealText = "2026 • PRECIOUS BOND • FOREVER • "
        ),
        CardSceneTemplate(
            name = "荣耀时刻",
            subtitleBase = "HONOR ID • SUMMIT",
            field1Label = "ID",
            field2Label = "DATE",
            field3Label = "STATUS",
            protagonistLabel = "NAME",
            highlightLabel = "ACHIEVEMENT",
            tagLabel = "FIELD",
            protagonistHint = "姓名 / 昵称",
            highlightHint = "达成荣耀 / 里程碑",
            tagHint = "领域 / 归属",
            field3Hint = "高光状态",
            field3Options = listOf("巅峰", "突破", "夺冠", "闪耀", "无畏", "圆满", "启航", "传奇"),
            motto = "SHINE BRIGHT AT THE SUMMIT",
            collectionTag = "MILESTONE COLLECTION",
            sealText = "2026 • MILESTONE • OFFICIAL • "
        )
    )

    fun findMatchingPreset(card: MemoryCard): CardSceneTemplate {
        return presets.firstOrNull {
            it.protagonistLabel == card.protagonistLabel && it.field1Label == card.field1Label
        } ?: presets.firstOrNull {
            it.protagonistLabel == card.protagonistLabel
        } ?: presets.first()
    }

    /**
     * Upgrades legacy long subtitles and dot-separated dates (e.g. 08.19 -> 08/19) on existing saved cards.
     */
    fun normalizeLegacyCard(card: MemoryCard): MemoryCard {
        val migratedSubtitle = when {
            card.subtitle.contains("WORLD FOOTPRINT", ignoreCase = true) -> "JOURNEY PASS • 2026"
            card.subtitle.contains("LIFE ARCHIVE", ignoreCase = true) ||
                card.subtitle.contains("LIFE HIGHLIGHT", ignoreCase = true) -> "MEMORY ID • LIFE • 2026"
            card.subtitle.contains("ANNIVERSARY", ignoreCase = true) -> "PRECIOUS BOND • 2026"
            card.subtitle.contains("COLLECTOR EDITION", ignoreCase = true) -> "HONOR ID • SUMMIT • 2026"
            card.subtitle.length > 27 && card.subtitle.endsWith("2026") -> {
                findMatchingPreset(card).buildSubtitle(2026)
            }
            else -> card.subtitle
        }

        val migratedDate = if (Regex("^\\d{2}\\.\\d{2}$").matches(card.field2Value.trim())) {
            card.field2Value.trim().replace('.', '/')
        } else {
            card.field2Value
        }

        return if (migratedSubtitle != card.subtitle || migratedDate != card.field2Value) {
            card.copy(subtitle = migratedSubtitle, field2Value = migratedDate)
        } else {
            card
        }
    }

    fun defaultSampleCards(): List<MemoryCard> {
        val sampleWaveSignature = listOf(
            SignatureStroke(
                points = listOf(
                    NormalizedPoint(0.18f, 0.76f),
                    NormalizedPoint(0.24f, 0.34f),
                    NormalizedPoint(0.30f, 0.16f),
                    NormalizedPoint(0.28f, 0.70f),
                    NormalizedPoint(0.23f, 0.82f),
                    NormalizedPoint(0.35f, 0.48f),
                    NormalizedPoint(0.45f, 0.32f),
                    NormalizedPoint(0.44f, 0.68f),
                    NormalizedPoint(0.56f, 0.38f),
                    NormalizedPoint(0.58f, 0.66f),
                    NormalizedPoint(0.71f, 0.40f),
                    NormalizedPoint(0.69f, 0.62f),
                    NormalizedPoint(0.83f, 0.44f)
                )
            )
        )

        return listOf(
            MemoryCard(
                id = "sample-gold-1",
                title = "橘子海与盛夏晚风",
                subtitle = "MEMORY ID • LIFE • 2026",
                rarity = CardRarity.GOLD,
                shineValue = 0.018214f,
                artworkPreset = ArtworkPreset.SUNSET_OCEAN,
                field1Label = "NO.",
                field1Value = "001 163",
                field2Label = "DATE",
                field2Value = "08/19",
                field3Label = "MOOD",
                field3Value = "微醺",
                protagonistLabel = "PROTAGONIST",
                protagonistValue = "Wooyou",
                highlightLabel = "MOMENT",
                highlightValue = "日落沉入海岸线",
                tagLabel = "PLACE",
                tagValue = "青岛海边",
                backStory = "傍晚六点半的海风带着微咸暖意，整片海面被晚霞染成温柔的橘子汽水色，时间慢得刚刚好。",
                signatureStrokes = sampleWaveSignature,
                sealText = "2026 • SHINING MEMORY • OFFICIAL • ",
                motto = "KEEP EVERY SPARKLE ALIVE",
                collectionTag = "LIFE HIGHLIGHT SERIES",
                isFavorite = true,
                createdAt = System.currentTimeMillis()
            ),
            MemoryCard(
                id = "sample-red-2",
                title = "跨年零点的漫天烟火",
                subtitle = "PRECIOUS BOND • 2026",
                rarity = CardRarity.RED,
                shineValue = 0.062026f,
                artworkPreset = ArtworkPreset.STARRY_FIREWORKS,
                field1Label = "NO.",
                field1Value = "002 026",
                field2Label = "DATE",
                field2Value = "12/31",
                field3Label = "FEELING",
                field3Value = "温暖",
                protagonistLabel = "WITH",
                protagonistValue = "挚友们",
                highlightLabel = "MEMORY",
                highlightValue = "零点钟声与愿望",
                tagLabel = "CHAPTER",
                tagValue = "跨年夜",
                backStory = "倒数声落下的瞬间，第一簇金色烟火在夜空炸开，照亮了身边每一张仰起头欢呼的笑脸。",
                signatureStrokes = emptyList(),
                sealText = "2026 • PRECIOUS BOND • FOREVER • ",
                motto = "EVERY SECOND WITH YOU SHINES",
                collectionTag = "ETERNAL HEART ARCHIVE",
                isFavorite = true,
                createdAt = System.currentTimeMillis() - 3600_000L
            ),
            MemoryCard(
                id = "sample-prismatic-3",
                title = "雪山之巅的第一缕光",
                subtitle = "JOURNEY PASS • 2026",
                rarity = CardRarity.PRISMATIC,
                shineValue = 0.005200f,
                artworkPreset = ArtworkPreset.SNOW_MOUNTAIN,
                field1Label = "PASS",
                field1Value = "003 520",
                field2Label = "DATE",
                field2Value = "10/04",
                field3Label = "WEATHER",
                field3Value = "破晓",
                protagonistLabel = "TRAVELER",
                protagonistValue = "追光者",
                highlightLabel = "SCENERY",
                highlightValue = "破晓日照金山",
                tagLabel = "CITY",
                tagValue = "梅里雪山",
                backStory = "凌晨守候在观景台，当第一束晨光刺破云层点燃雪峰之巅，所有的奔赴都在这一刻有了答案。",
                signatureStrokes = emptyList(),
                sealText = "2026 • JOURNEY PASS • VERIFIED • ",
                motto = "COLLECT THE WORLD IN LIGHT",
                collectionTag = "WANDERLUST EDITION",
                isFavorite = false,
                createdAt = System.currentTimeMillis() - 7200_000L
            )
        )
    }
}
