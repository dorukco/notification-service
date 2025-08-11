package com.dodo.notification

import com.dodo.notification.plugin.configureDatabase
import com.dodo.notification.plugin.configureDependencyInjection
import com.dodo.notification.plugin.configureRouting
import com.dodo.notification.plugin.configureStatusPages
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.netty.EngineMain
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import kotlinx.serialization.json.Json


fun main(args: Array<String>): Unit = EngineMain.main(args)

fun Application.module() {
    configureRouting()
    configureSerialization()
    configureDependencyInjection()
    configureDatabase()
    configureStatusPages()
}

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
            isLenient = true
        })
    }
}