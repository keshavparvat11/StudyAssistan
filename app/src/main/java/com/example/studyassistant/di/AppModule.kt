package com.example.studyassistant.di

import android.content.Context
import androidx.room.Room
import com.example.studyassistant.data.local.dao.ChatMessageDao
import com.example.studyassistant.data.local.dao.FlashcardDao
import com.example.studyassistant.data.local.dao.QuizResultDao
import com.example.studyassistant.data.local.dao.StudySessionDao
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.example.studyassistant.data.local.database.StudyAssistantDatabase
import com.example.studyassistant.data.remote.api.GeminiApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, gson: Gson): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.groq.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    @Provides
    @Singleton
    fun provideGeminiApiService(retrofit: Retrofit): GeminiApiService =
        retrofit.create(GeminiApiService::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StudyAssistantDatabase =
        Room.databaseBuilder(
            context,
            StudyAssistantDatabase::class.java,
            "study_assistant_db"
        ).build()

    @Provides
    @Singleton
    fun provideChatMessageDao(db: StudyAssistantDatabase): ChatMessageDao = db.chatMessageDao()

    @Provides
    @Singleton
    fun provideStudySessionDao(db: StudyAssistantDatabase): StudySessionDao = db.studySessionDao()

    @Provides
    @Singleton
    fun provideFlashcardDao(db: StudyAssistantDatabase): FlashcardDao = db.flashcardDao()

    @Provides
    @Singleton
    fun provideQuizResultDao(db: StudyAssistantDatabase): QuizResultDao = db.quizResultDao()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context = context
}
