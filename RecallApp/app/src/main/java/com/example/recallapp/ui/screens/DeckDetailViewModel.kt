package com.example.recallapp.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recallapp.data.Flashcard
import com.example.recallapp.domain.repository.QuoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface CardsUiState {
    object Loading : CardsUiState
    data class Success(val cards: List<Flashcard>) : CardsUiState
    data class Error(val message: String) : CardsUiState
}

class DeckDetailViewModel(
    val deckId: String,
    private val repository: QuoteRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<CardsUiState>(CardsUiState.Loading)
    val uiState: StateFlow<CardsUiState> = _uiState.asStateFlow()

    fun loadCards(limit: Int = 10) {
        _uiState.value = CardsUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                val quotes = repository.getQuotes()
                val cards = quotes.sortedBy { it.id }.take(limit).mapIndexed { index, quote ->
                    Flashcard(
                        id = "$deckId-${quote.id}",
                        deckId = deckId,
                        question = "Card #${index + 1}: ${quote.quote}",
                        answer = quote.author
                    )
                }
                CardsUiState.Success(cards)
            } catch (e: IOException) {
                CardsUiState.Error("No internet connection. Check your network and try again.")
            } catch (e: HttpException) {
                CardsUiState.Error("Server error (${e.code()}). Please try again later.")
            } catch (e: Exception) {
                CardsUiState.Error(e.message ?: "An unexpected error occurred.")
            }
        }
    }
}
