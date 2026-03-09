package com.tmdb.app.util

import java.io.IOException
import java.net.UnknownHostException

sealed class ErrorType {
    data class Network(val message: String) : ErrorType()
    data class Server(val code: Int, val message: String) : ErrorType()
    data class Validation(val field: String, val message: String) : ErrorType()
    data class Auth(val message: String) : ErrorType()
    data class Unknown(val message: String) : ErrorType()
}

fun ErrorType.getMessage(): String = when (this) {
    is ErrorType.Network -> message
    is ErrorType.Server -> message
    is ErrorType.Validation -> message
    is ErrorType.Auth -> message
    is ErrorType.Unknown -> message
}

fun Exception.toErrorType(): ErrorType {
    return when (this) {
        is IOException, is UnknownHostException -> ErrorType.Network(message ?: "Error de conexión")
        else -> ErrorType.Unknown(message ?: "Error desconocido")
    }
}
