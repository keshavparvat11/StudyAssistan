package com.example.studyassistant.data.remote.api

import com.example.studyassistant.data.remote.dto.GeminiRequest
import com.example.studyassistant.data.remote.dto.GeminiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface GeminiApiService {
        @POST("openai/v1/chat/completions")
        suspend fun generateContent(
            @Header("Authorization") authorization: String,
            @Body request: GeminiRequest
        ): Response<GeminiResponse>
}

