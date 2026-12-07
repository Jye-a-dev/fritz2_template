package features.example.types

import dev.fritz2.core.Lens
import dev.fritz2.core.lensOf
import kotlinx.serialization.Serializable

@Serializable
enum class TaskPriority(
    val label: String,
) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
}

enum class TaskFilter(
    val label: String,
) {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed"),
}

@Serializable
data class TaskItem(
    val id: String,
    val title: String,
    val assigneeEmail: String,
    val priority: TaskPriority,
    val estimateHours: Int,
    val completed: Boolean = false,
)

@Serializable
data class TaskDraft(
    val title: String = "",
    val assigneeEmail: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val estimateHours: String = "4",
)

object TaskDraftLenses {
    val title: Lens<TaskDraft, String> =
        lensOf("title", TaskDraft::title) { parent, value -> parent.copy(title = value) }

    val assigneeEmail: Lens<TaskDraft, String> =
        lensOf("assigneeEmail", TaskDraft::assigneeEmail) { parent, value ->
            parent.copy(assigneeEmail = value)
        }

    val priority: Lens<TaskDraft, TaskPriority> =
        lensOf("priority", TaskDraft::priority) { parent, value -> parent.copy(priority = value) }

    val estimateHours: Lens<TaskDraft, String> =
        lensOf("estimateHours", TaskDraft::estimateHours) { parent, value ->
            parent.copy(estimateHours = value)
        }
}

enum class ValidationSeverity {
    INFO,
    WARNING,
    ERROR,
}

data class FieldValidationMessage(
    override val path: String,
    val text: String,
    val severity: ValidationSeverity = ValidationSeverity.ERROR,
) : dev.fritz2.validation.ValidationMessage {
    override val isError: Boolean
        get() = severity == ValidationSeverity.ERROR
}

@Serializable
data class TaskBoardState(
    val items: List<TaskItem> = emptyList(),
    val filter: TaskFilter = TaskFilter.ALL,
    val exportedJson: String = "",
    val syncStatus: String = "Local reactive store",
)
