package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Sends a text prompt to the Gemini API and returns the generated string.
     * Gracefully checks for empty or placeholder API keys.
     */
    suspend fun generateContent(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API Key is placeholder. Prompt: $prompt")
            return@withContext "API_KEY_MISSING"
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$apiKey"

        try {
            // Construct request JSON using standard org.json library (available in Android SDK)
            val requestJson = JSONObject()
            
            // Contents
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            requestJson.put("contents", contentsArray)

            // System Instruction
            if (!systemInstruction.isNullOrBlank()) {
                val sysInstObj = JSONObject()
                val sysInstPartsArray = JSONArray()
                val sysInstPartObj = JSONObject()
                sysInstPartObj.put("text", systemInstruction)
                sysInstPartsArray.put(sysInstPartObj)
                sysInstObj.put("parts", sysInstPartsArray)
                requestJson.put("systemInstruction", sysInstObj)
            }

            // Generation config
            val genConfig = JSONObject()
            genConfig.put("temperature", 0.3) // Lower temperature for more structured, factual job matches
            requestJson.put("generationConfig", genConfig)

            val body = requestJson.toString().toRequestBody(JSON_MEDIA_TYPE)
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                if (response.isSuccessful && responseBody != null) {
                    val jsonResponse = JSONObject(responseBody)
                    val candidates = jsonResponse.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val content = candidates.getJSONObject(0).optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "No text generated.")
                        }
                    }
                    return@withContext "Error: Unexpected response structure"
                } else {
                    val errorCode = response.code
                    Log.e(TAG, "API call failed with code $errorCode: $responseBody")
                    
                    // Parse detailed error if available
                    val errorMsg = if (responseBody != null) {
                        try {
                            val errJson = JSONObject(responseBody)
                            errJson.optJSONObject("error")?.optString("message") ?: "HTTP error $errorCode"
                        } catch (e: Exception) {
                            "HTTP error $errorCode"
                        }
                    } else {
                        "HTTP error $errorCode"
                    }
                    return@withContext "Error: $errorMsg"
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during call: ${e.message}", e)
            return@withContext "Error connection failed: ${e.localizedMessage ?: "Unknown error"}"
        }
    }
}
