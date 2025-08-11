package com.dodo.notification.repository

import com.dodo.notification.model.CreateNotificationRequest
import com.dodo.notification.model.NotificationType
import com.dodo.notification.model.Notifications
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class NotificationRepositoryTest {

    private val repository = NotificationRepository()

    @BeforeTest
    fun setup() {
        Database.connect("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1", driver = "org.h2.Driver")
        transaction {
            SchemaUtils.create(Notifications)
        }
    }

    @Test
    fun `should save notification and return it with generated id`() {
        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "Test Notification",
            description = "Test Description",
            messenger = "discord"
        )

        val result = repository.save(request)

        assertNotNull(result.id)
        assertEquals(NotificationType.Info, result.type)
        assertEquals("Test Notification", result.name)
        assertEquals("Test Description", result.description)
        assertEquals("discord", result.messenger)
        assertNotNull(result.createdAt)
    }

    @Test
    fun `should save warning notification correctly`() {
        val request = CreateNotificationRequest(
            type = NotificationType.Warning,
            name = "Warning Notification",
            description = "Warning Description",
            messenger = "teams"
        )

        val result = repository.save(request)

        assertEquals(NotificationType.Warning, result.type)
        assertEquals("Warning Notification", result.name)
        assertEquals("Warning Description", result.description)
        assertEquals("teams", result.messenger)
    }

    @Test
    fun `should find notification by id when it exists`() {
        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "Findable Notification",
            description = "Findable Description",
            messenger = "discord"
        )
        val savedNotification = repository.save(request)

        val result = repository.findById(savedNotification.id)

        assertNotNull(result)
        assertEquals(savedNotification.id, result.id)
        assertEquals(savedNotification.type, result.type)
        assertEquals(savedNotification.name, result.name)
        assertEquals(savedNotification.description, result.description)
        assertEquals(savedNotification.messenger, result.messenger)
    }

    @Test
    fun `should return null when notification id does not exist`() {
        val nonExistentId = 999

        val result = repository.findById(nonExistentId)

        assertNull(result)
    }

    @Test
    fun `should save multiple notifications with different ids`() {
        val request1 = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "First Notification",
            description = "First Description",
            messenger = "discord"
        )
        val request2 = CreateNotificationRequest(
            type = NotificationType.Warning,
            name = "Second Notification",
            description = "Second Description",
            messenger = "teams"
        )

        val result1 = repository.save(request1)
        val result2 = repository.save(request2)

        assertNotNull(result1.id)
        assertNotNull(result2.id)
        assertEquals("First Notification", result1.name)
        assertEquals("Second Notification", result2.name)

        val found1 = repository.findById(result1.id)
        val found2 = repository.findById(result2.id)
        
        assertNotNull(found1)
        assertNotNull(found2)
        assertEquals("First Notification", found1.name)
        assertEquals("Second Notification", found2.name)
    }
}