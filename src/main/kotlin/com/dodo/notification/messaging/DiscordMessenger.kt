package com.dodo.notification.messaging

import com.dodo.notification.model.Notification
import io.github.oshai.kotlinlogging.KotlinLogging

private val logger = KotlinLogging.logger {}

class DiscordMessenger(
    private val channelName: String = "notifications"
) : Messenger() {
    override fun sendMessage(notification: Notification): MessengerResult {
        logger.info { "Sending notification to Discord channel #$channelName: ${notification.name}" }

        //TODO messenger logic

        return MessengerResult(
            success = true,
            message = notification.description
        )
    }
}