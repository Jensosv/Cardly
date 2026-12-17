package dev.emlabs.cardly.domain.model

sealed interface DomainError {
    data object EmptyEmail : DomainError
    data object EmptyPassword : DomainError
    data object InvalidCredentials : DomainError
    data object EmptyCardNumber : DomainError
    data class InvalidCardFormat(val rawPan: String) : DomainError
    data object NetworkUnavailable : DomainError
    data class ServerError(val statusCode: Int, val message: String? = null) : DomainError
    data class Unknown(val message: String? = null) : DomainError
}
