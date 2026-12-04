package com.mostaqbalak.app.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

data class LocalGoogleProfile(
    val displayName: String,
    val email: String,
    val photoUrl: String?
)

/**
 * Google Sign-In via Android Credential Manager ONLY.
 * No Firebase Cloud Firestore or external database is used.
 * Progress and preferences remain stored strictly on this device via Room & DataStore.
 */
class CredentialManagerGoogleAuth(private val context: Context) {

    suspend fun signIn(webClientId: String): Result<LocalGoogleProfile> {
        return try {
            val credentialManager = CredentialManager.create(context)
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
                context = context
            )

            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            Result.success(
                LocalGoogleProfile(
                    displayName = googleIdTokenCredential.displayName ?: "Mostaqbalak Learner",
                    email = googleIdTokenCredential.id,
                    photoUrl = googleIdTokenCredential.profilePictureUri?.toString()
                )
            )
        } catch (e: GetCredentialException) {
            Result.failure(e)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }
}
