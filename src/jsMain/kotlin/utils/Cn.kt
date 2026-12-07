package utils

fun cn(vararg classes: String?): String =
    classes
        .asSequence()
        .mapNotNull { it?.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(" ")
