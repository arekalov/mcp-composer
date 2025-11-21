package com.arekalov

import com.arekalov.clients.JobApiMcpClient
import com.arekalov.clients.TodoistMcpClient
import com.arekalov.service.ComposerService
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation as ClientContentNegotiation
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation as ServerContentNegotiation
import kotlinx.serialization.json.Json

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    // Настройка Content Negotiation для JSON
    install(ServerContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
            prettyPrint = true
            isLenient = true
        })
    }
    
    // Создание HTTP клиента для вызовов к другим MCP серверам
    val httpClient = HttpClient(CIO) {
        install(ClientContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }
    
    // Создание клиентов для других MCP серверов
    val jobApiMcpClient = JobApiMcpClient(httpClient)
    val todoistMcpClient = TodoistMcpClient(httpClient)
    
    // Создание сервиса-композитора
    val composerService = ComposerService(jobApiMcpClient, todoistMcpClient)
    
    // Настройка роутинга
    configureRouting(composerService)
}
