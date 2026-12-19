
package com.example.recallapp.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recallapp.data.Flashcard
import com.example.recallapp.domain.repository.DeckRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface CardsUiState {
    object Loading : CardsUiState

    data class Success(
        val cards: List<Flashcard>,
        val title: String
    ) : CardsUiState

    data class Error(val message: String) : CardsUiState
}

class DeckDetailViewModel(
    private val deckId: String,
    private val repository: DeckRepository
) : ViewModel() {

    val uiState: StateFlow<CardsUiState> =
        combine(repository.decksFlow, repository.cardsFlow(deckId)) { decks, cards ->
            CardsUiState.Success(
                cards = cards,
                title = decks.firstOrNull { it.id == deckId }?.title ?: "Deck"
            ) as CardsUiState
        }
            .catch { e ->
                emit(CardsUiState.Error(e.message ?: "Failed to load cards"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = CardsUiState.Loading
            )

    // CREATE
    fun addCard(question: String, answer: String) {
        val cleanQuestion = question.trim()
        val cleanAnswer = answer.trim()

        if (cleanQuestion.isBlank() || cleanAnswer.isBlank()) return

        viewModelScope.launch {
            try {
                val card = Flashcard(
                    id = UUID.randomUUID().toString(),
                    deckId = deckId,
                    question = cleanQuestion,
                    answer = cleanAnswer,
                    mastered = false
                )

                repository.addCard(deckId, card)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // UPDATE
    fun updateCard(
        card: Flashcard,
        question: String,
        answer: String
    ) {
        val cleanQuestion = question.trim()
        val cleanAnswer = answer.trim()

        if (cleanQuestion.isBlank() || cleanAnswer.isBlank()) return

        viewModelScope.launch {
            try {
                repository.updateCard(
                    deckId,
                    card.copy(
                        question = cleanQuestion,
                        answer = cleanAnswer
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // DELETE
    fun deleteCard(card: Flashcard) {
        viewModelScope.launch {
            try {
                repository.deleteCard(deckId, card.id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
