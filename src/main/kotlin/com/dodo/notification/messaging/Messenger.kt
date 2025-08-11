package com.dodo.notification.messaging

import com.dodo.notification.model.Notification

sealed class Messenger {
    abstract fun sendMessage(notification: Notification): MessengerResult

    companion object {
        fun fromString(type: String): Messenger? = when (type.lowercase()) {
            "discord" -> DiscordMessenger()
            "teams" -> TeamsMessenger()
            else -> null
        }

        fun getSupportedTypes(): List<String> = listOf("discord", "teams")
    }
}

data class MessengerResult(
    val success: Boolean,
    val message: String? = null
)