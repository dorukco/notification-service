package com.dodo.notification.plugin

import com.dodo.notification.messaging.Messenger
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

class NotificationNotFoundException(id: Int) : Exception("Notification with ID $id not found")
class InvalidNotificationException(message: String) : Exception(message)
class ValidationException(message: String) : Exception(message)
class UnsupportedMessengerException(messengerType: String) :
    Exception(
        "Messenger type '$messengerType' is not supported. Supported types: ${
            Messenger.getSupportedTypes().joinToString(", ")
        }"
    )

private val logger = KotlinLogging.logger {}

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<NotificationNotFoundException> { call, cause ->
            logger.warn { "Notification not found: ${cause.message}" }
            call.respond(io.ktor.http.HttpStatusCode.NotFound, cause.message ?: "Notification not found")
        }

        exception<InvalidNotificationException> { call, cause ->
            logger.warn { "Invalid notification: ${cause.message}" }
            call.respond(io.ktor.http.HttpStatusCode.BadRequest, cause.message ?: "Invalid notification")
        }

        exception<ValidationException> { call, cause ->
            logger.warn { "Validation error: ${cause.message}" }
            call.respond(io.ktor.http.HttpStatusCode.BadRequest, cause.message ?: "Validation failed")
        }

        exception<UnsupportedMessengerException> { call, cause ->
            logger.warn { "Unsupported messenger: ${cause.message}" }
            call.respond(io.ktor.http.HttpStatusCode.BadRequest, cause.message ?: "Unsupported messenger")
        }

        exception<BadRequestException> { call, cause ->
            logger.warn { "Illegal argument: ${cause.message}" }
            call.respond(io.ktor.http.HttpStatusCode.BadRequest, "Invalid request")
        }

        exception<Throwable> { call, cause ->
            logger.error(cause) { "Unhandled exception: ${cause.message}" }
            call.respond(io.ktor.http.HttpStatusCode.InternalServerError, "Internal server error")
        }
    }
}