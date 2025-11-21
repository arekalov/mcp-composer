package com.arekalov.mcp

import com.arekalov.models.MCPToolCallRequest
import com.arekalov.models.MCPToolCallResponse
import com.arekalov.models.MCPToolDefinition
import com.arekalov.models.MCPToolsListResponse
import com.arekalov.service.ComposerService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

fun Route.mcpRoutes(composerService: ComposerService) {
    route("/mcp") {
        
        // GET /mcp/tools/list - список доступных инструментов
        get("/tools/list") {
            application.environment.log.info("📋 Received request for tools list")
            
            val tools = listOf(
                MCPToolDefinition(
                    name = "get_daily_summary",
                    description = "Получить дневную сводку: задачи на сегодня из Todoist + случайный анекдот из JokeAPI. Возвращает комбинированный результат.",
                    inputSchema = buildJsonObject {
                        put("type", "object")
                        put("properties", buildJsonObject { })
                        put("required", buildJsonObject { })
                    }
                )
            )
            
            application.environment.log.info("✅ Returning ${tools.size} available tools")
            call.respond(MCPToolsListResponse(tools = tools))
        }
        
        // POST /mcp/tools/call - вызов инструмента
        post("/tools/call") {
            application.environment.log.info("═══════════════════════════════════════")
            application.environment.log.info("🔧 Received tool call request")
            
            val request = try {
                call.receive<MCPToolCallRequest>()
            } catch (e: Exception) {
                application.environment.log.error("❌ Failed to parse request: ${e.message}", e)
                call.respond(
                    HttpStatusCode.BadRequest,
                    MCPToolCallResponse(
                        result = "",
                        error = "Invalid request format: ${e.message}"
                    )
                )
                return@post
            }
            
            application.environment.log.info("Tool name: ${request.name}")
            application.environment.log.info("Arguments: ${request.arguments}")
            
            if (request.name != "get_daily_summary") {
                application.environment.log.error("❌ Unknown tool: ${request.name}")
                call.respond(
                    HttpStatusCode.BadRequest,
                    MCPToolCallResponse(
                        result = "",
                        error = "Unknown tool: ${request.name}"
                    )
                )
                return@post
            }
            
            val startTime = System.currentTimeMillis()
            
            // Вызываем композитор
            val summaryResult = composerService.getDailySummary()
            
            val response = if (summaryResult.isSuccess) {
                val summary = summaryResult.getOrNull()!!
                val formattedText = composerService.formatDailySummary(summary)
                
                application.environment.log.info("✅ Tool executed successfully in ${System.currentTimeMillis() - startTime}ms")
                application.environment.log.info("Result length: ${formattedText.length} characters")
                
                MCPToolCallResponse(
                    result = formattedText,
                    error = null
                )
            } else {
                val error = summaryResult.exceptionOrNull()?.message ?: "Unknown error"
                application.environment.log.error("❌ Tool execution failed: $error")
                
                MCPToolCallResponse(
                    result = "",
                    error = error
                )
            }
            
            application.environment.log.info("═══════════════════════════════════════")
            call.respond(response)
        }
    }
}

