package com.example.recallapp.domain.repository

import com.example.recallapp.domain.model.Quote

interface QuoteRepository {
    suspend fun getQuotes(): List<Quote>
}