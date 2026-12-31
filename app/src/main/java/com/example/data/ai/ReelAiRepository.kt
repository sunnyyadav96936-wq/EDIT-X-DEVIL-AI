package com.example.data.ai

import android.util.Log
import com.example.data.model.GeneratedReelPackage
import com.example.data.model.ReelScene
import com.example.data.model.TrendingTopic
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ReelAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val STUDIO_SYSTEM_INSTRUCTION = """
You are the lead viral Instagram Reels director and scriptwriter for EDIT X DEVIL, a bold luxury Indian creator brand.
You specialize in punchy, high-retention 9:16 vertical Reels for Indian audiences in Hindi (pure natural Devanagari script when Hindi is requested) and Hinglish (conversational Hindi written in Roman letters mixed with sharp English words).
Your hooks stop scrolling in under 2 seconds. Your deep male voiceover scripts feel cinematic, intense, commanding, and easy to read aloud with natural [pause] markers.
Always deliver original, copyright-safe, platform-safe content with zero spammy filler.
"""

class ReelAiRepository {

    private val reelPackageSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short punchy project title, 3 to 7 words"),
            "hook" to Schema.string(description = "Scroll-stopping opening 2-second hook line"),
            "voiceoverText" to Schema.string(
                description = "Full deep male voiceover script with dramatic pacing and [pause] cues"
            ),
            "caption" to Schema.string(
                description = "Engaging Instagram Reel caption with a strong CTA to comment or follow"
            ),
            "hashtags" to Schema.string(
                description = "Space-separated string of 8 to 12 targeted hashtags starting with #"
            ),
            "scenes" to Schema.array(
                description = "Ordered scene-by-scene 9:16 video production plan totaling target duration",
                items = Schema.obj(
                    properties = mapOf(
                        "sceneNumber" to Schema.integer(description = "1-based index"),
                        "timeRange" to Schema.string(description = "Timestamp range like 0-3s"),
                        "durationSec" to Schema.integer(description = "Scene duration in seconds"),
                        "visualDirection" to Schema.string(description = "What to shoot or place in 9:16 frame"),
                        "onScreenText" to Schema.string(description = "Short bold kinetic subtitle overlay"),
                        "voiceLine" to Schema.string(description = "Exact spoken voiceover line for this scene"),
                        "editCue" to Schema.string(description = "Transition, zoom, SFX, or color-grade note")
                    )
                )
            )
        )
    )

    private val trendingTopicsSchema = Schema.obj(
        properties = mapOf(
            "topics" to Schema.array(
                description = "Exactly 6 fresh viral Instagram Reel ideas for Indian creators",
                items = Schema.obj(
                    properties = mapOf(
                        "topic" to Schema.string(description = "Catchy viral Reel topic title"),
                        "hookPreview" to Schema.string(description = "Punchy opening line"),
                        "viralAngle" to Schema.string(description = "What makes this twist stand out"),
                        "suggestedDuration" to Schema.integer(description = "15, 30, 45, or 60"),
                        "whyItWorks" to Schema.string(description = "Brief psychology explaining high retention/shares")
                    )
                )
            )
        )
    )

    private fun reelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = reelPackageSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun trendingConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = trendingTopicsSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun voicePolishConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryReelModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            systemInstruction = content { text(STUDIO_SYSTEM_INSTRUCTION) },
            generationConfig = reelConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackReelModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            systemInstruction = content { text(STUDIO_SYSTEM_INSTRUCTION) },
            generationConfig = reelConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryTrendingModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            systemInstruction = content { text(STUDIO_SYSTEM_INSTRUCTION) },
            generationConfig = trendingConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackTrendingModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            systemInstruction = content { text(STUDIO_SYSTEM_INSTRUCTION) },
            generationConfig = trendingConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryVoiceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            systemInstruction = content { text(STUDIO_SYSTEM_INSTRUCTION) },
            generationConfig = voicePolishConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackVoiceModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            systemInstruction = content { text(STUDIO_SYSTEM_INSTRUCTION) },
            generationConfig = voicePolishConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateReelPackage(
        topic: String,
        language: String,
        niche: String,
        tone: String,
        durationSeconds: Int,
        customAngle: String,
        onProgressHint: (String) -> Unit = {}
    ): GeneratedReelPackage {
        val sceneCount = when (durationSeconds) {
            15 -> 4
            30 -> 5
            45 -> 6
            else -> 7
        }
        val languageInstruction = if (language.equals("Hindi", ignoreCase = true)) {
            "Write hook, voiceoverText, onScreenText, voiceLine, and caption in natural crisp Hindi (Devanagari script). Hashtags may use English/Hinglish tags."
        } else {
            "Write hook, voiceoverText, onScreenText, voiceLine, and caption in catchy modern Hinglish (Hindi written in Roman letters mixed with sharp English power words)."
        }
        val extraTwist = if (customAngle.isNotBlank()) "Extra creator direction: $customAngle" else ""

        val prompt = """
Create a viral 9:16 Instagram Reel blueprint for EDIT X DEVIL.
Topic: $topic
Language: $language
Niche: $niche
Tone: $tone
Target Duration: ${durationSeconds} seconds
Number of scenes: $sceneCount
$languageInstruction
$extraTwist

Requirements:
- Keep scene durations summing cleanly to about ${durationSeconds}s.
- Make hook punchy and scroll-stopping in the first 2 seconds.
- Write voiceoverText specifically for a DEEP, intense male narrator with [pause] markers where dramatic breath fits.
- Make visualDirection beginner-friendly (easy to shoot on phone or edit using stock B-roll in 9:16 vertical format).
- Keep onScreenText short (2-6 words per scene) so it pops in gold captions inside the 9:16 safe zone.
        """.trimIndent()

        onProgressHint("Crafting viral hook & ${sceneCount}-scene blueprint...")
        val jsonString = runWithFallback(primaryReelModel, fallbackReelModel) { model ->
            val buffer = StringBuilder()
            var receivedText = false
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    if (!receivedText) {
                        receivedText = true
                        onProgressHint("Writing voiceover, caption & hashtags...")
                    }
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty script. Please try again.")
        }

        val json = JSONObject(jsonString)
        val scenesJson = json.getJSONArray("scenes")
        val scenes = (0 until scenesJson.length()).map { i ->
            val obj = scenesJson.getJSONObject(i)
            ReelScene(
                sceneNumber = obj.optInt("sceneNumber", i + 1),
                timeRange = obj.optString("timeRange", "0-5s"),
                durationSec = obj.optInt("durationSec", (durationSeconds / sceneCount).coerceAtLeast(2)),
                visualDirection = obj.optString("visualDirection", ""),
                onScreenText = obj.optString("onScreenText", ""),
                voiceLine = obj.optString("voiceLine", ""),
                editCue = obj.optString("editCue", "")
            )
        }

        return GeneratedReelPackage(
            title = json.optString("title", topic.take(40)).ifBlank { topic.take(40) },
            topic = topic,
            language = language,
            niche = niche,
            tone = tone,
            durationSeconds = durationSeconds,
            hook = json.getString("hook"),
            voiceoverText = json.getString("voiceoverText"),
            caption = json.getString("caption"),
            hashtags = json.getString("hashtags"),
            scenes = scenes
        )
    }

    suspend fun generateTrendingTopics(
        niche: String,
        language: String
    ): List<TrendingTopic> {
        val langRule = if (language.equals("Hindi", ignoreCase = true)) {
            "Write topic titles and hookPreview in crisp Hindi (Devanagari). viralAngle and whyItWorks in clear Hinglish or Hindi."
        } else {
            "Write topic titles, hookPreview, viralAngle, and whyItWorks in punchy modern Hinglish."
        }
        val prompt = """
Generate 6 trending, high-retention Instagram Reel topic ideas right now for Indian creators.
Niche: $niche
Language: $language
$langRule
Focus on shareable, debate-starting, save-worthy vertical 9:16 concepts that beginners can film or edit today.
Avoid generic clichés.
        """.trimIndent()

        val jsonString = runWithFallback(primaryTrendingModel, fallbackTrendingModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned no trending topics. Please retry.")
        }

        val json = JSONObject(jsonString)
        val arr = json.getJSONArray("topics")
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            TrendingTopic(
                topic = obj.getString("topic"),
                hookPreview = obj.getString("hookPreview"),
                viralAngle = obj.optString("viralAngle", ""),
                niche = niche,
                suggestedDuration = obj.optInt("suggestedDuration", 30).let {
                    if (it in listOf(15, 30, 45, 60)) it else 30
                },
                whyItWorks = obj.optString("whyItWorks", "")
            )
        }
    }

    suspend fun polishVoiceover(
        draftText: String,
        language: String,
        deliveryStyle: String
    ): String {
        val prompt = """
Rewrite the following Reel voiceover script so it sounds commanding and unforgettable when read by a DEEP MALE voiceover artist.
Language: $language
Delivery Style: $deliveryStyle
Add natural [pause] cues where a bass drop or breath makes the line hit harder.
Return ONLY the polished voiceover script text with no intro or extra explanation.

Draft:
$draftText
        """.trimIndent()

        val output = runWithFallback(primaryVoiceModel, fallbackVoiceModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (output.isBlank()) {
            throw IllegalStateException("AI returned an empty voiceover rewrite.")
        }
        return output.trim()
    }
}

fun formatAiErrorMessage(e: Exception): String {
    val msg = e.message.orEmpty()
    val lower = msg.lowercase()
    return when {
        "app check" in lower || "403" in lower ->
            "Online AI is not configured or App Check verification was rejected (HTTP 403). Your saved local projects still work offline."
        "network" in lower || "unable to resolve host" in lower || "failed to connect" in lower ->
            "No internet connection detected. Connect to Wi-Fi or mobile data to use online AI generation."
        "quota" in lower || "429" in lower || "resource_exhausted" in lower ->
            "Online AI rate limit reached. Please wait a moment and try again."
        "timeout" in lower || "deadline" in lower ->
            "AI generation timed out. Check your connection and try again."
        msg.isNotBlank() -> msg
        else -> "Online AI generation failed. Please verify your internet connection and retry."
    }
}
