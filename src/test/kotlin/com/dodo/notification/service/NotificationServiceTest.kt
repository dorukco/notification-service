package com.dodo.notification.service

import com.dodo.notification.messaging.Messenger
import com.dodo.notification.messaging.MessengerResult
import com.dodo.notification.model.CreateNotificationRequest
import com.dodo.notification.model.Notification
import com.dodo.notification.model.NotificationType
import com.dodo.notification.plugin.NotificationNotFoundException
import com.dodo.notification.plugin.UnsupportedMessengerException
import com.dodo.notification.plugin.ValidationException
import com.dodo.notification.repository.NotificationRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class NotificationServiceTest {

    private val notificationRepository = mockk<NotificationRepository>()
    private val notificationService = NotificationService(notificationRepository)

    @Test
    fun `should save and return notification successfully`() {
        val mockMessenger = mockk<Messenger>()
        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "Test Notification",
            description = "Test Description",
            messenger = "discord"
        )
        val expectedNotification = Notification(
            id = 1,
            type = NotificationType.Info,
            name = "Test Notification",
            description = "Test Description",
            messenger = "discord",
            createdAt = "2025-01-01T00:00:00Z"
        )

        mockkObject(Messenger)
        every { Messenger.fromString("discord") } returns mockMessenger
        every { notificationRepository.save(request) } returns expectedNotification

        val result = notificationService.addNotification(request)

        assertEquals(expectedNotification, result)
        verify { notificationRepository.save(request) }
        verify(exactly = 0) { mockMessenger.sendMessage(any()) }
    }

    @Test
    fun `should throw ValidationException when name exceeds 255 characters`() {
        val longName = "a".repeat(256)
        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = longName,
            description = "Test Description",
            messenger = "discord"
        )

        assertFailsWith<ValidationException> {
            notificationService.addNotification(request)
        }
    }


    @Test
    fun `should throw UnsupportedMessengerException when messenger is invalid`() {
        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "Test Notification",
            description = "Test Description",
            messenger = "invalid_messenger"
        )

        assertFailsWith<UnsupportedMessengerException> {
            notificationService.addNotification(request)
        }
    }

    @Test
    fun `should send warning notification via messenger`() {
        val mockMessenger = mockk<Messenger>()
        val request = CreateNotificationRequest(
            type = NotificationType.Warning,
            name = "Warning Notification",
            description = "Warning Description",
            messenger = "teams"
        )
        val expectedNotification = Notification(
            id = 1,
            type = NotificationType.Warning,
            name = "Warning Notification",
            description = "Warning Description",
            messenger = "teams",
            createdAt = "2025-01-01T00:00:00Z"
        )

        mockkObject(Messenger)
        every { Messenger.fromString("teams") } returns mockMessenger
        every { mockMessenger.sendMessage(expectedNotification) } returns MessengerResult(true, "Message sent")
        every { notificationRepository.save(request) } returns expectedNotification

        val result = notificationService.addNotification(request)

        assertEquals(expectedNotification, result)
        verify { notificationRepository.save(request) }
        verify { mockMessenger.sendMessage(expectedNotification) }
    }

    @Test
    fun `should handle successful message sending for warning notification`() {
        val mockMessenger = mockk<Messenger>()
        val request = CreateNotificationRequest(
            type = NotificationType.Warning,
            name = "Warning Notification",
            description = "Warning Description",
            messenger = "discord"
        )
        val expectedNotification = Notification(
            id = 1,
            type = NotificationType.Warning,
            name = "Warning Notification",
            description = "Warning Description",
            messenger = "discord",
            createdAt = "2025-01-01T00:00:00Z"
        )

        mockkObject(Messenger)
        every { Messenger.fromString("discord") } returns mockMessenger
        every { mockMessenger.sendMessage(expectedNotification) } returns MessengerResult(
            true,
            "Message sent successfully"
        )
        every { notificationRepository.save(request) } returns expectedNotification

        val result = notificationService.addNotification(request)

        assertEquals(expectedNotification, result)
        verify { notificationRepository.save(request) }
        verify { mockMessenger.sendMessage(expectedNotification) }
    }

    @Test
    fun `should handle failed message sending for warning notification`() {
        val mockMessenger = mockk<Messenger>()
        val request = CreateNotificationRequest(
            type = NotificationType.Warning,
            name = "Warning Notification",
            description = "Warning Description",
            messenger = "teams"
        )
        val expectedNotification = Notification(
            id = 1,
            type = NotificationType.Warning,
            name = "Warning Notification",
            description = "Warning Description",
            messenger = "teams",
            createdAt = "2025-01-01T00:00:00Z"
        )

        mockkObject(Messenger)
        every { Messenger.fromString("teams") } returns mockMessenger
        every { mockMessenger.sendMessage(expectedNotification) } returns MessengerResult(
            false,
            "Failed to send message"
        )
        every { notificationRepository.save(request) } returns expectedNotification

        val result = notificationService.addNotification(request)

        assertEquals(expectedNotification, result)
        verify { notificationRepository.save(request) }
        verify { mockMessenger.sendMessage(expectedNotification) }
    }

    @Test
    fun `should return notification by id successfully`() {
        val id = 1
        val expectedNotification = Notification(
            id = id,
            type = NotificationType.Info,
            name = "Test Notification",
            description = "Test Description",
            messenger = "discord",
            createdAt = "2025-01-01T00:00:00Z"
        )

        every { notificationRepository.findById(id) } returns expectedNotification

        val result = notificationService.getNotificationById(id)

        assertEquals(expectedNotification, result)
        verify { notificationRepository.findById(id) }
    }

    @Test
    fun `should throw NotificationNotFoundException when notification not found`() {
        val id = 999
        every { notificationRepository.findById(id) } returns null

        assertFailsWith<NotificationNotFoundException> {
            notificationService.getNotificationById(id)
        }
        verify { notificationRepository.findById(id) }
    }

    @Test
    fun `should handle valid notification request with minimum length inputs`() {
        val request = CreateNotificationRequest(
            type = NotificationType.Info,
            name = "A",
            description = "B",
            messenger = "discord"
        )
        val expectedNotification = Notification(
            id = 1,
            type = NotificationType.Info,
            name = "A",
            description = "B",
            messenger = "discord",
            createdAt = "2025-01-01T00:00:00Z"
        )

        every { notificationRepository.save(request) } returns expectedNotification

        val result = notificationService.addNotification(request)

        assertEquals(expectedNotification, result)
        verify { notificationRepository.save(request) }
    }
}