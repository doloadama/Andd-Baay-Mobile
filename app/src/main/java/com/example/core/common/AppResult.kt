package com.example.core.common

import java.io.Serializable

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
    object Loading : AppResult<Nothing>
}

sealed class AppError(open val message: String) : Serializable {
    object NoNetwork : AppError("Pas de connexion d'internet")
    data class Http(val code: Int, override val message: String) : AppError(message)
    data class Validation(val fieldErrors: Map<String, String>) : AppError("Données invalides")
    object Unauthorized : AppError("Session expirée")
    object Timeout : AppError("Délai dépassé")
    data class Unknown(val throwable: Throwable) : AppError(throwable.message ?: "Erreur inconnue")
}
