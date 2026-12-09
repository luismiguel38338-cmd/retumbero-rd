package com.example.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

/**
 * Inicio de sesión opcional con Google mediante Credential Manager:
 *
 * 1. Credential Manager muestra el selector oficial de cuentas de Google.
 * 2. De ahí sale un ID token de Google (GoogleIdTokenCredential).
 * 3. Ese token se intercambia por una sesión de Firebase Auth.
 *
 * El `default_web_client_id` lo genera el plugin de Google Services desde
 * app/google-services.json. Todos los errores se devuelven en español y sin
 * fingir sesiones.
 */
object GoogleSignIn {

    suspend fun signIn(context: Context): Result<FirebaseUser> {
        val webClientId = try {
            context.getString(R.string.default_web_client_id)
        } catch (e: Exception) {
            return Result.failure(
                IllegalStateException(
                    "Falta la configuración de Firebase (google-services.json). " +
                        "La app debe compilarse con ese archivo para iniciar sesión."
                )
            )
        }

        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val response = try {
            credentialManager.getCredential(context, request)
        } catch (e: GetCredentialCancellationException) {
            return Result.failure(IllegalStateException("Inicio de sesión cancelado."))
        } catch (e: NoCredentialException) {
            return Result.failure(
                IllegalStateException(
                    "No se encontró ninguna cuenta de Google disponible en este dispositivo."
                )
            )
        } catch (e: GetCredentialException) {
            return Result.failure(
                IllegalStateException("No se pudo abrir el selector de cuentas de Google: ${e.message}")
            )
        }

        val credential = response.credential
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return Result.failure(
                IllegalStateException("La credencial recibida no es una cuenta de Google válida.")
            )
        }

        val googleCredential = try {
            GoogleIdTokenCredential.createFrom(credential.data)
        } catch (e: GoogleIdTokenParsingException) {
            return Result.failure(
                IllegalStateException("No se pudo leer la cuenta de Google seleccionada.")
            )
        }

        val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
        return try {
            val authResult = FirebaseAuth.getInstance()
                .signInWithCredential(firebaseCredential)
                .await()
            val user = authResult.user
            if (user == null) {
                Result.failure(IllegalStateException("Firebase no devolvió ningún usuario."))
            } else {
                Result.success(user)
            }
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("Firebase rechazó el inicio de sesión: ${e.message}")
            )
        }
    }
}
