package com.arekalov.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

// Модели для MCP протокола

@Serializable
data class MCPToolDefinition(
    val name: String,
    val description: String,
    val inputSchema: JsonObject
)

@Serializable
data class MCPToolsListResponse(
    val tools: List<MCPToolDefinition>
)

@Serializable
data class MCPToolCallRequest(
    val name: String,
    val arguments: JsonObject? = null
)

@Serializable
data class MCPToolCallResponse(
    val result: String,
    val error: String? = null
)

// Модели для ответов от других MCP серверов

// Ответ от jobapimcp
@Serializable
data class JokeApiMCPResponse(
    val result: String,
    val error: String? = null
)

// Модель запроса для simpletodoistmcp (другой формат)
@Serializable
data class TodoistMCPRequest(
    val name: String,
    val arguments: Map<String, String> = emptyMap()
)

// Ответ от simpletodoistmcp
@Serializable
data class TodoistMCPResponse(
    val content: List<TodoistMCPContent>,
    val isError: Boolean = false
)

@Serializable
data class TodoistMCPContent(
    val type: String = "text",
    val text: String
)

// Модель для комбинированного ответа
@Serializable
data class DailySummaryData(
    val tasks: String,
    val joke: String
)

