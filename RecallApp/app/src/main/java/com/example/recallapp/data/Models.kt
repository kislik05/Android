package com.example.recallapp.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Deck(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val cardCount: Int = 0,
    @ServerTimestamp val createdAt: Date? = null
)

data class Flashcard(
    val id: String = "",
    val deckId: String = "",
    val question: String = "",
    val answer: String = "",
    val mastered: Boolean = false,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val nextReviewAt: Date? = null,
    val lastReviewedAt: Date? = null
)
