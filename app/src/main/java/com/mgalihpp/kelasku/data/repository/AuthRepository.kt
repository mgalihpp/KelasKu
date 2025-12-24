package com.mgalihpp.kelasku.data.repository

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.mgalihpp.kelasku.data.model.User
import com.google.firebase.auth.UserProfileChangeRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

sealed class AuthState {
    object Loading : AuthState()
    data class Authenticated(val user: User) : AuthState()
    object Unauthenticated : AuthState()
    data class Error(val message: String) : AuthState()
}

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context
) {
    // TODO: Replace with your Firebase Web Client ID from Firebase Console
    private val webClientId = "423753523326-4ab4lj0sm1ltq5b7mvuglbe14ku84osq.apps.googleusercontent.com"

    val authState: Flow<AuthState> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser != null) {
                trySend(AuthState.Authenticated(firebaseUser.toUser()))
            } else {
                trySend(AuthState.Unauthenticated)
            }
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    val currentUser: User?
        get() = auth.currentUser?.toUser()

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    suspend fun signInWithGoogle(activityContext: Context): Result<User> {
        return try {
            val credentialManager = CredentialManager.create(activityContext)
            
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = activityContext
            )

            handleSignInResult(result)
        } catch (e: androidx.credentials.exceptions.NoCredentialException) {
            Result.failure(Exception("Tidak ada akun Google yang terdaftar di perangkat ini. Silakan tambahkan akun Google di Pengaturan."))
        } catch (e: androidx.credentials.exceptions.GetCredentialCancellationException) {
            Result.failure(Exception("Login dibatalkan"))
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("sign in required", ignoreCase = true) == true ->
                    "Silakan masuk ke akun Google Anda terlebih dahulu"
                e.message?.contains("network", ignoreCase = true) == true ->
                    "Tidak dapat terhubung ke internet. Periksa koneksi Anda."
                e.message?.contains("cancelled", ignoreCase = true) == true ->
                    "Login dibatalkan"
                else -> "Gagal masuk dengan Google: ${e.message ?: "Kesalahan tidak diketahui"}"
            }
            Result.failure(Exception(errorMessage))
        }
    }

    private suspend fun handleSignInResult(result: GetCredentialResponse): Result<User> {
        val credential = result.credential

        return when {
            credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL -> {
                try {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCredential = GoogleAuthProvider.getCredential(
                        googleIdTokenCredential.idToken, null
                    )
                    val authResult = auth.signInWithCredential(firebaseCredential).await()
                    val firebaseUser = authResult.user
                        ?: return Result.failure(Exception("Gagal masuk dengan Google"))

                    val user = firebaseUser.toUser()
                    saveUserToFirestore(user)
                    Result.success(user)
                } catch (e: GoogleIdTokenParsingException) {
                    Result.failure(Exception("Token Google tidak valid"))
                }
            }
            else -> Result.failure(Exception("Tipe kredensial tidak didukung"))
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user?.toUser()
                ?: return Result.failure(Exception("Gagal masuk"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmail(email: String, password: String, displayName: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
                ?: return Result.failure(Exception("Gagal mendaftar"))
            
            val user = User(
                id = firebaseUser.uid,
                email = email,
                displayName = displayName
            )
            saveUserToFirestore(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun saveUserToFirestore(user: User) {
        try {
            firestore.collection("users")
                .document(user.id)
                .set(mapOf(
                    "email" to user.email,
                    "displayName" to user.displayName,
                    "photoUrl" to user.photoUrl,
                    "createdAt" to user.createdAt
                ))
                .await()
        } catch (e: Exception) {
            // Silent fail - user data can be synced later
        }
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun updateProfile(displayName: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: return Result.failure(Exception("Tidak ada user login"))
            
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName)
                .build()
                
            user.updateProfile(profileUpdates).await()
            
            // Also update firestore
            val updatedUser = user.toUser().copy(displayName = displayName)
            saveUserToFirestore(updatedUser)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun FirebaseUser.toUser(): User {
        return User(
            id = uid,
            email = email ?: "",
            displayName = displayName ?: email?.substringBefore("@") ?: "Pengguna",
            photoUrl = photoUrl?.toString()
        )
    }
}
