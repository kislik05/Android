package com.example.recallapp.data.repository

import com.example.recallapp.data.remote.ApiService
import com.example.recallapp.domain.model.Quote
import com.example.recallapp.domain.repository.QuoteRepository

class QuoteRepositoryImpl(
    private val apiService: ApiService
) : QuoteRepository {
    override suspend fun getQuotes(): List<Quote> {
        val response = apiService.getQuotes(30)
        return response.quotes.map { dto ->
            Quote(
                id = dto.id,
                quote = dto.quote,
                author = dto.author
            )
        }
    }
}
