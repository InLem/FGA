package io.github.fate_grand_automata.runner

import android.net.Uri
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
    suspend fun send(event: String, task: String, reason: String): Boolean = withContext(Dispatchers.IO) {
        val configuredUrl = prefsCore.webhookUrl.get().trim()
        if (configuredUrl.isBlank()) return@withContext false

        val uri = runCatching {
            Uri.parse(configuredUrl).also {
                require(it.scheme == "https" || it.scheme == "http")
                require(!it.host.isNullOrBlank())
            }.buildUpon()
                .appendQueryParameter("event", event)
                .appendQueryParameter("task", task)
                .appendQueryParameter("reason", reason.take(500))
                .appendQueryParameter("timestamp", System.currentTimeMillis().toString())
                .appendQueryParameter("message", "$task: $event - $reason".take(700))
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
