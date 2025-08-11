package com.dodo.notification.plugin

import com.dodo.notification.model.CreateNotificationRequest
import com.dodo.notification.service.NotificationService
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import org.koin.ktor.ext.inject

private val logger = KotlinLogging.logger {}

fun Application.configureRouting() {
    val notificationService by inject<NotificationService>()

    routing {
        get("/") {
            call.respondText("Simple Notification API", ContentType.Text.Plain)
        }

        get("/api/notifications/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: throw InvalidNotificationException("Invalid notification ID")

            val notification = notificationService.getNotificationById(id)

            logger.info { "Retrieved notification: ID=${notification.id}" }
            call.respond(notification)
        }

        post("/api/notifications") {
            val request = call.receive<CreateNotificationRequest>()

            if (request.name.isBlank() || request.description.isBlank()) {
                throw ValidationException("Name and description are required")
            }

            val notification = notificationService.addNotification(request)
            logger.info { "Notification created successfully: ID=${notification.id}, Type=${notification.type}" }
            call.respond(HttpStatusCode.Created, notification)
        }
    }
}