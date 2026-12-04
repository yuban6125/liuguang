package com.shiningmemory.cards.data

import android.content.Context
import com.shiningmemory.cards.model.CardTemplates
import com.shiningmemory.cards.model.MemoryCard
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class MemoryRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val storageFile: File
        get() = File(context.filesDir, "memory_cards_v1.json")

    suspend fun loadCards(): List<MemoryCard> = withContext(Dispatchers.IO) {
        if (!storageFile.exists()) {
            val defaults = CardTemplates.defaultSampleCards()
            saveCards(defaults)
            return@withContext defaults
        }
        try {
            val text = storageFile.readText()
            val parsed = json.decodeFromString<List<MemoryCard>>(text)
            if (parsed.isEmpty()) {
                val defaults = CardTemplates.defaultSampleCards()
                saveCards(defaults)
                defaults
            } else {
                val migrated = parsed.map { CardTemplates.normalizeLegacyCard(it) }
                if (migrated != parsed) {
                    saveCards(migrated)
                }
                migrated
            }
        } catch (e: Exception) {
            e.printStackTrace()
            CardTemplates.defaultSampleCards()
        }
    }

    suspend fun saveCards(cards: List<MemoryCard>) = withContext(Dispatchers.IO) {
        try {
            val serialized = json.encodeToString(cards)
            storageFile.writeText(serialized)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
