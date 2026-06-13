package com.example.studyassistant.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.example.studyassistant.domain.model.ApiResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {
    val currentUser: FirebaseUser? get() = firebaseAuth.currentUser

    val authState: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    suspend fun signIn(email: String, password: String): ApiResult<FirebaseUser> {
        return try {
            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            ApiResult.Success(result.user!!)
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Sign in failed")
        }
    }

    suspend fun register(email: String, password: String): ApiResult<FirebaseUser> {
        return try {
            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            ApiResult.Success(result.user!!)
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Registration failed")
        }
    }

    suspend fun resetPassword(email: String): ApiResult<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            ApiResult.Success(Unit)
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Password reset failed")
        }
    }

    fun signOut() = firebaseAuth.signOut()
}
