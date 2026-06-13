package com.example.studyassistant.data.remote.dto

import com.google.gson.annotations.SerializedName

// Request DTOs
data class GeminiRequest(
    val contents: List<Content>,
    @SerializedName("generationConfig")
    val generationConfig: GenerationConfig = GenerationConfig()
)

data class Content(
    val parts: List<Part>,
    val role: String = "user"
)

data class Part(
    val text: String
)

data class GenerationConfig(
    val temperature: Float = 0.7f,
    @SerializedName("maxOutputTokens")
    val maxOutputTokens: Int = 2048,
    @SerializedName("topP")
    val topP: Float = 0.95f
)

// Response DTOs
data class GeminiResponse(
    val candidates: List<Candidate>?,
    val error: GeminiError?
)

data class Candidate(
    val content: Content?,
    @SerializedName("finishReason")
    val finishReason: String?
)

data class GeminiError(
    val code: Int,
    val message: String,
    val status: String
)

// Domain model for flashcard generation
data class FlashcardGenerationResponse(
    val flashcards: List<FlashcardDto>
)

data class FlashcardDto(
    val question: String,
    val answer: String
)

// Domain model for quiz generation
data class QuizGenerationResponse(
    val questions: List<QuizQuestionDto>
)

data class QuizQuestionDto(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
