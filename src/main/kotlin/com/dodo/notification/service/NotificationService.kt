package com.dodo.notification.service

import com.dodo.notification.messaging.Messenger
import com.dodo.notification.model.CreateNotificationRequest
import com.dodo.notification.model.Notification
import com.dodo.notification.model.NotificationType
import com.dodo.notification.plugin.NotificationNotFoundException
import com.dodo.notification.plugin.UnsupportedMessengerException
import com.dodo.notification.plugin.ValidationException
import com.dodo.notification.repository.NotificationRepository
import io.github.oshai.kotlinlogging.KotlinLogging

private val logger = KotlinLogging.logger {}

class NotificationService(
    private val notificationRepository: NotificationRepository
) {

    fun addNotification(request: CreateNotificationRequest): Notification {
        return runCatching {
            logger.debug { "Processing notification request: ${request.name}" }

            validateNotificationRequest(request)
            val messenger = Messenger.fromString(request.messenger)
                ?: throw UnsupportedMessengerException(request.messenger)

            val notification = notificationRepository.save(request)
            logger.info { "Notification saved with ID: ${notification.id}" }

            if (notification.type == NotificationType.Warning) {
                val result = messenger.sendMessage(notification)

                if (result.success) {
                    logger.info { "Warning notification sent via ${request.messenger} with ID: ${notification.id}" }
                } else {
                    logger.warn { "Failed to send warning notification via ${request.messenger} with ID: ${notification.id}" }
                }
            } else {
                logger.debug { "Skipping messenger send for non-warning notification type: ${notification.type}" }
            }

            notification
        }.onFailure { exception ->
            logger.error(exception) { "Error processing notification request: ${request.name}" }
        }.getOrThrow()
    }

    fun getNotificationById(id: Int): Notification {
        logger.debug { "Fetching notification with ID: $id" }

        return notificationRepository.findById(id)
            ?: throw NotificationNotFoundException(id)
    }

    private fun validateNotificationRequest(request: CreateNotificationRequest) {
        if (request.name.length > 255) {
            throw ValidationException("Notification name cannot exceed 255 characters")
        }

        if (request.description.length > 1000) {
            throw ValidationException("Notification description cannot exceed 1000 characters")
        }
    }
}