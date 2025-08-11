package com.dodo.notification.model

import kotlinx.serialization.Serializable
import java.time.Instant
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.timestamp

object Notifications : IntIdTable() {
    val type = varchar("type", 50)
    val name = varchar("name", 255)
    val description = text("description")
    val messenger = varchar("messenger", 50)
    val createdAt = timestamp("created_at").default(Instant.now())
}

@Serializable
enum class NotificationType {
    Info, Warning
}

@Serializable
data class Notification(
    val id: Int,
    val type: NotificationType,
    val name: String,
    val description: String,
    val messenger: String,
    val createdAt: String
)

@Serializable
data class CreateNotificationRequest(
    val type: NotificationType,
    val name: String,
    val description: String,
    val messenger: String
)