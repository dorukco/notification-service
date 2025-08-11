package com.dodo.notification.repository

import com.dodo.notification.model.CreateNotificationRequest
import com.dodo.notification.model.Notification
import com.dodo.notification.model.NotificationType
import com.dodo.notification.model.Notifications
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction

class NotificationRepository {
    fun save(request: CreateNotificationRequest): Notification {
        return transaction {
            val id = Notifications.insert {
                it[type] = request.type.name
                it[name] = request.name
                it[description] = request.description
                it[messenger] = request.messenger
            } get Notifications.id

            Notifications.select { Notifications.id eq id }
                .single()
                .let { row ->
                    Notification(
                        id = row[Notifications.id].value,
                        type = NotificationType.valueOf(row[Notifications.type]),
                        name = row[Notifications.name],
                        description = row[Notifications.description],
                        messenger = row[Notifications.messenger],
                        createdAt = row[Notifications.createdAt].toString()
                    )
                }
        }
    }

    fun findById(id: Int): Notification? {
        return transaction {
            Notifications.select { Notifications.id eq id }
                .singleOrNull()
                ?.let { row ->
                    Notification(
                        id = row[Notifications.id].value,
                        type = NotificationType.valueOf(row[Notifications.type]),
                        name = row[Notifications.name],
                        description = row[Notifications.description],
                        messenger = row[Notifications.messenger],
                        createdAt = row[Notifications.createdAt].toString()
                    )
                }
        }
    }
}