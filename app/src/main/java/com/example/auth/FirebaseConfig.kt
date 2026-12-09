package com.example.auth

import android.content.Context

/**
 * Detección honesta de la configuración de Firebase.
 *
 * El plugin de Google Services genera el recurso `google_app_id` a partir de
 * app/google-services.json. Si ese recurso no existe o está vacío, la opción
 * de Google se muestra deshabilitada con una nota clara en Ajustes, en vez de
 * fallar o fingir que el inicio de sesión está disponible.
 */
object FirebaseConfig {

    fun isConfigured(context: Context): Boolean {
        val resId = context.resources.getIdentifier(
            "google_app_id",
            "string",
            context.packageName
        )
        if (resId == 0) return false

        return runCatching {
            context.getString(resId).isNotBlank()
        }.getOrDefault(false)
    }
}
