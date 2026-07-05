package com.example.data

import android.util.Log
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.BuildConfig

object GeminiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private const val MODEL = "gemini-3.5-flash"

    suspend fun generateResponse(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API KEY NOT CONFIGURED.\n\nPlease configure your GEMINI_API_KEY in the Secrets panel of AI Studio to activate the Life Engine AI Coach."
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$apiKey"

        try {
            val rootJson = JSONObject()
            
            // Contents
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            rootJson.put("contents", contentsArray)

            // System Instruction if provided
            if (systemInstruction != null) {
                val sysInstObj = JSONObject()
                val sysPartsArray = JSONArray()
                val sysPartObj = JSONObject()
                sysPartObj.put("text", systemInstruction)
                sysPartsArray.put(sysPartObj)
                sysInstObj.put("parts", sysPartsArray)
                rootJson.put("systemInstruction", sysInstObj)
            }

            val requestBody = rootJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e("GeminiClient", "API Error: Status ${response.code}, Body: $errBody")
                    return@withContext "AI Error: Received HTTP ${response.code} from Gemini. Please verify that your API key is correctly configured in the AI Studio Secrets panel."
                }

                val responseBody = response.body?.string() ?: ""
                Log.d("GeminiClient", "Raw response: $responseBody")
                
                if (responseBody.isBlank()) {
                    return@withContext "AI Error: Empty response body from Gemini."
                }

                val responseJson = JSONObject(responseBody)
                
                // Parse candidates
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    
                    // Check finishReason first
                    val finishReason = candidate.optString("finishReason", "")
                    if (finishReason.isNotEmpty() && finishReason != "STOP" && finishReason != "MAX_TOKENS") {
                        return@withContext "AI Response Interrupted: Finished with reason '$finishReason'."
                    }
                    
                    val content = candidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val text = parts.getJSONObject(0).optString("text", "")
                            if (text.isNotBlank()) {
                                return@withContext text
                            }
                        }
                    }
                }

                // Check for prompt feedback block
                val promptFeedback = responseJson.optJSONObject("promptFeedback")
                if (promptFeedback != null) {
                    val blockReason = promptFeedback.optString("blockReason", "")
                    if (blockReason.isNotEmpty()) {
                        return@withContext "AI Request Blocked: Blocked by Gemini safety filters (Reason: $blockReason)."
                    }
                }

                return@withContext "AI: Response returned empty or could not be fully parsed. Please refine your query."
            }
        } catch (e: Exception) {
            Log.e("GeminiClient", "Exception during Gemini API call", e)
            return@withContext "Connection Error: ${e.message}"
        }
    }
}
