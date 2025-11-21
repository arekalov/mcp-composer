package com.arekalov.clients

import com.arekalov.models.TodoistMCPRequest
import com.arekalov.models.TodoistMCPResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import org.slf4j.LoggerFactory

class TodoistMcpClient(
    private val httpClient: HttpClient,
    private val baseUrl: String = "http://localhost:1234"
) {
    private val logger = LoggerFactory.getLogger(TodoistMcpClient::class.java)
    
    suspend fun getActiveTasks(): Result<String> = runCatching {
        logger.info("📋 Calling Todoist MCP for active tasks...")
        val startTime = System.currentTimeMillis()
        
        val request = TodoistMCPRequest(
            name = "get_active_tasks",
            arguments = emptyMap()
        )
        
        val response: TodoistMCPResponse = httpClient.post("$baseUrl/tools/call") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
        
        val duration = System.currentTimeMillis() - startTime
        
        if (response.isError) {
            logger.error("❌ Todoist MCP returned error: ${response.content.firstOrNull()?.text}")
            throw Exception("Error from Todoist MCP: ${response.content.firstOrNull()?.text ?: "Unknown error"}")
        }
        
        val result = response.content.firstOrNull()?.text ?: ""
        logger.info("✅ Got tasks from Todoist MCP in ${duration}ms, length: ${result.length}")
        result
    }.onFailure { error ->
        logger.error("❌ Failed to call Todoist MCP: ${error.message}", error)
    }
}

