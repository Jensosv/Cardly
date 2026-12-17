package dev.emlabs.cardly.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterCardRequestDto(
    @SerialName("cardNumber")
    val cardNumber: String
)
