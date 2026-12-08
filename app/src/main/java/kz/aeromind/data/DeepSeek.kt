package kz.aeromind.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

@Serializable private data class DsMessage(val content: String? = null)
@Serializable private data class DsChoice(val message: DsMessage)
@Serializable private data class DsResponse(val choices: List<DsChoice> = emptyList())

class DeepSeekProvider(private val model: String = "deepseek-flash") : LlmProvider {
    override suspend fun complete(apiKey: String, system: String, turns: List<ChatTurn>): String {
        val body = buildJsonObject {
            put("model", model)
            putJsonArray("messages") {
                addJsonObject { put("role", "system"); put("content", system) }
                turns.forEach { t -> addJsonObject { put("role", t.role); put("content", t.content) } }
            }
            putJsonObject("response_format") { put("type", "json_object") }
            put("temperature", 0.3)
            put("max_tokens", 700)
            put("stream", false)
        }.toString()
        val request = Request.Builder()
            .url("https://api.deepseek.com/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()
        val response = JSON.decodeFromString<DsResponse>(execute(request))
        return response.choices.firstOrNull()?.message?.content ?: throw IllegalStateException("Пустой ответ")
    }
}
