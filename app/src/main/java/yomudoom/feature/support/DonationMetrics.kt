package yomudoom.feature.support

import eu.kanade.tachiyomi.BuildConfig
import eu.kanade.tachiyomi.network.NetworkHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import logcat.LogPriority
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import tachiyomi.core.common.Constants
import tachiyomi.core.common.preference.Preference
import tachiyomi.core.common.preference.PreferenceStore
import tachiyomi.core.common.util.system.logcat
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get
import java.util.concurrent.TimeUnit

/**
 * Anonymous, aggregated counter for the support screen (shared `donation-metrics` worker).
 *
 * Sends only `{app, event, unique}`: no identifiers, device info or personal data.
 * Fire-and-forget on IO with a short timeout; every failure is swallowed.
 */
object DonationMetrics {

    const val SUPPORT_VIEW = "support_view"
    const val DONATE_CLICK_PATREON = "donate_click_patreon"
    const val DONATE_CLICK_STRIPE = "donate_click_stripe"
    const val DONATE_COPY_PIX = "donate_copy_pix"

    private const val APP_ID = "yomudoom"
    private val JSON = "application/json; charset=utf-8".toMediaType()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    private val client: OkHttpClient by lazy {
        Injekt.get<NetworkHelper>().client.newBuilder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(3, TimeUnit.SECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .callTimeout(3, TimeUnit.SECONDS)
            .cache(null)
            .build()
    }

    fun track(event: String) {
        if (BuildConfig.DEBUG) return
        scope.launch {
            try {
                // Serialised so two quick taps never both report unique = true.
                mutex.withLock {
                    val sentFlag = sentFlag(event)
                    val unique = !sentFlag.get()
                    if (send(event, unique) && unique) sentFlag.set(true)
                }
            } catch (e: Throwable) {
                logcat(LogPriority.DEBUG, e) { "Donation metrics send failed" }
            }
        }
    }

    private fun sentFlag(event: String): Preference<Boolean> =
        Injekt.get<PreferenceStore>().getBoolean(Preference.appStateKey("donation_metrics_sent_$event"), false)

    private fun send(event: String, unique: Boolean): Boolean {
        val body = """{"app":"$APP_ID","event":"$event","unique":$unique}""".toRequestBody(JSON)
        val request = Request.Builder()
            .url(Constants.URL_DONATION_METRICS_EVENT)
            .header("User-Agent", "YomuDoom")
            .post(body)
            .build()
        return client.newCall(request).execute().use { it.isSuccessful }
    }
}
