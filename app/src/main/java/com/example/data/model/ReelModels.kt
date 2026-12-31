package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

data class ReelScene(
    val sceneNumber: Int,
    val timeRange: String,
    val durationSec: Int,
    val visualDirection: String,
    val onScreenText: String,
    val voiceLine: String,
    val editCue: String
)

data class ReviewChecklist(
    val hookChecked: Boolean = false,
    val captionChecked: Boolean = false,
    val hashtagsChecked: Boolean = false,
    val copyrightChecked: Boolean = false,
    val safeZoneChecked: Boolean = false
) {
    val completedCount: Int
        get() = listOf(
            hookChecked,
            captionChecked,
            hashtagsChecked,
            copyrightChecked,
            safeZoneChecked
        ).count { it }

    val allChecked: Boolean
        get() = completedCount == 5
}

data class TrendingTopic(
    val topic: String,
    val hookPreview: String,
    val viralAngle: String,
    val niche: String,
    val suggestedDuration: Int,
    val whyItWorks: String
)

data class GeneratedReelPackage(
    val title: String,
    val topic: String,
    val language: String,
    val niche: String,
    val tone: String,
    val durationSeconds: Int,
    val hook: String,
    val voiceoverText: String,
    val caption: String,
    val hashtags: String,
    val scenes: List<ReelScene>
)

data class ReelProject(
    val id: Long = 0L,
    val title: String,
    val topic: String,
    val language: String,
    val niche: String,
    val tone: String,
    val durationSeconds: Int,
    val aspectRatio: String = "9:16",
    val hook: String,
    val voiceoverText: String,
    val caption: String,
    val hashtags: String,
    val scenes: List<ReelScene>,
    val captionStyle: String = "Gold Cinematic",
    val voicePitch: Float = 0.72f,
    val voiceRate: Float = 0.94f,
    val isApprovedForPublish: Boolean = false,
    val reviewChecklist: ReviewChecklist = ReviewChecklist(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

object ReelCatalog {
    val languages = listOf("Hinglish", "Hindi")
    val niches = listOf(
        "Motivation",
        "Attitude & Shayari",
        "Tech & AI",
        "Dark Facts",
        "Finance",
        "Fitness",
        "Comedy",
        "Life Lessons"
    )
    val tones = listOf(
        "Intense Devil",
        "Deep Emotional",
        "High-Energy Viral",
        "Calm Storyteller"
    )
    val durations = listOf(15, 30, 45, 60)
    val captionStyles = listOf("Gold Cinematic", "Bold Viral", "Minimal Ivory")

    val quickTopicPrompts = listOf(
        "Silent hustle vs loud flexing",
        "3 free AI tools nobody tells students",
        "Why 90% people quit after 7 days",
        "Middle-class mindset trap in India",
        "Late night gym discipline truth"
    )
}

object ReelJsonCodec {
    fun encodeScenes(scenes: List<ReelScene>): String {
        val array = JSONArray()
        scenes.forEach { scene ->
            val obj = JSONObject()
            obj.put("sceneNumber", scene.sceneNumber)
            obj.put("timeRange", scene.timeRange)
            obj.put("durationSec", scene.durationSec)
            obj.put("visualDirection", scene.visualDirection)
            obj.put("onScreenText", scene.onScreenText)
            obj.put("voiceLine", scene.voiceLine)
            obj.put("editCue", scene.editCue)
            array.put(obj)
        }
        return array.toString()
    }

    fun decodeScenes(json: String): List<ReelScene> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                ReelScene(
                    sceneNumber = obj.optInt("sceneNumber", i + 1),
                    timeRange = obj.optString("timeRange", "0-${(i + 1) * 5}s"),
                    durationSec = obj.optInt("durationSec", 5),
                    visualDirection = obj.optString("visualDirection", ""),
                    onScreenText = obj.optString("onScreenText", ""),
                    voiceLine = obj.optString("voiceLine", ""),
                    editCue = obj.optString("editCue", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeChecklist(checklist: ReviewChecklist): String {
        val obj = JSONObject()
        obj.put("hookChecked", checklist.hookChecked)
        obj.put("captionChecked", checklist.captionChecked)
        obj.put("hashtagsChecked", checklist.hashtagsChecked)
        obj.put("copyrightChecked", checklist.copyrightChecked)
        obj.put("safeZoneChecked", checklist.safeZoneChecked)
        return obj.toString()
    }

    fun decodeChecklist(json: String): ReviewChecklist {
        if (json.isBlank()) return ReviewChecklist()
        return try {
            val obj = JSONObject(json)
            ReviewChecklist(
                hookChecked = obj.optBoolean("hookChecked", false),
                captionChecked = obj.optBoolean("captionChecked", false),
                hashtagsChecked = obj.optBoolean("hashtagsChecked", false),
                copyrightChecked = obj.optBoolean("copyrightChecked", false),
                safeZoneChecked = obj.optBoolean("safeZoneChecked", false)
            )
        } catch (_: Exception) {
            ReviewChecklist()
        }
    }
}

fun buildShareablePackText(project: ReelProject): String = buildString {
    appendLine("EDIT X DEVIL AI — REEL PACK (${project.aspectRatio} | ${project.durationSeconds}s)")
    appendLine("Title: ${project.title}")
    appendLine("Language: ${project.language} | Niche: ${project.niche} | Tone: ${project.tone}")
    appendLine()
    appendLine("🔥 VIRAL HOOK:")
    appendLine(project.hook)
    appendLine()
    appendLine("🎙️ DEEP MALE VOICEOVER:")
    appendLine(project.voiceoverText)
    appendLine()
    appendLine("🎬 SCENE-BY-SCENE PLAN:")
    project.scenes.forEach { scene ->
        appendLine("Scene ${scene.sceneNumber} (${scene.timeRange}): ${scene.visualDirection}")
        if (scene.onScreenText.isNotBlank()) appendLine("  Text: \"${scene.onScreenText}\"")
        if (scene.voiceLine.isNotBlank()) appendLine("  VO: ${scene.voiceLine}")
        if (scene.editCue.isNotBlank()) appendLine("  Edit/SFX: ${scene.editCue}")
    }
    appendLine()
    appendLine("📝 INSTAGRAM CAPTION:")
    appendLine(project.caption)
    appendLine()
    appendLine(project.hashtags)
}
