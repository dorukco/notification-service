package com.dodo.notification.plugin

import com.dodo.notification.repository.NotificationRepository
import com.dodo.notification.service.NotificationService
import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureDependencyInjection() {
    install(Koin) {
        slf4jLogger()
        modules(notificationModule)
    }
}

val notificationModule = module {
    single { NotificationRepository() }
    single { NotificationService(get()) }
}