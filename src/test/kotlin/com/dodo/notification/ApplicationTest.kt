package com.dodo.notification

import com.dodo.notification.model.CreateNotificationRequest
import com.dodo.notification.model.Notification
import com.dodo.notification.model.NotificationType
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApplicationTest {

    @Test
    fun `should return 200 on root endpoint`() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        client.get("/").apply {
            assertEquals(HttpStatusCode.OK, status)
        }
    }

    @Test
    fun `should create notification successfully`() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "Test Notification",
            description = "Test Description",
            messenger = "discord"
        )

        client.post("/api/notifications") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.apply {
            assertEquals(HttpStatusCode.Created, status)
            val response = body<Notification>()
            assertEquals("Test Notification", response.name)
            assertEquals("Test Description", response.description)
            assertEquals("discord", response.messenger)
            assertEquals(NotificationType.Info, response.type)
            assertTrue(response.id > 0)
        }
    }

    @Test
    fun `should create warning notification successfully`() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val request = CreateNotificationRequest(
            type = NotificationType.Warning,
            name = "Warning Notification",
            description = "Warning Description",
            messenger = "teams"
        )

        client.post("/api/notifications") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.apply {
            assertEquals(HttpStatusCode.Created, status)
            val response = body<Notification>()
            assertEquals("Warning Notification", response.name)
            assertEquals("Warning Description", response.description)
            assertEquals("teams", response.messenger)
            assertEquals(NotificationType.Warning, response.type)
        }
    }

    @Test
    fun `should retrieve notification by id successfully`() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val createRequest = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "Retrievable Notification",
            description = "Retrievable Description",
            messenger = "discord"
        )

        val createResponse = client.post("/api/notifications") {
            contentType(ContentType.Application.Json)
            setBody(createRequest)
        }
        val createdNotification = createResponse.body<Notification>()

        client.get("/api/notifications/${createdNotification.id}").apply {
            assertEquals(HttpStatusCode.OK, status)
            val response = body<Notification>()
            assertEquals(createdNotification.id, response.id)
            assertEquals("Retrievable Notification", response.name)
            assertEquals("Retrievable Description", response.description)
            assertEquals("discord", response.messenger)
        }
    }

    @Test
    fun `should return 400 when creating notification with blank name`() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "",
            description = "Test Description",
            messenger = "discord"
        )

        client.post("/api/notifications") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.apply {
            assertEquals(HttpStatusCode.BadRequest, status)
        }
    }

    @Test
    fun `should return 400 when creating notification with blank description`() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "Test Name",
            description = "",
            messenger = "discord"
        )

        client.post("/api/notifications") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.apply {
            assertEquals(HttpStatusCode.BadRequest, status)
        }
    }

    @Test
    fun `should return 400 when creating notification with unsupported messenger`() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "Test Name",
            description = "Test Description",
            messenger = "unsupported_messenger"
        )

        client.post("/api/notifications") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.apply {
            assertEquals(HttpStatusCode.BadRequest, status)
        }
    }

    @Test
    fun `should return 404 when retrieving non-existent notification`() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        client.get("/api/notifications/999").apply {
            assertEquals(HttpStatusCode.NotFound, status)
        }
    }

    @Test
    fun `should return 400 when retrieving notification with invalid id`() = testApplication {
        application {
            module()
        }

        val client = createClient {
            install(ContentNegotiation) {
                json()
            }
        }

        client.get("/api/notifications/invalid").apply {
            assertEquals(HttpStatusCode.BadRequest, status)
        }
    }
}