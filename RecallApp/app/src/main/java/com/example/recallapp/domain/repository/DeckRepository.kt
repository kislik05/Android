package com.example.recallapp.domain.repository

import com.example.recallapp.data.Deck
import com.example.recallapp.data.Flashcard
import kotlinx.coroutines.flow.Flow

interface DeckRepository {
    val decksFlow: Flow<List<Deck>>

    fun cardsFlow(deckId: String): Flow<List<Flashcard>>

    suspend fun addDeck(deck: Deck)
    suspend fun updateDeck(deck: Deck)
    suspend fun deleteDeck(deckId: String)

    suspend fun addCard(deckId: String, card: Flashcard)
    suspend fun updateCard(deckId: String, card: Flashcard)
    suspend fun deleteCard(deckId: String, cardId: String)

    suspend fun saveFcmToken(token: String)
}