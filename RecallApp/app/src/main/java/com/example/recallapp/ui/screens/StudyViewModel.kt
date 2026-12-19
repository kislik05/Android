package com.example.recallapp.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recallapp.data.Flashcard
import com.example.recallapp.domain.repository.DeckRepository
import com.example.recallapp.domain.srs.ReviewRating
import com.example.recallapp.domain.srs.SrsCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyViewModel(
    private val deckId: String,
    private val repository: DeckRepository
) : ViewModel() {

    val cards: StateFlow<List<Flashcard>> =
        repository.cardsFlow(deckId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun markCard(card: Flashcard, mastered: Boolean) {
        viewModelScope.launch {
            try {
                repository.updateCard(
                    deckId = deckId,
                    card = card.copy(mastered = mastered)
                )
            } catch (e: Exception) {
                Log.e("StudyViewModel", "Error marking card ${card.id}", e)
            }
        }
    }

    fun reviewCard(card: Flashcard, rating: ReviewRating) {
        viewModelScope.launch {
            try {
                val updatedCard = SrsCalculator.calculateNextReview(card, rating)
                repository.updateCard(
                    deckId = deckId,
                    card = updatedCard
                )
            } catch (e: Exception) {
                Log.e("StudyViewModel", "Error reviewing card ${card.id} with rating $rating", e)
            }
        }
    }
}