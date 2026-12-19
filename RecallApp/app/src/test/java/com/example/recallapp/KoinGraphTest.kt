package com.example.recallapp

import com.example.recallapp.data.remote.ApiService
import com.example.recallapp.di.appModule
import com.example.recallapp.di.networkModule
import com.example.recallapp.domain.repository.QuoteRepository
import com.example.recallapp.ui.screens.DeckDetailViewModel
import com.example.recallapp.ui.screens.workout.WorkoutTimerViewModel
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.test.KoinTest
import org.koin.test.get

class KoinGraphTest : KoinTest {

    @Test
    fun verifyKoinGraphModules() {
        stopKoin()
        startKoin {
            modules(networkModule, appModule)
        }

        // Verify Network & Repository Singletons
        val apiService: ApiService = get()
        val repository: QuoteRepository = get()
        assertNotNull(apiService)
        assertNotNull(repository)

        // Verify Parameterized ViewModel Injection (Bonus Task)
        val deckViewModel: DeckDetailViewModel = get { parametersOf("spanish-101") }
        assertNotNull(deckViewModel)

        stopKoin()
    }
}
