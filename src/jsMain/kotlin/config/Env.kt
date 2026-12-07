package config

object Env {
    val appUrl: String by lazy {
        runCatching { js("__FRITZ2_APP_URL__") as? String }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: "http://localhost:5000"
    }

    val apiBaseUrl: String by lazy {
        runCatching { js("__FRITZ2_API_BASE_URL__") as? String }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: "http://localhost:8000/api"
    }
}
