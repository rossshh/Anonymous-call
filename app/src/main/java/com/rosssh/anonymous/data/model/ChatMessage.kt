package com.rosssh.anonymous.data.model

/**
 * Represents a text chat message sent during a video call
 * via LiveKit data channels.
 */
data class ChatMessage(
    val id: String = System.currentTimeMillis().toString(),
    val text: String,
    val isLocal: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
