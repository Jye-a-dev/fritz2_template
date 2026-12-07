package features.example.components

import components.ui.BadgeTone
import components.ui.ButtonVariant
import components.ui.fieldErrors
import components.ui.uiBadge
import components.ui.uiButton
import components.ui.uiCard
import config.Env
import dev.fritz2.core.RenderContext
import dev.fritz2.core.placeholder
import dev.fritz2.core.selected
import dev.fritz2.core.type
import dev.fritz2.core.value
import dev.fritz2.core.values
import features.example.stores.TaskBoardStore
import features.example.types.TaskDraftLenses
import features.example.types.TaskFilter
import features.example.types.TaskItem
import features.example.types.TaskPriority
import kotlinx.coroutines.flow.map
import utils.cn

fun RenderContext.taskBoardPage(store: TaskBoardStore) {
    val draft = store.draftStore
    val titleStore = draft.map(TaskDraftLenses.title)
    val emailStore = draft.map(TaskDraftLenses.assigneeEmail)
    val priorityStore = draft.map(TaskDraftLenses.priority)
    val hoursStore = draft.map(TaskDraftLenses.estimateHours)

    div("min-h-screen bg-slate-950 px-4 py-10 text-slate-100 sm:px-6 lg:px-8") {
        div("mx-auto max-w-5xl space-y-8") {
            headerSection(store)

            div("grid gap-6 lg:grid-cols-12") {
                div("lg:col-span-5") {
                    taskFormCard(
                        store = store,
                        titleStore = titleStore,
                        emailStore = emailStore,
                        priorityStore = priorityStore,
                        hoursStore = hoursStore,
                    )
                }

                div("space-y-6 lg:col-span-7") {
                    taskListCard(store)
                    jsonPreviewCard(store)
                }
            }
        }
    }
}

private fun RenderContext.headerSection(store: TaskBoardStore) {
    div("flex flex-col gap-4 border-b border-slate-800 pb-6 sm:flex-row sm:items-end sm:justify-between") {
        div("space-y-2") {
            div("flex flex-wrap items-center gap-2") {
                uiBadge("Fritz2 1.0-RC21", BadgeTone.Brand)
                uiBadge("Kotlin/JS IR", BadgeTone.Neutral)
                uiBadge("Tailwind CSS v4", BadgeTone.Success)
            }
            h1("text-3xl font-bold tracking-tight text-white") {
                +"Fritz2 Reactive Workspace"
            }
            p("text-sm text-slate-400") {
                +"Flow-driven stores, Validation DSL, kotlinx.serialization, and Tailwind CSS v4."
            }
        }

        div("flex flex-col items-start gap-1 text-xs text-slate-400 sm:items-end") {
            span { +"App: ${Env.appUrl}" }
            span { +"API: ${Env.apiBaseUrl}" }
            span("text-indigo-300") {
                store.data.map { it.syncStatus }.renderText()
            }
        }
    }
}

private fun RenderContext.taskFormCard(
    store: TaskBoardStore,
    titleStore: dev.fritz2.core.Store<String>,
    emailStore: dev.fritz2.core.Store<String>,
    priorityStore: dev.fritz2.core.Store<TaskPriority>,
    hoursStore: dev.fritz2.core.Store<String>,
) {
    val draft = store.draftStore

    uiCard {
        h2("text-lg font-semibold text-white") { +"Create Task" }
        p("mt-1 text-xs text-slate-400") {
            +"Validated automatically via Fritz2 ValidatingStore."
        }

        form("mt-5 space-y-4") {
            div {
                label("mb-1.5 block text-xs font-medium text-slate-300") {
                    +"Task Title *"
                }
                input(
                    "w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white " +
                        "placeholder:text-slate-500 focus:border-indigo-500 focus:outline-none",
                ) {
                    type("text")
                    placeholder("e.g., Ship production bundle")
                    value(titleStore.data)
                    changes.values() handledBy titleStore.update
                }
                fieldErrors(
                    draft.messages.map { msgs ->
                        msgs.filter { it.path == TaskDraftLenses.title.id }.map { it.text }
                    },
                )
            }

            div {
                label("mb-1.5 block text-xs font-medium text-slate-300") {
                    +"Assignee Email"
                }
                input(
                    "w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white " +
                        "placeholder:text-slate-500 focus:border-indigo-500 focus:outline-none",
                ) {
                    type("email")
                    placeholder("dev@fritz2.dev")
                    value(emailStore.data)
                    changes.values() handledBy emailStore.update
                }
                fieldErrors(
                    draft.messages.map { msgs ->
                        msgs.filter { it.path == TaskDraftLenses.assigneeEmail.id }.map { it.text }
                    },
                )
            }

            div("grid grid-cols-2 gap-3") {
                div {
                    label("mb-1.5 block text-xs font-medium text-slate-300") {
                        +"Priority"
                    }
                    select(
                        "w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white " +
                            "focus:border-indigo-500 focus:outline-none",
                    ) {
                        TaskPriority.entries.forEach { priority ->
                            option {
                                value(priority.name)
                                selected(priorityStore.data.map { it == priority })
                                +priority.label
                            }
                        }
                        changes.values().map { TaskPriority.valueOf(it) } handledBy priorityStore.update
                    }
                }

                div {
                    label("mb-1.5 block text-xs font-medium text-slate-300") {
                        +"Estimate (hrs)"
                    }
                    input(
                        "w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white " +
                            "focus:border-indigo-500 focus:outline-none",
                    ) {
                        type("number")
                        value(hoursStore.data)
                        changes.values() handledBy hoursStore.update
                    }
                }
            }

            fieldErrors(
                draft.messages.map { msgs ->
                    msgs.filter { it.path == TaskDraftLenses.estimateHours.id }.map { it.text }
                },
            )

            div("flex items-center gap-2 pt-2") {
                uiButton(ButtonVariant.Primary, extraClass = "flex-1") {
                    type("button")
                    +"Add Task"
                    clicks handledBy {
                        store.submitDraft()
                    }
                }

                uiButton(ButtonVariant.Secondary) {
                    type("button")
                    +"Reset"
                    clicks handledBy store.resetDraft
                }
            }
        }
    }
}

