package kz.aeromind.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

val JSON = Json { ignoreUnknownKeys = true; explicitNulls = false; coerceInputValues = true }

class HttpStatusException(val code: Int) : IOException("HTTP $code")

/** Без журналирования запросов: в заголовках может быть ключ DeepSeek. */
val HTTP: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(40, TimeUnit.SECONDS)
    .build()

suspend fun execute(request: Request): String = withContext(Dispatchers.IO) {
    HTTP.newCall(request).execute().use { response ->
        if (!response.isSuccessful) throw HttpStatusException(response.code)
        response.body.string()
    }
}

suspend fun getText(url: String): String = execute(
    Request.Builder().url(url).header("User-Agent", "AeroMind-Android-beta").build(),
)
