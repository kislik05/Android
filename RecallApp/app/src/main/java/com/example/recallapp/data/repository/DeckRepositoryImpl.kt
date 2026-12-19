package com.example.recallapp.data.repository

import com.example.recallapp.data.Deck
import com.example.recallapp.data.Flashcard
import com.example.recallapp.domain.repository.DeckRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DeckRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : DeckRepository {

    private fun userDecksCollection() =
        auth.currentUser?.uid?.let { uid ->
            firestore.collection("users").document(uid).collection("decks")
        }

    private fun userDocRef() =
        auth.currentUser?.uid?.let { uid ->
            firestore.collection("users").document(uid)
        }

    private fun cardsCollection(deckId: String) =
        userDecksCollection()
            ?.document(deckId)
            ?.collection("cards")

    override val decksFlow: Flow<List<Deck>>
        get() {
            val col = userDecksCollection() ?: return emptyFlow()

            return col.orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Deck::class.java)
                }
        }

    override fun cardsFlow(deckId: String): Flow<List<Flashcard>> {
        val col = cardsCollection(deckId) ?: return emptyFlow()

        return col.snapshots().map { snapshot ->
            snapshot.toObjects(Flashcard::class.java)
        }
    }

    override suspend fun addDeck(deck: Deck) {
        val col = userDecksCollection()
            ?: throw IllegalStateException("User not logged in")

        col.add(deck).await()
    }

    override suspend fun updateDeck(deck: Deck) {
        val col = userDecksCollection()
            ?: throw IllegalStateException("User not logged in")

        col.document(deck.id).set(deck, SetOptions.merge()).await()
    }

    override suspend fun deleteDeck(deckId: String) {
        val col = userDecksCollection()
            ?: throw IllegalStateException("User not logged in")

        val cards = col.document(deckId)
            .collection("cards")
            .get()
            .await()

        val batch = firestore.batch()
        cards.documents.forEach { document ->
            batch.delete(document.reference)
        }
        batch.delete(col.document(deckId))
        batch.commit().await()
    }

    override suspend fun addCard(deckId: String, card: Flashcard) {
        val col = cardsCollection(deckId)
            ?: throw IllegalStateException("User not logged in")

        require(card.id.isNotBlank()) { "Card ID cannot be empty" }

        col.document(card.id).set(card).await()
    }

    override suspend fun updateCard(deckId: String, card: Flashcard) {
        val col = cardsCollection(deckId)
            ?: throw IllegalStateException("User not logged in")

        col.document(card.id).set(card, SetOptions.merge()).await()
    }

    override suspend fun deleteCard(deckId: String, cardId: String) {
        val col = cardsCollection(deckId)
            ?: throw IllegalStateException("User not logged in")

        col.document(cardId).delete().await()
    }

    override suspend fun saveFcmToken(token: String) {
        val docRef = userDocRef() ?: return
        val data = mapOf("fcmToken" to token)
        docRef.set(data, SetOptions.merge()).await()
    }
}