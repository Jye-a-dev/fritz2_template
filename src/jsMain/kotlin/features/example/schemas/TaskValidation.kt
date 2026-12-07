package features.example.schemas

import dev.fritz2.validation.Validation
import dev.fritz2.validation.validation
import features.example.types.FieldValidationMessage
import features.example.types.TaskDraft
import features.example.types.TaskDraftLenses
import features.example.types.ValidationSeverity

object TaskValidation {
    private val emailRegex = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")

    val rules: Validation<TaskDraft, Unit, FieldValidationMessage> =
        validation { inspector ->
            val title = inspector.map(TaskDraftLenses.title)
            val trimmedTitle = title.data.trim()
            if (trimmedTitle.isEmpty()) {
                add(
                    FieldValidationMessage(
                        path = title.path,
                        text = "Task title is required.",
                        severity = ValidationSeverity.ERROR,
                    ),
                )
            } else if (trimmedTitle.length < 3) {
                add(
                    FieldValidationMessage(
                        path = title.path,
                        text = "Task title must be at least 3 characters.",
                        severity = ValidationSeverity.ERROR,
                    ),
                )
            }

            val email = inspector.map(TaskDraftLenses.assigneeEmail)
            val trimmedEmail = email.data.trim()
            if (trimmedEmail.isNotEmpty() && !emailRegex.matches(trimmedEmail)) {
                add(
                    FieldValidationMessage(
                        path = email.path,
                        text = "Enter a valid assignee email address.",
                        severity = ValidationSeverity.ERROR,
                    ),
                )
            }

            val hours = inspector.map(TaskDraftLenses.estimateHours)
            val parsedHours = hours.data.trim().toIntOrNull()
            if (parsedHours == null || parsedHours !in 1..40) {
                add(
                    FieldValidationMessage(
                        path = hours.path,
                        text = "Estimate must be a whole number between 1 and 40 hours.",
                        severity = ValidationSeverity.ERROR,
                    ),
                )
            }
        }
}
