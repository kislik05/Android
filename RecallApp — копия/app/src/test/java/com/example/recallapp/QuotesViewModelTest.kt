package com.example.recallapp

import com.example.recallapp.domain.model.Quote
import com.example.recallapp.domain.repository.QuoteRepository
import com.example.recallapp.ui.screens.quotes.QuotesUiState
import com.example.recallapp.ui.screens.quotes.QuotesViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class QuotesViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadQuotes success updates state to Success`() {
        val fakeQuotes = listOf(Quote(1, "Test Quote", "Test Author"))
        val fakeRepo = object : QuoteRepository {
            override suspend fun getQuotes(): List<Quote> = fakeQuotes
        }

        val viewModel = QuotesViewModel(fakeRepo)
        val state = viewModel.uiState.value

        assertTrue(state is QuotesUiState.Success)
        assertEquals(fakeQuotes, (state as QuotesUiState.Success).quotes)
    }

    @Test
    fun `loadQuotes network error updates state to Error and retry recovers`() {
        var shouldFail = true
        val fakeQuotes = listOf(Quote(1, "Test Quote", "Test Author"))
        val fakeRepo = object : QuoteRepository {
            override suspend fun getQuotes(): List<Quote> {
                if (shouldFail) throw IOException("Network error")
                return fakeQuotes
            }
        }

        val viewModel = QuotesViewModel(fakeRepo)
        var state = viewModel.uiState.value

        assertTrue(state is QuotesUiState.Error)
        assertEquals("No internet connection. Check your network and try again.", (state as QuotesUiState.Error).message)

        // Retry after network restored
        shouldFail = false
        viewModel.retry()

        state = viewModel.uiState.value
        assertTrue(state is QuotesUiState.Success)
        assertEquals(fakeQuotes, (state as QuotesUiState.Success).quotes)
    }
}
