package com.example.recallapp.ui.screens.quotes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recallapp.domain.model.Quote
import com.example.recallapp.domain.repository.QuoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface QuotesUiState {
    data object Loading : QuotesUiState
    data class Success(val quotes: List<Quote>) : QuotesUiState
    data class Error(val message: String) : QuotesUiState
}

class QuotesViewModel(
    private val repository: QuoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<QuotesUiState>(QuotesUiState.Loading)
    val uiState: StateFlow<QuotesUiState> = _uiState.asStateFlow()

    init {
        loadQuotes()
    }

    fun loadQuotes() {
        _uiState.value = QuotesUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                val quotes = repository.getQuotes()
                QuotesUiState.Success(quotes)
            } catch (e: IOException) {
                QuotesUiState.Error("No internet connection. Check your network and try again.")
            } catch (e: HttpException) {
                QuotesUiState.Error("Server error (${e.code()}). Please try again later.")
            } catch (e: Exception) {
                QuotesUiState.Error(e.message ?: "An unexpected error occurred.")
            }
        }
    }

    fun retry() {
        loadQuotes()
    }
}
