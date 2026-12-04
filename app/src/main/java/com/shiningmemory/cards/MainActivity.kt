package com.shiningmemory.cards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import com.shiningmemory.cards.ui.AppTab
import com.shiningmemory.cards.ui.MainViewModel
import com.shiningmemory.cards.ui.screens.CardEditorScreen
import com.shiningmemory.cards.ui.screens.MainShowcaseScreen

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFF4B728),
                    background = Color(0xFF07090E),
                    surface = Color(0xFF101420)
                )
            ) {
                val cards by viewModel.cards.collectAsState()
                val photoMap by viewModel.photoMap.collectAsState()
                val selectedCardId by viewModel.selectedCardId.collectAsState()
                val activeTab by viewModel.activeTab.collectAsState()
                val editingPair by viewModel.editingCard.collectAsState()
                val gyroEnabled by viewModel.gyroEnabled.collectAsState()

                val currentCard = cards.firstOrNull { it.id == selectedCardId } ?: cards.firstOrNull()

                val editing = editingPair
                if (editing != null) {
                    BackHandler { viewModel.cancelEditing() }
                    CardEditorScreen(
                        initialCard = editing.first,
                        isNewCard = editing.second,
                        onCancel = { viewModel.cancelEditing() },
                        onSave = { saved -> viewModel.saveEditedCard(saved, editing.second) }
                    )
                } else {
                    if (activeTab != AppTab.SHOWCASE) {
                        BackHandler { viewModel.selectTab(AppTab.SHOWCASE) }
                    }
                    MainShowcaseScreen(
                        cards = cards,
                        photoMap = photoMap,
                        currentCard = currentCard,
                        activeTab = activeTab,
                        gyroEnabled = gyroEnabled,
                        onSelectTab = viewModel::selectTab,
                        onToggleGyro = viewModel::toggleGyro,
                        onStepCard = viewModel::stepCard,
                        onQuickChangeRarity = { tier ->
                            currentCard?.let { viewModel.quickChangeRarity(it.id, tier) }
                        },
                        onSelectCardFromWall = viewModel::selectCardForShowcase,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onCreateNew = viewModel::startCreateNewCard,
                        onEditCard = viewModel::startEditCard,
                        onDeleteCard = viewModel::deleteCard
                    )
                }
            }
        }
    }
}
