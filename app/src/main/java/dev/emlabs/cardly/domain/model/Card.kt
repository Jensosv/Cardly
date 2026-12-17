package dev.emlabs.cardly.domain.model

data class Card(val pan: String) {
    fun formattedPan(): String = pan.chunked(4).joinToString(" ")
}
