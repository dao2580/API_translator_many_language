package vn.edu.usth.api_translate

import android.util.Log
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

object TranslatorClient {
    private const val TAG = "TranslatorClient"
    private const val ENDPOINT = "https://api.cognitive.microsofttranslator.com/translate"
    private const val API_VERSION = "3.0"
    // Timeout để không bị treo
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    @Throws(Exception::class)
    fun translateEnTo(text: String, targetLang: String): String {
        val url = buildString {
            append("$ENDPOINT?api-version=$API_VERSION")
            append("&from=en")
            append("&to=${URLEncoder.encode(targetLang, "UTF-8")}")
        }

        val jsonBody = """[{"Text":${text.safeJsonString()}}]"""
        val body = jsonBody.toRequestBody("application/json".toMediaType())

        Log.d(TAG, "URL=$url")
        Log.d(TAG, "keyLen=${BuildConfig.AZURE_TRANSLATOR_KEY.length}, region=${BuildConfig.AZURE_TRANSLATOR_REGION}")

        val request = Request.Builder()
            .url(url)
            .post(body)
            .addHeader("Ocp-Apim-Subscription-Key", BuildConfig.AZURE_TRANSLATOR_KEY)
            .addHeader("Ocp-Apim-Subscription-Region", BuildConfig.AZURE_TRANSLATOR_REGION)
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            Log.d(TAG, "HTTP ${resp.code}: $raw")
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code}: $raw")
            }
            val arr = JSONArray(raw)
            val translations = arr.getJSONObject(0).getJSONArray("translations")
            return translations.getJSONObject(0).getString("text")
        }
    }

    private fun String.safeJsonString(): String =
        "\"" + this.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r") + "\""
}
