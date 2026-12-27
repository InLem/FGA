package io.github.fate_grand_automata.runner

import android.net.Uri
import android.os.Build
import io.github.fate_grand_automata.prefs.core.PrefsCore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sends task events to a MacroDroid-compatible webhook.
 *
 * MacroDroid exposes query parameters as trigger variables, so the request uses GET rather than
 * putting the event details in a JSON body.
 */
@Singleton
class WebhookNotifier @Inject constructor(private val prefsCore: PrefsCore) {
    private fun detectedDeviceName(): String {
        val manufacturer = Build.MANUFACTURER.trim().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.trim()
        return when {
            model.isBlank() -> manufacturer.ifBlank { "Android device" }
            manufacturer.isBlank() || model.startsWith(manufacturer, ignoreCase = true) -> model
            else -> "$manufacturer $model"
        }
    }

    suspend fun send(message: String): Boolean = withContext(Dispatchers.IO) {
        val configuredUrl = prefsCore.webhookUrl.get().trim()
        if (configuredUrl.isBlank()) return@withContext false

        val uri = runCatching {
            Uri.parse(configuredUrl).also {
                require(it.scheme == "https")
                require(!it.host.isNullOrBlank())
            }.buildUpon()
                .appendQueryParameter("vol1", prefsCore.webhookDeviceName.get().trim().ifBlank { detectedDeviceName() })
                .appendQueryParameter("vol2", message.take(700))
                .build()
        }.getOrElse {
            Timber.w(it, "Webhook URL is invalid")
            return@withContext false
        }

        var connection: HttpURLConnection? = null
        try {
            connection = URL(uri.toString()).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", "FGA-Webhook")
            val code = connection.responseCode
            if (code !in 200..299) Timber.w("Webhook request failed with HTTP %d", code)
            code in 200..299
        } catch (e: Exception) {
            // A webhook failure must never interrupt or change the automation result.
            Timber.w(e, "Webhook request failed")
            false
        } finally {
            connection?.disconnect()
        }
    }
}
