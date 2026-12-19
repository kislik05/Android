package com.example.recallapp.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recallapp.data.Deck
import com.example.recallapp.domain.repository.DeckRepository
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DeckListUiState {
    object Loading : DeckListUiState
    data class Success(val decks: List<Deck>) : DeckListUiState
    data class Error(val message: String) : DeckListUiState
}

class DeckListViewModel(
    private val deckRepository: DeckRepository,
    private val analytics: FirebaseAnalytics
) : ViewModel() {

    val uiState: StateFlow<DeckListUiState> = deckRepository.decksFlow
        .map<List<Deck>, DeckListUiState> { decks ->
            DeckListUiState.Success(decks)
        }
        .catch { e ->
            emit(DeckListUiState.Error(e.message ?: "Failed to load decks"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DeckListUiState.Loading
        )

    fun addDeck(title: String, category: String, cardCount: Int) {
        viewModelScope.launch {
            try {
                val deck = Deck(
                    title = title,
                    category = category,
                    cardCount = cardCount
                )
                deckRepository.addDeck(deck)

                analytics.logEvent("deck_created") {
                    param("deck_category", category)
                }
            } catch (_: Exception) {}
        }
    }

    fun deleteDeck(deckId: String, category: String) {
        viewModelScope.launch {
            try {
                deckRepository.deleteDeck(deckId)

                analytics.logEvent("deck_deleted") {
                    param("deck_category", category)
                }
            } catch (_: Exception) {}
        }
    }
}
