package com.arekalov

import com.arekalov.mcp.mcpRoutes
import com.arekalov.service.ComposerService
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting(composerService: ComposerService) {
    routing {
        get("/") {
            call.respondText("MCP Composer Server is running on port 8081")
        }
        
        // MCP endpoints
        mcpRoutes(composerService)
    }
}
