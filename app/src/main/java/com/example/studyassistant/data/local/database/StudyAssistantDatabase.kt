package com.example.studyassistant.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.studyassistant.data.local.dao.ChatMessageDao
import com.example.studyassistant.data.local.dao.FlashcardDao
import com.example.studyassistant.data.local.dao.QuizResultDao
import com.example.studyassistant.data.local.dao.StudySessionDao
import com.example.studyassistant.data.local.entity.ChatMessageEntity
import com.example.studyassistant.data.local.entity.FlashcardEntity
import com.example.studyassistant.data.local.entity.QuizResultEntity
import com.example.studyassistant.data.local.entity.StudySessionEntity

@Database(
    entities = [
        ChatMessageEntity::class,
        StudySessionEntity::class,
        FlashcardEntity::class,
        QuizResultEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudyAssistantDatabase : RoomDatabase() {
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun quizResultDao(): QuizResultDao
}
