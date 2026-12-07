package com.miguelmialdea.domain.error

sealed class DomainError(message: String? = null, cause: Throwable? = null) :
    Exception(message, cause) {
    class Network(cause: Throwable) : DomainError(cause = cause)

    class Server(val code: Int) : DomainError("HTTP $code")

    class NotFound : DomainError("Destination not found")

    class Unknown(cause: Throwable) : DomainError(cause = cause)
}
