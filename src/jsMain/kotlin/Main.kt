import dev.fritz2.core.render
import features.example.components.taskBoardPage
import features.example.stores.TaskBoardStore

fun main() {
    val store = TaskBoardStore()
    render("#target") {
        taskBoardPage(store)
    }
}
