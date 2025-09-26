package vn.edu.usth.api_translate

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import vn.edu.usth.api_translate.BuildConfig


object TranslatorClient {
    private val client = OkHttpClient()
    private const val ENDPOINT =
        "https://api.cognitive.microsofttranslator.com/translate?api-version=3.0&from=vi&to=en"

    suspend fun translateViToEn(labels: List<String>): List<String> =
        withContext(Dispatchers.IO) {
            val cleaned = labels.map { it.trim() }.filter { it.isNotEmpty() }
            if (cleaned.isEmpty()) return@withContext emptyList<String>()

            val payload = cleaned.joinToString(prefix = "[", postfix = "]", separator = ",") {
                "{\"Text\":\"${it.replace("\"", "\\\"")}\"}"
            }.toRequestBody("application/json".toMediaType())

            val req = Request.Builder()
                .url(ENDPOINT)
                .post(payload)
                .addHeader("Ocp-Apim-Subscription-Key", BuildConfig.AZURE_KEY)
                .addHeader("Ocp-Apim-Subscription-Region", BuildConfig.AZURE_REGION)
                .addHeader("Content-Type", "application/json")
                .build()

            client.newCall(req).execute().use { resp ->
                val text = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) error("Translate failed: ${resp.code} $text")
                val arr = JSONArray(text)
                List(arr.length()) { i ->
                    arr.getJSONObject(i)
                        .getJSONArray("translations")
                        .getJSONObject(0)
                        .getString("text")
                }
            }
        }
}
