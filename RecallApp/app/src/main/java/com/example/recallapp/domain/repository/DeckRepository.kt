package com.example.recallapp.domain.repository

import com.example.recallapp.data.Deck
import kotlinx.coroutines.flow.Flow

interface DeckRepository {
    val decksFlow: Flow<List<Deck>>
    suspend fun addDeck(deck: Deck)
    suspend fun updateDeck(deck: Deck)
    suspend fun deleteDeck(deckId: String)
    suspend fun saveFcmToken(token: String)
}
