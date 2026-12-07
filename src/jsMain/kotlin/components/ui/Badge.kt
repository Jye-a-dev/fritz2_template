package components.ui

import dev.fritz2.core.RenderContext
import utils.cn

enum class BadgeTone {
    Neutral,
    Brand,
    Success,
    Warning,
    Danger,
}

fun RenderContext.uiBadge(
    text: String,
    tone: BadgeTone = BadgeTone.Neutral,
    extraClass: String = "",
) {
    val toneClasses =
        when (tone) {
            BadgeTone.Neutral -> "border-slate-700 bg-slate-800/80 text-slate-300"
            BadgeTone.Brand -> "border-indigo-500/30 bg-indigo-500/15 text-indigo-300"
            BadgeTone.Success -> "border-emerald-500/30 bg-emerald-500/15 text-emerald-300"
            BadgeTone.Warning -> "border-amber-500/30 bg-amber-500/15 text-amber-300"
            BadgeTone.Danger -> "border-rose-500/30 bg-rose-500/15 text-rose-300"
        }

    span(
        cn(
            "inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium",
            toneClasses,
            extraClass,
        ),
    ) {
        +text
    }
}
