package com.example.recallapp.data.remote

import com.example.recallapp.data.Flashcard

data class QuotesResponse(val quotes: List<QuoteDto>, val total: Int)

data class QuoteDto(val id: Int, val quote: String, val author: String)

fun QuoteDto.toFlashcard(deckId: String) = Flashcard(
    id = "$deckId-$id",
    deckId = deckId,
    question = quote,
    answer = author
)