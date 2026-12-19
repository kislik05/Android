package com.example.recallapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("quotes")
    suspend fun getQuotes(@Query("limit") limit: Int): QuotesResponse
}
