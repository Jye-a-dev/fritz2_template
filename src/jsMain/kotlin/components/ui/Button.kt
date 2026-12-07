package components.ui

import dev.fritz2.core.HtmlTag
import dev.fritz2.core.RenderContext
import org.w3c.dom.HTMLButtonElement
import utils.cn

enum class ButtonVariant {
    Primary,
    Secondary,
    Ghost,
    Danger,
}

fun RenderContext.uiButton(
    variant: ButtonVariant = ButtonVariant.Primary,
    extraClass: String = "",
    block: HtmlTag<HTMLButtonElement>.() -> Unit,
): HtmlTag<HTMLButtonElement> {
    val variantClasses =
        when (variant) {
            ButtonVariant.Primary -> {
                "bg-indigo-600 text-white hover:bg-indigo-500 focus-visible:ring-indigo-400"
            }

            ButtonVariant.Secondary -> {
                "border border-slate-700 bg-slate-800 text-slate-100 hover:bg-slate-700 focus-visible:ring-slate-500"
            }

            ButtonVariant.Ghost -> {
                "text-slate-300 hover:bg-slate-800/80 hover:text-white focus-visible:ring-slate-500"
            }

            ButtonVariant.Danger -> {
                "border border-rose-500/30 bg-rose-500/15 text-rose-300 hover:bg-rose-500/25 focus-visible:ring-rose-400"
            }
        }

    return button(
        cn(
            "inline-flex items-center justify-center gap-2 rounded-lg px-3.5 py-2 text-sm font-medium transition",
            "focus-visible:outline-none focus-visible:ring-2 disabled:cursor-not-allowed disabled:opacity-50",
            variantClasses,
            extraClass,
        ),
        content = block,
    )
}
