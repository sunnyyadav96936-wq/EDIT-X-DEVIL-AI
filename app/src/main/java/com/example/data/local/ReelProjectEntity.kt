package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.ReelJsonCodec
import com.example.data.model.ReelProject

@Entity(tableName = "reel_projects")
data class ReelProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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
    val scenesJson: String,
    val captionStyle: String = "Gold Cinematic",
    val voicePitch: Float = 0.72f,
    val voiceRate: Float = 0.94f,
    val isApprovedForPublish: Boolean = false,
    val reviewChecklistJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

fun ReelProjectEntity.toDomain(): ReelProject = ReelProject(
    id = id,
    title = title,
    topic = topic,
    language = language,
    niche = niche,
    tone = tone,
    durationSeconds = durationSeconds,
    aspectRatio = aspectRatio,
    hook = hook,
    voiceoverText = voiceoverText,
    caption = caption,
    hashtags = hashtags,
    scenes = ReelJsonCodec.decodeScenes(scenesJson),
    captionStyle = captionStyle,
    voicePitch = voicePitch,
    voiceRate = voiceRate,
    isApprovedForPublish = isApprovedForPublish,
    reviewChecklist = ReelJsonCodec.decodeChecklist(reviewChecklistJson),
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ReelProject.toEntity(): ReelProjectEntity = ReelProjectEntity(
    id = id,
    title = title,
    topic = topic,
    language = language,
    niche = niche,
    tone = tone,
    durationSeconds = durationSeconds,
    aspectRatio = aspectRatio,
    hook = hook,
    voiceoverText = voiceoverText,
    caption = caption,
    hashtags = hashtags,
    scenesJson = ReelJsonCodec.encodeScenes(scenes),
    captionStyle = captionStyle,
    voicePitch = voicePitch,
    voiceRate = voiceRate,
    isApprovedForPublish = isApprovedForPublish,
    reviewChecklistJson = ReelJsonCodec.encodeChecklist(reviewChecklist),
    createdAt = createdAt,
    updatedAt = updatedAt
)
