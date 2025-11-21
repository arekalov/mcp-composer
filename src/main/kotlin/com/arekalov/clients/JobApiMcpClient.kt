package com.arekalov.clients

import com.arekalov.models.JokeApiMCPResponse
import com.arekalov.models.MCPToolCallRequest
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.serialization.json.buildJsonObject
import org.slf4j.LoggerFactory

class JobApiMcpClient(
    private val httpClient: HttpClient,
    private val baseUrl: String = "http://localhost:8080"
) {
    private val logger = LoggerFactory.getLogger(JobApiMcpClient::class.java)
    
    suspend fun getRandomJoke(): Result<String> = runCatching {
        logger.info("🎭 Calling JobAPI MCP for random joke...")
        val startTime = System.currentTimeMillis()
        
        val request = MCPToolCallRequest(
            name = "random_joke",
            arguments = buildJsonObject { }
        )
        
        val response: JokeApiMCPResponse = httpClient.post("$baseUrl/mcp/tools/call") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
        
        val duration = System.currentTimeMillis() - startTime
        
        if (response.error != null) {
            logger.error("❌ JobAPI MCP returned error: ${response.error}")
            throw Exception("Error from JobAPI MCP: ${response.error}")
        }
        
        logger.info("✅ Got joke from JobAPI MCP in ${duration}ms, length: ${response.result.length}")
        response.result
    }.onFailure { error ->
        logger.error("❌ Failed to call JobAPI MCP: ${error.message}", error)
    }
}

