package com.dodo.notification.messaging

import com.dodo.notification.model.Notification
import io.github.oshai.kotlinlogging.KotlinLogging

private val logger = KotlinLogging.logger {}

class TeamsMessenger(
    private val teamName: String = "Development Team"
) : Messenger() {
    override fun sendMessage(notification: Notification): MessengerResult {
        logger.info { "Sending notification to Microsoft Teams ($teamName): ${notification.name}" }

        return MessengerResult(
            success = true,
            message = notification.description
        )
    }

}