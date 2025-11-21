package com.arekalov.service

import com.arekalov.clients.JobApiMcpClient
import com.arekalov.clients.TodoistMcpClient
import com.arekalov.models.DailySummaryData
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.slf4j.LoggerFactory

class ComposerService(
    private val jobApiMcpClient: JobApiMcpClient,
    private val todoistMcpClient: TodoistMcpClient
) {
    private val logger = LoggerFactory.getLogger(ComposerService::class.java)
    
    /**
     * Получает дневную сводку: задачи на сегодня + анекдот
     * Выполняет оба запроса параллельно для оптимизации
     */
    suspend fun getDailySummary(): Result<DailySummaryData> = runCatching {
        logger.info("🚀 Starting parallel requests to JobAPI and Todoist MCPs")
        val overallStartTime = System.currentTimeMillis()
        
        coroutineScope {
            // Выполняем оба запроса параллельно
            val tasksDeferred = async { 
                logger.debug("⏳ Starting tasks request...")
                todoistMcpClient.getActiveTasks() 
            }
            val jokeDeferred = async { 
                logger.debug("⏳ Starting joke request...")
                jobApiMcpClient.getRandomJoke() 
            }
            
            // Ждем результаты
            val tasksResult = tasksDeferred.await()
            val jokeResult = jokeDeferred.await()
            
            val overallDuration = System.currentTimeMillis() - overallStartTime
            logger.info("⏱️ Both requests completed in ${overallDuration}ms")
            
            // Проверяем результаты
            if (tasksResult.isFailure) {
                val error = "Failed to get tasks: ${tasksResult.exceptionOrNull()?.message}"
                logger.error("❌ $error")
                throw Exception(error)
            }
            
            if (jokeResult.isFailure) {
                val error = "Failed to get joke: ${jokeResult.exceptionOrNull()?.message}"
                logger.error("❌ $error")
                throw Exception(error)
            }
            
            // Создаем объединенный ответ
            val summary = DailySummaryData(
                tasks = tasksResult.getOrNull() ?: "",
                joke = jokeResult.getOrNull() ?: ""
            )
            
            logger.info("✅ Successfully composed daily summary: tasks(${summary.tasks.length} chars), joke(${summary.joke.length} chars)")
            summary
        }
    }
    
    /**
     * Форматирует дневную сводку в текстовый формат
     */
    fun formatDailySummary(summary: DailySummaryData): String {
        logger.debug("📝 Formatting daily summary")
        return buildString {
            appendLine("🎯 ДНЕВНАЯ СВОДКА")
            appendLine()
            appendLine("😄 АНЕКДОТ ДНЯ:")
            appendLine(summary.joke)
            appendLine()
            appendLine("📋 ЗАДАЧИ НА СЕГОДНЯ:")
            appendLine(summary.tasks)
        }
    }
}

