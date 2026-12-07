package components.ui

import dev.fritz2.core.RenderContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun RenderContext.fieldErrors(messages: Flow<List<String>>) {
    messages.map { it.firstOrNull() }.render { errorText ->
        if (errorText != null) {
            p("mt-1.5 text-xs font-medium text-rose-400") {
                +errorText
            }
        }
    }
}
