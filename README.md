# 🎓 AI Study Assistant

> An intelligent Android study companion powered by Google Gemini AI — built with modern Android development best practices.

![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple?logo=kotlin)
![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue?logo=jetpackcompose)
![Gemini](https://img.shields.io/badge/AI-Gemini%201.5%20Flash-orange?logo=google)
![Firebase](https://img.shields.io/badge/Auth-Firebase-yellow?logo=firebase)

---


## ✨ Features

### 🤖 AI Chat
- Ask any study-related question and get instant AI responses
- Full conversation history saved locally
- Context-aware multi-turn conversations powered by Gemini 1.5 Flash

### 🃏 Flashcards
- Generate flashcards on any topic using AI in seconds
- Animated flip-card study mode
- Track which cards you know vs still learning
- Spaced repetition — unknown cards shown more frequently

### 📝 Quiz
- AI generates multiple-choice questions on any topic
- Instant feedback with correct answer highlighting
- Detailed explanations for every question
- Score tracking and history with past results

### ⏱️ Study Sessions
- Live stopwatch timer to track study time
- Log sessions with title and subject
- Full history of past sessions with duration

### 📊 Dashboard
- Total study time, sessions completed
- Flashcard mastery percentage
- Average quiz score at a glance

### 🌙 Dark / Light Theme
- Toggle between dark and light mode
- Preference saved across app restarts with DataStore

### 🔐 Firebase Authentication
- Email and password sign up / login
- Secure session management
- Password reset support

### 💾 Offline First
- All chats, flashcards, quiz results, and sessions stored locally in Room
- Full offline access to previously generated content

---

## 🏗️ Architecture

This project follows **Clean Architecture** with **MVVM** pattern:

```
┌──────────────────────────────────────────────────────┐
│                  Presentation Layer                   │
│         Jetpack Compose UI  +  ViewModels             │
│              StateFlow  +  Navigation                 │
├──────────────────────────────────────────────────────┤
│                    Domain Layer                       │
│            Models  +  ApiResult sealed class          │
├──────────────────────────────────────────────────────┤
│                     Data Layer                        │
│   Room DB   │  Retrofit + OkHttp  │  Firebase Auth   │
│                    DataStore                          │
└──────────────────────────────────────────────────────┘
```

---

## 📁 Project Structure

```
com.example.studyassistant
│
├── 📂 data
│   ├── 📂 local
│   │   ├── dao/                  → Room DAOs (Chat, Session, Flashcard, Quiz)
│   │   ├── entity/               → Room Entity data classes
│   │   └── database/             → StudyAssistantDatabase
│   ├── 📂 remote
│   │   ├── api/                  → GeminiApiService (Retrofit)
│   │   └── dto/                  → Request / Response data classes
│   └── 📂 repository
│       ├── AuthRepository        → Firebase sign in / register
│       ├── GeminiRepository      → AI chat, flashcards, quiz, summary
│       ├── ChatRepository        → Local chat history
│       ├── SessionRepository     → Study session CRUD
│       ├── FlashcardRepository   → Flashcard CRUD
│       ├── QuizRepository        → Quiz result storage
│       └── PreferencesRepository → DataStore (dark mode)
│
├── 📂 domain
│   └── model/                    → ChatMessage, Flashcard, QuizQuestion,
│                                    StudySession, QuizResult, StudyStats, ApiResult
│
├── 📂 presentation
│   ├── auth/login/               → LoginViewModel + LoginScreen
│   ├── auth/register/            → RegisterViewModel + RegisterScreen
│   ├── chat/                     → ChatViewModel + ChatScreen
│   ├── dashboard/                → DashboardViewModel + DashboardScreen
│   ├── flashcards/               → FlashcardsViewModel + FlashcardsScreen
│   ├── quiz/                     → QuizViewModel + QuizScreen
│   ├── sessions/                 → SessionsViewModel + SessionsScreen
│   └── settings/                 → ThemeViewModel + SettingsScreen
│
├── 📂 di
│   └── AppModule.kt              → Hilt DI (Room, Retrofit, Firebase, Gson)
│
├── 📂 navigation
│   └── Navigation.kt             → NavHost + Screen sealed class + animations
│
├── 📂 ui/theme
│   ├── Theme.kt                  → Material3 dark + light color scheme
│   └── Typography.kt             → Custom type scale
│
├── MainActivity.kt
└── StudyAssistantApp.kt          → @HiltAndroidApp entry point
```

---

## 🛠️ Tech Stack

| Category | Technology |
|---|---|
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material Design 3 |
| **Architecture** | MVVM + Clean Architecture |
| **Dependency Injection** | Hilt (Dagger) |
| **Local Database** | Room (SQLite) |
| **Networking** | Retrofit 2 + OkHttp 4 |
| **AI / LLM** | Google Gemini 1.5 Flash API |
| **Authentication** | Firebase Authentication |
| **Preferences** | Jetpack DataStore |
| **Navigation** | Navigation Compose |
| **Async** | Kotlin Coroutines + StateFlow |
| **Image Loading** | Coil |
| **Serialization** | Gson |
| **Min SDK** | API 24 (Android 7.0) |
| **Target SDK** | API 34 (Android 14) |

---

## 🗄️ Database Schema

```
chat_messages
  id (PK, autoGenerate) | text | isUser | timestamp | sessionId

study_sessions
  id (PK) | title | subject | startTime | endTime | durationMinutes

flashcards
  id (PK, autoGenerate) | question | answer | topic | createdAt | reviewCount | isKnown

quiz_results
  id (PK, autoGenerate) | topic | score | totalQuestions | date | questionsJson
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- Android device or emulator running API 24+
- Google account (for Firebase and Gemini API)

---

### Step 1 — Clone the Repository

```bash
git clone https://github.com/yourusername/AIStudyAssistant.git
cd AIStudyAssistant
```

Open the project in Android Studio.

---

### Step 2 — Get a Gemini API Key

1. Visit **https://aistudio.google.com/apikey**
2. Click **"Create API key in new project"**
3. Copy the key — it starts with `AIzaSy...`

Add it to `local.properties` in the project root:

```properties
sdk.dir=C\:\\Users\\yourname\\AppData\\Local\\Android\\Sdk
GEMINI_API_KEY=AIzaSy...your_key_here
```

> ⚠️ Never commit `local.properties` to version control. It is already in `.gitignore`.

---

### Step 3 — Setup Firebase

1. Go to **https://console.firebase.google.com**
2. Click **"Add project"** → follow the setup wizard
3. Click **"Add app"** → select Android
4. Enter package name: `com.example.studyassistant`
5. Download **`google-services.json`**
6. Place it inside the `app/` folder
7. In Firebase Console → **Authentication → Sign-in method → Enable Email/Password**

---

### Step 4 — Build & Run

```bash
./gradlew assembleDebug
```

Or press **Run ▶** in Android Studio.

---

## 📺 Screen Flow

```
┌─────────┐     ┌──────────┐
│  Login  │────▶│ Register │
└────┬────┘     └──────────┘
     │
     ▼
┌─────────────┐
│  Dashboard  │ ← Stats overview
└──────┬──────┘
       │
  ┌────┴─────────────────────────┐
  │                              │
  ▼          ▼          ▼        ▼        ▼
┌──────┐ ┌────────┐ ┌──────┐ ┌──────┐ ┌──────────┐
│ Chat │ │Sessions│ │Flash │ │ Quiz │ │Settings  │
│  AI  │ │ Timer  │ │cards │ │ MCQ  │ │Dark mode │
└──────┘ └────────┘ └──────┘ └──────┘ └──────────┘
```

---

## 🔑 Key Implementation Details

### Gemini API Integration
All AI features route through a single `GeminiRepository` that handles chat, flashcard generation, quiz generation, and text summarization — keeping networking logic centralized and testable.

### Offline-First Design
Every AI response is persisted to Room immediately. Users can review past chats, flashcards, and quiz results without an internet connection.

### Reactive State Management
Each screen has a dedicated ViewModel exposing a single `UiState` data class via `StateFlow`. The UI collects state using `collectAsState()` — no manual lifecycle management needed.

### Dependency Injection
Hilt provides the full dependency graph — from Room DAOs up through repositories to ViewModels — with zero manual wiring.


---

<p align="center">Built with ❤️ using Kotlin + Jetpack Compose + Gemini AI</p>
