package com.trademindai.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

data class GeminiModel(val name: String, val displayName: String)

class GeminiDirectClient(private val keyStore: SecureApiKeyStore) {
    private val http = OkHttpClient.Builder().connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS).callTimeout(100, TimeUnit.SECONDS).build()
    private val base = "https://generativelanguage.googleapis.com/v1beta"
    private val media = "application/json; charset=utf-8".toMediaType()
    private fun key() = keyStore.read()?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("Simpan Gemini API key terlebih dahulu.")
    suspend fun listEligibleModels(): List<GeminiModel> = withContext(Dispatchers.IO) {
        val req = Request.Builder().url("$base/models").header("x-goog-api-key", key()).get().build()
        execute(req) { body ->
            val arr = body.optJSONArray("models") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val id = item.optString("name").substringAfterLast('/')
                    val match = Regex("^gemini-(\\d+)\\.(\\d+)(?:[-.]|$)").find(id) ?: continue
                    val major = match.groupValues[1].toIntOrNull() ?: continue
                    val minor = match.groupValues[2].toIntOrNull() ?: continue
                    val methods = item.optJSONArray("supportedGenerationMethods") ?: JSONArray()
                    val supported = (0 until methods.length()).any { methods.optString(it) == "generateContent" }
                    if (supported && (major > 3 || (major == 3 && minor >= 5))) {
                        add(GeminiModel(id, item.optString("displayName", id)))
                    }
                }
            }.distinctBy { it.name }.sortedBy { it.name }
        }
    }
    suspend fun testConnection(): String {
        val models = listEligibleModels()
        if (models.isEmpty()) throw IOException("Tidak ada model Gemini >= 3.5 yang mendukung generateContent pada API key ini.")
        return "Terhubung. Ditemukan ${models.size} model Gemini >= 3.5."
    }
    suspend fun generateText(model: String, prompt: String): String = withContext(Dispatchers.IO) {
        require(prompt.isNotBlank())
        require(Regex("^gemini-(\\d+)\\.(\\d+)(?:[-.]|$)").find(model)?.let {
            val a=it.groupValues[1].toInt(); val b=it.groupValues[2].toInt(); a>3 || (a==3 && b>=5)
        } == true) { "Model harus Gemini 3.5 atau lebih tinggi." }
        val payload = JSONObject().put("contents", JSONArray().put(JSONObject().put("parts",
            JSONArray().put(JSONObject().put("text", prompt)))))
        val req = Request.Builder().url("$base/models/$model:generateContent")
            .header("x-goog-api-key", key()).post(payload.toString().toRequestBody(media)).build()
        execute(req) { body ->
            val candidates = body.optJSONArray("candidates") ?: throw IOException("Jawaban Gemini tidak tersedia.")
            val parts = candidates.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts") ?: JSONArray()
            (0 until parts.length()).mapNotNull { parts.optJSONObject(it)?.optString("text")?.takeIf(String::isNotBlank) }
                .joinToString("\n").ifBlank { throw IOException("Jawaban Gemini kosong.") }
        }
    }
    private fun <T> execute(req: Request, parse: (JSONObject)->T): T {
        http.newCall(req).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            val body = if (raw.isBlank()) JSONObject() else JSONObject(raw)
            if (!response.isSuccessful) throw IOException(body.optJSONObject("error")?.optString("message") ?: "HTTP ${response.code}")
            return parse(body)
        }
    }
}
