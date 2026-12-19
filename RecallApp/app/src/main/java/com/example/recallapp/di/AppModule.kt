package com.example.recallapp.di

import com.example.recallapp.data.repository.AuthRepositoryImpl
import com.example.recallapp.data.repository.DeckRepositoryImpl
import com.example.recallapp.data.repository.QuoteRepositoryImpl
import com.example.recallapp.domain.repository.AuthRepository
import com.example.recallapp.domain.repository.DeckRepository
import com.example.recallapp.domain.repository.QuoteRepository
import com.example.recallapp.ui.screens.DeckDetailViewModel
import com.example.recallapp.ui.screens.DeckListViewModel
import com.example.recallapp.ui.screens.StudyViewModel
import com.example.recallapp.ui.screens.auth.LoginViewModel
import com.example.recallapp.ui.screens.workout.WorkoutTimerViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single<QuoteRepository> { QuoteRepositoryImpl(apiService = get()) }
    single<AuthRepository> { AuthRepositoryImpl(firebaseAuth = get(), firestore = get()) }
    single<DeckRepository> { DeckRepositoryImpl(firestore = get(), auth = get()) }

    viewModelOf(::WorkoutTimerViewModel)
    viewModelOf(::DeckDetailViewModel)
    viewModelOf(::StudyViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::DeckListViewModel)
}
