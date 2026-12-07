package features.example.api

import config.Env
import features.example.types.TaskItem
import features.example.types.TaskPriority
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object TaskApiClient {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    val endpoint: String
        get() = "${Env.apiBaseUrl}/tasks"

    fun seedTasks(): List<TaskItem> =
        listOf(
            TaskItem(
                id = "task-1",
                title = "Configure Kotlin/JS IR + Fritz2 reactive stores",
                assigneeEmail = "core@fritz2.dev",
                priority = TaskPriority.HIGH,
                estimateHours = 3,
                completed = true,
            ),
            TaskItem(
                id = "task-2",
                title = "Verify Tailwind CSS v4 utility compilation",
                assigneeEmail = "ui@fritz2.dev",
                priority = TaskPriority.MEDIUM,
                estimateHours = 2,
                completed = false,
            ),
            TaskItem(
                id = "task-3",
                title = "Wire kotlinx.serialization schema payload",
                assigneeEmail = "api@fritz2.dev",
                priority = TaskPriority.LOW,
                estimateHours = 4,
                completed = false,
            ),
        )

    fun serializeTasks(items: List<TaskItem>): String = json.encodeToString(items)

    fun deserializeTasks(payload: String): List<TaskItem> = json.decodeFromString(payload)
}
