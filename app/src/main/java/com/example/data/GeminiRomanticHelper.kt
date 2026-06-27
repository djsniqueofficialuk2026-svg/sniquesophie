package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

object GeminiRomanticHelper {
    private const val TAG = "GeminiRomanticHelper"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private fun escapeJson(str: String): String {
        return str.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }

    suspend fun generateLoveContent(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API_KEY_MISSING"
        }

        val requestBodyJson = """
            {
                "contents": [
                    {
                        "parts": [
                            {
                                "text": "${escapeJson(prompt)}"
                            }
                        ]
                    }
                ],
                "generationConfig": {
                    "temperature": 0.85
                }
            }
        """.trimIndent()

        val requestBody = requestBodyJson.toRequestBody("application/json".toMediaType())
        val url = "$BASE_URL?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Request failed with code ${response.code}: $errBody")
                    return@withContext "Failed to generate romantic text. API returned error: ${response.code}"
                }

                val bodyString = response.body?.string() ?: return@withContext "Empty response from server"
                return@withContext extractTextFromResponse(bodyString)
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network exception during content generation", e)
            return@withContext "Network connection error: ${e.message}. Please check your connection."
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected exception during content generation", e)
            return@withContext "An unexpected error occurred: ${e.message}"
        }
    }

    private fun extractTextFromResponse(json: String): String {
        try {
            // Use Moshi to parse the JSON structure
            val mapAdapter = moshi.adapter(Map::class.java)
            val root = mapAdapter.fromJson(json) as? Map<*, *> ?: return "Error parsing response"
            val candidates = root["candidates"] as? List<*> ?: return "No response text generated"
            val candidate = candidates.firstOrNull() as? Map<*, *> ?: return "No candidates found"
            val content = candidate["content"] as? Map<*, *> ?: return "No content block"
            val parts = content["parts"] as? List<*> ?: return "No parts in content"
            val part = parts.firstOrNull() as? Map<*, *> ?: return "Empty parts block"
            return part["text"] as? String ?: "No text returned"
        } catch (e: Exception) {
            Log.e(TAG, "Moshi extraction failed, attempting regex fallback", e)
            // Fallback to simple regex if structure differs
            try {
                val regex = "\"text\"\\s*:\\s*\"([^\"]+)\"".toRegex()
                val match = regex.find(json)
                if (match != null) {
                    val raw = match.groupValues[1]
                    return raw.replace("\\n", "\n").replace("\\\"", "\"")
                }
            } catch (ex: Exception) {
                Log.e(TAG, "Regex fallback also failed", ex)
            }
            return "Failed to parse romantic text."
        }
    }
}
