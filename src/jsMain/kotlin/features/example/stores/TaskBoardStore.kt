package features.example.stores

import dev.fritz2.core.RootStore
import dev.fritz2.validation.ValidatingStore
import dev.fritz2.validation.storeOf
import features.example.api.TaskApiClient
import features.example.schemas.TaskValidation
import features.example.types.FieldValidationMessage
import features.example.types.TaskBoardState
import features.example.types.TaskDraft
import features.example.types.TaskFilter
import features.example.types.TaskItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.js.Date

class TaskBoardStore :
    RootStore<TaskBoardState>(
        initialData =
            TaskApiClient.seedTasks().let { initial ->
                TaskBoardState(
                    items = initial,
                    exportedJson = TaskApiClient.serializeTasks(initial),
                    syncStatus = "Ready (${TaskApiClient.endpoint})",
                )
            },
        job = Job(),
    ) {
    val draftStore: ValidatingStore<TaskDraft, Unit, FieldValidationMessage> =
        storeOf(TaskDraft(), TaskValidation.rules, job = Job())

    val filteredItems: Flow<List<TaskItem>> =
        data.map { state ->
            when (state.filter) {
                TaskFilter.ALL -> state.items
                TaskFilter.ACTIVE -> state.items.filterNot { it.completed }
                TaskFilter.COMPLETED -> state.items.filter { it.completed }
            }
        }

    val addTask =
        handle<TaskDraft> { state, draft ->
            val hours = draft.estimateHours.trim().toIntOrNull() ?: 1
            val created =
                TaskItem(
                    id = "task-${Date.now().toLong()}",
                    title = draft.title.trim(),
                    assigneeEmail = draft.assigneeEmail.trim().ifEmpty { "unassigned@fritz2.dev" },
                    priority = draft.priority,
                    estimateHours = hours,
                    completed = false,
                )
            val updatedItems = listOf(created) + state.items
            state.copy(
                items = updatedItems,
                exportedJson = TaskApiClient.serializeTasks(updatedItems),
                syncStatus = "Added \"${created.title}\"",
            )
        }

    val toggleTask =
        handle<String> { state, taskId ->
            val updatedItems =
                state.items.map { item ->
                    if (item.id == taskId) item.copy(completed = !item.completed) else item
                }
            state.copy(
                items = updatedItems,
                exportedJson = TaskApiClient.serializeTasks(updatedItems),
                syncStatus = "Updated task status",
            )
        }

    val removeTask =
        handle<String> { state, taskId ->
            val updatedItems = state.items.filterNot { it.id == taskId }
            state.copy(
                items = updatedItems,
                exportedJson = TaskApiClient.serializeTasks(updatedItems),
                syncStatus = "Removed task",
            )
        }

    val setFilter =
        handle<TaskFilter> { state, nextFilter ->
            state.copy(filter = nextFilter)
        }

    val clearCompleted =
        handle { state ->
            val updatedItems = state.items.filterNot { it.completed }
            state.copy(
                items = updatedItems,
                exportedJson = TaskApiClient.serializeTasks(updatedItems),
                syncStatus = "Cleared completed tasks",
            )
        }

    fun submitDraft() {
        val current = draftStore.current
        val errors = TaskValidation.rules(current, Unit).filter { it.isError }
        if (errors.isEmpty()) {
            addTask(current)
            draftStore.update(TaskDraft())
        } else {
            update(
                this.current.copy(
                    syncStatus = errors.first().text,
                ),
            )
        }
    }

    val resetDraft =
        draftStore.handle {
            TaskDraft()
        }
}