private fun RenderContext.taskListCard(store: TaskBoardStore) {
    uiCard {
        div("flex flex-wrap items-center justify-between gap-3") {
            div {
                h2("text-lg font-semibold text-white") { +"Task Queue" }
                p("text-xs text-slate-400") {
                    store.data
                        .map { state ->
                            val activeCount = state.items.count { !it.completed }
                            "$activeCount active of ${state.items.size} total"
                        }.renderText()
                }
            }

            div("flex flex-wrap items-center gap-1.5") {
                TaskFilter.entries.forEach { filterOption ->
                    button(
                        "rounded-lg px-3 py-1.5 text-xs font-medium transition",
                    ) {
                        className(
                            store.data.map { state ->
                                if (state.filter == filterOption) {
                                    "bg-indigo-600 text-white"
                                } else {
                                    "bg-slate-800 text-slate-300 hover:bg-slate-700"
                                }
                            },
                        )
                        type("button")
                        +filterOption.label
                        clicks.map { filterOption } handledBy store.setFilter
                    }
                }

                uiButton(ButtonVariant.Ghost, extraClass = "px-2.5 py-1.5 text-xs") {
                    type("button")
                    +"Clear Done"
                    clicks handledBy store.clearCompleted
                }
            }
        }

        div("mt-4 space-y-2.5") {
            store.filteredItems.renderEach(TaskItem::id) { item ->
                val tone =
                    when (item.priority) {
                        TaskPriority.HIGH -> BadgeTone.Danger
                        TaskPriority.MEDIUM -> BadgeTone.Warning
                        TaskPriority.LOW -> BadgeTone.Brand
                    }

                div(
                    cn(
                        "flex items-center justify-between gap-3 rounded-xl border border-slate-800 bg-slate-950/70 px-3.5 py-3",
                        if (item.completed) "opacity-65" else null,
                    ),
                ) {
                    div("min-w-0 flex-1 space-y-1") {
                        div("flex flex-wrap items-center gap-2") {
                            span(
                                cn(
                                    "truncate text-sm font-medium",
                                    if (item.completed) "line-through text-slate-400" else "text-white",
                                ),
                            ) {
                                +item.title
                            }
                            uiBadge(item.priority.label, tone)
                        }
                        p("text-xs text-slate-400") {
                            +"${item.assigneeEmail} · ${item.estimateHours}h"
                        }
                    }

                    div("flex items-center gap-2") {
                        uiButton(
                            if (item.completed) ButtonVariant.Secondary else ButtonVariant.Ghost,
                            extraClass = "px-2.5 py-1 text-xs",
                        ) {
                            type("button")
                            +(if (item.completed) "Reopen" else "Done")
                            clicks.map { item.id } handledBy store.toggleTask
                        }

                        uiButton(ButtonVariant.Danger, extraClass = "px-2.5 py-1 text-xs") {
                            type("button")
                            +"Delete"
                            clicks.map { item.id } handledBy store.removeTask
                        }
                    }
                }
            }
        }
    }
}

private fun RenderContext.jsonPreviewCard(store: TaskBoardStore) {
    uiCard {
        div("flex items-center justify-between") {
            h2("text-sm font-semibold text-white") { +"Serialized Payload (kotlinx.serialization)" }
            uiBadge("JSON", BadgeTone.Neutral)
        }
        pre("mt-3 max-h-56 overflow-auto rounded-xl border border-slate-800 bg-slate-950 p-3 text-xs text-emerald-300") {
            store.data.map { it.exportedJson }.renderText()
        }
    }
}
