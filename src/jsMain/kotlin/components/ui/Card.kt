package components.ui

import dev.fritz2.core.HtmlTag
import dev.fritz2.core.RenderContext
import org.w3c.dom.HTMLDivElement
import utils.cn

fun RenderContext.uiCard(
    extraClass: String = "",
    block: HtmlTag<HTMLDivElement>.() -> Unit,
) {
    div(
        cn(
            "rounded-2xl border border-slate-800 bg-slate-900/75 p-5 shadow-xl shadow-black/20 backdrop-blur",
            extraClass,
        ),
        content = block,
    )
}
