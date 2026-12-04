package com.shiningmemory.cards.ui

import android.app.Application
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shiningmemory.cards.data.MemoryRepository
import com.shiningmemory.cards.data.PhotoStorage
import com.shiningmemory.cards.model.CardRarity
import com.shiningmemory.cards.model.CardTemplates
import com.shiningmemory.cards.model.MemoryCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AppTab {
    SHOWCASE,
    WALL,
    HIGHLIGHTS
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MemoryRepository(application.applicationContext)

    private val _cards = MutableStateFlow<List<MemoryCard>>(emptyList())
    val cards: StateFlow<List<MemoryCard>> = _cards.asStateFlow()

    // Pre-decoded photo map ensures zero photo flashing on rapid card switching
    private val _photoMap = MutableStateFlow<Map<String, ImageBitmap>>(emptyMap())
    val photoMap: StateFlow<Map<String, ImageBitmap>> = _photoMap.asStateFlow()

    private val _selectedCardId = MutableStateFlow<String?>(null)
    val selectedCardId: StateFlow<String?> = _selectedCardId.asStateFlow()

    private val _activeTab = MutableStateFlow(AppTab.SHOWCASE)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _editingCard = MutableStateFlow<Pair<MemoryCard, Boolean>?>(null)
    val editingCard: StateFlow<Pair<MemoryCard, Boolean>?> = _editingCard.asStateFlow()

    private val _gyroEnabled = MutableStateFlow(true)
    val gyroEnabled: StateFlow<Boolean> = _gyroEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.loadCards()
            preloadBitmapsForCards(loaded)
            _cards.value = loaded
            _selectedCardId.value = loaded.firstOrNull()?.id
        }
    }

    private suspend fun preloadBitmapsForCards(cardList: List<MemoryCard>) {
        val currentMap = _photoMap.value.toMutableMap()
        var changed = false
        cardList.forEach { card ->
            val path = card.photoPath
            if (!path.isNullOrBlank() && !currentMap.containsKey(path)) {
                PhotoStorage.loadImageBitmap(path)?.let { bmp ->
                    currentMap[path] = bmp
                    changed = true
                }
            }
        }
        if (changed) {
            _photoMap.value = currentMap
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun toggleGyro() {
        _gyroEnabled.value = !_gyroEnabled.value
    }

    fun stepCard(delta: Int) {
        val list = _cards.value
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == _selectedCardId.value }.coerceAtLeast(0)
        val nextIdx = (currentIdx + delta + list.size) % list.size
        _selectedCardId.value = list[nextIdx].id
    }

    fun selectCardForShowcase(card: MemoryCard) {
        _selectedCardId.value = card.id
        _activeTab.value = AppTab.SHOWCASE
    }

    fun quickChangeRarity(cardId: String, rarity: CardRarity) {
        val updated = _cards.value.map {
            if (it.id == cardId) it.copy(rarity = rarity) else it
        }
        _cards.value = updated
        viewModelScope.launch { repository.saveCards(updated) }
    }

    fun toggleFavorite(card: MemoryCard) {
        val updated = _cards.value.map {
            if (it.id == card.id) it.copy(isFavorite = !it.isFavorite) else it
        }
        _cards.value = updated
        viewModelScope.launch { repository.saveCards(updated) }
    }

    fun startCreateNewCard() {
        val nextNumber = _cards.value.size + 1
        val cal = Calendar.getInstance()
        val today = SimpleDateFormat("MM/dd", Locale.US).format(cal.time)
        val currentYear = cal.get(Calendar.YEAR)
        val defaultPreset = CardTemplates.presets.first()
        val newCard = MemoryCard(
            title = "新的闪耀瞬间",
            subtitle = defaultPreset.buildSubtitle(currentYear),
            rarity = CardRarity.GOLD,
            shineValue = Random.nextDouble(0.005, 0.160).toFloat(),
            field1Label = defaultPreset.field1Label,
            field1Value = String.format(Locale.US, "%03d %03d", nextNumber, Random.nextInt(100, 999)),
            field2Label = defaultPreset.field2Label,
            field2Value = today,
            field3Label = defaultPreset.field3Label,
            field3Value = defaultPreset.field3Options.first(),
            protagonistLabel = defaultPreset.protagonistLabel,
            protagonistValue = "我",
            highlightLabel = defaultPreset.highlightLabel,
            highlightValue = "值得铭记的一天",
            tagLabel = defaultPreset.tagLabel,
            tagValue = "日常",
            backStory = "",
            signatureText = "",
            signatureStrokes = emptyList(),
            sealText = defaultPreset.sealText,
            motto = defaultPreset.motto,
            collectionTag = defaultPreset.collectionTag,
            isFavorite = true
        )
        _editingCard.value = newCard to true
    }

    fun startEditCard(card: MemoryCard) {
        _editingCard.value = card to false
    }

    fun cancelEditing() {
        _editingCard.value = null
    }

    fun saveEditedCard(saved: MemoryCard, isNew: Boolean) {
        val path = saved.photoPath
        if (!path.isNullOrBlank()) {
            PhotoStorage.getCachedBitmap(path)?.let { cached ->
                if (!_photoMap.value.containsKey(path)) {
                    _photoMap.value = _photoMap.value + (path to cached)
                }
            }
        }
        val current = _cards.value
        val updated = if (isNew) {
            listOf(saved) + current
        } else {
            current.map { if (it.id == saved.id) saved else it }
        }
        _cards.value = updated
        _selectedCardId.value = saved.id
        _editingCard.value = null
        _activeTab.value = AppTab.SHOWCASE
        viewModelScope.launch {
            preloadBitmapsForCards(updated)
            repository.saveCards(updated)
        }
    }

    fun deleteCard(card: MemoryCard) {
        val current = _cards.value
        if (current.size <= 1) return
        val updated = current.filterNot { it.id == card.id }
        _cards.value = updated
        if (_selectedCardId.value == card.id) {
            _selectedCardId.value = updated.firstOrNull()?.id
        }
        viewModelScope.launch { repository.saveCards(updated) }
    }
}
