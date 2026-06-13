package com.example.studyassistant.data.repository

import android.util.Log
import com.google.gson.Gson
import com.example.studyassistant.BuildConfig
import com.example.studyassistant.data.remote.api.GeminiApiService
import com.example.studyassistant.data.remote.dto.Content
import com.example.studyassistant.data.remote.dto.FlashcardDto
import com.example.studyassistant.data.remote.dto.GeminiRequest
import com.example.studyassistant.data.remote.dto.Part
import com.example.studyassistant.data.remote.dto.QuizQuestionDto
import com.example.studyassistant.data.remote.dto.*
import com.example.studyassistant.domain.model.ApiResult
import com.example.studyassistant.domain.model.ChatMessage
import com.example.studyassistant.domain.model.Flashcard
import com.example.studyassistant.domain.model.QuizQuestion
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiRepository @Inject constructor(
    private val apiService: GeminiApiService,
    private val gson: Gson
) {
    private val apiKey = BuildConfig.GEMINI_API_KEY

    suspend fun sendMessage(
        userMessage: String,
        conversationHistory: List<ChatMessage> = emptyList()
    ): ApiResult<String> {
        return try {
            val contents = buildList {
                // Add system context
                add(
                    Content(
                        parts = listOf(
                            Part(
                                "You are an intelligent AI Study Assistant. Help students learn effectively. " +
                                        "Be concise, clear, and encouraging. Use examples when helpful."
                            )
                        ),
                        role = "user"
                    )
                )
                add(
                    Content(
                        parts = listOf(Part("Understood! I'm your AI Study Assistant. How can I help you learn today?")),
                        role = "model"
                    )
                )
                // Add conversation history
                conversationHistory.takeLast(10).forEach { msg ->
                    add(
                        Content(
                            parts = listOf(Part(msg.text)),
                            role = if (msg.isUser) "user" else "model"
                        )
                    )
                }
                // Add current message
                add(
                    Content(
                        parts = listOf(Part(userMessage)),
                        role = "user"
                    )
                )
            }

            val request = GeminiRequest(contents = contents)
            Log.d("GEMINI_TEST", "Repository Key = '$apiKey'")
            val response = apiService.generateContent(apiKey, request)

            if (response.isSuccessful) {
                val body = response.body()
                val text = body?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (text != null) {
                    ApiResult.Success(text)
                } else {
                    ApiResult.Error("Empty response from AI")
                }
            } else {
                ApiResult.Error("API Error: ${response.code()} - ${response.message()}")
            }
        } catch (e: Exception) {
            ApiResult.Error("Network error: ${e.localizedMessage}")
        }
    }

    suspend fun generateFlashcards(topic: String, count: Int = 10): ApiResult<List<Flashcard>> {
        return try {
            val prompt = """
                Generate $count flashcards about "$topic" for studying.
                Return ONLY a valid JSON array with no markdown formatting:
                [
                  {"question": "...", "answer": "..."},
                  ...
                ]
                Make questions clear and answers concise but complete.
            """.trimIndent()

            val request = GeminiRequest(
                contents = listOf(Content(parts = listOf(Part(prompt))))
            )
            val response = apiService.generateContent(apiKey, request)

            if (response.isSuccessful) {
                val text = response.body()?.candidates?.firstOrNull()
                    ?.content?.parts?.firstOrNull()?.text ?: ""

                val cleanJson = text.trim()
                    .removePrefix("```json").removePrefix("```")
                    .removeSuffix("```").trim()

                val dtos = gson.fromJson(cleanJson, Array<FlashcardDto>::class.java)
                val flashcards = dtos.map { dto ->
                    Flashcard(
                        question = dto.question,
                        answer = dto.answer,
                        topic = topic
                    )
                }
                ApiResult.Success(flashcards)
            } else {
                ApiResult.Error("Failed to generate flashcards")
            }
        } catch (e: Exception) {
            ApiResult.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun generateQuiz(topic: String, count: Int = 5): ApiResult<List<QuizQuestion>> {
        return try {
            val prompt = """
                Generate $count multiple-choice quiz questions about "$topic".
                Return ONLY a valid JSON array with no markdown formatting:
                [
                  {
                    "question": "...",
                    "options": ["A. ...", "B. ...", "C. ...", "D. ..."],
                    "correctIndex": 0,
                    "explanation": "..."
                  }
                ]
                correctIndex is 0-based (0=A, 1=B, 2=C, 3=D).
            """.trimIndent()

            val request = GeminiRequest(
                contents = listOf(Content(parts = listOf(Part(prompt))))
            )
            val response = apiService.generateContent(apiKey, request)

            if (response.isSuccessful) {
                val text = response.body()?.candidates?.firstOrNull()
                    ?.content?.parts?.firstOrNull()?.text ?: ""

                val cleanJson = text.trim()
                    .removePrefix("```json").removePrefix("```")
                    .removeSuffix("```").trim()

                val dtos = gson.fromJson(cleanJson, Array<QuizQuestionDto>::class.java)
                val questions = dtos.map { dto ->
                    QuizQuestion(
                        question = dto.question,
                        options = dto.options,
                        correctIndex = dto.correctIndex,
                        explanation = dto.explanation
                    )
                }
                ApiResult.Success(questions)
            } else {
                ApiResult.Error("Failed to generate quiz")
            }
        } catch (e: Exception) {
            ApiResult.Error("Error: ${e.localizedMessage}")
        }
    }

    suspend fun summarizeText(text: String): ApiResult<String> {
        return try {
            val prompt = """
                Summarize the following study material clearly and concisely.
                Use bullet points for key concepts. Keep it under 300 words.
                
                TEXT:
                $text
            """.trimIndent()

            val request = GeminiRequest(
                contents = listOf(Content(parts = listOf(Part(prompt))))
            )
            val response = apiService.generateContent(apiKey, request)

            if (response.isSuccessful) {
                val summary = response.body()?.candidates?.firstOrNull()
                    ?.content?.parts?.firstOrNull()?.text
                ApiResult.Success(summary ?: "Could not generate summary")
            } else {
                ApiResult.Error("Failed to summarize")
            }
        } catch (e: Exception) {
            ApiResult.Error("Error: ${e.localizedMessage}")
        }
    }
}
