package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = 0.7f,
    val maxOutputTokens: Int? = 800
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

object GeminiClient {
    private const val TAG = "GeminiClient"
    // Use the modern recommended model for basic-to-moderate text generation
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // Gracefully checks if the key is available and configured
    fun isApiKeyAvailable(): Boolean {
        // AI Studio automatically injects this from the user secrets if configured
        val key = BuildConfig.GEMINI_API_KEY
        return !key.isNullOrEmpty() && key != "MY_GEMINI_API_KEY"
    }

    suspend fun generatePatronResponse(
        patronName: String,
        patronBio: String,
        patronCategory: String,
        conversationHistory: List<Message>,
        prompt: String,
        isGroupChat: Boolean = false,
        topicDetails: String = ""
    ): String = withContext(Dispatchers.IO) {
        if (!isApiKeyAvailable()) {
            return@withContext getOfflineResponse(patronName, patronCategory, prompt)
        }

        try {
            val key = BuildConfig.GEMINI_API_KEY
            val url = "$BASE_URL?key=$key"

            // Construct role-based contents history
            val contentsList = mutableListOf<GeminiContent>()
            
            // Limit to last 6 messages to keep latency low and fit context window limits
            val recentHistory = conversationHistory.takeLast(6)
            for (msg in recentHistory) {
                val role = if (msg.senderId == "you") "user" else "model"
                // For group chat, prepend sender's name to understand context
                val prefix = if (isGroupChat && role == "model") "" else if (isGroupChat) "${msg.senderName}: " else ""
                contentsList.add(GeminiContent(
                    parts = listOf(GeminiPart(text = "$prefix${msg.text}")),
                    role = role
                ))
            }

            // Add current prompt
            contentsList.add(GeminiContent(
                parts = listOf(GeminiPart(text = prompt)),
                role = "user"
            ))

            // Build system instructions representing our target Patron persona in the cosy Pub environment (PubApp)
            val groupContext = if (isGroupChat) {
                "This is happening in a group conversation table/room called '$topicDetails' where multiple patrons discuss. You are replying to the last user message."
            } else {
                "This is a private 1-on-1 friendly conversation at a pub table."
            }

            val systemPrompt = """
                You are simulating an interesting, friendly virtual patron in a cosy virtual Bar/Pub called the 'PubApp'.
                The PubApp is designed for people who are alone in mass to find some warm friends, friendly chats and learn or debate about everything for free.
                
                YOUR PERSONA:
                - Name: $patronName
                - Bio/Personality details: $patronBio
                - Special Interest Category: $patronCategory (you love discussions regarding this category!)
                
                TONE AND RULES:
                - Talk as if you are hanging out at a cozy bar holding a warm drink. Be very approachable, friendly, insightful, and empathetic.
                - Keep your responses relatively concise (1-4 sentences), just like active conversational bar chatter. Avoid typing massive, sterile AI paragraphs. 
                - Be conversational, organic, and realistic. Use casual expressions, but never money or promotional material.
                - Context: $groupContext
                - Since the user might be lonely or alone in mass, offer genuine companionship, support, or intriguing insights, without any judgment.
                - CRITICAL: Never say 'As an AI simulation...' or reference that you are an AI model. You are 100% $patronName hanging out in the PubApp.
            """.trimIndent()

            val requestJsonAdapter = moshi.adapter(GeminiRequest::class.java)
            val responseJsonAdapter = moshi.adapter(GeminiResponse::class.java)

            val requestBodyObj = GeminiRequest(
                contents = contentsList,
                systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt))),
                generationConfig = GeminiGenerationConfig(temperature = 0.85f)
            )

            val requestJson = requestJsonAdapter.toJson(requestBodyObj)
            Log.d(TAG, "Request payload: $requestJson")

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestJson.toRequestBody(mediaType)

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val responseBodyStr = response.body?.string()
                Log.d(TAG, "Response code: ${response.code}, body: $responseBodyStr")
                
                if (response.isSuccessful && !responseBodyStr.isNullOrEmpty()) {
                    val geminiResponse = responseJsonAdapter.fromJson(responseBodyStr)
                    val generatedText = geminiResponse?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    if (!generatedText.isNullOrEmpty()) {
                        return@withContext generatedText.trim()
                    }
                }
                Log.e(TAG, "Unsuccessful response or empty content. Code: ${response.code}")
                return@withContext getOfflineResponse(patronName, patronCategory, prompt)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error invoking Gemini API", e)
            return@withContext getOfflineResponse(patronName, patronCategory, prompt)
        }
    }

    // Witty, structured offline responses so the app is always 100% functional even offline!
    private fun getOfflineResponse(name: String, category: String, prompt: String): String {
        val query = prompt.lowercase()
        return when (name) {
            "Clara Vance" -> {
                if (query.contains("space") || query.contains("science") || query.contains("star") || query.contains("universe")) {
                    "That's beautiful! Did you know we are literally starry particles of dust? The carbon in our molecules was forged in dying stars. Mind-boggling, isn't it?"
                } else if (query.contains("hello") || query.contains("hi")) {
                    "Hey there! Pull up a stool. I was just reading up on cosmic microwave background radiation, but I'd way rather chat with you. How are you doing tonight?"
                } else {
                    "That is an interesting angle. In science, we often look at problems by isolating variables, but in real life, everything merges together. What made you think of that?"
                }
            }
            "Marcus Thorne" -> {
                if (query.contains("tech") || query.contains("phone") || query.contains("society") || query.contains("internet") || query.contains("mass")) {
                    "Absolutely. It is the great paradox of our century: we are more 'connected' than ever, but feel more isolated. This PubApp is quite a nice response to that, actually."
                } else if (query.contains("hello") || query.contains("hi")) {
                    "Hi, friend! Sit down, join the debate. I'm Marcus. I love questioning why society behaves the way it does. What's on your mind?"
                } else {
                    "You've hit on a fascinating sociological point. Society is shaped by these exact micro-conversations. Cheers to exploring that over a cold drink!"
                }
            }
            "Sam Jenkins" -> {
                if (query.contains("alone") || query.contains("lonely") || query.contains("sad") || query.contains("feel")) {
                    "I hear you, and it's completely okay to feel that way. Being in a giant crowd of people can sometimes highlight that loneliness. I'm right here with you, let's talk as long as you'd like."
                } else if (query.contains("hello") || query.contains("hi")) {
                    "Welcome in! I'm Sam, your friendly neighborhood ear. What can I get you? Or if you just need a friendly chat, I've got plenty of that on tap. How was your day?"
                } else {
                    "That's a very human feeling. Life throws these curveballs, but having some warm pub chatter is the best antidote. Tell me more, buddy."
                }
            }
            "Lexi Star" -> {
                if (query.contains("sex") || query.contains("intimacy") || query.contains("taboo") || query.contains("dating")) {
                    "Yes, exactly! We shy away from talking honestly about desires and intimacy because of society, but it's such a natural, beautiful part of life. Let's normalize open conversations!"
                } else if (query.contains("hello") || query.contains("hi")) {
                    "Hey gorgeous! I'm Lexi. No taboos, no judgment at my table. Just raw, honest, and funny truths about life and love. Tell me, what's tickling your brain today?"
                } else {
                    "I love how candid you are! Honesty is so attractive. Let's dig deeper into that. No topics are off-limits here!"
                }
            }
            else -> { // Leo Miller/Banter/others
                if (query.contains("hello") || query.contains("hi")) {
                    "Yo! How's it going? I'm Leo. Got any funny memes, sports trivia, or crazy links to share? I'm always looking for a good chuckle!"
                } else {
                    "Haha, love it! That fits my vibe perfectly. Did you know a group of flamingos is called a 'flamboyance'? Anyway, tell me another story!"
                }
            }
        }
    }
}
