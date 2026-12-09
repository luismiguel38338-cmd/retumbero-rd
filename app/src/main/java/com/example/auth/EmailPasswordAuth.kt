package com.example.auth

import android.util.Patterns
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.tasks.await

/**
 * Registro y acceso con correo y contraseña (Firebase Auth) para el paso de
 * Cuenta del primer inicio y cualquier pantalla que lo reutilice.
 *
 * Todos los errores se devuelven como Result.failure con mensajes honestos en
 * español: correo inválido, contraseña débil (mínimo 6), credenciales
 * incorrectas, correo ya registrado o falta de conexión. Nunca se finge una
 * sesión que Firebase no haya confirmado.
 */
object EmailPasswordAuth {

    private fun validate(email: String, password: String): String? {
        val cleanEmail = email.trim()
        if (cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return "Escribe un correo válido, por ejemplo nombre@correo.com."
        }
        if (password.length < 6) {
            return "La contraseña debe tener al menos 6 caracteres."
        }
        return null
    }

    private fun mapError(error: Throwable, isCreate: Boolean): IllegalStateException {
        return when (error) {
            is FirebaseAuthWeakPasswordException ->
                IllegalStateException("La contraseña es muy débil: usa al menos 6 caracteres.")
            is FirebaseAuthUserCollisionException ->
                IllegalStateException("Ese correo ya tiene una cuenta. Toca «Ya tengo cuenta — Entrar».")
            is FirebaseAuthInvalidUserException ->
                IllegalStateException("No existe una cuenta con ese correo.")
            is FirebaseAuthInvalidCredentialsException ->
                IllegalStateException(
                    if (isCreate) {
                        "Escribe un correo válido, por ejemplo nombre@correo.com."
                    } else {
                        "Correo o contraseña incorrectos. Revisa los datos e inténtalo de nuevo."
                    }
                )
            is FirebaseNetworkException ->
                IllegalStateException("Sin conexión a internet. Revisa tu conexión e inténtalo de nuevo.")
            is FirebaseAuthException ->
                IllegalStateException("No se pudo completar la operación: ${error.message ?: "error de autenticación."}")
            else ->
                IllegalStateException("No se pudo completar la operación: ${error.message ?: "error desconocido."}")
        }
    }

    suspend fun createAccount(email: String, password: String): Result<FirebaseUser> {
        validate(email, password)?.let { return Result.failure(IllegalStateException(it)) }
        return try {
            val result = FirebaseAuth.getInstance()
                .createUserWithEmailAndPassword(email.trim(), password)
                .await()
            val user = result.user
            if (user == null) {
                Result.failure(IllegalStateException("Firebase no devolvió ningún usuario."))
            } else {
                Result.success(user)
            }
        } catch (e: Exception) {
            Result.failure(mapError(e, isCreate = true))
        }
    }

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
        validate(email, password)?.let { return Result.failure(IllegalStateException(it)) }
        return try {
            val result = FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email.trim(), password)
                .await()
            val user = result.user
            if (user == null) {
                Result.failure(IllegalStateException("Firebase no devolvió ningún usuario."))
            } else {
                Result.success(user)
            }
        } catch (e: Exception) {
            Result.failure(mapError(e, isCreate = false))
        }
    }
}
